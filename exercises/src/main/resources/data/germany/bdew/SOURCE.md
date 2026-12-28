# The day of a household, from BDEW

- **What:** how much power a home uses on average in every quarter of an hour, `household_day.csv`: on a working day in December, and on a Sunday or holiday in May
- **Made by:** [BDEW](https://www.bdew.de/energie/standardlastprofile-strom/), the organization of German energy companies. It is their profile H25, of 2025
- **License:** we took it from [demandlib](https://github.com/oemof/demandlib), version 0.2.2, by the oemof developer group, with the MIT License. The text is in [LICENSE.md](LICENSE.md)
- **From:** [the Python package](https://pypi.org/project/demandlib/), downloaded on 28 December 2026
- **What we changed:** the program [houses.py](../../../../../../../tools/houses.py) takes two of the 36 kinds of days. It makes the busiest quarter in December 750 watts, because [an example of the Dutch company Stedin](https://www.stedin.net/-/media/project/online/files/duurzaamheid-en-innovatie/position-paper-slim-laden.pdf) has 300 homes that need 225 kilowatts together.
- **Good to know:** this is the average of very many homes. A single home is much more restless: 50 watts at night, and thousands when the oven is on.
