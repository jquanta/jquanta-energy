# Heat pump or gas boiler?

**A gas boiler burns gas to warm your house. A heat pump takes heat out of the cold air outside. Which one is cheaper, which one is cleaner, and does the answer change if you live somewhere else?**

![A warm house on a cold day. Heat leaks out through the roof and the walls. On the left, a gas boiler burns gas. On the right, a heat pump takes heat out of the cold air outside](heat_leaks.svg)

It's freezing outside. Still, a machine next to the house pulls heat out of the air. That sounds like a trick, but your fridge does it every day. It takes heat out of cold food, and gives it to the kitchen. Feel the back or the side of a fridge that is working: it's warm.

People argue a lot about heat pumps. "It's too cold here." "Electricity is far too expensive." You don't have to argue. You can calculate it, with the real weather of 2025 and the real prices of 2026.

- **Level:** 1, from about 13 years old
- **Energy:** how a house loses heat, and what a boiler and a heat pump do about it
- **Java:** your own methods, a `for` loop, units and a chart
- **You get:** [the temperature of every day of 2025 in 24 cities](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/era5/cities_2025.csv), and the prices of gas and electricity in 10 countries

## The science: you don't make heat, you replace it

A warm house loses heat all day, through the walls, the windows and the roof. If you do nothing, it gets as cold as outside. The heating only puts back what leaks away. The colder it is outside, the faster the heat leaks.

**Power** is how fast you use energy. We measure it in watts (W) or kilowatts (kW). **Energy** is what you use in the end, and what you pay for. We measure it in kilowatt-hours (kWh). Use a power of 1 kW for one hour, and you have used 1 kWh.

In Java, those are two different types: `Power` and `Energy`. If you mix them up, your program doesn't even start.

**Guess first:** with gas, the house in Amsterdam costs about €1,700 a year. What does the same warm house cost with a heat pump? **Less than half**, **about the same**, or **twice as much**?

## Step 1: how fast does the heat leak?

Open `exercises/src/main/java/jquanta/energy/exercises/level1/HeatPumpOrGas.java`. Our house loses **150 watts for every degree** that it is colder outside than **18 °C**. That is a house of about 100 square meters, with normal insulation.

Why 18, if it is 20 °C inside? People, lamps, computers and the sun give the last 2 degrees for free.

1. Finish the method `heatLoss`. When it is 18 °C or warmer outside, the heating stays off, so then the answer is `Power.ZERO`.
2. How much heat does the house lose when it is 0 °C outside? And at −10 °C?
3. How much energy is that in a whole day of 0 °C?

<details>
<summary>Hint</summary>

How many degrees colder is it than 18 °C? Then you take 150 W that many times:

```java
if (outside.ge(HEATING_OFF)) {   // greater or equal
    return Power.ZERO;
}
double degrees = HEATING_OFF.subtract(outside)
        .getInUnit(Temperature.Unit.K);
return LOSS_PER_DEGREE.scaleBy(degrees);
```

A difference between two temperatures is in kelvin (K). A step of 1 K is just as large as a step of 1 °C.

</details>

<details>
<summary>Hint: a whole day</summary>

A power times a time is an energy: `power.multiply(ONE_DAY)`. The method `kwh` makes a text of it.

</details>

<details>
<summary>The answer</summary>

2. **2.7 kW**, and **4.2 kW**. 2.7 kW is as much as 270 LED lamps of 10 watts.
3. **65 kWh.**

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/energy/exercises/level1/HeatPumpOrGasTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: a whole year of heat

`city("Amsterdam")` gives you a city, and `city.days()` all 365 days of 2025. Every day has an average temperature: `day.average()`.

Finish the method `heat`: add up the heat of all days. How much heat does the house in Amsterdam need?

<details>
<summary>Hint</summary>

```java
Energy total = Energy.ZERO;
for (CityWeather.Day day : city.days()) {
    // Add the heat of this day
}
return total;
```

`total = total.add(energy)` adds an energy.

</details>

<details>
<summary>The answer</summary>

**9,181 kWh.**

</details>

## Step 3: with gas

A boiler burns gas, but not all of the energy ends up in your house. Some of it goes out through the chimney. Our boiler gives **0.86 kWh of heat for every kWh of gas** on the bill.

1. Finish the method `gas`. How much gas do you need for the heat of step 2? More than the heat, or less?
2. How many cubic meters is that? One cubic meter of gas has 9.77 kWh. The method `cubicMeters` divides them.
3. What does it cost in the Netherlands? `country("Netherlands").gas()` is the price, and a price can calculate the `cost` of an energy.
4. Burning one cubic meter of gas gives 1.78 kilograms of CO₂. Finish the method `co2OfGas`. How much CO₂ is it in a year?

<details>
<summary>Hint</summary>

From every kWh of gas, you get only 0.86 kWh of heat. So you need more gas than heat: divide. An energy has a method for that, `heat.divideBy(BOILER)`.

For the CO₂, take `CO2_OF_CUBIC_METER` as many times as there are cubic meters, with `scaleBy`.

</details>

<details>
<summary>The answer</summary>

1. **10,676 kWh.**
2. **1,093 cubic meters.** An average home in the Netherlands uses 928, also for showers and cooking. So our house is a bit larger, or a bit older.
3. **€1,730** a year.
4. **1.95 tons of CO₂.** That's about as heavy as a big car, every year.

</details>

## Step 4: a pump for heat

A heat pump doesn't make heat. It moves heat that is already there. Even air of −10 °C still has a lot of heat in it: it could be much colder. The electricity is only for the moving. So **1 kWh of electricity can give 3 kWh of heat**, or more. The other 2 kWh come from the air outside.

How many times? That depends on how far the heat pump has to lift the heat: from the cold air to the warm water in your radiators. That's like carrying water up the stairs: every extra floor takes more work. A cold day makes it harder in two ways: the air is colder, and the water in the radiators has to be warmer.

The method `timesTheHeat` is ready for you. The formula in it comes from three researchers. They looked at many heat pumps, and at how well they work in real houses.

Print `timesTheHeat` for −10, 0, 7 and 15 °C. When is a heat pump at its best?

<details>
<summary>The answer</summary>

| Outside | 1 kWh of electricity gives |
|---|---|
| −10 °C | 1.79 kWh of heat |
| 0 °C | 2.60 kWh of heat |
| 7 °C | 3.36 kWh of heat |
| 15 °C | 4.06 kWh of heat |

It's at its best when you need it the least. But even at −10 °C, you get more heat than you pay for. A boiler never does that.

</details>

## Step 5: the same year with a heat pump

1. Finish the method `electricityOn`: the electricity for the heat of one day.
2. Finish the method `electricity`: add up the whole year. How much is it for Amsterdam?
3. What does it cost, and how much CO₂ does it give? `country("Netherlands").co2(electricity)` knows how clean the electricity is.
4. Draw a chart with both: the gas and the electricity of every day.

<details>
<summary>Hint: one day</summary>

First the heat of that day, as in step 2. Then divide by the number of times:

```java
return heat.divideBy(timesTheHeat(day.average()));
```

</details>

<details>
<summary>Hint: the chart</summary>

```java
SimpleChart chart = new SimpleChart("What do we use every day?");
chart.setXAxis("2025", Duration.Unit.day);
chart.setYAxis("Energy in a day", Energy.Unit.kWh);
for (CityWeather.Day day : city.days()) {
    Duration number = ONE_DAY.scaleBy(day.date().getDayOfYear());
    chart.addPoint("Electricity", number, electricityOn(day));
    // And the gas of that day
}
chart.show();
```

You need `import jquanta.common.charts.SimpleChart;` at the top of the file.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the 365 days of 2025 in Amsterdam. The red line, for gas, jumps between 40 and 85 kilowatt-hours in winter, and is zero for most of the summer. The blue line, for electricity, has the same shape, but stays far below it: at most 32 kilowatt-hours](year_chart.png)

</details>

<details>
<summary>The answer</summary>

2. **2,855 kWh.** Over the whole year, you get 3.22 times as much heat as electricity.
3. **€697**, and **0.72 tons of CO₂**.

And your guess? With €697 against €1,730, the heat pump costs **less than half**. It also gives only about a third of the CO₂.

How can that be? One kWh of electricity costs 1.5 times as much as one kWh of gas in the Netherlands. But you need 3.7 times less of it.

</details>

## Step 6: now move the house

Pick up the house and put it down in another country. `Country.ALL` is a list of 10 countries, each with a city, two prices and its electricity.

Make a table: what do gas and a heat pump cost in every country, and how much CO₂ do they give? Look for the country where the heat pump saves the most, and the one where it saves nothing.

<details>
<summary>Hint</summary>

```java
for (Country country : Country.ALL) {
    CityWeather city = city(country.city());
    Euro costOfGas = country.gas().cost(gas(heat(city)));
    // And the rest
}
```

</details>

<details>
<summary>The answer</summary>

| City | Heat | Gas | Heat pump | CO₂ of gas | CO₂ of the heat pump |
|---|---|---|---|---|---|
| Amsterdam, Netherlands | 9,181 kWh | €1,730 | €697 | 1.95 t | 0.72 t |
| Vienna, Austria | 10,246 kWh | €1,477 | €1,124 | 2.17 t | 0.40 t |
| Copenhagen, Denmark | 10,987 kWh | €1,547 | €840 | 2.33 t | 0.40 t |
| Paris, France | 8,208 kWh | €1,289 | €628 | 1.74 t | 0.10 t |
| Berlin, Germany | 10,560 kWh | €1,419 | €1,284 | 2.24 t | 1.19 t |
| Budapest, Hungary | 9,809 kWh | €376 | €375 | 2.08 t | 0.53 t |
| Dublin, Ireland | 9,763 kWh | €1,343 | €1,103 | 2.07 t | 0.74 t |
| Rome, Italy | 4,338 kWh | €575 | €365 | 0.92 t | 0.33 t |
| Madrid, Spain | 6,531 kWh | €600 | €479 | 1.38 t | 0.29 t |
| Stockholm, Sweden | 12,997 kWh | €3,326 | €1,380 | 2.75 t | 0.16 t |

It saves the most in **Stockholm**, the coldest city of them all. So "it's too cold here" isn't the point. In **Budapest**, it saves nothing: gas is very cheap there. In all ten cities, the heat pump gives less CO₂.

</details>

So what decides? Not so much the weather. It's the price of electricity, compared to the price of gas. A large part of both prices is tax, and people choose how high a tax is.

## What it means for people

The bill in this exercise is only for the energy. The machine itself is not in it. A heat pump often costs thousands of euros more than a boiler. If you own a house and have savings, you can earn that back. If you rent your home, your landlord decides. And if you have no savings, even a good plan can be out of reach. That's why many countries help people to pay for one.

A heat pump also hangs outside and makes some noise. And if a whole street gets one, the electricity cables have to carry much more on a cold day. You find out more about that in [Every car charges at six](../../level-3/2_every_car_at_six/every_car_at_six.md).

## How sure is this?

- **Exact:** the sums. All 365 days are in them.
- **From real sources:** the temperatures, the prices, the CO₂, the energy in the gas, and the formula for the heat pump.
- **Our choice:** the house. 150 watts for every degree is a normal house, but yours can be anything from 50 to 400. A house that loses twice as much costs twice as much, with both machines. So the winner stays the same. Our boiler is a good modern one.

**Left out:**

- **Hot water** for the shower.
- **The fixed part of the bill.** Without gas, you don't pay for the gas connection anymore. That's good for the heat pump.
- **CO₂ before the boiler.** For electricity, everything counts, also building the power stations. For gas, only the burning. Gas also leaks on its way to you, so the real number is higher.
- **The liquid inside a heat pump.** Some of these liquids warm up the Earth if they leak. New machines use better ones.

So a real bill can easily be a few hundred euros higher or lower. Check it with your own home: look up the gas or electricity that you used last year for heating. Then change `LOSS_PER_DEGREE` until your program gives the same.

## Extra challenges

**Warm feet.** Under a warm floor, the water isn't as hot as in radiators: `30 - 0.5 * degrees` instead of `40 - degrees`. How much electricity does that save?

<details>
<summary>The answer</summary>

2,538 kWh instead of 2,855. That's **11% less**. The heat pump doesn't have to lift the heat as far.

</details>

**A country that burns coal.** In Poland, one kWh of electricity gives 591 grams of CO₂. Is a heat pump in Warsaw cleaner than gas? And how dirty may electricity be before gas wins in Amsterdam?

<details>
<summary>The answer</summary>

In Warsaw, the heat pump gives **203 grams** of CO₂ for one kWh of heat, and gas gives **212**. That's nearly the same. But the heat pump gets cleaner every time a coal power station closes. The boiler doesn't.

In Amsterdam, gas wins only if one kWh of electricity gives more than **681 grams**.

</details>

**The coldest day.** Which day of 2025 was the coldest in Amsterdam? How much power does the heat pump use that day?

<details>
<summary>The answer</summary>

**25 December**, with −2.6 °C on average. The heat pump uses **1.31 kW**, all day long. You need that number again in [Every car charges at six](../../level-3/2_every_car_at_six/every_car_at_six.md).

</details>

**Your own house.** `ClimateSquare.fromResource("/data/europe/era5/climate_2025.csv")` has the days of 2025 for all of Europe, in squares of 1 degree. `ClimateSquare.closest(squares, place)` finds yours. How much heat would the house need where you live? And in Tromsø, in the far north of Norway?

<details>
<summary>The answer</summary>

In Tromsø: **20,887 kWh**, more than twice as much as in Amsterdam. For your own place, only your program knows.

</details>

**Better walls.** You have money for one thing: a heat pump, or better walls. With better walls, the house in Amsterdam loses only 75 watts for every degree. Which one saves more in a year? And what do they save together?

<details>
<summary>The answer</summary>

75 watts is half of 150, so you need half as much heat on every day.

| | Costs in a year | Saves |
|---|---|---|
| As it was, with gas | €1,730 | |
| Better walls, with gas | €865 | €865 |
| A heat pump | €697 | €1,033 |
| Both | €348 | €1,381 |

(We rounded every number at the end.)

The heat pump saves more. But look at "both": that's less than €865 and €1,033 together. With better walls, there is less left to save.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The temperatures:** ERA5 of the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union.
- **The formula for the heat pump:** [Time series of heat demand and heat pump efficiency for energy system modeling](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6773861/), by Oliver Ruhnau, Lion Hirth and Aaron Praktiknjo, 2019. The 0.85 in it is their correction for real houses.
- **The prices of electricity and gas:** Eurostat, first half of 2026, with all taxes, for a home with a normal use: [electricity](https://ec.europa.eu/eurostat/statistics-explained/index.php/Electricity_price_statistics) and [gas](https://ec.europa.eu/eurostat/statistics-explained/index.php/Natural_gas_price_statistics).
- **The CO₂ of electricity in 2025:** Ember, in [Our World in Data](https://ourworldindata.org/grapher/carbon-intensity-electricity).
- **The energy and the CO₂ of gas:** the [Netherlands list of fuels](https://english.rvo.nl/sites/default/files/2026-06/the-Netherlands-list-of-fuels-January-2026.pdf) of 2026.
- **The average home:** [Statistics Netherlands (CBS)](https://www.cbs.nl/nl-nl/longread/aanvullende-statistische-diensten/2026/de-energierekening-januari-2026?onepage=true), January 2026.

**Next:** [When do you charge the car?](../2_charge_the_car/charge_the_car.md), about a day on which you got money for using electricity.
