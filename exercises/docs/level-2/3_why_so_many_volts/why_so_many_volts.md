# Why so many volts?

**A socket at home gives you 230 volts. Why does a big power line need 380,000?**

![A wind farm sends 600 megawatts through a power line of 100 kilometers to a city. On the way, the wires get warm, and part of the power is lost](power_on_the_way.svg)

A wind farm makes 600 megawatts of power, enough for a city. But the city is 100 kilometers away. On the way, the wires get warm, and that heat is lost. How much? That depends on the voltage.

- **Level:** 2, from about 15 years old
- **Energy:** current, resistance, and power lost as heat
- **Java:** a loop over an array, small methods, a chart, and searching
- **You get:** an empty file

It helps to do [Why does a cable reel get hot?](https://jquanta.dev/physics/exercises/docs/level-1/18_why_does_a_cable_reel_get_hot/why_does_a_cable_reel_get_hot.html) first, in JQuanta Physics. It is much shorter, and it's about the same kind of heat.

## The grid: power, current and heat

The power that a line carries is the voltage times the current. A big power line has three parts, each with its own current, so there is a √3 in the formula:

**current = power ÷ (√3 × voltage)**

So for the same power, more voltage means less current.

A current in a wire makes it warm. The heat that you lose in one part of the line is **current × current × resistance**. In all three parts together, it's three times that.

`PowerLine.threePhaseCurrent` and `PowerLine.heatLost` know these formulas. They come from the library of [JQuanta Physics](https://jquanta.dev/physics/), and this program can use them.

## The wires

Each of the three parts of the line is a *bundle* of 4 wires, side by side. In Germany, power lines of 380,000 volts usually have bundles of 3 or 4 wires. We chose the wire type Al/St 265/35: 265 mm² of aluminum around a core of 35 mm² of steel. The steel makes it strong, and the aluminum carries the current.

| One wire Al/St 265/35 | |
|---|---|
| Resistance | 0.1095 Ω per kilometer |
| The most current it can carry | 680 A |

We keep the same wires for every voltage. Only the voltage changes.

**Guess first:** you send the same power through the same wires, but with twice the voltage. How much heat do you still lose? **The same**, **half of it**, or **a quarter**?

## Step 1: how much current?

Big power lines often have 110, 150, 220 or 380 kilovolts. Put these numbers in an array. For each of them, how much current flows through each part of the line, for 600 MW?

<details>
<summary>Hint</summary>

Megawatt is `Power.Unit.MW`, and kilovolt is `ElectricPotential.Unit.kV`. With `format(ElectricCurrent.Unit.A)`, you see the current in amperes.

</details>

<details>
<summary>The answer</summary>

| Voltage | Current |
|---|---|
| 110 kV | 3149 A |
| 150 kV | 2309 A |
| 220 kV | 1575 A |
| 380 kV | 912 A |

</details>

## Step 2: the resistance of a bundle

How large is the resistance of one bundle of 4 wires, 100 kilometers long?

<details>
<summary>Hint</summary>

First calculate the resistance of one wire of 100 km. The 4 wires carry the current together, side by side: that is *in parallel*. Look in `Electricity`, also from JQuanta Physics.

</details>

<details>
<summary>The answer</summary>

2.74 Ω. One wire of 100 km has 10.95 Ω, and 4 of them side by side have a quarter of that.

</details>

## Step 3: how much heat?

Now calculate, for each voltage, how much power is lost as heat. Which part of the 600 MW is that?

<details>
<summary>The answer</summary>

| Voltage | Lost as heat | Part of the 600 MW |
|---|---|---|
| 110 kV | 81 MW | 13.6% |
| 150 kV | 44 MW | 7.3% |
| 220 kV | 20 MW | 3.4% |
| 380 kV | 6.8 MW | 1.1% |

Look at 150 and 380 kV. The voltage is about 2.5 times as high, but the heat is more than 6 times as small.

</details>

## Step 4: too hot?

One wire can carry at most 680 A. Above that, it gets so hot that it stretches and hangs too low, closer to trees, roads and people. For which voltages is the current too large for the bundle?

<details>
<summary>The answer</summary>

The bundle can carry 2720 A. So at 110 kV, with 3149 A, the wires get too hot. You can't send 600 MW that way, whatever it costs. At 150 kV and more, it works.

</details>

## Step 5: the whole picture

Draw a chart with [`SimpleChart`](https://jquanta.dev/physics/exercises/docs/drawing_a_chart.html): the voltage from 100 to 800 kV, against the heat that you lose. Then search: from which voltage do you lose less than 1%? Try 1 kV more each time.

<details>
<summary>What the chart should look like</summary>

![The heat lost falls quickly: almost 100 MW at 100 kV, about 7 MW at 380 kV, and less than 2 MW at 800 kV](volts_chart.png)

</details>

<details>
<summary>The answer</summary>

From 406 kV. So even at 380 kV, you lose a bit more than 1%.

And your guess? With twice the voltage, you need half the current. But the current is in the formula for the heat *twice*: current × current. Half times half is a quarter. So you lose only **a quarter** of the heat.

That's why a big power line needs so many volts.

</details>

## Why not even higher?

If more voltage is so much better, why not a million volts? There are three reasons.

- **Sparks.** Air stops a spark only up to about 3 million volts per meter. Close to a thin wire, there are the most volts per meter. At a high voltage, the air around the wire starts to glow and crackle. This is called *corona*. It costs energy, and you can hear it as a buzz. A bundle of wires helps: together they act like one thick wire.
- **Size.** A higher voltage needs more air around the wires: longer insulators, wires further apart, and higher pylons. That is more steel, more land, and more people who don't want it near their home.
- **Cost.** At both ends, a transformer changes the voltage. For a higher voltage, it's bigger and more expensive.

The highest voltage ever used in a power line was 1150 kV, in Kazakhstan, from 1985. Today, that line works at 500 kV.

## How sure is this?

- **Exact:** the formulas, for wires that don't get warmer.
- **From real sources:** the resistance and the largest current of the wire Al/St 265/35, and bundles of 3 or 4 wires for 380 kV.
- **Our choice:** 600 MW, 100 km, this type of wire, and the same bundle for every voltage. In real life, a line of 110 kV has thinner bundles, and usually carries much less power.

**Left out:**

- **Warm wires.** A warm wire has a bit more resistance. So in real life, you lose a bit more.
- **The transformers and the corona.** They cost energy too.
- **The day.** The power isn't 600 MW all the time.

So the megawatts can be a bit different on a real line. But twice the voltage always means a quarter of the heat in the same wires.

## Extra challenges

**From a socket.** How much current would you need for 600 MW at 230 volts?

<details>
<summary>The answer</summary>

**1.5 million amperes!** Our bundle can carry 2720 A. So you'd need more than 500 of those bundles for each of the three parts.

</details>

**A whole year.** How much energy do you save in a year with 380 kV instead of 150 kV, if the line carries 600 MW all the time? For how many days could the line bring that energy to the city?

<details>
<summary>The answer</summary>

**324 gigawatt-hours.** That is as much as the line brings to the city in **22.5 days**.

</details>

**Under the line.** At 380 kV, the current makes a magnetic field. How far does it reach? That is the next question, in [Under a power line](https://jquanta.dev/physics/exercises/docs/level-3/7_under_a_power_line/under_a_power_line.html), in JQuanta Physics.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The wire Al/St 265/35:** a [data sheet](https://www.hsp-online.de/Product/aluminium-conductor-steel-reinforced-acsr-265-35-264-al1-34-st1a-297-7-mm%C2%B2-o-22-4-mm-31/) of a supplier.
- **Bundles of wires, and why they help:** [Bündelleiter](https://de.wikipedia.org/wiki/B%C3%BCndelleiter) on the German Wikipedia, and [Overhead power line](https://en.wikipedia.org/wiki/Overhead_power_line) on Wikipedia.
- **Sparks in the air:** [Dielectric strength](https://en.wikipedia.org/wiki/Dielectric_strength) and [Corona discharge](https://en.wikipedia.org/wiki/Corona_discharge) on Wikipedia.
- **The highest voltage:** [Ekibastuz–Kokshetau high-voltage line](https://en.wikipedia.org/wiki/Ekibastuz%E2%80%93Kokshetau_high-voltage_line) on Wikipedia.

**Next:** [A week without wind](../../level-3/1_week_without_wind/week_without_wind.md), about the week in which the wind farms hardly turned.
