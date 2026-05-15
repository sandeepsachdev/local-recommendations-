package com.localrecs.service;

import com.localrecs.model.Location;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class GeocodingService {

    private final Map<String, Location> suburbIndex = new LinkedHashMap<>();

    public GeocodingService() {
        seed();
    }

    private void add(String suburb, String postcode, double lat, double lon) {
        String display = suburb + ", NSW " + postcode;
        suburbIndex.put(normalise(suburb), new Location(lat, lon, display));
    }

    private void seed() {
        add("Sydney CBD", "2000", -33.8688, 151.2093);
        add("The Rocks", "2000", -33.8599, 151.2090);
        add("Haymarket", "2000", -33.8794, 151.2046);
        add("Darling Harbour", "2000", -33.8737, 151.2010);
        add("Pyrmont", "2009", -33.8693, 151.1956);
        add("Ultimo", "2007", -33.8801, 151.1986);
        add("Chippendale", "2008", -33.8870, 151.2003);
        add("Surry Hills", "2010", -33.8847, 151.2106);
        add("Darlinghurst", "2010", -33.8786, 151.2192);
        add("Potts Point", "2011", -33.8714, 151.2247);
        add("Elizabeth Bay", "2011", -33.8721, 151.2278);
        add("Rushcutters Bay", "2011", -33.8767, 151.2294);
        add("Kings Cross", "2011", -33.8740, 151.2222);
        add("Woolloomooloo", "2011", -33.8703, 151.2200);
        add("Paddington", "2021", -33.8843, 151.2298);
        add("Centennial Park", "2021", -33.8961, 151.2335);
        add("Edgecliff", "2027", -33.8786, 151.2398);
        add("Double Bay", "2028", -33.8779, 151.2417);
        add("Bellevue Hill", "2023", -33.8783, 151.2592);
        add("Rose Bay", "2029", -33.8740, 151.2697);
        add("Vaucluse", "2030", -33.8589, 151.2786);
        add("Watsons Bay", "2030", -33.8403, 151.2810);
        add("Dover Heights", "2030", -33.8740, 151.2792);
        add("Bondi Junction", "2022", -33.8932, 151.2503);
        add("Bondi", "2026", -33.8915, 151.2767);
        add("Bondi Beach", "2026", -33.8908, 151.2743);
        add("Bronte", "2024", -33.9043, 151.2638);
        add("Tamarama", "2026", -33.8993, 151.2700);
        add("Clovelly", "2031", -33.9143, 151.2607);
        add("Coogee", "2034", -33.9211, 151.2589);
        add("Randwick", "2031", -33.9173, 151.2413);
        add("Kensington", "2033", -33.9197, 151.2253);
        add("Kingsford", "2032", -33.9252, 151.2275);
        add("Maroubra", "2035", -33.9420, 151.2410);
        add("Mascot", "2020", -33.9301, 151.1957);
        add("Alexandria", "2015", -33.9116, 151.1948);
        add("Erskineville", "2043", -33.9023, 151.1853);
        add("Newtown", "2042", -33.8978, 151.1794);
        add("Enmore", "2042", -33.8990, 151.1715);
        add("Marrickville", "2204", -33.9100, 151.1551);
        add("St Peters", "2044", -33.9117, 151.1804);
        add("Stanmore", "2048", -33.8923, 151.1672);
        add("Petersham", "2049", -33.8950, 151.1564);
        add("Leichhardt", "2040", -33.8830, 151.1556);
        add("Annandale", "2038", -33.8841, 151.1722);
        add("Lilyfield", "2040", -33.8744, 151.1644);
        add("Rozelle", "2039", -33.8628, 151.1717);
        add("Balmain", "2041", -33.8584, 151.1798);
        add("Glebe", "2037", -33.8806, 151.1859);
        add("Forest Lodge", "2037", -33.8841, 151.1820);
        add("Camperdown", "2050", -33.8889, 151.1755);
        add("Redfern", "2016", -33.8923, 151.2042);
        add("Waterloo", "2017", -33.8987, 151.2074);
        add("Zetland", "2017", -33.9050, 151.2087);
        add("Rosebery", "2018", -33.9197, 151.2046);
        add("North Sydney", "2060", -33.8389, 151.2073);
        add("Kirribilli", "2061", -33.8479, 151.2167);
        add("Milsons Point", "2061", -33.8487, 151.2113);
        add("McMahons Point", "2060", -33.8475, 151.2034);
        add("Lavender Bay", "2060", -33.8500, 151.2059);
        add("Waverton", "2060", -33.8400, 151.2010);
        add("Crows Nest", "2065", -33.8266, 151.1990);
        add("St Leonards", "2065", -33.8243, 151.1944);
        add("Cammeray", "2062", -33.8264, 151.2138);
        add("Naremburn", "2065", -33.8214, 151.1985);
        add("Greenwich", "2065", -33.8328, 151.1834);
        add("Lane Cove", "2066", -33.8136, 151.1700);
        add("Artarmon", "2064", -33.8076, 151.1860);
        add("Chatswood", "2067", -33.7977, 151.1827);
        add("Willoughby", "2068", -33.8019, 151.1996);
        add("Northbridge", "2063", -33.8120, 151.2178);
        add("Castlecrag", "2068", -33.8014, 151.2185);
        add("Neutral Bay", "2089", -33.8328, 151.2178);
        add("Cremorne", "2090", -33.8290, 151.2299);
        add("Cremorne Point", "2090", -33.8385, 151.2261);
        add("Mosman", "2088", -33.8281, 151.2436);
        add("Balmoral", "2088", -33.8243, 151.2521);
        add("Manly", "2095", -33.7969, 151.2855);
        add("Fairlight", "2094", -33.7993, 151.2776);
        add("Balgowlah", "2093", -33.7977, 151.2585);
        add("Seaforth", "2092", -33.7993, 151.2497);
        add("Freshwater", "2096", -33.7793, 151.2865);
        add("Curl Curl", "2096", -33.7745, 151.2898);
        add("Dee Why", "2099", -33.7522, 151.2867);
        add("Brookvale", "2100", -33.7654, 151.2718);
        add("Collaroy", "2097", -33.7372, 151.3033);
        add("Narrabeen", "2101", -33.7156, 151.2986);
        add("Mona Vale", "2103", -33.6783, 151.3043);
        add("Newport", "2106", -33.6543, 151.3115);
        add("Avalon Beach", "2107", -33.6347, 151.3286);
        add("Palm Beach", "2108", -33.5961, 151.3236);
        add("Drummoyne", "2047", -33.8517, 151.1577);
        add("Five Dock", "2046", -33.8657, 151.1334);
        add("Concord", "2137", -33.8588, 151.1043);
        add("Rhodes", "2138", -33.8294, 151.0876);
        add("Strathfield", "2135", -33.8794, 151.0810);
        add("Burwood", "2134", -33.8775, 151.1037);
        add("Ashfield", "2131", -33.8870, 151.1252);
        add("Summer Hill", "2130", -33.8911, 151.1393);
        add("Lewisham", "2049", -33.8970, 151.1467);
        add("Parramatta", "2150", -33.8150, 151.0011);
        add("Westmead", "2145", -33.8064, 150.9866);
        add("Harris Park", "2150", -33.8228, 151.0046);
        add("Granville", "2142", -33.8324, 151.0103);
        add("Auburn", "2144", -33.8493, 151.0331);
        add("Lidcombe", "2141", -33.8633, 151.0429);
        add("Homebush", "2140", -33.8642, 151.0855);
        add("Sydney Olympic Park", "2127", -33.8483, 151.0654);
        add("Ryde", "2112", -33.8161, 151.1054);
        add("West Ryde", "2114", -33.8062, 151.0884);
        add("Meadowbank", "2114", -33.8166, 151.0875);
        add("Eastwood", "2122", -33.7912, 151.0816);
        add("Epping", "2121", -33.7714, 151.0814);
        add("Macquarie Park", "2113", -33.7765, 151.1228);
        add("North Ryde", "2113", -33.7935, 151.1295);
        add("Hornsby", "2077", -33.7044, 151.0992);
        add("Pennant Hills", "2120", -33.7385, 151.0717);
        add("Beecroft", "2119", -33.7484, 151.0653);
        add("Castle Hill", "2154", -33.7340, 151.0046);
        add("Baulkham Hills", "2153", -33.7600, 150.9928);
        add("Liverpool", "2170", -33.9209, 150.9237);
        add("Bankstown", "2200", -33.9170, 151.0356);
        add("Hurstville", "2220", -33.9676, 151.1023);
        add("Kogarah", "2217", -33.9619, 151.1320);
        add("Rockdale", "2216", -33.9520, 151.1378);
        add("Brighton-Le-Sands", "2216", -33.9605, 151.1567);
        add("Cronulla", "2230", -34.0560, 151.1530);
        add("Caringbah", "2229", -34.0432, 151.1212);
        add("Miranda", "2228", -34.0357, 151.1009);
        add("Sutherland", "2232", -34.0312, 151.0581);
        add("Sylvania", "2224", -34.0152, 151.1042);
    }

    private String normalise(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    public Optional<Location> geocode(String suburb) {
        if (suburb == null || suburb.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(suburbIndex.get(normalise(suburb)));
    }

    public List<Location> allSuburbs() {
        List<Location> sorted = new ArrayList<>(suburbIndex.values());
        sorted.sort(Comparator.comparing(l -> l.displayName().toLowerCase(Locale.ROOT)));
        return sorted;
    }
}
