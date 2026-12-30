# Where does the wind farm go?

**Far out on the North Sea, the wind is stronger. But the water is deeper there, and the cable gets longer. Where do you put a wind farm, so that the electricity is as cheap as possible?**

![The sea, cut open. Near the coast, a wind turbine stands in water of 24 meters deep, with a cable of 41 kilometers. Far away, another one stands in water of 39 meters deep, with more wind and a cable of 247 kilometers](two_places.svg)

You get the whole North Sea to choose from: 314 squares, each of about 30 by 55 kilometers. For every square, you know how deep the sea is, and how hard the wind blew in every hour of 2025.

You will build a wind farm of **1 gigawatt** there: 67 turbines, each higher than nearly every building in Europe. The top of a blade reaches 270 meters. If you choose the wrong square, that costs billions.

- **Level:** 2, from about 15 years old
- **Energy:** the power of the wind, and what decides the price of electricity
- **Java:** a `Map` from wind to hours, sorting by your own rule, and maps in colors
- **You get:** [the wind and the depth of the whole North Sea](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/era5/north_sea_2025.csv), a real design of a turbine, and the code for the map

Guess first: the wind in the far north is 17% stronger than near the Dutch coast. Is that enough to pay for a longer cable?

## The science: twice the wind, eight times the power

Wind is air that moves. If the wind blows twice as fast, every bit of air has 4 times as much energy. And also, twice as much air comes by in every second. Together that's 2 × 2 × 2 = **8 times** as much power.

But a turbine has a limit. Ours reaches its largest power, **15 megawatts**, at 10.6 meters per second. When the wind is stronger, it doesn't give more. With less than 3 m/s, it stands still. In a heavy storm, above 25 m/s, it stops to stay safe.

The library knows this already: `TURBINE.power(wind)` gives you the power in any wind. Look at [`WindTurbine`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/grid/WindTurbine.java) if you want to see how.

## Step 1: a map of the wind

Open `exercises/src/main/java/jquanta/energy/exercises/level2/WhereDoesTheWindFarmGo.java`. Every `WindSquare` has a `center`, a `depth`, and its `wind`: a `Map` that tells for each speed how long it blew that hard in 2025.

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

Now you can't use the average wind. (Why not? Think of the 8 times.) For every wind speed, you need the power of the turbine, times the time that it blew like that.

Turbines in a farm also take wind from each other, and sometimes one is broken. We say that **85%** is left: `LEFT`.

1. Finish the method `energyInYear`.
2. How much does one turbine make in both squares?
3. In the middle of the sea, there is 6% more wind. The power grows with 2 × 2 × 2, so do you get 3 × 6% more energy? Or less?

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
| The turbine and everything that costs the same everywhere | €15.9 million |
| For every meter of depth | €165,000 |
| For every kilometer of cable to the coast | €42,000 |

In deep water, the steel pole under the turbine has to be longer, but also much thicker.

1. Finish the method `cable`. [`COAST`](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/java/jquanta/energy/exercises/level2/WhereDoesTheWindFarmGo.java#L46-L53) has 14 places where a cable can come on land. Which one is the closest?
2. Finish the method `cost`. What does one turbine cost in both squares?

<details>
<summary>Hint</summary>

`COAST.values()` gives you the places. `square.center().distanceTo(place)` is the distance, and `a.lt(b)` tells you if `a` is less than `b`.

For the cost, `FOR_METER_OF_DEPTH.times(...)` wants a plain number. `square.depth().getInUnit(Length.Unit.m)` gives it to you.

</details>

<details>
<summary>The answer</summary>

Near the coast, 24 meters deep and with 41 km of cable: **€21.6 million**. In the middle, 39 meters deep and with 247 km of cable: **€32.7 million**.

</details>

## Step 4: the price of the electricity

What must your electricity cost, to pay for all this? You borrow the money, and you pay it back in about 25 years. The turbine also needs repairs. We say that all of that together is **a tenth of the cost, every year**.

1. Finish the method `price`: the money for one year, divided by the energy of one year.
2. What is the price in both squares?
3. In water deeper than 60 meters, a pole on the bottom doesn't work anymore. Finish the method `possible`, that leaves those squares out. How many are left?
4. Finish the method `cheapest`, that sorts them. What are the best places? Show them with `priceMap()`.

<details>
<summary>Hint: sorting</summary>

An `EnergyPrice` knows how to compare itself. So you only have to say what to sort by:

```java
List<WindSquare> sorted = new ArrayList<>(squares);
sorted.sort(Comparator.comparing(
        WhereDoesTheWindFarmGo::price));
return sorted;
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the North Sea with the price in colors. The cheapest squares are along the coasts of Denmark, Germany, the Netherlands and England. The middle of the sea is more expensive. The deep north is empty](price_map.png)

</details>

<details>
<summary>The answer</summary>

2. **€34.10** for one MWh near the coast, and **€47.55** in the middle.
3. **132** of the 314 squares.
4. The best five:

| Place | Depth | Cable | Price |
|---|---|---|---|
| 57.0, 8.0: northwest of Denmark | 25 m | 36 km | €32.15 |
| 55.0, 8.0: near the island of Sylt | 22 m | 59 km | €32.78 |
| 53.0, 4.5: near Texel | 16 m | 59 km | €33.26 |
| 55.5, 7.5: west of Esbjerg | 28 m | 58 km | €33.38 |
| 57.0, 7.5: a bit further from Denmark | 32 m | 55 km | €33.43 |

Real companies found the same coasts. Denmark's largest wind farm, Thor, was finished there at the end of 2026: 72 turbines, in water of 28 meters deep. And our first square, `at(52.5, 4)`, has two older Dutch wind farms in it, Luchterduinen and Prinses Amalia.

</details>

## Step 5: where the wind is the strongest

Find the square with the most wind of all 314. What would the electricity cost there, if a pole could stand on the bottom?

<details>
<summary>The answer</summary>

The square at 61.0, −2.5, north of Shetland, has an average of 10.6 m/s. But it is 216 meters deep, and the cable is 391 kilometers long. The price would be **€93.84**, nearly three times as much. The windiest place is one of the worst.

</details>

There are turbines that float, tied to the bottom with chains. They don't care much about the depth. They are still very expensive, but they would open up all those empty squares.

## Step 6: wind or sun?

Could you do the same with solar panels? They turn about 20% of the sunlight into electricity, and a part of that gets lost.

1. How many homes get their electricity from your farm of 67 turbines, at the best place? A home uses about 2,500 kWh a year.
2. How many square meters of solar panels make as much as **one** turbine: near Utrecht, and near Seville in Spain? The method `panels` is ready for you. The sunshine is in `ClimateSquare`.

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

1. 4.49 TWh a year, for about **1.8 million homes**.
2. **338,000 square meters** near Utrecht: 47 football fields for one turbine. Near Seville, **210,000 square meters**.

But don't choose too quickly. The sun shines in summer, and most wind blows in winter. A country that has both needs less storage.

</details>

## What it means for people

The sea looks empty, but it isn't. Ships sail along fixed routes. Fishermen have worked in the same places for hundreds of years, and can't go between the turbines anymore. Seals, porpoises and millions of birds live there too. In the Netherlands, turbines slow down in nights when very many birds fly over. For a few hours, the birds go first.

And cheap for whom? The cheapest places are close to the coast, where people see the turbines from the beach. Some find them beautiful, others find that their horizon is gone. A bit further away costs more, and everybody pays for that together. Who may decide about that?

## How sure is this?

- **From real sources:** the wind, the depth, the turbine, and how the cost grows with the depth and the cable.
- **Our price is too low.** The price list comes from a Danish study. It doesn't have everything in it, such as the transformer at sea, and building has become more expensive. A Dutch study of 2026 counts €2,603 for every kilowatt. In our list, it's €1,437 near the coast. In 2025, not one company wanted to build a new Dutch wind farm without help. So use this map to **compare** places, and not to buy a wind farm.
- **Our choice:** the 85%, the tenth of the cost for every year, and the 14 places on the coast.
- **Left out:**
  - **Everything that is in the way:** ships, nature, fishing, sand, cables, and areas of the army.
  - **The borders.** A cable goes to the closest coast, also if that is another country.
  - **One year.** 2025 was a bit less windy or more windy than others. A real company looks at 20 years.
  - **A square is large.** The depth is the average of 30 by 55 kilometers.

## Extra challenges

- **How often does it stand still?** At the best place, how many hours in 2025 did the turbine not turn at all? And how many hours did it give its full power?
- **A more expensive cable.** Make the cable twice as expensive. Does the best place change?
- **Your own forbidden area.** Draw a nature reserve with `GeoPolygon.circle(place, radius)`, and leave out all squares with their center in it. `polygon.contains(place)` tells you.
- **A smaller turbine.** Make a `WindTurbine` with a diameter of 160 meters and a power of 8 megawatts. How much does it make, compared to the big one?
- **When the wind drops.** The turbine gives 6.5 MW at 8 m/s. Guess what it gives at 9 m/s, and check it.

<details>
<summary>Some answers</summary>

- **How often does it stand still?** 420 hours, and it gave its full power for 3,234 hours. That's more than a third of the year.
- **When the wind drops:** 9.2 MW. One meter per second makes a difference of 42%.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-energy#for-parents-and-teachers).

## Where the numbers come from

- **The wind, the depth and the sunshine:** ERA5 of the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union.
- **The turbine:** the [IEA 15-megawatt turbine](https://www.nrel.gov/docs/fy20osti/75698.pdf). Researchers designed it, so that everybody can calculate with the same one.
- **The price list:** our summary of the formulas of the [Danish Energy Agency](https://ens.dk/media/3268/download) for a turbine of this size.
- **What it costs now:** the [advice of PBL](https://www.pbl.nl/en/downloads/pbl-2026-advice-offshore-wind-tender-2026-5971pdf) for a Dutch wind farm, 2026. Nobody wanted to build: [the Dutch government](https://english.rvo.nl/news/no-applications-construction-new-wind-farm-north-sea), 2025.
- **Thor:** [RWE](https://thor.rwe.com/about), and [all turbines are up](https://www.rwe.com/en/press/rwe-offshore-wind-gmbh/2026-12-07-thor-all-turbines-installed-at-denmarks-largest-offshore-wind-farm/), December 2026.
- **The birds:** the [start-stop procedure](https://www.noordzeeloket.nl/en/functions-use/offshore-wind-energy/start-stop/movie-start-stop/shutting-down-offshore-wind-turbines-during-peak) of the Dutch government.
- **The land on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [Why so many volts?](../3_why_so_many_volts/why_so_many_volts.md), about the long way from the wind farm to the city, and what gets lost.
