"""Makes the weather files in exercises/src/main/resources/data/europe/era5, from ERA5 of the Copernicus Climate Change Service.

    pip install numpy numcodecs scipy
    python3 tools/weather.py

It reads the public copy of ERA5 at Google Cloud (gcp-public-data-arco-era5), about 20 GB in all, and keeps only Europe, in
the folder tools/.cache. So the first time it takes a while, and after that only seconds.
"""
import concurrent.futures
import datetime as dt
import pathlib
import struct
import time
import urllib.request

import numpy as np

BUCKET = "https://storage.googleapis.com/gcp-public-data-arco-era5/"
HOURLY = BUCKET + "ar/full_37-1h-0p25deg-chunk-1.zarr-v3/"
DAILY = BUCKET + "raw/date-variable-single_level/%Y/%m/%d/{}/surface.nc"
HERE = pathlib.Path(__file__).parent
CACHE = HERE / ".cache"
FOLDER = HERE.parent / "exercises/src/main/resources/data/europe/era5"

# Europe, in squares of 0.25 degrees: from 72 to 34 degrees north, and from 25 degrees west to 45 degrees east
FIRST_ROW, LAST_ROW = (90 - 72) * 4, (90 - 34) * 4 + 1
COLUMNS = np.r_[(360 - 25) * 4:1440, 0:45 * 4 + 1]
LATITUDES = 72 - np.arange(LAST_ROW - FIRST_ROW) / 4
LONGITUDES = np.r_[-25:0:.25, 0:45.01:.25]

CITIES = [("Amsterdam", 52.37, 4.90), ("Athens", 37.98, 23.73), ("Barcelona", 41.39, 2.17), ("Berlin", 52.52, 13.40),
          ("Brussels", 50.85, 4.35), ("Budapest", 47.50, 19.04), ("Copenhagen", 55.68, 12.57), ("Dublin", 53.35, -6.26),
          ("Helsinki", 60.17, 24.94), ("Lisbon", 38.72, -9.14), ("London", 51.51, -0.13), ("Madrid", 40.42, -3.70),
          ("Munich", 48.14, 11.58), ("Oslo", 59.91, 10.75), ("Paris", 48.86, 2.35), ("Prague", 50.08, 14.44),
          ("Rome", 41.90, 12.50), ("Stockholm", 59.33, 18.07), ("Tallinn", 59.44, 24.75), ("Utrecht", 52.09, 5.12),
          ("Vienna", 48.21, 16.37), ("Vilnius", 54.69, 25.28), ("Warsaw", 52.23, 21.01), ("Zagreb", 45.81, 15.98)]

# Where the wind of the Netherlands is caught: four places at sea and three on land. The same for its sun, five places on land
WIND_PLACES = [("Borssele", 51.70, 3.00), ("Hollandse Kust Zuid", 52.30, 4.00), ("Hollandse Kust Noord", 52.70, 4.25),
               ("Gemini", 54.00, 6.00), ("Flevoland", 52.50, 5.50), ("Groningen", 53.40, 6.80), ("Zeeland", 51.70, 4.20)]
SUN_PLACES = [(52, 5), (53, 6.5), (51.5, 4), (51.4, 5.8), (52.5, 6.3)]
# A place at sea, or near it, for each neighbor
NEIGHBORS = [("Denmark", 55.50, 7.80), ("Norway", 59.30, 4.50), ("United Kingdom", 53.90, 1.80), ("Germany", 54.40, 7.70)]

ERA5 = ("# Contains modified Copernicus Climate Change Service information 2026: ERA5, see SOURCE.md.\n")


def download(address, headers=None):
    for attempt in range(6):
        try:
            with urllib.request.urlopen(urllib.request.Request(address, headers=headers or {}), timeout=60) as answer:
                return answer.read(), answer.headers
        except OSError:
            if attempt == 5:
                raise
            time.sleep(1 + attempt)


def hourly(variable, moment):
    from numcodecs import Blosc
    number = int((moment - dt.datetime(1900, 1, 1)).total_seconds() // 3600)
    data = Blosc().decode(download(f"{HOURLY}{variable}/{number}.0.0")[0])
    return np.frombuffer(data, "<f4").reshape(721, 1440)[FIRST_ROW:LAST_ROW][:, COLUMNS]


def temperature(moment):
    return hourly("2m_temperature", moment) - 273.15


def wind(moment):
    return np.hypot(hourly("100m_u_component_of_wind", moment), hourly("100m_v_component_of_wind", moment))


def sun(day):
    """The sunshine on a flat square meter, in joules, for each of the 24 hours that begin at 23:00 UTC of the day before."""
    address = day.strftime(DAILY).format("surface_solar_radiation_downwards")
    header, answer = download(address, {"Range": "bytes=0-12000"})
    size = 721 * 1440 * 2
    start = int(answer["Content-Range"].split("/")[1]) - 24 * size
    number = lambda name, skip: struct.unpack(">d", header[header.index(name) + skip:][:8])[0]
    scale, offset = number(b"scale_factor", 20), number(b"add_offset", 20)
    hours = []
    for hour in range(24):
        first = start + hour * size + FIRST_ROW * 2880
        last = first + (LAST_ROW - FIRST_ROW) * 2880 - 1
        data, _ = download(address, {"Range": f"bytes={first}-{last}"})
        hours.append(np.frombuffer(data, ">i2").reshape(-1, 1440)[:, COLUMNS] * scale + offset)
    return np.maximum(np.stack(hours), 0).astype("f4")


def cached(name, function, moments):
    """The numbers of all moments, from the cache if they are there already."""
    file = CACHE / f"{name}.npy"
    if not file.exists():
        CACHE.mkdir(exist_ok=True)
        with concurrent.futures.ThreadPoolExecutor(24) as pool:
            np.save(file, np.stack(list(pool.map(function, moments))).astype("f4"))
        print("Downloaded", name)
    return np.load(file, mmap_mode="r")


def fixed(name, variable):
    """Something that doesn't change, such as the depth of the sea."""
    from scipy.io import netcdf_file
    file = CACHE / f"{name}.nc"
    if not file.exists():
        CACHE.mkdir(exist_ok=True)
        file.write_bytes(download(dt.date(2025, 6, 1).strftime(DAILY).format(name))[0])
    with netcdf_file(file, mmap=False, maskandscale=True) as data:
        return np.ma.filled(data.variables[variable][0].astype(float), np.nan)[FIRST_ROW:LAST_ROW][:, COLUMNS]


def moments(first, last, step):
    first = dt.datetime.fromisoformat(first)
    count = int((dt.datetime.fromisoformat(last) - first) / dt.timedelta(hours=step))
    return [first + dt.timedelta(hours=step * i) for i in range(count)]


def quarters(name, function):
    """All of 2025, one moment for every 3 hours."""
    edges = ["2025-01-01", "2025-04-01", "2025-07-01", "2025-10-01", "2026-01-01"]
    return np.concatenate([cached(f"{name}25_{i + 1}", function, moments(edges[i], edges[i + 1], 3)) for i in range(4)])


def spot(latitude, longitude):
    return int(np.argmin(abs(LATITUDES - latitude))), int(np.argmin(abs(LONGITUDES - longitude)))


def on_land(latitude, longitude, land):
    """The closest square with mostly land. Otherwise, a city at the coast gets the weather of the sea."""
    row, column = spot(latitude, longitude)
    around = [(r, c) for r in range(row - 3, row + 4) for c in range(column - 3, column + 4) if land[r, c] >= .5]
    return min(around, key=lambda p: (LATITUDES[p[0]] - latitude) ** 2
               + ((LONGITUDES[p[1]] - longitude) * np.cos(np.radians(latitude))) ** 2)


def main():
    FOLDER.mkdir(parents=True, exist_ok=True)
    land = fixed("land_sea_mask", "lsm")
    depth = fixed("model_bathymetry", "wmb")
    temperatures = quarters("t", temperature)
    days = temperatures.reshape(365, 8, *temperatures.shape[1:]).mean(1)
    dates = [dt.date(2025, 1, 1) + dt.timedelta(i) for i in range(365)]
    file = CACHE / "s25.npy"
    if not file.exists():
        cached("s25", lambda day: sun(day).sum(0), dates)
    sunshine = np.load(file, mmap_mode="r").sum(0) / 3.6e6

    with open(FOLDER / "cities_2025.csv", "w") as out:
        out.write("# The average temperature of every day of 2025 in 24 cities, in degrees Celsius.\n" + ERA5)
        out.write("# On top: each city, with its latitude and longitude.\n")
        for name, latitude, longitude in CITIES:
            out.write(f"city, {name}, {latitude}, {longitude}\n")
        places = [on_land(latitude, longitude, land) for _, latitude, longitude in CITIES]
        for i, date in enumerate(dates):
            out.write(f"{date}, " + ", ".join(f"{days[i][p]:.1f}" for p in places) + "\n")

    with open(FOLDER / "climate_2025.csv", "w") as out:
        out.write("# The weather of 2025 in squares of 1 by 1 degree, only on land.\n" + ERA5)
        out.write("# The middle of the square: latitude, longitude. The sunshine of the year on a flat square meter, in kWh.\n"
                  "# Then a temperature in degrees Celsius, and the number of days with that average temperature, with 1 degree\n"
                  "# more, with 2 degrees more, and so on.\n")
        for latitude in range(71, 35, -1):
            for longitude in range(-10, 33):
                p = spot(latitude, longitude)
                if land[p] < .5:
                    continue
                numbers = np.round(days[:, p[0], p[1]]).astype(int)
                low = numbers.min()
                counts = np.bincount(numbers - low)
                out.write(f"{latitude}, {longitude}, {sunshine[p]:.0f}, {low}, " + ", ".join(map(str, counts)) + "\n")

    winds = quarters("w", wind)
    with open(FOLDER / "north_sea_2025.csv", "w") as out:
        out.write("# The wind of 2025 over the North Sea and the water around it, 100 meters above the water, in squares of 0.5\n"
                  "# by 0.5 degrees.\n" + ERA5)
        out.write("# The middle of the square: latitude, longitude. The depth of the sea in meters.\n"
                  "# Then the number of hours with a wind of 0 m/s (less than 0.5), 1 m/s (0.5 to 1.5), 2 m/s, and so on.\n")
        for latitude in np.arange(61, 50.9, -.5):
            for longitude in np.arange(-3, 13.1, .5):
                p = spot(latitude, longitude)
                if land[p] >= .1 or np.isnan(depth[p]):
                    continue
                counts = np.bincount(np.round(winds[:, p[0], p[1]]).astype(int)) * 3
                out.write(f"{latitude}, {longitude}, {depth[p]:.0f}, " + ", ".join(map(str, counts)) + "\n")

    # The week without wind. In November, the clock in the Netherlands is 1 hour ahead of UTC
    november = cached("w_nov_full", wind, moments("2024-11-01", "2024-12-01", 1))
    light = cached("s_nov_full", sun, [dt.date(2024, 11, 1) + dt.timedelta(i) for i in range(30)]).reshape(720, *land.shape)
    with open(FOLDER / "week_2024_11.csv", "w") as out:
        out.write("# The wind and the sun of 4 to 10 November 2024, for every hour, in Dutch time.\n" + ERA5)
        out.write("# On top: the places where we take the wind, with their latitude and longitude.\n")
        for name, latitude, longitude in WIND_PLACES + NEIGHBORS:
            out.write(f"place, {name}, {latitude}, {longitude}\n")
        out.write("# The day and the hour. The wind at 100 meters in m/s, for each place. The sunshine in the Netherlands, the\n"
                  "# average of 5 places, on a flat square meter, in watts.\n")
        for i in range(168):
            hour = 3 * 24 - 1 + i
            values = [november[(hour, *spot(a, b))] for _, a, b in WIND_PLACES + NEIGHBORS]
            # A file of ERA5 gives the sunshine of the hour that ends at that moment
            shine = np.mean([light[(hour + 1, *spot(a, b))] for a, b in SUN_PLACES]) / 3600
            out.write(f"{dt.date(2024, 11, 4) + dt.timedelta(i // 24)}, {i % 24}, "
                      + ", ".join(f"{v:.1f}" for v in values) + f", {shine:.0f}\n")

    # A sunny holiday, for the solar panels of a street. In May, the clock is 2 hours ahead of UTC
    may = np.concatenate([cached("s_may", sun, [dt.date(2025, 4, 30), dt.date(2025, 5, 1)])]).reshape(48, *land.shape)
    with open(FOLDER / "sunny_day.csv", "w") as out:
        out.write("# The sunshine in Amersfoort on 1 May 2025, on a flat square meter, in watts, for every hour in Dutch time.\n"
                  + ERA5)
        for hour in range(24):
            out.write(f"{hour}, {may[(24 + hour - 2 + 1, *spot(52.19, 5.37))] / 3600:.0f}\n")


if __name__ == "__main__":
    main()
