# Every car charges at six

**There can be plenty of electricity in the country, and still the lights in your street go out. How many electric cars can one street have, if all of them start to charge when their owners come home?**

![Houses in the evening, each with an electric car that is charging. All cables come together in one small transformer, that turns red](transformer.svg)

Somewhere near your home, there is probably a small building or a metal box without windows. You may walk past it every day. Inside is a **transformer**. It takes the high voltage of the big cables, and makes the 230 volts for your street out of it. Our transformer has 300 homes behind it. When it was built, nobody thought of electric cars.

In this exercise you take 300 real houses in the neighborhood Nieuwland in Amersfoort, in the middle of the Netherlands. You give them cars, and find out when it goes wrong. Then you save the street without a new cable: only with a better program.

- **Level:** 3, from about 17 years old
- **Energy:** power against energy, the peak, and smart charging
- **Java:** a simulation with chance, an interface for a plan, and a greedy algorithm
- **You get:** the outlines of 300 houses, [what homes use in every quarter of an hour](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/germany/bdew/household_day.csv), and the code for the map and the random cars

## The science: the peak decides

A car needs **7 kWh** for a normal day of 37 kilometers. That's less than a whole home uses on a winter day, without the car. For the country, it's no problem at all. But a charger has a power of **11 kW**, as much as fifteen homes together on a busy evening. For the cables, it's not the energy that counts, but the **largest power at one moment**.

Our transformer can carry **400 kW**. If it has to carry more, it gets too hot. After a while, a fuse stops it, and then the whole street is dark.

**Guess first:** it goes wrong if the street needs more power than the transformer can carry. How many cars does it take before that happens on at least one evening in ten? **20**, **50**, **150**, or **300**?

## Step 1: the homes

Open `exercises/src/main/java/jquanta/energy/exercises/level3/EveryCarAtSix.java`. The day begins at 12:00 and is cut into 96 quarters of an hour. So the night is in the middle. Quarter 24 is 18:00: `SIX_O_CLOCK`. The method `time` tells you the time of a quarter.

1. Finish the method `homes`: what do all 300 homes use together, in every quarter? `profile(1)` gives you what one average home uses in December, but that list begins at midnight.
2. Finish the method `busiest`. When do the homes use the most, and how much?
3. How many cars can charge at that moment, at the same time?

<details>
<summary>Hint</summary>

12:00 is number 48 in a list that begins at midnight. After number 95, you have to go back to 0. The remainder does that: `december.get((i + 48) % QUARTERS)`.

</details>

<details>
<summary>The answer</summary>

2. **225 kW**, at 18:45.
3. There is room for 175 kW. That's **15.9 cars**. For 300 homes!

</details>

**Check yourself.** There are tests in `exercises/src/test/java/jquanta/energy/exercises/level3/EveryCarAtSixTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the cars come home

`cars(100, new Random(1))` gives you 100 cars, each at another house. Two out of three come home between 17:00 and 19:00, the others earlier or later. With another number in `new Random(...)`, you get another evening.

1. Finish the method `atOnce`. Every car starts in the quarter in which it arrives, and goes on until it has 7 kWh. `inQuarter(needs)` tells you how much goes in during one quarter: 2.75 kWh, or less if the car is nearly full.
2. What is the busiest quarter now, and how much power is that?
3. Show `streetMap(cars, quarter)` for that quarter.

<details>
<summary>Hint</summary>

Start with a copy of the homes, and add every car to it:

```java
List<Power> street = new ArrayList<>(homes);
for (Car car : cars) {
    Energy needs = car.needs();
    for (int i = car.arrives(); needs.gt(Energy.ZERO); i++) {
        Energy energy = inQuarter(needs);
        // An energy divided by a time is a power.
        // Add it to number i, and subtract it from 'needs'
    }
}
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of 300 houses in rows. 64 are blue: they have an electric car. 36 are red: their car is charging right now. The others are gray](street_map.png)

</details>

<details>
<summary>The answer</summary>

2. **554 kW** at 18:15. That's much more than the 400 kW that the transformer can carry. And only one in three homes has an electric car. At that moment, 36 cars are charging.

</details>

## Step 3: how many cars can the street have?

One evening says little. Maybe everybody was late by chance. So try **500 evenings**, each with other cars, and count how often it goes wrong.

1. Finish the method `tooMuch`.
2. Finish the method `chance`. It gets a [`Charging`](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/java/jquanta/energy/exercises/level3/Charging.java): that is an interface for a plan. Your method `atOnce` fits it, so you can write `chance(50, EveryCarAtSix::atOnce)`.
3. What is the chance with 25, 50, 60, 75 and 100 cars?

<details>
<summary>Hint</summary>

Make **one** `Random` before the loop, and use it for all evenings. If you make a new one with the same number in every round, you get the same evening 500 times.

</details>

<details>
<summary>The answer</summary>

| Cars | Evenings with too much power |
|---|---|
| 25 | 0.0% |
| 50 | 24.4% |
| 60 | 64.8% |
| 75 | 98.6% |
| 100 | 100.0% |

So the answer is **50** cars: only one in six homes. On about one evening in four, that's already too much. And it goes quickly from "never" to "always".

</details>

## Step 4: a better program

A car that comes home at six leaves at seven in the morning. It stands still for 13 hours, and needs only 38 minutes of charging. So who says that it has to start at once?

Finish the method `smart`. Every car looks at the quarters between its arrival and `LEAVE`, that's 7:00. It charges in the quarters in which the street uses the least.

1. How much is the busiest quarter with 100 smart cars? And with 300, a car for every home?
2. What is the chance that it goes wrong with 300 smart cars?
3. Finish the method `chart`, and compare the two plans.

<details>
<summary>Hint</summary>

Make a list of all quarters that this car can use, and sort it by the power of the street:

```java
quarters.sort(Comparator.comparingDouble(
        i -> street.get(i).si));
```

Then fill the first ones, until the car has enough. Add every car to `street` before you look at the next car. Otherwise, all cars choose the same quarters.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the street over 24 hours. The red line, charge at once, has a high peak of 554 kilowatts around 18:15, far above the purple line at 400. The blue line, smart charging, stays at 225 kilowatts in the evening, and then stays flat at 180 during the whole night](street_chart.png)

</details>

<details>
<summary>The answer</summary>

1. With 100 cars: **225 kW**, exactly as much as without any car. All of them fit in the quiet hours of the night. With 300 cars: **288 kW**.
2. **0%.**

From 50 cars to at least 300, with the same cables. Nobody notices anything: at 7:00, every car is full.

</details>

This is a **greedy algorithm**: every car takes what is best now, and nobody changes their mind later. Here, that works very well.

## Step 5: or buy something bigger?

Suppose that people don't want smart charging. Everybody has a car, and all of them start at once.

1. How much power is that? How many times what the transformer can carry?
2. Finish the method `battery`. A battery next to the transformer gives everything above 400 kW, and fills up at night. How large must it be?

<details>
<summary>The answer</summary>

1. **1,155 kW**, nearly three times as much. You need more transformers, and thicker cables under the whole street.
2. **1,227 kWh.** That's a third of one steel box in [How do you store the wind?](../../level-2/1_store_the_wind/store_the_wind.md). A box like that could stand on the parking lot.

So there are three ways: dig up the street, buy a battery, or let the cars wait. The last one costs nearly nothing.

</details>

## Step 6: a sunny holiday

Now the other way around. It's 1 May 2025, a holiday with a lot of sun. Every home has 10 solar panels, that give 4 kW in full sun. But the homes use very little.

`sunnyDay()` is ready for you: the power of the street in every hour. Below zero, the electricity flows **back** into the grid. Is that a problem for the transformer? And could the cars help?

<details>
<summary>The answer</summary>

Yes. At 13:00, **602 kW** flows back. The transformer can carry only 400, in both directions. So in reality, many solar panels switch themselves off on a day like that.

The cars could help: with 19 cars charging at that hour, it fits again. But then they have to be at home at noon. So the best plan for the evening isn't the best plan for the day. In [When do you charge the car?](../../level-1/2_charge_the_car/charge_the_car.md), you saw that people even got money for charging at such an hour.

</details>

## What it means for people

In the Netherlands, this isn't about the future. In many places, the grid is full. In and around Utrecht, in the middle of the country, there has been no room for new or heavier connections since July 2026. If you want one, you go on a waiting list. Thicker cables are coming, but that takes years.

Smart charging sounds perfect. But who decides? With our program, somebody else chooses when your car charges. What if you have to go to the hospital at night, and the battery is empty? A good plan always leaves something in it, or has a button "now!". And who may press that button: everybody, or only the one who pays more?

It's also about sharing. The first ten cars in the street are no problem at all. The fiftieth one gets the blame, but every car takes just as much.

## How sure is this?

- **Exact:** the sums, for every quarter of an hour.
- **From real sources:** the 400 kW, the 300 homes, the 225 kW and the 7 kWh. They come from an example of Stedin, a Dutch grid company. It also finds room for 16 chargers. The shape of the day comes from the BDEW, a German organization: how much an average home uses in every quarter. We made the highest quarter 750 watts for each home, so that it fits with Stedin.
- **By chance:** which homes have a car, and when it comes home. The houses are real, the cars are not. We don't know who has a car there, and we don't know where the transformer is.
- **Our choice:** that most cars come home around 18:00, and the 4 kW of solar panels.

**Left out:**

- **A transformer can take a bit too much for a short time**, above all when it's cold. So "too much" doesn't mean a dark street right away.
- **The cables in the street** can be too thin, even if the transformer isn't full.
- **Not every car charges every day.** That makes it better. On the other hand, some come home empty after a long trip.

So for a real street, the number can be 40 or 80 instead of 50. But the two plans are so far apart that smart charging wins in every street like this one.

## Extra challenges

**Heat pumps.** On the coldest day in [Heat pump or gas boiler?](../../level-1/1_heat_pump_or_gas/heat_pump_or_gas.md), a heat pump uses 1.31 kW all day. What if all 300 homes have one? Is there still room for cars?

<details>
<summary>The answer</summary>

**No.** The street needs **618 kW**, without a single car. So with heat pumps, the street does need something bigger, or homes that lose less heat.

</details>

**How many cars at most?** With `smart`, how many cars can the street have, if a home may have more than one?

<details>
<summary>The answer</summary>

About **540** with our program. Stedin calculates it in another way, and finds 943.

</details>

**Everybody at cheap hours.** Make a third `Charging`: every car starts at 2:00, because electricity is cheap then. What happens with 100 cars?

<details>
<summary>The answer</summary>

The street needs **1,179 kW** at 2:00. That's more than twice as much as when everybody starts at once, at home, because now all 100 cars start in the same quarter.

This is a real problem. A plan that is good for one car can be terrible for all of them together.

</details>

**Slow chargers.** What if a charger has only 3.7 kW? Is that better for the street, without any plan?

<details>
<summary>The answer</summary>

A bit. Every car takes less power, but it charges about three times as long. So more cars charge at the same time.

| Cars | Too much with 11 kW | Too much with 3.7 kW |
|---|---|---|
| 50 | 24.4% | 0.0% |
| 60 | 64.8% | 1.2% |
| 75 | 98.6% | 79.4% |
| 100 | 100.0% | 100.0% |

With 100 cars, the busiest quarter is **472 kW** instead of 554. So slow chargers help a street with 60 cars, but not one with 100. A better plan helps much more than a slower charger.

</details>

**A fair plan.** At 7:00, every smart car is full. But what if you suddenly have to leave at 4:00 at night? How many of the 100 smart cars are full then? And can you think of a plan that is better for those people?

<details>
<summary>The answer</summary>

At 4:00, only **27** of the 100 cars are full. The other 73 are still waiting for a quiet quarter, or are half done.

One idea: everybody tells the program when they want to leave. The cars that leave first may choose first. Another idea: every car first charges a small part at once, such as 2 kWh for 10 kilometers, and the rest at night. Both ideas cost a bit of the quiet hours. So try them, and look at the busiest quarter.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The transformer, the homes and the cars:** [Stedin about smart charging](https://www.stedin.net/-/media/project/online/files/duurzaamheid-en-innovatie/position-paper-slim-laden.pdf) (in Dutch).
- **What a home uses:** the profile H25 of the BDEW, from the free program [demandlib](https://github.com/oemof/demandlib).
- **The houses:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), with the Open Database License.
- **The sun:** ERA5 of the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union.
- **The full grid:** [what the Dutch government says about it](https://www.rijksoverheid.nl/vraag-en-antwoord/energie-thuis/kan-ik-nog-een-nieuwe-aansluiting-of-verzwaring-krijgen-in-de-regio-utrecht) (in Dutch).

This is the last exercise about energy, for now. Do you want to know more about electricity itself? Try [JQuanta Physics](https://jquanta.dev/physics/).
