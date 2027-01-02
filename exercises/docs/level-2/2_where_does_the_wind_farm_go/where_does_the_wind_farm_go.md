# Where does the wind farm go?

**Far out on the North Sea, the wind is stronger. But the water is deeper there, and the cable gets longer. Where do you put a wind farm, so that the electricity is as cheap as possible?**

![The sea, cut open. Near the coast, a wind turbine stands in water of 24 meters deep, with a cable of 41 kilometers. Far away, another one stands in water of 39 meters deep, with more wind and a cable of 247 kilometers](two_places.svg)

You get the whole North Sea to choose from: 314 squares, each of about 30 by 55 kilometers. For every square, you know how deep the sea is, and how hard the wind blew in every hour of 2025.

You will build a wind farm of **1 gigawatt** there: 67 turbines, each higher than nearly every building in Europe. The top of a blade reaches 270 meters. If you choose the wrong square, that costs billions.

- **Level:** 2, from about 15 years old
- **Energy:** the power of the wind, and what decides the price of electricity
- **Java:** a `Map` from wind to hours, sorting by your own rule, and maps in colors
- **You get:** [the wind and the depth of the whole North Sea](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/era5/north_sea_2025.csv), a real design of a turbine, and the code for the map

## The science: twice the wind, eight times the power

Wind is air that moves. What if it blows twice as fast?

- Every bit of air has 4 times as much energy.
- In every second, twice as much air comes by.

Together that's 4 × 2 = **8 times** as much power.

But a turbine has a limit. Ours reaches its largest power, **15 megawatts**, at 10.6 meters per second. When the wind is stronger, it doesn't give more. With less than 3 m/s, it stands still. In a heavy storm, above 25 m/s, it stops to stay safe.

The library knows this already: `TURBINE.power(wind)` gives you the power in any wind. Look at [`WindTurbine`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/grid/WindTurbine.java) if you want to see how.

**Guess first:** in the far north, the wind is 17% stronger than near the Dutch coast. But the cable is much longer, and the sea is much deeper. What does the electricity cost there, compared to the best place? **Less**, **about the same**, or **nearly twice as much**?

## Step 1: a map of the wind

Open `exercises/src/main/java/jquanta/energy/exercises/level2/WhereDoesTheWindFarmGo.java`. Every [`WindSquare`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/weather/WindSquare.java) has a `center`, a `depth`, and its `wind`: a `Map` that tells for each speed how long it blew that hard in 2025.

1. Finish the method `averageWind`. A wind that blows for 700 hours counts for more than one that blows for 10 hours.
2. How strong is the wind near the Dutch coast, `at(52.5, 4)`, and in the middle of the sea, `at(55.5, 4.5)`?
3. Show `windMap()`. Where is the most wind?

<details>
<summary>Hint</summary>

Go through the map with its entries. The key is the wind, and the value is the time:

```java
double sum = 0;
double hours = 0;
for (Map.Entry<Speed, Duration> entry
        : square.wind().entrySet()) {
    sum += entry.getKey().si * entry.getValue().si;
    hours += entry.getValue().si;
}
return new Speed(sum / hours, Speed.Unit.m_s);
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the North Sea in colored squares. Along the coasts, the average wind is less than 9 meters per second. It gets stronger to the north. Between Scotland and Norway, it is more than 10](wind_map.png)

</details>

<details>
<summary>The answer</summary>

2. **9.1 m/s** near the coast, and **9.7 m/s** in the middle.
3. In the north, between Scotland and Norway. The highest average is **10.6 m/s**, north of Shetland.

</details>

**Check yourself.** There are tests in `exercises/src/test/java/jquanta/energy/exercises/level2/WhereDoesTheWindFarmGoTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: how much electricity in a year?

Now you can't use the average wind. One hour of strong wind gives much more than two hours of half that wind. So for every wind speed, you need the power of the turbine, times the time that it blew like that.

Turbines in a farm also take wind from each other, and sometimes one is broken. We say that **85%** is left: `LEFT`.

1. Finish the method `energyInYear`.
2. How much does one turbine make in both squares?
3. In the middle of the sea, there is 6% more wind. If every hour had 6% more wind, the power of the wind would grow by about 19%. Do you get that much more energy from the turbine? Or less?

<details>
<summary>Hint</summary>

It looks like step 1, but now you add up energies:

```java
Power power = TURBINE.power(entry.getKey());
total = total.add(power.multiply(entry.getValue()));
```

</details>

<details>
<summary>The answer</summary>

2. **63.3 GWh** near the coast, and **68.8 GWh** in the middle. That's about half of what the turbine would make if it always had enough wind.
3. Only 9% more. For many hours, the turbine is at its limit already. Then more wind doesn't help.

</details>

## Step 3: what does it cost?

Building at sea is expensive. Our price list has three lines, for one turbine:

| | |
|---|---|
| The turbine and everything that costs the same everywhere | €40.5 million |
| For every meter of depth | €75,000 |
| For every kilometer of cable to the coast | €76,000 |

The first line also has a part of the transformer in it: a whole building at sea, that all the turbines share.

In deep water, the steel pole under the turbine has to be longer, and also thicker.

1. Finish the method `cable`. [`COAST`](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/java/jquanta/energy/exercises/level2/WhereDoesTheWindFarmGo.java#L46-L53) has 14 places where a cable can come on land. Which one is the closest?
2. Finish the method `cost`. What does one turbine cost in both squares?

<details>
<summary>Hint</summary>

`COAST.values()` gives you the places. `square.center().distanceTo(place)` is the distance, and `a.lt(b)` tells you if `a` is less than `b`.

For the cost, `FOR_METER_OF_DEPTH.times(...)` wants a plain number. `square.depth().getInUnit(Length.Unit.m)` gives it to you.

</details>

<details>
<summary>The answer</summary>

Near the coast, 24 meters deep and with 41 km of cable: **€45.4 million**. In the middle, 39 meters deep and with 247 km of cable: **€62.2 million**.

</details>

## Step 4: the price of the electricity

What must your electricity cost, to pay for all this? You borrow the money, and you pay it back in about 25 years. The turbine also needs repairs. We say that all of that together is **a tenth of the cost, every year**.

1. Finish the method `price`: the money for one year, divided by the energy of one year.
2. What is the price in both squares?
3. In water deeper than 60 meters, a pole on the bottom doesn't work anymore. Finish the method `possible`, that leaves those squares out. How many are left?
4. Finish the method `cheapest`, that sorts them. What are the best places? Show them with `priceMap()`.

<details>
<summary>Hint: sorting</summary>

An [`EnergyPrice`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/market/EnergyPrice.java) knows how to compare itself. So you only have to say what to sort by:

```java
List<WindSquare> sorted = new ArrayList<>(squares);
sorted.sort(Comparator.comparing(
        WhereDoesTheWindFarmGo::price));
return sorted;
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the North Sea with the price in colors. The cheapest squares are west of Denmark. Along the coasts of Germany, the Netherlands and England, it costs a bit more. The middle of the sea is the most expensive. The deep north is empty](price_map.png)

</details>

<details>
<summary>The answer</summary>

2. **€71.76** for one MWh near the coast, and **€90.43** in the middle.
3. **132** of the 314 squares.
4. The best five:

| Place | Depth | Cable | Price |
|---|---|---|---|
| 57.0, 7.5: northwest of Denmark | 32 m | 55 km | €67.01 |
| 57.0, 8.0: the square next to it, closer to the coast | 25 m | 36 km | €67.33 |
| 56.5, 7.5: west of Denmark | 34 m | 49 km | €67.51 |
| 55.5, 7.5: west of Esbjerg | 28 m | 58 km | €68.36 |
| 55.0, 8.0: near the island of Sylt | 22 m | 59 km | €69.46 |

Look at the first two. Number 1 has deeper water and a longer cable, but it still wins, because there is a bit more wind.

Real companies found the same coast. In the third square stands the largest wind farm of Denmark, Thor. In December 2026, the last of its 72 turbines was put up, in water of about 28 meters deep. And our first square, `at(52.5, 4)`, has two older Dutch wind farms in it, Luchterduinen and Prinses Amalia.

</details>

## Step 5: where the wind is the strongest

Find the square with the most wind of all 314. What would the electricity cost there, if a pole could stand on the bottom?

<details>
<summary>The answer</summary>

The square at 61.0, −2.5, north of Shetland, has an average of 10.6 m/s. But it is 216 meters deep, and the cable is 391 kilometers long. The price would be **€119.34** for one MWh. At the best place, it's €67.01.

So it costs **nearly twice as much**. The windiest place is a bad place for a wind farm.

</details>

There are turbines that float, tied to the bottom with chains. For them, the depth matters much less. They are still very expensive. But with them, you could use all those empty squares.

## Step 6: wind or sun?

Could you do the same with solar panels? They turn about 20% of the sunlight into electricity, and a part of that gets lost.

1. How many homes get their electricity from your farm of 67 turbines, at the best place? A home uses about 2,500 kWh a year.
2. How many square meters of solar panels make as much as **one** turbine: near Utrecht, and near Seville in Spain? The method `panels` is ready for you. The sunshine is in [`ClimateSquare`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/weather/ClimateSquare.java).

<details>
<summary>Hint</summary>

```java
List<ClimateSquare> land = ClimateSquare.fromResource(
        "/data/europe/era5/climate_2025.csv");
ClimateSquare utrecht = ClimateSquare.closest(land,
        new GeoPlace(52.1, 5.2));
```

</details>

<details>
<summary>The answer</summary>

1. 4.71 TWh a year, for about **1.9 million homes**.
2. **354,000 square meters** near Utrecht: 50 football fields for one turbine. Near Seville, **220,000 square meters**.

But don't choose too quickly. The sun shines most in summer, and the wind blows most in winter. A country that has both needs less storage.

</details>

## What it means for people

The sea looks empty, but it isn't. Ships sail along fixed routes. Fishermen have worked in the same places for hundreds of years, and can't go between the turbines anymore. Seals, porpoises and millions of birds live there too. In the Netherlands, turbines slow down in nights when very many birds fly over. For a few hours, the birds go first.

And cheap for whom? The cheapest places are close to the coast, where people see the turbines from the beach. Some find them beautiful, others find that their horizon is gone. A bit further away costs more, and everybody pays for that together. Who may decide about that?

## How sure is this?

- **Exact:** the sums, for every square and every wind speed.
- **From real sources:** the wind, the depth, the turbine, and how the cost grows with the depth and the cable.
- **Our choice:** the 85%, the tenth of the cost for every year, and the 14 places on the coast.

**Our price can be too low.** The price list comes from the Danish government. A Dutch study of 2026 looks at a wind farm without the transformer and the cable to the coast. It counts €2,603 for every kilowatt. With our list, that's about €2,170 near the coast. So the Dutch number is a fifth higher. In 2025, not one company wanted to build a new Dutch wind farm without help.

The Danish list is made for water of 20 to 40 meters deep, and cables of 20 to 100 kilometers. For longer cables, companies use direct current. That needs other machines, with other prices. In step 5, we go far outside the list. So there, our price is only a rough idea.

**Left out:**

- **Everything that is in the way:** ships, nature, fishing, sand, cables, and areas of the army.
- **The borders.** A cable goes to the closest coast, also if that is another country.
- **Other years.** We only have 2025. A real company looks at 20 years.
- **What is inside a square.** The depth is the average of 30 by 55 kilometers.

So use this map to **compare** places, and not to buy a wind farm. The best five are so close together that another year, or another price list, could change their order.

## Extra challenges

**How often does it stand still?** At the best place, how many hours in 2025 did the turbine not turn at all? And how many hours did it give its full power?

<details>
<summary>The answer</summary>

It stood still for **396 hours**, and it gave its full power for **3,639 hours**. That's 5 months of the year.

</details>

**A more expensive cable.** Make the cable twice as expensive. Does the best place change?

<details>
<summary>The answer</summary>

**Yes.** Now the square next to it wins, at 57.0, 8.0, for €71.41. Its cable is only 36 kilometers long. The old winner needs 55 kilometers, and falls to number 3, with €72.96.

So a bit more wind isn't always worth a longer cable. It depends on what the cable costs.

</details>

**Your own forbidden area.** Draw a nature reserve with `GeoPolygon.circle(place, radius)`, and leave out all squares with their center in it. `polygon.contains(place)` tells you. What if the reserve is a circle of 100 kilometers around the best place?

<details>
<summary>The answer</summary>

Then **124** of the 132 squares are left. The best one is now the square west of Esbjerg, for **€68.36**. That's only 2% more. So here, nature costs very little.

</details>

**A smaller turbine.** Make a `WindTurbine` with a diameter of 160 meters and a power of 8 megawatts. It catches the same part of the wind as the big one: 0.456. How much does it make at the best place, compared to the big one?

<details>
<summary>The answer</summary>

**35.0 GWh** a year, and the big one makes 70.3. That's about half.

Its blades catch the wind from a circle that is less than half as large. So for the same electricity, you need two poles in the sea instead of one.

</details>

**When the wind drops.** The turbine gives 6.5 MW at 8 m/s. Guess what it gives at 9 m/s, and check it.

<details>
<summary>The answer</summary>

**9.2 MW.** One meter per second makes a difference of 42%.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The wind, the depth and the sunshine:** ERA5 of the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union.
- **The turbine:** the [IEA 15-megawatt turbine](https://docs.nlr.gov/docs/fy20osti/75698.pdf). Researchers designed it, so that everybody can calculate with the same one.
- **The price list:** the [technology catalogue](https://ens.dk/en/analyses-and-statistics/technology-data-generation-electricity-and-district-heating) of the Danish Energy Agency, August 2026, table 7 of the chapter about wind at sea. It gives the costs for every megawatt, in euros of 2023. We calculated them for a turbine of 15 megawatts.
- **What it costs now:** the [advice of PBL](https://www.pbl.nl/en/downloads/pbl-2026-advice-offshore-wind-tender-2026-5971pdf) for a Dutch wind farm, 2026. Nobody wanted to build: a [letter of the Dutch government](https://english.rvo.nl/sites/default/files/2025-11/Letter-to-Parliament-Outcome-tender-Nederwiek-I-A-October2025.pdf), 2025.
- **Thor:** [RWE](https://thor.rwe.com/about), and [all turbines are up](https://www.rwe.com/en/press/rwe-offshore-wind-gmbh/2026-12-07-thor-all-turbines-installed-at-denmarks-largest-offshore-wind-farm/), December 2026.
- **The birds:** the [start-stop procedure](https://www.noordzeeloket.nl/en/functions-use/offshore-wind-energy/start-stop/movie-start-stop/shutting-down-offshore-wind-turbines-during-peak) of the Dutch government.
- **The land on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [Why so many volts?](../3_why_so_many_volts/why_so_many_volts.md), about the long way from the wind farm to the city, and what gets lost.
