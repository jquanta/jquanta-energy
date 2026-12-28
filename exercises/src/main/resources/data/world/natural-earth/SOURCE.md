# Natural Earth

- **What:** the land of Europe, `europe.csv`, and the outlines of 26 countries, in the folder `countries`
- **Made by:** [Natural Earth](https://www.naturalearthdata.com), by Tom Patterson, Nathaniel Vaughn Kelso and many others
- **License:** public domain. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Made with Natural Earth."
- **From:** [the land](https://naturalearth.s3.amazonaws.com/50m_physical/ne_50m_land.zip) and [the countries](https://naturalearth.s3.amazonaws.com/50m_cultural/ne_50m_admin_0_countries.zip), 1:50 million, downloaded on 28 December 2026
- **What we changed:** the program [natural_earth.py](../../../../../../../tools/natural_earth.py) cuts out Europe and the land around it, leaves out small islands and makes the lines a bit simpler. Of every country, only the part in Europe is there.
- **Good to know:** a coast can be a few kilometers off. The countries are the ones with a price in our data. This list doesn't choose a side about any border.
