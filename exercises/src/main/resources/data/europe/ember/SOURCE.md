# Ember

- **What:** the price of electricity on the day-ahead market, where power plants and energy companies trade for the next day:
  - **1 May 2026** in 26 countries, `2026-05-01.csv`
  - **6 and 7 November 2024** in the same countries, `2024-11-06.csv`
  - **4 to 10 November 2024** in the 5 countries around the North Sea, `week_2024_11.csv`
  - **All of 2025** in 8 countries, `year_2025.csv`
- **Made by:** [Ember](https://ember-energy.org/data/european-wholesale-electricity-price-data), from the data of ENTSO-E, EMR and SEMOpx
- **License:** Creative Commons Attribution 4.0 (CC BY 4.0). The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Prices: Ember, CC BY 4.0"
- **From:** [the hourly prices of all countries](https://storage.googleapis.com/emb-prod-bkt-publicdata/public-downloads/price/outputs/european_wholesale_electricity_price_data_hourly.zip), downloaded on 28 December 2026
- **What we changed:** the program [prices.py](../../../../../../../tools/prices.py) picks the days and the countries, and turns the time into Dutch time. `year_2025.csv` is in winter time all year, so that every day has 24 hours.
- **Good to know:**
  - The market trades in quarters of an hour since October 2025. Ember gives the average of each hour, so a single quarter can be higher or lower.
  - Norway, Sweden, Denmark and Italy have more than one price at the same time, one for each zone. Ember gives one number for the country. In the south of Norway, where the cables to the other countries begin, the price is often higher than that.
  - It is the price for companies. At home, taxes and the costs of the cables come on top.
