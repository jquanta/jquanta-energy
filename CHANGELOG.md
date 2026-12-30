# What changed

Every version of JQuanta Energy, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version, with the real weather and the real prices of Europe.

### The exercises

- [Heat pump or gas boiler?](https://jquanta.dev/energy/exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.html): warm the same house for a year in ten cities, and compare the costs and the CO₂.
- [When do you charge the car?](https://jquanta.dev/energy/exercises/docs/level-1/2_charge_the_car/charge_the_car.html): find the cheapest hours of 1 May 2026, when electricity cost less than nothing, and of a whole year.
- [How do you store the wind?](https://jquanta.dev/energy/exercises/docs/level-2/1_store_the_wind/store_the_wind.html): build a lake, batteries and hydrogen, and draw on a map how much land each of them needs.
- [Where does the wind farm go?](https://jquanta.dev/energy/exercises/docs/level-2/2_where_does_the_wind_farm_go/where_does_the_wind_farm_go.html): choose the best of 314 squares in the North Sea, with the real wind, the depth and the cable.
- [Why so many volts?](https://jquanta.dev/energy/exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.html): send 600 megawatts over 100 kilometers, and find out why more volts lose less heat. It comes from JQuanta Physics.
- [A week without wind](https://jquanta.dev/energy/exercises/docs/level-3/1_week_without_wind/week_without_wind.html): do the sums for every hour of a dark week in November 2024, and then change the country.
- [Every car charges at six](https://jquanta.dev/energy/exercises/docs/level-3/2_every_car_at_six/every_car_at_six.html): fill a street with electric cars until it goes wrong, and save it with a better program.

### The website

- [The homepage](https://jquanta.dev/energy/) shows all exercises.
- [For teachers](https://jquanta.dev/energy/docs/for_teachers.html) shows which topics the exercises cover, what they build on, and helps you choose an exercise, do it for real, and discuss it.
- Every exercise page starts with a guess, says how sure the answer is, and has the answers to the extra challenges.
- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.

### The library

- `Euro` and `EnergyPrice` are money, and the price of energy. A price can be negative. A price times an energy is a cost.
- `HourPrice` and `PriceTable` give the price of every hour, for many countries.
- `CityWeather` is the temperature of a city on every day, and `HourWeather` the wind and the sun in every hour.
- `WindSquare` is a piece of the sea with its wind and its depth, and `ClimateSquare` a piece of Europe with its sun and its temperatures.
- `WindTurbine` tells how much power you get from the wind.
- `Interconnector` is a cable between two countries. Six of them in the North Sea are ready.
- `House` is a real house on the map.

### Uses

- Java 25, DJUnits 6.1.0, JQuanta Common 0.7.0 for the charts and maps, and JQuanta Physics 0.2.0.
