"""Makes the electricity prices in exercises/src/main/resources/data/europe/ember, from the hourly prices of Ember.

    python3 tools/prices.py

You need Python 3.9 or newer, and nothing else.
"""
import csv
import datetime as dt
import io
import pathlib
import urllib.request
import zipfile

ADDRESS = ("https://storage.googleapis.com/emb-prod-bkt-publicdata/public-downloads/price/outputs/"
           "european_wholesale_electricity_price_data_hourly.zip")
HERE = pathlib.Path(__file__).parent
FOLDER = HERE.parent / "exercises/src/main/resources/data/europe/ember"
SOURCE = "# In euros for a megawatt-hour (MWh). Made by Ember, CC BY 4.0: see SOURCE.md.\n"

# The single days have all these countries, so that students can find their own
COUNTRIES = ["Austria", "Belgium", "Bulgaria", "Croatia", "Czechia", "Denmark", "Estonia", "Finland", "France", "Germany",
             "Greece", "Hungary", "Italy", "Latvia", "Lithuania", "Netherlands", "Norway", "Poland", "Portugal", "Romania",
             "Slovakia", "Slovenia", "Spain", "Sweden", "Switzerland", "United Kingdom"]
YEAR_COUNTRIES = ["Denmark", "France", "Germany", "Netherlands", "Norway", "Poland", "Spain", "United Kingdom"]
NORTH_SEA = ["Netherlands", "Denmark", "Germany", "Norway", "United Kingdom"]


def read():
    file = HERE / ".cache/prices.zip"
    if not file.exists():
        file.parent.mkdir(exist_ok=True)
        urllib.request.urlretrieve(ADDRESS, file)
    prices = {}
    with zipfile.ZipFile(file) as archive:
        for country in COUNTRIES:
            with archive.open(f"{country}.csv") as data:
                for row in csv.reader(io.TextIOWrapper(data, "utf-8")):
                    if row[2] >= "2024" and row[0] == country and row[4]:
                        prices[country, dt.datetime.fromisoformat(row[2])] = float(row[4])
    return prices


def write(name, title, countries, first, hours, ahead, prices):
    """@param ahead how many hours the clock is ahead of UTC"""
    with open(FOLDER / name, "w") as out:
        out.write(title + SOURCE)
        out.write("day, hour, " + ", ".join(countries) + "\n")
        for i in range(hours):
            clock = dt.datetime.fromisoformat(first) + dt.timedelta(hours=i)
            row = [prices[country, clock - dt.timedelta(hours=ahead)] for country in countries]
            out.write(f"{clock.date()}, {clock.hour}, " + ", ".join(f"{price:.2f}" for price in row) + "\n")


def main():
    FOLDER.mkdir(parents=True, exist_ok=True)
    prices = read()
    write("2026-05-01.csv", "# The price of electricity on 1 May 2026, for every hour, in Dutch time.\n",
          COUNTRIES, "2026-05-01", 24, 2, prices)
    write("2024-11-06.csv", "# The price of electricity on 6 and 7 November 2024, for every hour, in Dutch time.\n",
          COUNTRIES, "2024-11-06", 48, 1, prices)
    write("week_2024_11.csv", "# The price of electricity from 4 to 10 November 2024, for every hour, in Dutch time.\n",
          NORTH_SEA, "2024-11-04", 168, 1, prices)
    write("year_2025.csv", "# The price of electricity in 2025, for every hour. All year in Dutch winter time, so every day has 24\n"
          "# hours. In summer, the clock on the wall is 1 hour later.\n",
          YEAR_COUNTRIES, "2025-01-01", 365 * 24, 1, prices)


if __name__ == "__main__":
    main()
