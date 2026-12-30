# When do you charge the car?

**On 1 May 2026, electricity cost less than nothing for some hours: you got money if you used it. When do you charge an electric car, and how much does waiting for the right hour save in a year?**

![The same car on the same day. On the left, at one o'clock in the afternoon, the sun shines and a wind turbine turns: you get €5.48. On the right, at eight o'clock in the evening, it is dark: you pay €1.96](two_hours.svg)

Imagine a baker who gives you money to take bread. That only happens if there is far too much bread, and throwing it away costs even more. With electricity, it really happens.

1 May 2026 was a holiday in most of Europe. Many factories were closed. The sun was shining, and there was wind. So there was much more electricity than people needed. And you can't leave electricity on a shelf: somebody has to use it, in the same second.

- **Level:** 1, from about 13 years old
- **Energy:** why the price of electricity changes every hour, and what a negative price is
- **Java:** lists, looking for the lowest value, and negative numbers
- **You get:** [the real price of every hour](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/ember/2026-05-01.csv) in 26 countries, and the code for a map of Europe

## The science: always in balance

In the power grid, all power stations and all users are connected. At every moment, exactly as much electricity must go in as comes out. If that isn't so, machines get damaged, or the lights go out.

The price helps to keep the balance. Every day, companies buy and sell the electricity of the next day on a market, hour by hour.

- **Too little electricity?** The price goes up, and some users wait.
- **Too much?** The price goes down, even below zero. Some power stations can't stop for a few hours, or they pay a lot to start again. So they'd rather pay you.

On the market, the price is in **euros for a megawatt-hour** (MWh). That's 1000 kWh, about as much as two people at home use in five months.

**Guess first:** most days aren't as special as this one. If you charge every night, and always wait for the cheapest hour, how much do you save in a whole year? About **€10**, **€150**, or **€1,000**?

## Step 1: the price of every hour

Open `exercises/src/main/java/jquanta/energy/exercises/level1/ChargeTheCar.java` and run it. You see the prices of 1 May 2026 in the Netherlands. A line with 13:00 is about the hour from 13:00 to 14:00.

1. Finish the method `cheapestHour`. It goes through the list, and keeps the hour with the lowest price.
2. Which hour was the cheapest, and what was the price?
3. Finish the method `chart`. Why does the line have this shape?

<details>
<summary>Hint: the cheapest hour</summary>

Start with the first hour. For each hour, ask if it is cheaper than the best one until now:

```java
HourPrice cheapest = hours.getFirst();
for (HourPrice hour : hours) {
    if (hour.price().compareTo(cheapest.price()) < 0) {
        cheapest = hour;
    }
}
return cheapest;
```

`compareTo` gives a number below zero if the first price is lower than the second one.

</details>

<details>
<summary>Hint: the chart</summary>

Go through the hours, and add a point for each of them:

```java
chart.addPoint("Netherlands", hour.hour(),
        hour.price().perMegawattHour());
```

</details>

<details>
<summary>What the chart should look like</summary>

![A line chart of the price on 1 May 2026. In the night, it is about 100 euros. After 8 o'clock, it falls, to nearly minus 500 euros at 13 o'clock. Then it climbs again, to 178 euros at 20 o'clock](price_chart.png)

</details>

<details>
<summary>The answer</summary>

2. At **13:00**: **−€498.44** for one MWh.
3. The deep valley is the work of the sun. In the evening, the solar panels stop, and everybody comes home and starts to cook. So then the price is the highest: €177.86 at 20:00.

The market has a lowest price. On that day it was −€500, so the price was nearly at the bottom. Since 28 May 2026, it can go down to −€600.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/energy/exercises/level1/ChargeTheCarTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: one hour of charging

The charger on the wall has a power of **11 kW**. That's `CHARGER`.

Finish the method `costOfOneHour`. What does it cost at the cheapest hour? And at 20:00?

<details>
<summary>Hint</summary>

A power times a time is an energy. And a price knows what an energy costs:

```java
Energy energy = CHARGER.multiply(ONE_HOUR);
return hour.price().cost(energy);
```

A price and a power can't make money together. Try it: Java doesn't let you. First you need the time.

</details>

<details>
<summary>The answer</summary>

At 13:00: **−€5.48**. A negative cost means that you get it. At 20:00, you pay **€1.96**.

</details>

## Step 3: 250 kilometers

You want to visit your grandmother, 250 kilometers away. The car uses **19 kWh for 100 kilometers**.

1. Finish the method `energyFor`. How much electricity do you need, and how many hours of charging is that? The method `hoursNeeded` rounds up to whole hours.
2. Finish the method `cost`. It adds up a number of hours, one after the other, from a certain `start`. What do you pay if you start at midnight? And if you start at 18:00?
3. Finish the method `bestStart`. It tries every start, and gives you the best one. When is that, and what does it cost?

<details>
<summary>Hint: the best start</summary>

It looks a lot like `cheapestHour`. But now you compare the cost of 5 hours together:

```java
int best = 0;
for (int start = 0; start + count <= hours.size(); start++) {
    // Is cost(hours, start, count) lower than the best one?
}
return best;
```

Why `start + count <= hours.size()`? Otherwise, you'd go on charging after the end of the list.

</details>

<details>
<summary>The answer</summary>

1. 47.5 kWh, so **5 hours**. (The last hour isn't full, but we count it all.)
2. **€5.60** from midnight, and **€7.84** from 18:00.
3. From **11:00** to 16:00: **−€17.63**. You get money for a trip to your grandmother.

</details>

## Step 4: a day without wind

Now another day: 6 November 2024. Gray clouds hung over Europe, and there was hardly any wind. The Germans have a word for that: *Dunkelflaute*, a dark calm.

You come home at 18:00, and at 7:00 the next morning you have to go. `night(NOVEMBER.prices("Netherlands"))` is ready for you: a list with the hours from 18:00 to 7:00. The first one in the list has number 0.

1. What does it cost if you put the plug in at 18:00, and the car starts at once?
2. When should it start, and what does it cost then?

<details>
<summary>The answer</summary>

1. **€14.27.**
2. At **2:00** in the night: **€5.36**. In the list, that is number 8.

It costs less than half as much, and you're asleep anyway. The worst hour was 17:00, with €550 for one MWh. In [A week without wind](../../level-3/1_week_without_wind/week_without_wind.md), you find out where the electricity came from in that week.

</details>

## Step 5: a map of Europe

Was it like this everywhere on 1 May? Show the map: `map(13).show()`. It gives every country a color for its price from 13:00 to 14:00.

1. Which country pays the most?
2. Can you see groups of countries? What could keep them together, or apart?
3. Try other hours too.

<details>
<summary>What the map should look like</summary>

![A map of Europe on 1 May 2026 at 13 o'clock. From France to Poland and Hungary, all countries are dark blue: you get a lot of money. Spain, Portugal, Denmark and Sweden are light blue. Norway, Finland, Italy and the countries in the southeast are yellow. The United Kingdom is red](price_map.png)

</details>

<details>
<summary>The answer</summary>

1. The United Kingdom: €105.70. In the Netherlands, on the other side of the sea, it is −€498.44 at the same time.
2. The countries in the middle of Europe are connected by many thick cables. So electricity flows easily from one to the other, and their prices stay close together. To Spain and to the United Kingdom, there are only a few cables. When those are full, the price on both sides goes its own way.

</details>

## Step 6: a whole year

One lucky day is nice, but what about all the other days? An electric car in the Netherlands drives about 37 kilometers a day. That takes 7 kWh: less than one hour of charging.

`nights(year)` gives you a list with all nights of 2025, each from 18:00 to 7:00.

1. Finish the method `yearAtOnce`: every night, you charge in the first hour. `EVERY_DAY` is the electricity that you need.
2. Finish the method `yearSmart`: every night, the car waits for the cheapest hour.
3. How much do you save in the Netherlands? And in other countries?
4. Finish the method `negativeHours`. How often did you get money in 2025?

<details>
<summary>Hint</summary>

```java
Euro total = Euro.ZERO;
for (List<HourPrice> night : nights(year)) {
    EnergyPrice price = night.getFirst().price();
    total = total.plus(price.cost(EVERY_DAY));
}
return total;
```

For the smart car, you have a method already that finds the cheapest hour of a list. [The prices of the year](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/resources/data/europe/ember/year_2025.csv) are in `PriceTable.fromResource("/data/europe/ember/year_2025.csv")`.

</details>

<details>
<summary>The answer</summary>

| Country | At once | Smart | You save | Hours below zero |
|---|---|---|---|---|
| Denmark | €333 | €168 | €165 | 337 |
| France | €239 | €111 | €128 | 507 |
| Germany | €363 | €196 | €167 | 569 |
| Netherlands | €347 | €189 | **€158** | 584 |
| Norway | €140 | €86 | €54 | 15 |
| Poland | €421 | €224 | €196 | 310 |
| Spain | €212 | €147 | €65 | 553 |
| United Kingdom | €337 | €187 | €150 | 168 |

In the Netherlands, you save €158. So **€150** was the right guess: not a fortune, but nearly half of what you'd pay.

In Norway, you save the least: most of its electricity comes from water behind dams. If it's not needed, the water just waits.

</details>

You don't have to get up at night for this. Many chargers and cars can do it by themselves: you tell them when you want to leave.

## What it means for people

It's not only about your own money. When cars wait for hours with a lot of wind and sun, less of that goes to waste. And in the evening, fewer power stations have to burn gas.

But not everybody can join in. You need a car and a charger, or a big battery. If you live in a flat, you often charge on the street, for a fixed price. And a family that cooks at six can't wait until two in the night. So the people who can wait get the cheap hours. The others pay for the expensive ones, or they have a contract with a fixed price: safe, but without the lucky days.

And who pays, if the price is below zero? The owners of power stations and of solar panels. If a solar park loses money on every sunny day, nobody wants to build the next one. That's why batteries are so interesting: they buy when it's cheap, and sell when it's expensive. That is the next exercise.

## How sure is this?

- **Exact:** the sums.
- **From real sources:** all prices.
- **Our choice:** 19 kWh for 100 kilometers, an average electric car. A small one uses less, and in winter every car uses more. And 11 kW: at home, many chargers do 3.7 or 7.4 kW. Then it takes longer.

**Left out:**

- **Taxes and other costs.** This is the price on the market. At home, you pay tax for every kWh, and a bit to the energy company. See the first extra challenge.
- **A part gets lost** on the way into the battery, about one tenth.
- **Quarters of an hour.** Since October 2025, the market has a price for every quarter. We use the average of the hour.
- **Summer time.** In the file of 2025, it's winter time all year. So in summer, "18:00" is 19:00 on your clock.

So your real bill is higher than ours. But the tax is the same in every hour, so what you save by waiting stays about the same.

## Extra challenges

**With tax.** In the Netherlands, €0.11085 of tax comes on top for every kWh. That's `TAX`. Do you still get money at 13:00 on 1 May? In how many hours of that day?

<details>
<summary>The answer</summary>

Yes: **€4.26** for one hour of charging. In **4 hours** of that day, the price was so low that you got money even with the tax.

</details>

**Your own country.** `MAY.countries()` shows you all 26 countries. Look for the best 5 hours in each of them. Where do you get the most for your trip to your grandmother? And where do you still have to pay?

<details>
<summary>The answer</summary>

| Country | Start | The trip costs |
|---|---|---|
| Hungary | 11:00 | −€20.27 |
| Slovakia | 11:00 | −€18.32 |
| Czechia | 11:00 | −€17.96 |
| Netherlands | 11:00 | −€17.63 |
| Spain | 12:00 | −€0.11 |
| Norway | 10:00 | €1.70 |
| United Kingdom | 0:00 | €5.49 |

In **16 of the 26** countries, you get money. **Hungary** is the best place, and in the **United Kingdom** you pay the most. There, the best time was the middle of the night.

</details>

**Hop, hop, hop.** Does the car have to charge 5 hours in a row? Pick the 5 cheapest hours of the night of 6 November, wherever they are. How much more does that save?

<details>
<summary>The answer</summary>

**Nothing at all**, in this night. The 5 cheapest hours are already next to each other.

</details>

**The other way around.** Some cars can give electricity back. Buy 10 kWh in the cheapest hour of 1 May, and sell them in the most expensive one. What do you earn? What if one tenth gets lost?

<details>
<summary>The answer</summary>

**€6.76.** With the loss, **€6.59**: you buy 10 kWh, and sell only 9. You even got money for the kWh that you lost.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **All prices:** the [hourly prices of Ember](https://ember-energy.org/data/european-wholesale-electricity-price-data), from the data of the European power grids.
- **What happened on 1 May 2026:** [Scholt Energy](https://scholt.com/en-nl/market-updates/developments-on-the-energy-markets-in-may-2026) and [Euronews](https://www.euronews.com/2026/05/05/electricity-prices-are-dropping-below-zero-in-europe-heres-why-that-isnt-a-good-thing). The new lowest price of −€600: [OTE](https://www.ote-cr.cz/en/about-ote/ote-news/harmonised-minimum-clearing-price-for-sdac-to-be-set-to-600-eur-mwh-starting-from-the-28th-may-2026-trading-date), the company behind the Czech electricity market.
- **What the car uses:** the average of all electric cars in the [EV Database](https://ev-database.org/cheatsheet/energy-consumption-electric-car).
- **How far it drives:** 13,462 kilometers in a year, from [Statistics Netherlands (CBS)](https://longreads.cbs.nl/the-netherlands-in-numbers-2020/how-much-is-our-average-mileage-in-electric-cars), for 2019.
- **The tax:** €0.11085 for one kWh in 2026, with VAT, from the [ANWB](https://www.anwb.nl/energie/energiebelasting).
- **The countries on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [How do you store the wind?](../../level-2/1_store_the_wind/store_the_wind.md), about batteries, hydrogen and lakes in the mountains.
