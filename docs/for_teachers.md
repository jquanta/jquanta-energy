# For teachers: choose an energy exercise

**Seven exercises in which students answer a question about energy, with real data and a program of their own. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different in energy](#what-is-different-in-energy) · [What it builds on](#what-it-builds-on) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. That program is almost finished. After that, do Heat pump or gas boiler?: the methods are there already, and students only fill them in.
- **They know some Java:** choose what fits your lesson. Level 2 and 3 don't need level 1.

**The maths:** level 1 needs multiplying, dividing, and negative numbers. Level 2 needs percentages, the area of a circle, and a third power. Level 3 needs averages, chance, and a model that goes on in small steps.

## What is different in energy

**It is about a debate.** Students have heard at home that heat pumps are too expensive, or that windmills are the answer to everything. Here, they calculate it. The exercises don't choose a side: often, both have a point, and the number decides where.

**The data are real.** Students work with the weather of 2025, the prices of electricity in 26 countries, and the wind over the whole North Sea. The data are in the download, and they don't change: everybody gets the same answers, also next year. [The table on GitHub](https://github.com/jquanta/jquanta-energy#real-data) shows who made them, and what you may do with them. After the first run, everything works offline, except the map of your own town in How do you store the wind? Without internet, that map is empty, but the circles and the answers are still right.

**The answer is never the end.** Every exercise closes with "What it means for people" and "How sure is this?". There, students read what comes from a source, what we chose ourselves, and what we left out. That is often the best part to talk about.

**Prices get old.** The prices of gas and electricity for homes are those of the first half of 2026. The exercise says where to find new ones, and students can put them in themselves.

## What it builds on

Energy isn't a science of its own. It takes ideas from several subjects and puts them to work, so it lies on top of them: see [the three tiers](https://jquanta.dev/docs/architecture.html#three-tiers). Students don't have to do those subjects first. Every exercise explains what it needs. But if an idea is new, this is where to practice it.

| Subject | The ideas that you need | Where |
|---|---|---|
| [Physics](https://jquanta.dev/physics/) | Power and energy, heat that leaks away, the energy of height, the energy of air that moves, current and resistance. [Why does a cable reel get hot?](https://jquanta.dev/physics/exercises/docs/level-1/18_why_does_a_cable_reel_get_hot/why_does_a_cable_reel_get_hot.html) is a short start | All seven exercises |
| [Chemistry](https://jquanta.dev/chemistry/) | Burning gas gives CO₂. Splitting water gives hydrogen | Heat pump or gas boiler?, How do you store the wind? |
| [Geography](https://jquanta.dev/geography/) | Climate, the depth of the sea, distances on a round Earth, countries that need each other | Heat pump or gas boiler?, Where does the wind farm go?, A week without wind |
| [Maths](https://jquanta.dev/maths/) | Averages, percentages, and chance by trying it many times | Every car charges at six |

The price of electricity also needs a bit of economics: how supply and demand make a price. That is explained in When do you charge the car?

## What it covers

Energy has no chapter list of its own in most schools. The topics below come back in physics, geography, economics and technology. An exercise shows one part of a topic, and doesn't replace a chapter.

| Topic | Exercises | In the library |
|---|---|---|
| Power and energy | [When do you charge the car?](../exercises/docs/level-1/2_charge_the_car/charge_the_car.md), [Every car charges at six](../exercises/docs/level-3/2_every_car_at_six/every_car_at_six.md) | The types `Power` and `Energy` are in DJUnits |
| Heating a home | [Heat pump or gas boiler?](../exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.md) | `CityWeather`, `EnergyPrice` |
| Fossil fuels and CO₂ | [Heat pump or gas boiler?](../exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.md), [A week without wind](../exercises/docs/level-3/1_week_without_wind/week_without_wind.md) |  |
| Wind and sun | [Where does the wind farm go?](../exercises/docs/level-2/2_where_does_the_wind_farm_go/where_does_the_wind_farm_go.md), [A week without wind](../exercises/docs/level-3/1_week_without_wind/week_without_wind.md) | `WindTurbine`, `WindSquare`, `ClimateSquare`, `HourWeather` |
| Storing energy | [How do you store the wind?](../exercises/docs/level-2/1_store_the_wind/store_the_wind.md), [A week without wind](../exercises/docs/level-3/1_week_without_wind/week_without_wind.md) | Students write the types themselves |
| Supply, demand and price | [When do you charge the car?](../exercises/docs/level-1/2_charge_the_car/charge_the_car.md) | `PriceTable`, `HourPrice`, `Euro` |
| Countries that share electricity | [A week without wind](../exercises/docs/level-3/1_week_without_wind/week_without_wind.md), [When do you charge the car?](../exercises/docs/level-1/2_charge_the_car/charge_the_car.md) | `Interconnector` |
| A full power grid | [Every car charges at six](../exercises/docs/level-3/2_every_car_at_six/every_car_at_six.md) | `House` |
| Voltage, current and what a cable loses | [Why so many volts?](../exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.md) | `Electricity` and `PowerLine` are in JQuanta Physics |
| **Not yet** | How a nuclear power plant works, geothermal energy, how the grid keeps its rhythm of 50 times per second, the energy that goes into making things, energy outside Europe |  |

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question.

### Level 1: from about 13 years old

| Exercise | Energy | Java | Stop after |
|---|---|---|---|
| [1. Heat pump or gas boiler?](../exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.md) | How a house loses heat, what a boiler and a heat pump do, costs and CO₂ | Methods, a `for` loop, units, a chart | Step 5 |
| [2. When do you charge the car?](../exercises/docs/level-1/2_charge_the_car/charge_the_car.md) | Why the price changes every hour, negative prices | A list of objects, looking for the lowest value, negative numbers | Step 3 |

### Level 2: from about 15 years old

| Exercise | Energy | Java | Stop after |
|---|---|---|---|
| [1. How do you store the wind?](../exercises/docs/level-2/1_store_the_wind/store_the_wind.md) | Energy of height, batteries, hydrogen, what gets lost | An `interface`, records, one list with different kinds of things | Step 5 |
| [2. Where does the wind farm go?](../exercises/docs/level-2/2_where_does_the_wind_farm_go/where_does_the_wind_farm_go.md) | The power of the wind, what decides the price of electricity | A `Map`, sorting by your own rule, maps in colors | Step 4 |
| [3. Why so many volts?](../exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.md) | Power, current, heat in a wire | An array, small methods, a chart, searching, from an empty file. The √3 is in the library | Step 4 |

### Level 3: from about 17 years old

| Exercise | Energy | Java | Stop after |
|---|---|---|---|
| [1. A week without wind](../exercises/docs/level-3/1_week_without_wind/week_without_wind.md) | Supply and demand in every hour, cables between countries, storage | A simulation that remembers something, methods as arguments | Step 4 |
| [2. Every car charges at six](../exercises/docs/level-3/2_every_car_at_six/every_car_at_six.md) | The peak, a transformer, smart charging | Chance by trying it 500 times, an `interface` for a plan, a greedy algorithm | Step 4 |

**Do these first:** it helps to do

- When do you charge the car? before Every car charges at six. Both are about waiting for the right hour
- How do you store the wind? before A week without wind. Its last step uses the same batteries
- Where does the wind farm go? before A week without wind, for the power of a turbine
- [Why does a cable reel get hot?](https://jquanta.dev/physics/exercises/docs/level-1/18_why_does_a_cable_reel_get_hot/why_does_a_cable_reel_get_hot.html), in JQuanta Physics, before Why so many volts? It is the first step, for level 1
- [The long way around Africa](https://jquanta.dev/geography/exercises/docs/level-1/1_around_africa/around_africa.html), in JQuanta Geography, before Where does the wind farm go?, if distances on a round Earth are new

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Heat pump or gas boiler? | Put warm water in two equal jars, one of them in a sock. Measure the temperature every five minutes. Put a third one in the fridge: it cools faster | Jars with a lid, a sock, a thermometer |
| When do you charge the car? | Play the market: ten students sell electricity, ten buy it, and write a price on a card. Then the sun comes out, and there are fifteen sellers | Cards, pens |
| How do you store the wind? | Lift a bottle of 1 liter one meter up, 360 times. That is 1 watt-hour. A phone battery holds about 15 | A bottle of water, patience |
| Where does the wind farm go? | Make a small windmill of paper, and count its turns in front of a fan, close by and further away | Paper, a pin, a fan |
| Why so many volts? | Find the power lines near you on a map, with their voltage. Then look at a real pylon from the road: how many wires hang together in a bundle? | [Open Infrastructure Map](https://openinframap.org/), binoculars |
| A week without wind | Give everybody a card with what they need, such as 3 or 5. One group makes electricity, with a die for the wind. Every round, the sums must match | Cards, a die |
| Every car charges at six | Let everybody pour a cup of water in one funnel, all at once. Then do it again, with a plan | A funnel, cups, a bucket |

**Take care:** use water that is warm, but not hot. Nobody opens a battery, a socket or a gray building with a transformer.

Energy is about money too. In your class, there may be a family that can't pay for its heating, or that works in gas or coal. So keep it about the numbers, and let nobody defend their own home.

## Questions to discuss

**Guess, and then be surprised**

- **Heat pump or gas boiler?, step 4:** a heat pump gives more heat than the electricity that goes in. Why doesn't that break a law of nature?
- **When do you charge the car?, step 1:** who would pay you to use electricity, and why don't they just stop their power plant?
- **How do you store the wind?, step 2:** a ton of water falls half a kilometer, and gives only 1.19 kWh. Did you expect more?
- **Where does the wind farm go?, step 2:** if the wind is twice as strong, there is eight times as much power. Why does a turbine not give eight times as much in a year?
- **Why so many volts?, step 5:** a power line gets twice the voltage. How much less heat does it lose?
- **A week without wind, step 5:** ten times as many turbines hardly help in the worst hour. Why not?
- **Every car charges at six, step 3:** the street goes quickly from "never" to "always". Where else do you see that?

**Can you trust the numbers?**

- **Heat pump or gas boiler?, step 6:** gas is cheap in Budapest, because the government decides the price. Is that a real price?
- **Where does the wind farm go?, step 4:** another study finds a price that is a fifth higher. Why can the best place still be right?
- **Why so many volts?, step 4:** at 110 kV, the program calculates the heat without any problem. Why can't the line carry 600 MW at all?
- **A week without wind, step 2:** our model gives 15 GWh, and the weather institute 17. Is that good enough?
- **Every car charges at six, step 2:** you decide when people come home. What if you are wrong?

**What would you choose?**

- **When do you charge the car?, step 6:** people with a car and a smart meter save money. What about people without one?
- **How do you store the wind?, step 6:** you need a lake for a dark week, and a village is in the way. Who decides?
- **Where does the wind farm go?, step 4:** the cheapest place is where people fish and birds fly. How do you put that in your program?
- **A week without wind, step 3:** Norway helps its neighbors, and pays more for its own electricity. Would you still build the cable?
- **Every car charges at six, step 4:** who may choose when your car charges: you, the grid company, or a program?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-energy/tree/solutions/exercises/src/main/java/jquanta/energy/exercises), in a folder for each level, [see their tests](https://github.com/jquanta/jquanta-energy/tree/solutions/exercises/src/test/java/jquanta/energy/exercises), or [download everything](https://github.com/jquanta/jquanta-energy/archive/refs/heads/solutions.zip) to run them yourself.

**Tests for students:** an exercise with methods to fill in comes with tests for them, and students switch them on themselves. Why so many volts? starts with an empty file, so there, the answers are on the page.
