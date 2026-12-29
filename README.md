# JQuanta Energy

**Find out how we get our electricity and heat, in Java, with real data.** Warm a house without gas, get money for charging a car, and keep the lights on in a week without wind. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Heat pump or gas boiler?](exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.md) | 1 | One burns gas, the other takes heat out of cold air. Which one is cheaper, which one is cleaner, and where? |
| [When do you charge the car?](exercises/docs/level-1/2_charge_the_car/charge_the_car.md) | 1 | On 1 May 2026, you got money for using electricity. How much does waiting for the right hour save in a year? |
| [How do you store the wind?](exercises/docs/level-2/1_store_the_wind/store_the_wind.md) | 2 | Lift water, fill batteries, or make hydrogen. How big does each of them have to be, and how much do you lose? |
| [Where does the wind farm go?](exercises/docs/level-2/2_where_does_the_wind_farm_go/where_does_the_wind_farm_go.md) | 2 | Far out on the North Sea, the wind is stronger. But the water is deeper, and the cable gets longer. Which place is the best? |
| [Why so many volts?](exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.md) | 2 | A socket gives 230 volts. Why does a big power line need 380,000? |
| [A week without wind](exercises/docs/level-3/1_week_without_wind/week_without_wind.md) | 3 | In November 2024, the wind nearly stopped. Where did the electricity come from, and what would help the next time? |
| [Every car charges at six](exercises/docs/level-3/2_every_car_at_six/every_car_at_six.md) | 3 | Everybody comes home and plugs in the car. How many electric cars can one street have? |

- **Start:** open `exercises/src/main/java/jquanta/energy/exercises/level1/HeatPumpOrGas.java` and run it. You need Java 25 or newer.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Library:** the folder `lib` knows the prices of energy, the weather of cities and of the sea, wind turbines, and the cables on the bottom of the North Sea. [JQuanta Common](https://github.com/jquanta/jquanta-common) does the math on a round Earth, and draws the maps and the charts. One exercise also uses the formulas for electricity of [JQuanta Physics](https://github.com/jquanta/jquanta-physics).
- **Pages:** the [homepage](https://jquanta.dev/energy/) is `index.html`. There is also a page [for teachers](docs/for_teachers.md).
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again.

## Real data

All data are in `exercises/src/main/resources/data`, in a folder for each country or area, with a folder for each source in it. There, `SOURCE.md` tells where the data come from and what we changed, and `LICENSE.md` what you may do with them.

| Data | Area | Made by | License |
|---|---|---|---|
| [The temperature, the wind and the sun](exercises/src/main/resources/data/europe/era5/SOURCE.md) | Europe | Copernicus Climate Change Service | CC BY 4.0 |
| [The price of electricity in every hour](exercises/src/main/resources/data/europe/ember/SOURCE.md) | Europe | Ember | CC BY 4.0 |
| [The day of a household](exercises/src/main/resources/data/germany/bdew/SOURCE.md) | Germany | BDEW, from demandlib | MIT |
| [300 houses in Amersfoort](exercises/src/main/resources/data/netherlands/openstreetmap/SOURCE.md) | The Netherlands | OpenStreetMap contributors | ODbL 1.0 |
| [The land of Europe, and 26 countries](exercises/src/main/resources/data/world/natural-earth/SOURCE.md) | The whole world | Natural Earth | Public domain |

The programs that made these files are in `tools`. The ends of the cables, in `lib/src/main/resources/jquanta/energy/grid`, are real, and the bends in between are our own. They are not for navigation.

## For parents and teachers

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-energy/tree/solutions/exercises/src/main/java/jquanta/energy/exercises).

## Free to use

You may use, change and share the code and the texts under the [BSD 3-Clause license](LICENSE). The data have their own licenses, see the table above.
