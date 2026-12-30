# How do you store the wind?

**The wind blows today, but you need the electricity next week. You can lift water, fill batteries, or make hydrogen. How big does each of them have to be, and how much do you lose?**

![A wind turbine, and three ways to store its electricity: a lake up in the mountains, a pile of steel boxes with batteries, and tanks full of hydrogen](four_stores.svg)

"Why don't we just store it?" Everybody asks that about wind and sun sooner or later. It's a good question. But the answer is a number, and nobody ever says which one. How big is a battery for a city? As big as a fridge, a school, or a village?

In this exercise you build three kinds of storage, and draw them as circles on a map of your own town. Then you try to get a whole country through a dark week.

- **Level:** 2, from about 15 years old
- **Energy:** energy of height, batteries, hydrogen, and what gets lost on the way
- **Java:** an `interface`, records, and one list with different kinds of things
- **You get:** the interface, the start of three records, and the numbers of real machines

Guess first: put **1 GWh** in batteries. Is that a field as large as a tennis court, a football field, or a whole village?

## The science: you can't store electricity

Electricity itself doesn't keep. You always have to turn it into something else, and back again later:

- **Height.** Pump water up. When it falls down, it turns a turbine. The energy of height is mass × gravity × height.
- **Chemistry.** In a battery, a current moves tiny particles from one side to the other. They want to go back.
- **Another substance.** Electricity splits water into oxygen and **hydrogen**. Later, you burn the hydrogen.

Every step loses a bit: it becomes heat. The part that comes back, compared to what you put in, is the **round trip**.

## Step 1: how much is 1 GWh?

A gigawatt-hour (GWh) is a million kWh. An average home in the Netherlands uses about **2,500 kWh a year**.

Open `exercises/src/main/java/jquanta/energy/exercises/level2/StoreTheWind.java` and finish the method `homesForDay`. How many homes can use 1 GWh for one day?

<details>
<summary>The answer</summary>

**146,000 homes.** That's a city with more than 300,000 people. The largest wind turbines, of 15 megawatts, need 67 hours of strong wind to make this much.

</details>

## Step 2: lift water

Open `Lake.java`. A lake has a `height`, how far its water falls, and a `drop`, how far the level goes down from full to empty.

1. Finish the method `fromCubicMeter`. How many kWh do you get from 1 cubic meter of water, that's 1000 kilograms, that falls 500 meters? The turbine turns 87% of it into electricity.
2. Finish `water` and `area`. How big is the lake in the mountains for 1 GWh?
3. The Netherlands has no mountains. The highest dike that you could dream of gives about 15 meters. How big is `FLAT_LAND`?

<details>
<summary>Hint: one cubic meter</summary>

Mass × gravity × height is an energy in joules, if you use kilograms, m/s² and meters. `.si` gives you the number in exactly those units:

```java
double joules = WATER.si * GRAVITY.si * height.si;
return new Energy(joules * TURBINE, Energy.Unit.J);
```

</details>

<details>
<summary>Hint: the area</summary>

A lake is like a big box: volume = area × height. So the area is the volume divided by the `drop`. With units, a `Volume` divided by a `Length` is an `Area`, by itself.

</details>

<details>
<summary>The answer</summary>

1. **1.19 kWh.** A ton of water falls half a kilometer, and you can use a hair dryer for about half an hour. Height isn't a very strong way to store energy.
2. 844,000 cubic meters of water, and that's a lake of **28,000 square meters**: four football fields, 30 meters deep.
3. **1.87 square kilometers**, or 260 football fields. The height is 33 times less, so you need 33 times as much water. And that lake is only half as deep.

</details>

**Check yourself.** There are tests in `exercises/src/test/java/jquanta/energy/exercises/level2/StoreTheWindTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 3: fill batteries

A battery for the power grid is a steel box, about as large as a container on a ship. One box gives back **3,916 kWh**, and has a mass of **38 tons**.

Open `Batteries.java`, and finish `boxes` and `area`. How many boxes do you need for 1 GWh? How heavy are they together, and how much land do they need?

<details>
<summary>The answer</summary>

**256 boxes**, together **9,754 tons**: almost as heavy as the Eiffel Tower. They need **16,300 square meters**, a bit more than two football fields.

</details>

## Step 4: make hydrogen

Hydrogen is the lightest gas there is. To store it in a tank, you press it together, with 700 times the pressure of the air. Then there is still only 40 kilograms in a cubic meter.

You need **52.5 kWh** of electricity to make 1 kilogram. In that kilogram are 33.3 kWh. A good power station makes 20 kWh of electricity out of it.

Open `Hydrogen.java`, and finish `comesBack`, `mass` and `area`. The tanks are 10 meters high.

<details>
<summary>The answer</summary>

**50 tons** of hydrogen, in tanks on only **125 square meters**. That's half a tennis court, for a whole city! But only **38%** of your electricity comes back.

</details>

## Step 5: one list with everything

A lake, a battery and a tank are very different things. But you can ask all of them the same questions: how big are you, and how much comes back? That is what an **interface** is for. Open [`Storage.java`](https://github.com/jquanta/jquanta-energy/blob/master/exercises/src/main/java/jquanta/energy/exercises/level2/Storage.java): everything that is a `Storage` can answer these questions. So they fit in one list, `ALL`, and one loop can compare them.

Finish the method `print`. How much electricity do you have to put in, to get 1 GWh back?

<details>
<summary>Hint</summary>

`storage.putIn(back)` is ready for you, in the interface. It works for every kind of storage, also for one that you think of tomorrow.

</details>

<details>
<summary>The answer</summary>

| | Land for 1 GWh | Put in | Lost |
|---|---|---|---|
| Lake in the mountains | 28,120 m² | 1.33 GWh | 25% |
| Lake with a dike | 1.87 km² | 1.33 GWh | 25% |
| Batteries | 16,313 m² | 1.07 GWh | 6% |
| Hydrogen in tanks | 125 m² | 2.63 GWh | 62% |

The smallest one loses the most. For hydrogen, you need 2.5 times as many wind turbines as for batteries.

</details>

## Step 6: circles on the map

A number like "1.87 square kilometers" says little. A circle around your own house says a lot.

1. Finish the method `radius`. The area of a circle is π × r², and you know the area.
2. Put your own town in `HERE`, and show `cityMap(GIGAWATT_HOUR)`. (This map gets its streets from the internet.) Which places that you know are inside the circles?
3. Now the real test. In November 2024, the Netherlands used about 342 GWh a day. `DARK_WEEK` is seven of those days. Show `countryMap(DARK_WEEK)`, and print the table for it. Which storage could carry the country through a week without wind and sun?

<details>
<summary>What the map should look like</summary>

![A map of the Netherlands with four circles for a dark week. The lake with a dike is a huge circle in the middle of the country, 76 kilometers wide. The lake in the mountains and the batteries are small circles, like a town. The hydrogen tanks are only a tiny dot](week_map.png)

</details>

<details>
<summary>The answer</summary>

2. The lake with a dike has a radius of 772 meters. The batteries: 72 meters. The hydrogen: 6 meters.
3. A dark week is **2,394 GWh**.

| | Land | Put in |
|---|---|---|
| Lake in the mountains | 67 km² | 3,192 GWh |
| Lake with a dike | 4,488 km² | 3,192 GWh |
| Batteries | 39 km² | 2,555 GWh |
| Hydrogen in tanks | 0.3 km² | 6,284 GWh |

The lake with a dike takes a tenth of the whole country. The batteries would fit on the land of a town. But that is **611,000 boxes**, and you use them only a few times a year. You'd pay for all of them, all the time. For a night, batteries are great. For a whole week, hydrogen makes more sense: it loses a lot, but the storage itself is small and cheap.

</details>

## What it means for people

There isn't one best way. For a few hours, use batteries. For weeks or seasons, use hydrogen, or somebody else's mountains. Norway has lakes for 87,000 GWh. That's why there is a cable between Norway and the Netherlands.

Every way also has a price that isn't on your map. For a lake, a valley disappears under water, sometimes with villages in it. For batteries, people dig up lithium and other metals, often far away from the ones who use the electricity. Hydrogen burns easily, and nobody wants to live next to a tank like that. So "where do we put it?" is also a question about who has to live with it.

## How sure is this?

- **From real sources:** the batteries, the hydrogen, the losses, and the electricity that the country used.
- **Our choice:** the two lakes. 500 meters is nearly as high as at Dinorwig, a real one in Wales. Our lake with a dike looks like a real plan. In 1981, the engineer Luc Lievense wanted to build one in the Markermeer, a big lake near Amsterdam: 60 square kilometers, with a dike of 20 meters, for 33 GWh. Our formula gives 62. It was never built.
- **Left out:**
  - **Safety.** Around hydrogen tanks, you need a lot of empty land. In reality, big amounts go into caves deep under the ground.
  - **The second lake.** Water that comes down also needs a place.
  - **The other machines:** the pumps, the factory that makes the hydrogen, and the power station that burns it.
  - **How fast it goes.** A battery can be full of energy, and still be too slow for everybody at once. That's power, not energy.
  - **A dark week isn't completely dark.** There is always some wind and sun. In [A week without wind](../../level-3/1_week_without_wind/week_without_wind.md), you use the real weather.

## Extra challenges

- **Caves.** Deep under the north of the Netherlands are thick layers of salt. You can make a cave in it, for 216 GWh of hydrogen. 60% of that comes back as electricity. How many caves do you need for the dark week?
- **All cars together.** A parked electric car can give back 30 kWh, and still drive home. How many cars make 1 GWh?
- **A new kind of storage.** Some companies lift blocks of concrete. How much energy does a block of 35 tons give, 100 meters up? Make a record `Blocks` that is a `Storage`, and add it to the list. You don't have to change anything else.
- **Norway.** How many dark weeks of the Netherlands fit in the lakes of Norway?
- **What does it cost?** Look up the price of a big battery. Add a method to the interface, and compare.

<details>
<summary>Some answers</summary>

- **Caves:** 18.5, so 19. The first one is being prepared now, near Zuidwending in Groningen.
- **All cars together:** 33,334 cars. The Netherlands has far more electric cars than that. So a whole country of cars is a very big battery.
- **A new kind of storage:** 9.5 kWh. That's a warm shower or two. You need more than 100,000 blocks for 1 GWh.
- **Norway:** 36.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-energy#for-parents-and-teachers).

## Where the numbers come from

- **The batteries:** the [datasheet of the Megapack 2 XL](https://portal.ct.gov/-/media/csc/3_petitions-medialibrary/petitions_medialibrary/mediapetitionnos1601-1700/pe1607/petitionersubmissions/supplement-attachment-a---megapack_2_xl_datasheet.pdf) from Tesla. The land comes from [Canary Media](https://www.canarymedia.com/articles/batteries/tesla-just-launched-the-megablock-a-big-easy-to-deploy-grid-battery): 248 MWh on an acre, or 61 kWh on a square meter. That is what Tesla promises for its newest boxes.
- **The lakes:** [Dinorwig](https://en.wikipedia.org/wiki/Dinorwig_Power_Station) stores 9.1 GWh, its water falls about 536 meters, and 74 to 76% comes back.
- **The lake in the Markermeer:** [IO+](https://ioplus.nl/archive/nl/de-kracht-van-water-de-mogelijkheden-voor-elektriciteitsopslag-in-nederland/) about the plan of Lievense (in Dutch): 120 terajoules, or 33 GWh.
- **Hydrogen:** 700 times the pressure of the air gives about 40 kg in a cubic meter, from [this article](https://arxiv.org/abs/1702.06015). The [World Nuclear Association](https://world-nuclear.org/information-library/energy-and-the-environment/hydrogen-production-and-uses) gives the electricity for 1 kilogram, and says that at most 40% comes back.
- **The caves:** [HyStock](https://www.gasunie.nl/en/projects/hystock-hydrogen-storage), from Gasunie.
- **Norway:** [Energy Facts Norway](https://energifaktanorge.no/en/norsk-energiforsyning/kraftproduksjon/).
- **What a home uses:** 2,500 kWh is rounded. A home in the example of [Statistics Netherlands (CBS)](https://www.cbs.nl/nl-nl/longread/aanvullende-statistische-diensten/2026/de-energierekening-januari-2026?onepage=true) takes 2,620 kWh from the grid in a year.
- **What the country used in November 2024:** [Ember](https://ember-energy.org/data/monthly-electricity-data/).
- **The countries on the map:** made with [Natural Earth](https://www.naturalearthdata.com), free for everybody.

**Next:** [Where does the wind farm go?](../2_where_does_the_wind_farm_go/where_does_the_wind_farm_go.md), about wind, deep water and money.
