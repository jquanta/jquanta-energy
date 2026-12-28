"""Makes the land and the countries on the maps, in exercises/src/main/resources/data/world/natural-earth.

    pip install pyshp shapely
    python3 tools/natural_earth.py

It downloads two files of Natural Earth, 1:50 million, and cuts Europe out of them. Natural Earth is in the public domain.
"""
import pathlib
import urllib.request

import shapefile
from shapely.geometry import box, shape

import prices

ADDRESS = "https://naturalearth.s3.amazonaws.com/"
HERE = pathlib.Path(__file__).parent
FOLDER = HERE.parent / "exercises/src/main/resources/data/world/natural-earth"
EUROPE = box(-12, 34.5, 35, 71.5)
# More land around it, so that a wide map has no edge in the middle of Russia
AROUND = box(-75, 12, 100, 82)


def read(name, folder):
    file = HERE / ".cache" / f"{name}.zip"
    if not file.exists():
        file.parent.mkdir(exist_ok=True)
        urllib.request.urlretrieve(f"{ADDRESS}{folder}/{name}.zip", file)
    return shapefile.Reader(str(file))


def write(name, title, area, smallest=.01):
    pieces = [p for p in getattr(area, "geoms", [area]) if p.geom_type == "Polygon" and p.area > smallest]
    with open(FOLDER / name, "w") as out:
        out.write(f"# {title}. Made with Natural Earth, 1:50 million: see SOURCE.md.\n"
                  "# After every line with \"part\", a new piece of land starts, and after \"hole\" a hole in it.\n"
                  "# Each place is a latitude and a longitude.\n")
        for piece in pieces:
            for word, ring in [("part", piece.exterior)] + [("hole", r) for r in piece.interiors]:
                out.write(word + "\n")
                out.writelines(f"{y:.3f}, {x:.3f}\n" for x, y in list(ring.coords)[:-1])


def main():
    (FOLDER / "countries").mkdir(parents=True, exist_ok=True)
    land = None
    for record in read("ne_50m_land", "50m_physical").shapes():
        piece = shape(record.__geo_interface__).buffer(0).intersection(AROUND)
        land = piece if land is None else land.union(piece)
    write("europe.csv", "The land of Europe, and what is around it", land.simplify(.03), .03)
    for item in read("ne_50m_admin_0_countries", "50m_cultural").iterShapeRecords():
        name = item.record["NAME_EN"].replace("Czech Republic", "Czechia")
        if name in prices.COUNTRIES:
            area = shape(item.shape.__geo_interface__).buffer(0).intersection(EUROPE)
            write(f"countries/{name.lower().replace(' ', '_')}.csv", name, area.simplify(.02))


if __name__ == "__main__":
    main()
