# ERA5, from the Copernicus Climate Change Service

- **What:** the weather, calculated back from millions of measurements, for squares of about 30 by 30 kilometers:
  - **The temperature of every day of 2025** in 24 cities, `cities_2025.csv`
  - **The days of 2025 at each temperature, and the sunshine**, for all of Europe in squares of 1 degree, `climate_2025.csv`
  - **The wind of 2025 over the North Sea**, and how deep the sea is, `north_sea_2025.csv`
  - **The wind and the sun of 4 to 10 November 2024**, for every hour, `week_2024_11.csv`
  - **The sun in Amersfoort on 1 May 2025**, for every hour, `sunny_day.csv`
- **Made by:** the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union, carried out by ECMWF
- **License:** Creative Commons Attribution 4.0 (CC BY 4.0), [since 2 July 2025](https://forum.ecmwf.int/t/cc-by-licence-to-replace-licence-to-use-copernicus-products-on-02-july-2025/13464). The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Contains modified Copernicus Climate Change Service information 2026"
- **From:** the [public copy at Google Cloud](https://github.com/google-research/arco-era5), downloaded on 28 December 2026. Neither the European Commission nor ECMWF is responsible for how we use it
- **What we changed:** the program [weather.py](../../../../../../../tools/weather.py) cuts Europe out of it. The temperature and the wind of 2025 are from one moment in every 3 hours. A day is a day in UTC. The wind is the wind at 100 meters above the ground or the water. A city gets the closest square with mostly land.
- **Good to know:** a square is much larger than a city, so a street in the center can be some degrees warmer. Over the sea, ERA5 is quite good for wind. On land, hills and houses make it less certain.
