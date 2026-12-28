"""Makes the street of Every car at six, in exercises/src/main/resources/data: 300 houses in Amersfoort, from OpenStreetMap,
and how much electricity a household uses during the day.

    pip install pyarrow shapely numpy demandlib
    python3 tools/houses.py

The houses come from Overture Maps, which has the buildings of OpenStreetMap as files that a computer can search quickly.
"""
import csv
import io
import pathlib
import pickle
import urllib.request

import numpy as np
import shapely.wkb

FILE = ("https://overturemaps-us-west-2.s3.amazonaws.com/release/2026-12-16.0/theme=buildings/type=building/"
        "part-00233-c7b5ee1b-77ea-5c7a-9e27-5fde8ec9fb61-c000.zstd.parquet")
# The parts of that large file with this neighborhood in it
PARTS = (71, 77, 88)
WEST, SOUTH, EAST, NORTH = 5.365, 52.188, 5.385, 52.200
CENTER = (52.1970, 5.3785)
HERE = pathlib.Path(__file__).parent
DATA = HERE.parent / "exercises/src/main/resources/data"


class Remote(io.RawIOBase):
    """A file on the internet, of which we read only the parts that we need."""

    def __init__(self, address):
        with urllib.request.urlopen(urllib.request.Request(address, method="HEAD")) as answer:
            self.size = int(answer.headers["Content-Length"])
        self.address, self.place = address, 0

    def readable(self):
        return True

    def seekable(self):
        return True

    def tell(self):
        return self.place

    def seek(self, offset, whence=0):
        self.place = (0, self.place, self.size)[whence] + offset
        return self.place

    def readinto(self, buffer):
        last = min(self.place + len(buffer), self.size) - 1
        if last < self.place:
            return 0
        request = urllib.request.Request(self.address, headers={"Range": f"bytes={self.place}-{last}"})
        with urllib.request.urlopen(request) as answer:
            data = answer.read()
        buffer[:len(data)] = data
        self.place += len(data)
        return len(data)


def buildings():
    file = HERE / ".cache/houses.pkl"
    if not file.exists():
        import pyarrow as pa
        import pyarrow.parquet as pq
        found = []
        parquet = pq.ParquetFile(io.BufferedReader(Remote(FILE), 1 << 20))
        for part in PARTS:
            table = parquet.read_row_group(part, columns=["geometry", "bbox", "class", "sources"])
            box = table["bbox"].combine_chunks()
            inside = ((np.array(box.field("xmin")) < EAST) & (np.array(box.field("xmax")) > WEST)
                      & (np.array(box.field("ymin")) < NORTH) & (np.array(box.field("ymax")) > SOUTH))
            found += table.filter(pa.array(inside)).to_pylist()
        file.parent.mkdir(exist_ok=True)
        file.write_bytes(pickle.dumps(found))
    return pickle.loads(file.read_bytes())


def houses():
    found = [item for item in buildings() if item["class"] == "house"]
    assert all(source["dataset"] == "OpenStreetMap" for item in found for source in item["sources"])
    shapes = [shapely.wkb.loads(item["geometry"]) for item in found]
    shapes = [s for s in shapes if s.geom_type == "Polygon"]
    away = lambda s: ((s.centroid.y - CENTER[0]) * 111.3) ** 2 + ((s.centroid.x - CENTER[1]) * 68.3) ** 2
    shapes = sorted(sorted(shapes, key=away)[:300], key=lambda s: (-round(s.centroid.y, 4), s.centroid.x))
    folder = DATA / "netherlands/openstreetmap"
    folder.mkdir(parents=True, exist_ok=True)
    with open(folder / "houses_amersfoort.csv", "w") as out:
        out.write("# 300 houses in Nieuwland, a part of Amersfoort. (c) OpenStreetMap contributors, ODbL 1.0: see SOURCE.md.\n"
                  "# On every line one house: the latitude and longitude of its corners.\n")
        for s in shapes:
            corners = list(s.simplify(.000003).exterior.coords)[:-1]
            out.write(", ".join(f"{y:.6f}, {x:.6f}" for x, y in corners) + "\n")


def household():
    import demandlib
    file = pathlib.Path(demandlib.__file__).parent / "bdew/bdew_data/h25.csv"
    with open(file, encoding="utf-8") as data:
        rows = list(csv.reader(data))
    names = list(zip(rows[0], rows[1]))
    winter, holiday = names.index(("Dezember", "WT")), names.index(("Mai", "FT"))
    folder = DATA / "germany/bdew"
    folder.mkdir(parents=True, exist_ok=True)
    with open(folder / "household_day.csv", "w") as out:
        out.write("# How much power one home in a street uses on average, in watts, in every quarter of an hour. The shape of the day\n"
                  "# comes from many households. We made the highest quarter 750 watts. Made with the profile H25 of BDEW, from demandlib: see SOURCE.md.\n"
                  "# The time at the start, a working day in December, and a Sunday or holiday in May.\n")
        # The transformer in the example of Stedin gives 225 kW to 300 homes on its busiest moment, so 750 W for each
        scale = 750 / max(float(row[winter]) for row in rows[2:])
        for row in rows[2:]:
            watts = [float(row[column]) * scale for column in (winter, holiday)]
            out.write(f"{row[0][:5]}, {watts[0]:.0f}, {watts[1]:.0f}\n")


if __name__ == "__main__":
    houses()
    household()
