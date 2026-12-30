package jquanta.energy.exercises.level1;

import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.HourPrice;
import jquanta.energy.market.PriceTable;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static jquanta.energy.exercises.level1.ChargeTheCar.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ChargeTheCarAnswersTest {

    private static final List<HourPrice> DAY = MAY.prices("Netherlands");

    @Test
    public void testStep1And2() {
        assertEquals(13, cheapestHour(DAY).hour());
        assertEquals("-€498.44/MWh", cheapestHour(DAY).price().toString());
        assertEquals("€177.86/MWh", DAY.get(20).price().toString());
        assertEquals(20, DAY.stream().max((a, b) -> a.price().compareTo(b.price())).orElseThrow().hour());
        assertEquals("-€5.48", costOfOneHour(DAY.get(13)).toString());
        assertEquals("€1.96", costOfOneHour(DAY.get(20)).toString());
    }

    @Test
    public void testStep3() {
        Energy trip = energyFor(new Length(250, Length.Unit.km));
        assertEquals(47.5, trip.getInUnit(Energy.Unit.kWh), 1e-9);
        assertEquals(5, hoursNeeded(trip));
        assertEquals("€5.60", cost(DAY, 0, 5).toString());
        assertEquals("€7.84", cost(DAY, 18, 5).toString());
        assertEquals(11, bestStart(DAY, 5));
        assertEquals("-€17.63", cost(DAY, 11, 5).toString());
    }

    @Test
    public void testStep4() {
        List<HourPrice> november = NOVEMBER.prices("Netherlands");
        List<HourPrice> night = night(november);
        assertEquals("€14.27", cost(night, 0, 5).toString());
        assertEquals(8, bestStart(night, 5));
        assertEquals(2, night.get(8).hour());
        assertEquals("€5.36", cost(night, 8, 5).toString());
        assertEquals("€550.00/MWh", november.get(17).price().toString());
        assertTrue(november.stream().allMatch(hour -> hour.price().perMegawattHour() <= 550));
        // Hop, hop, hop: the 5 cheapest hours, wherever they are
        assertEquals(List.of(2, 3, 4, 5, 6), night.stream().sorted((a, b) -> a.price().compareTo(b.price())).limit(5)
                .map(HourPrice::hour).sorted().toList());
    }

    @Test
    public void testStep5() {
        assertEquals(26, MAY.countries().size());
        assertEquals("United Kingdom", MAY.countries().stream().max((a, b) ->
                MAY.prices(a).get(13).price().compareTo(MAY.prices(b).get(13).price())).orElseThrow());
        assertEquals("€105.70/MWh", MAY.prices("United Kingdom").get(13).price().toString());
        Map<String, List<String>> groups = Map.of(
                "You get a lot of money", List.of("France", "Poland", "Hungary", "Germany", "Netherlands"),
                "You get a bit of money", List.of("Spain", "Portugal", "Denmark", "Sweden"),
                "Free, or cheap", List.of("Norway", "Finland", "Italy", "Greece", "Romania", "Bulgaria"),
                "You pay", List.of("United Kingdom"));
        groups.forEach((meaning, countries) -> countries.forEach(country ->
                assertEquals(meaning, meaning(MAY.prices(country).get(13).price()), country)));
        assertNotNull(map(13));
    }

    @Test
    public void testStep6() {
        assertEquals(7, EVERY_DAY.getInUnit(Energy.Unit.kWh), 0.05);
        PriceTable year = PriceTable.fromResource("/data/europe/ember/year_2025.csv");
        check(year, "Denmark", 333, 168, 165, 337);
        check(year, "France", 239, 111, 128, 507);
        check(year, "Germany", 363, 196, 167, 569);
        check(year, "Netherlands", 347, 189, 158, 584);
        check(year, "Norway", 140, 86, 54, 15);
        check(year, "Poland", 421, 224, 196, 310);
        check(year, "Spain", 212, 147, 65, 553);
        check(year, "United Kingdom", 337, 187, 150, 168);
        assertEquals(8, year.countries().size());
    }

    private static void check(PriceTable table, String country, double atOnce, double smart, double saves, int negative) {
        List<HourPrice> year = table.prices(country);
        assertEquals(365 * 24, year.size());
        assertEquals(364, nights(year).size());
        assertEquals(atOnce, yearAtOnce(year).amount(), 0.5, country);
        assertEquals(smart, yearSmart(year).amount(), 0.5, country);
        assertEquals(saves, yearAtOnce(year).minus(yearSmart(year)).amount(), 0.5, country);
        assertEquals(negative, negativeHours(year), country);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals("-€4.26", costOfOneHour(DAY.get(13)).plus(TAX.cost(CHARGER.multiply(ONE_HOUR))).toString());
        assertEquals(4, IntStream.range(0, 24).filter(i ->
                DAY.get(i).price().perMegawattHour() + TAX.perMegawattHour() < 0).count());
        EnergyPrice low = DAY.get(13).price();
        EnergyPrice high = DAY.get(20).price();
        Energy ten = new Energy(10, Energy.Unit.kWh);
        assertEquals("€6.76", high.cost(ten).minus(low.cost(ten)).toString());
        assertEquals("€6.59", high.cost(ten.scaleBy(0.9)).minus(low.cost(ten)).toString());
    }

    @Test
    public void testYourOwnCountry() {
        checkBest("Hungary", 11, "-€20.27");
        checkBest("Slovakia", 11, "-€18.32");
        checkBest("Czechia", 11, "-€17.96");
        checkBest("France", 11, "-€17.54");
        checkBest("Germany", 11, "-€14.05");
        checkBest("Spain", 12, "-€0.11");
        checkBest("Norway", 10, "€1.70");
        checkBest("United Kingdom", 0, "€5.49");
        List<Double> costs = MAY.countries().stream().map(MAY::prices)
                .map(day -> cost(day, bestStart(day, 5), 5).amount()).toList();
        assertEquals(26, costs.size());
        assertEquals(3, costs.stream().filter(cost -> cost < cost(DAY, 11, 5).amount()).count(), "better than the Netherlands");
        assertEquals(16, costs.stream().filter(cost -> cost < 0).count(), "you get money");
        assertEquals(5.49, costs.stream().max(Double::compare).orElseThrow(), 0.005);
    }

    private static void checkBest(String country, int start, String cost) {
        List<HourPrice> day = MAY.prices(country);
        assertEquals(start, bestStart(day, 5), country);
        assertEquals(cost, cost(day, start, 5).toString(), country);
    }
}
