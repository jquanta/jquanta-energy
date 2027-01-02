# A week without wind

**In November 2024, the wind in Europe nearly stopped, under a thick layer of clouds. All turbines together gave almost nothing. Where did the electricity come from? And could a country with much more wind and sun get through a week like that?**

![A gray evening. Wind turbines stand still in the fog, and solar panels get no sun. In all houses, the lights are on](gray_week.svg)

There is a German word for it that everybody who works with energy knows: *Dunkelflaute*, a dark calm. It doesn't happen often. But the lights have to stay on in that week too. It's the hardest question about wind and sun, and people argue a lot about it.

You have the real weather of that week, for every hour, from the Netherlands to Norway. You also have the real prices. So you can find out what happened, and then change the country.

- **Level:** 3, from about 17 years old
- **Energy:** supply and demand in every hour, cables between countries, and storage
- **Java:** a simulation that remembers something, and methods as arguments
- **You get:** [the wind, the sun](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/era5/week_2024_11.csv) and [the prices](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/ember/week_2024_11.csv) of 168 hours, six cables on the bottom of the North Sea, and the code for the map

## The science: power in every hour

A country doesn't need an amount of electricity in a year. It needs enough **power in every hour**. So you do the sums for each hour:

> gap = what we use − wind − sun − nuclear − what comes in through the cables

The **gap** is what is still missing. It has to come from power stations that you can switch on. In the Netherlands, they burn mostly gas. If the gap is below zero, there is too much electricity.

**Guess first:** in that week, power stations had to make most of the electricity. With **five times** as many turbines and solar panels, how much of that work would be left for them? **Nothing**, **about a tenth**, or **more than half**?

## Step 1: wind and sun

Open `exercises/src/main/java/jquanta/energy/exercises/level3/WeekWithoutWind.java`. `TURBINES` has all wind turbines of the Netherlands at the end of 2024, at seven places. Together they have a power of 11.7 gigawatts (GW), if the wind is strong everywhere.

1. Finish the method `wind`. For each place, `TYPE.part(speed)` tells you which part of its largest power a turbine gives in that wind. Also multiply by `LEFT`, because turbines take each other's wind, and some are broken.
2. Finish the method `sun`. In full sun, with 1000 watts on a square meter, all panels together give `PANELS`.

<details>
<summary>Hint</summary>

```java
for (Map.Entry<String, Power> farm : TURBINES.entrySet()) {
    Speed speed = hour.wind().get(farm.getKey());
    double part = TYPE.part(speed);
    // Add this part of farm.getValue(), times LEFT
}
```

For the sun, `hour.sunshine().divide(FULL_SUN).si` is a plain number, from 0 to 1.

</details>

**Check yourself.** There are tests in `exercises/src/test/java/jquanta/energy/exercises/level3/WeekWithoutWindTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: a whole day, and the whole week

A power that changes every hour is not an energy yet. Each hour, you have to multiply it by the time.

1. Finish the method `sum`. It takes a list of hours, and a **method** that gives the power in an hour. So you can use it for everything: `sum(hours, WeekWithoutWind::wind)`.
2. How much wind and sun was there on each day, and how much did the country use? `day(WEDNESDAY)` gives you the hours of 6 November.
3. Finish the method `chart`, with the use, the wind, and the wind and sun together.

<details>
<summary>Hint</summary>

`power.apply(hour)` calls the method that you got. Then `multiply(ONE_HOUR)` makes an energy of it.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of seven days. The red line, what we use, goes up and down between 10 and 18 gigawatts. The blue line, wind and sun, stays far below it: it has a peak of a few gigawatts at noon. The green line, only wind, is nearly zero from Tuesday afternoon to Thursday morning](week_chart.png)

</details>

<details>
<summary>The answer</summary>

| Day | Wind | Sun | Use | Wind and sun together |
|---|---|---|---|---|
| Monday 4 November | 29.1 GWh | 35.2 GWh | 357 GWh | 18% |
| Tuesday | 16.8 GWh | 43.1 GWh | 357 GWh | 17% |
| **Wednesday** | **0.7 GWh** | **14.2 GWh** | 357 GWh | **4%** |
| Thursday | 17.3 GWh | 19.3 GWh | 357 GWh | 10% |
| Friday | 36.9 GWh | 29.7 GWh | 357 GWh | 19% |
| Saturday | 14.5 GWh | 13.9 GWh | 309 GWh | 9% |
| Sunday | 19.8 GWh | 18.4 GWh | 309 GWh | 12% |

On Wednesday, 11.7 gigawatts of turbines gave as much in the whole day as they can give in four minutes of strong wind. The Dutch weather institute KNMI also found 4%, with 17 GWh of wind and sun together. Our model gives 15.

</details>

## Step 3: help from the neighbors

On the bottom of the North Sea are cables between the countries. Electricity goes through them **from the cheap country to the expensive one**. That is just trade: buy where it's cheap, sell where it's expensive.

1. Finish the method `to`: to which country does the electricity go in this hour?
2. Show `cableMap` for Wednesday from 17:00 to 18:00. What do you see?
3. Finish the method `fromCables`. For the Netherlands, add everything that comes in, and take away what goes out. On the way, 4.2% gets lost: `Interconnector.arrives(power)` knows that.
4. How much came through these cables on Wednesday? And how often did the Netherlands help the United Kingdom in this week?

<details>
<summary>Hint</summary>

Go through [`Interconnector.NORTH_SEA`](https://github.com/jquanta/jquanta-energy/blob/master/lib/src/main/java/jquanta/energy/grid/Interconnector.java#L23-L29), and look only at the cables with `cable.touches(HOME)`. If `to(cable, hour).equals(HOME)`, then the electricity comes in. Otherwise, take away the `cable.capacity()`.

</details>

<details>
<summary>What the map should look like</summary>

![A map of the North Sea with six cables: NorNed, BritNed, COBRAcable, North Sea Link, Viking Link and Skagerrak. At the right are the prices: the Netherlands 550 euros, Denmark 549.71, Germany 820.11, Norway 23.33 and the United Kingdom 303.18](cable_map.png)

</details>

<details>
<summary>The answer</summary>

2. In Norway, electricity costs **€23.33**, and at the same moment **€550** in the Netherlands. All cables lead away from Norway. In Germany, it's even €820.
3. At that moment, **2.3 GW** comes in through the three cables. That's an eighth of what the country uses.
4. On Wednesday, **19 GWh** came in. In the whole week it was only 39 GWh, because it also went the other way. NorNed brought electricity from Norway in all 168 hours. But BritNed did that in only 58 hours. In the other **110 hours**, the Netherlands helped the United Kingdom.

</details>

## Step 4: the gap

1. Finish the method `gap`. For now, `times` is 1. How much was missing in the whole week?
2. Finish the method `worstHour`. When was the gap the largest, and how large?
3. Was there wind somewhere else? On the same Wednesday, calculate which part of its full power a turbine would have given near Denmark, Germany, the United Kingdom and Norway. `hour.wind()` has those places too.

<details>
<summary>The answer</summary>

1. **1,976 GWh**. That is what power stations had to make, mostly from gas: more than 80% of everything.
2. On Monday at 18:00: **16.5 GW**. All power stations have to be ready for that one hour.
3. Denmark 1%, Germany 0%, the United Kingdom 3%, and Norway 17%. The calm was as large as the whole North Sea. So a cable to a neighbor with the same weather doesn't help much. The rescue comes from a neighbor with **something else**, such as the lakes in Norway.

</details>

## Step 5: a country with five times as much

Now you build the country of the future. The weather stays the same.

1. What is the gap in the whole week with 2, 3, 5 and 10 times as much wind and sun?
2. And what is the largest gap in one hour?

<details>
<summary>What the chart should look like for 5 times</summary>

![The same seven days, with five times as much wind and sun. On most days, the blue line has a high peak at noon, up to 40 gigawatts, far above the red line. But in every night, and on the whole of Wednesday, it is below the red line](future_chart.png)

</details>

<details>
<summary>Hint</summary>

`sum` takes a method with one argument, but `gap` has two. With a lambda you can fill in the second one: `sum(WEATHER, hour -> gap(hour, 5))`. But careful! That also counts the hours with too much, as if you could keep them. What is really missing, you calculate in step 6, with a battery of size zero.

</details>

<details>
<summary>The answer</summary>

| Wind and sun | Missing in the week | Largest gap in one hour |
|---|---|---|
| as in 2024 | 1,976 GWh | 16.5 GW |
| 2 times | 1,667 GWh | 15.4 GW |
| 3 times | 1,409 GWh | 15.3 GW |
| 5 times | 1,060 GWh | 15.3 GW |
| 10 times | 596 GWh | 15.3 GW |

With 5 times as much, 1,060 of the 1,976 GWh are still missing: **more than half**.

And look at the last column. It hardly changes! Ten times nothing is still nothing. So you save a lot of gas. But on a windless evening, you still need nearly all of the power stations, or something else that can do their work.

</details>

## Step 6: remember what is left

On the sunny days, there is too much at noon. So let's add batteries. Now your program has to **remember** something: how much is in them.

Finish the method `missing`. The batteries start the week full. In every hour, the gap comes out of them. If they get empty, the rest is missing. If they get full, the rest is lost.

How much is still missing with 10, 100 and 1,000 GWh of batteries?

<details>
<summary>Hint</summary>

```java
Energy after = inBattery.subtract(
        gap(hour, times).multiply(ONE_HOUR));
if (after.lt(Energy.ZERO)) {
    // Empty! 'after' is below zero: that much is missing
} else {
    // Never more than 'size'
}
```

A gap below zero makes `after` larger. So the same line also charges the batteries.

</details>

<details>
<summary>The answer</summary>

| Wind and sun | No battery | 10 GWh | 100 GWh | 1,000 GWh |
|---|---|---|---|---|
| as in 2024 | 1,976 | 1,966 | 1,876 | 976 |
| 3 times | 1,409 | 1,369 | 1,258 | 358 |
| 5 times | 1,060 | 997 | 663 | **0** |
| 10 times | 596 | 524 | 231 | **0** |

Today, batteries hardly help in a week like this, because there is nothing to put in them. They only give back what was in them at the start. With 5 times as much wind and sun, batteries of 100 GWh save nearly 400 GWh, because they are filled again and again.

And 1,000 GWh? That's 256,000 steel boxes, as you saw in [How do you store the wind?](../../level-2/1_store_the_wind/store_the_wind.md). So for a week like this, countries think of hydrogen, of cables to the mountains, of factories that use less for a few days, and of power stations that stand still for most of the year.

</details>

## What it means for people

The lights stayed on in that week. But for one hour, electricity cost six times as much as in the night before. A family with a fixed contract didn't notice. But a factory that buys its electricity for every hour had to choose: pay that price, or stop its machines for a while.

In Norway, people looked at the same map as you, and many of them got angry. When the cables are full, their own electricity gets more expensive too, because of a calm in another country. Two old cables to Denmark have to be replaced soon, or stopped. In December 2024, the largest party in the government said that it didn't want new ones. Helping each other works only if both sides find it fair.

So "just build more windmills" is too simple, and so is "wind doesn't work". With five times as much, you'd need only about half of the gas, also in this terrible week. And for the last bit, you have to choose: who stands ready for a week that hardly ever comes, and who pays for that?

## How sure is this?

- **Exact:** the sums, for all 168 hours.
- **From real sources:** the wind and the sun of every hour, the prices, the cables, the turbines and the solar panels, and how much the country used in that month.
- **Our choice:** how the use changes during the day. We know the total of the month, and drew a normal day ourselves: low at night, high at six. The real line is a bit different every day.
- **Made to fit:** `LEFT` is 0.73, because then the wind of all of November 2024 is just as much as in reality.

**Left out:**

- **The cables over land** to Germany and Belgium. They are much larger than those in the sea. But on that Wednesday, there was hardly any wind in Germany either.
- **Half-full cables.** In our model, a cable is always full. If the prices are nearly the same, as in Denmark, it's really only partly used.
- **One price for all of Norway.** The south, where the cables start, was more expensive than the average that we have.
- **What the batteries lose**, and how fast they can go.
- **More use.** With heat pumps and electric cars, a country will use more electricity than in 2024.

We can check one day: for the wind and the sun on Wednesday, we get 15 GWh, and the weather institute KNMI found 17. So a single number can easily be a tenth wrong. But "more than half" and "hardly changes" stay true.

## Extra challenges

**Only more wind.** Which one helps more in this week: 5 times the wind, or 5 times the sun? Give `gap` two numbers instead of one.

<details>
<summary>The answer</summary>

| | Missing in the week | Largest gap in one hour |
|---|---|---|
| as in 2024 | 1,976 GWh | 16.5 GW |
| 5 times the sun | 1,504 GWh | 16.5 GW |
| 5 times the wind | 1,435 GWh | 15.3 GW |
| 5 times both | 1,060 GWh | 15.3 GW |

**The wind** helps a bit more, even in a week without wind. The sun does nothing for the largest gap: at 18:00 in November, it's dark.

</details>

**A bigger cable.** What if NorNed were ten times as large? How much would the power stations have to make then?

<details>
<summary>The answer</summary>

**962 GWh** instead of 1,976: about half. One very thick cable to Norway helps more in this week than 5 times as much wind and sun.

But in our model, the price in Norway stays the same. In reality, it would go up, and people there wouldn't like that.

</details>

**Everybody a bit less.** On cold evenings, some companies get money if they use less. How much smaller is the largest gap if everybody uses 5% less from 17:00 to 20:00?

<details>
<summary>The answer</summary>

**15.6 GW** instead of 16.5. That's about two large power stations that you don't have to build, for three hours of patience.

</details>

**A clever battery.** Our battery starts to work as soon as there is a gap. Make one that keeps its electricity for the worst hours. How much lower can you make the largest gap, with 10 GWh?

<details>
<summary>Hint</summary>

Choose a limit, such as 15 GW. The power stations never give more than that. If the gap is larger, the battery gives the rest. If the gap is smaller, the power stations use what they have left to fill the battery again.

Is the battery never empty? Then try a lower limit.

</details>

<details>
<summary>The answer</summary>

| Batteries | Largest gap, as in 2024 | With 5 times as much wind and sun |
|---|---|---|
| None | 16.5 GW | 15.3 GW |
| 1 GWh | 15.5 GW | 14.8 GW |
| **10 GWh** | **13.7 GW** | **12.3 GW** |
| 50 GWh | 11.7 GW | 9.4 GW |

In step 6, 10 GWh of batteries did almost nothing. Now the same batteries do the work of nearly **3 GW** of power stations. The batteries are the same. Only the program is better.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The wind and the sun:** ERA5 of the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), of the European Union.
- **The prices:** the [hourly prices of Ember](https://ember-energy.org/data/european-wholesale-electricity-price-data). What the Netherlands used and made in November 2024: [Ember, for every month](https://ember-energy.org/data/monthly-electricity-data/).
- **The 4% and the 17 GWh:** [KNMI](https://www.knmi.nl/over-het-knmi/nieuws/somber-windstil-herfstweer-zorgt-voor-hoge-elektriciteitsprijzen), the weather institute of the Netherlands (in Dutch).
- **The turbines and the solar panels:** [Statistics Netherlands (CBS)](https://www.cbs.nl/nl-nl/longread/rapportages/2025/hernieuwbare-energie-in-nederland-2024/4-windenergie), end of 2024 (in Dutch).
- **The cables:** [NorNed](https://en.wikipedia.org/wiki/NorNed), with the 4.2% that gets lost, [COBRAcable](https://en.wikipedia.org/wiki/COBRAcable), and the pages of the others next to them. The two ends are real. The bends in between are ours.
- **The anger in Norway:** [Euronews, December 2024](https://www.euronews.com/2024/12/13/norway-aims-to-cut-energy-links-with-europe-due-to-soaring-prices).
- **The land on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [Every car charges at six](../2_every_car_at_six/every_car_at_six.md), about the cable under your own street.
