package jquanta.energy.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.Euro;
import jquanta.energy.market.HourPrice;
import jquanta.energy.market.PriceTable;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/2_charge_the_car/charge_the_car.md. */
public class ChargeTheCar {

    /** A holiday with a lot of sun and wind. */
    static final PriceTable MAY = PriceTable.fromResource("/data/europe/ember/2026-05-01.csv");
    /** Two gray days without wind: 6 and 7 November 2024. */
    static final PriceTable NOVEMBER = PriceTable.fromResource("/data/europe/ember/2024-11-06.csv");

    /** The box on the wall that charges the car. */
    static final Power CHARGER = new Power(11, Power.Unit.kW);
    static final Duration ONE_HOUR = new Duration(1, Duration.Unit.h);
    /** The car uses 19 kWh for 100 kilometers. */
    static final Energy FOR_100_KILOMETERS = new Energy(19, Energy.Unit.kWh);
    static final Length HUNDRED_KILOMETERS = new Length(100, Length.Unit.km);

    /** The tax in the Netherlands, that comes on top of the price. */
    static final EnergyPrice TAX = EnergyPrice.perKilowattHour(0.11085);

    public static void main(String[] args) {
        List<HourPrice> may = MAY.prices("Netherlands");

        // Step 1
        for (HourPrice hour : may) {
            System.out.println(hour.hour() + ":00  " + hour.price());
        }
        HourPrice lowest = cheapestHour(may);
        System.out.println("The lowest: " + lowest.price() + " at " + lowest.hour() + ":00");
        chart("1 May 2026", may).show();

        // Step 2
        System.out.println("One hour at that price: " + costOfOneHour(lowest) + ", and at 20:00 " + costOfOneHour(may.get(20)));

        // Step 3
        Energy trip = energyFor(new Length(250, Length.Unit.km));
        System.out.println("250 km takes " + trip.getInUnit(Energy.Unit.kWh) + " kWh, so " + hoursNeeded(trip) + " hours");
        System.out.println("5 hours from 0:00: " + cost(may, 0, 5) + ", from 18:00: " + cost(may, 18, 5));
        int best = bestStart(may, 5);
        System.out.println("Best start: " + best + ":00, " + cost(may, best, 5));

        // Step 4
        List<HourPrice> november = night(NOVEMBER.prices("Netherlands"));
        System.out.println("6 November from 18:00: " + cost(november, 0, 5));
        int start = bestStart(november, 5);
        System.out.println("Best start: " + november.get(start).hour() + ":00, " + cost(november, start, 5));
        for (HourPrice hour : NOVEMBER.prices("Netherlands").subList(16, 20)) {
            System.out.println(hour.hour() + ":00  " + hour.price());
        }

        // Step 5
        map(13).show();
        for (String country : MAY.countries()) {
            System.out.print(country + " " + MAY.prices(country).get(13).price() + ", ");
        }
        System.out.println();

        // Step 6
        PriceTable year = PriceTable.fromResource("/data/europe/ember/year_2025.csv");
        for (String country : year.countries()) {
            List<HourPrice> prices = year.prices(country);
            Euro atOnce = yearAtOnce(prices);
            Euro smart = yearSmart(prices);
            System.out.println(country + ": " + atOnce + " and " + smart + ", saves " + atOnce.minus(smart) + ", negative "
                    + negativeHours(prices));
        }

        // Extra challenges
        System.out.println("One hour with tax: " + costOfOneHour(lowest).plus(TAX.cost(CHARGER.multiply(ONE_HOUR))));
        System.out.println("Hours below the tax: " + may.stream().filter(hour -> hour.price().perMegawattHour() + TAX.perMegawattHour() < 0).count());
        for (String country : MAY.countries()) {
            List<HourPrice> prices = MAY.prices(country);
            int bestThere = bestStart(prices, 5);
            System.out.println(country + ": from " + bestThere + ":00, " + cost(prices, bestThere, 5));
        }
    }

    /** Step 1: the hour with the lowest price. */
    static HourPrice cheapestHour(List<HourPrice> hours) {
        HourPrice cheapest = hours.getFirst();
        for (HourPrice hour : hours) {
            if (hour.price().compareTo(cheapest.price()) < 0) {
                cheapest = hour;
            }
        }
        return cheapest;
    }

    /** Step 2: what it costs to charge the car for this hour. */
    static Euro costOfOneHour(HourPrice hour) {
        return hour.price().cost(CHARGER.multiply(ONE_HOUR));
    }

    /** Step 3: the electricity that the car needs for this distance. */
    static Energy energyFor(Length distance) {
        return FOR_100_KILOMETERS.scaleBy(distance.divide(HUNDRED_KILOMETERS).si);
    }

    /** Step 3: how many hours it takes to charge this much. Ready for you: it rounds up to whole hours. */
    static int hoursNeeded(Energy energy) {
        return (int) Math.ceil(energy.divide(CHARGER).getInUnit(Duration.Unit.h));
    }

    /** Step 3: what it costs to charge for so many hours, one after the other. */
    static Euro cost(List<HourPrice> hours, int start, int count) {
        Euro total = Euro.ZERO;
        for (int i = start; i < start + count; i++) {
            total = total.plus(costOfOneHour(hours.get(i)));
        }
        return total;
    }

    /** Step 3: at which place in the list should you start, to pay the least? */
    static int bestStart(List<HourPrice> hours, int count) {
        int best = 0;
        for (int start = 0; start + count <= hours.size(); start++) {
            if (cost(hours, start, count).compareTo(cost(hours, best, count)) < 0) {
                best = start;
            }
        }
        return best;
    }

    /** Step 4: from 18:00 on the first day until 7:00 on the next one. */
    static List<HourPrice> night(List<HourPrice> twoDays) {
        return twoDays.subList(18, 24 + 7);
    }

    /** Step 6: 19 kWh for 100 kilometers, and 37 kilometers a day. That is less than one hour of charging. */
    static final Energy EVERY_DAY = energyFor(new Length(37, Length.Unit.km));

    /** Step 6: a whole year, if you always charge at 18:00. */
    static Euro yearAtOnce(List<HourPrice> year) {
        Euro total = Euro.ZERO;
        for (List<HourPrice> night : nights(year)) {
            total = total.plus(night.getFirst().price().cost(EVERY_DAY));
        }
        return total;
    }

    /** Step 6: a whole year, if the car waits for the cheapest hour of the night. */
    static Euro yearSmart(List<HourPrice> year) {
        Euro total = Euro.ZERO;
        for (List<HourPrice> night : nights(year)) {
            total = total.plus(cheapestHour(night).price().cost(EVERY_DAY));
        }
        return total;
    }

    /** All nights of a year, each from 18:00 to 7:00. Ready for you. */
    static List<List<HourPrice>> nights(List<HourPrice> year) {
        List<List<HourPrice>> nights = new ArrayList<>();
        for (int hour = 0; hour + 48 <= year.size(); hour += 24) {
            nights.add(night(year.subList(hour, hour + 48)));
        }
        return nights;
    }

    /** Step 6: how often was electricity cheaper than nothing? */
    static int negativeHours(List<HourPrice> hours) {
        int count = 0;
        for (HourPrice hour : hours) {
            if (hour.price().isNegative()) {
                count++;
            }
        }
        return count;
    }

    /** Step 1: the price of every hour. */
    static SimpleChart chart(String day, List<HourPrice> hours) {
        SimpleChart chart = new SimpleChart("The price of electricity on " + day);
        chart.setXAxis("Hour of the day");
        chart.setYAxis("Price (€ for 1 MWh)");
        for (HourPrice hour : hours) {
            chart.addPoint("Netherlands", hour.hour(), hour.price().perMegawattHour());
        }
        return chart;
    }

    /** Step 5: a color for every price. Ready for you. */
    static WorldMap map(int hour) {
        WorldMap map = new WorldMap("Electricity on 1 May 2026, from " + hour + ":00 to " + (hour + 1) + ":00");
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/europe.csv"));
        map.setView(new GeoBounds(35, -11, 71, 32));
        for (String country : MAY.countries()) {
            GeoPolygon land = GeoPolygon.fromResource("/data/world/natural-earth/countries/"
                    + country.toLowerCase().replace(' ', '_') + ".csv");
            EnergyPrice price = MAY.prices(country).get(hour).price();
            map.addArea(meaning(price), land, color(price));
        }
        map.addSource("Prices: Ember, CC BY 4.0", "https://ember-energy.org");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Step 5: what this price means for you, in a few words. */
    static String meaning(EnergyPrice price) {
        double euros = price.perMegawattHour();
        if (euros < -100) {
            return "You get a lot of money";
        } else if (euros < 0) {
            return "You get a bit of money";
        } else if (euros < 50) {
            return "Free, or cheap";
        } else {
            return "You pay";
        }
    }

    static Color color(EnergyPrice price) {
        double euros = price.perMegawattHour();
        if (euros < -100) {
            return new Color(0x1F5FA8);
        } else if (euros < 0) {
            return new Color(0x7FB2E5);
        } else if (euros < 50) {
            return new Color(0xF3C64B);
        } else {
            return new Color(0xC8452F);
        }
    }
}
