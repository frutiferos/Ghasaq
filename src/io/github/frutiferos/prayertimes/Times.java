package io.github.frutiferos.prayertimes;

import java.util.Locale;

/** Umm al-Qura times for Saudi cities. All instants are minutes since the epoch, UTC. */
final class Times {
    static final String[] NAMES = {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha", "Midnight", "Sahar"};
    private static final boolean[] IS_PRAYER = {true, false, true, true, true, true, false, false};
    static final int TZ = 180, SHOW_PASSED = 30;
    static final String DEFAULT_CITY = "Dammam";
    static final String[] CITIES = {"Abha", "Al Ahsa", "Al Bahah", "Al Kharj", "Al Khobar", "Arar", "Buraydah",
            "Dammam", "Dhahran", "Hafar Al Batin", "Hail", "Jeddah", "Jizan", "Jubail", "Khamis Mushait",
            "Madinah", "Makkah", "Najran", "Qatif", "Riyadh", "Sakaka", "Tabuk", "Taif", "Yanbu"};
    /** Latitude and longitude, in the same order as CITIES. */
    private static final double[][] PLACES = {{18.2164, 42.5053}, {25.3647, 49.5877}, {20.0129, 41.4677},
            {24.1554, 47.3346}, {26.2172, 50.1971}, {30.9753, 41.0381}, {26.3260, 43.9750},
            {26.4207, 50.0888}, {26.2886, 50.1140}, {28.4328, 45.9708}, {27.5114, 41.7208}, {21.5433, 39.1728},
            {16.8892, 42.5511}, {27.0046, 49.6460}, {18.3060, 42.7297},
            {24.4672, 39.6111}, {21.4225, 39.8262}, {17.4924, 44.1277}, {26.5652, 50.0089}, {24.7136, 46.6753},
            {29.9697, 40.2064}, {28.3835, 36.5662}, {21.2703, 40.4158}, {24.0895, 38.0618}};
    private static double lat, lon;

    static { setCity(DEFAULT_CITY); }

    static int cityIndex(String name) {
        for (int i = 0; i < CITIES.length; i++) if (CITIES[i].equals(name)) return i;
        return cityIndex(DEFAULT_CITY);
    }

    static void setCity(String name) {
        double[] p = PLACES[cityIndex(name)];
        lat = Math.toRadians(p[0]);
        lon = p[1];
    }

    /** Umm al-Qura calendar: first day of Ramadan, first day of Shawwal (epoch days). */
    private static final int[][] RAMADAN = {{20857,20886},{21211,21240},{21565,21594},{21919,21949},{22274,22303},{22629,22658},{22983,23013},{23337,23367},{23691,23721},{24045,24075},{24400,24429},{24754,24784},{25109,25138},{25463,25493},{25818,25847},{26172,26202},{26526,26556},{26880,26910},{27235,27264},{27590,27619},{27944,27974},{28299,28328},{28653,28683},{29007,29037},{29361,29391},{29716,29745},{30070,30100},{30425,30454},{30779,30809},{31134,31163},{31488,31517},{31842,31871},{32196,32226},{32551,32580},{32906,32935},{33260,33290},{33614,33644},{33968,33998},{34322,34352},{34677,34706},{35031,35061},{35386,35415},{35741,35770}};

    static long day(long minute) { return (minute + TZ) / 1440; }

    static boolean isRamadan(long day) {
        for (int[] r : RAMADAN) if (day >= r[0] && day < r[1]) return true;
        return false;
    }

    /** {declination in radians, equation of time in hours} */
    private static double[] sun(double jd) {
        double d = jd - 2451545.0;
        double g = Math.toRadians((357.529 + .98560028 * d) % 360), q = (280.459 + .98564736 * d) % 360;
        double l = Math.toRadians((q + 1.915 * Math.sin(g) + .020 * Math.sin(2 * g)) % 360);
        double e = Math.toRadians(23.439 - .00000036 * d);
        double ra = Math.toDegrees(Math.atan2(Math.cos(e) * Math.sin(l), Math.cos(l))) / 15;
        double eq = (q / 15 - ra) % 24;
        if (eq > 12) eq -= 24;
        if (eq < -12) eq += 24;
        return new double[]{Math.asin(Math.sin(e) * Math.sin(l)), eq};
    }

    /** Local hour at which the sun is {@code below} degrees under the horizon. */
    private static double at(double jd, double below, double guess, int side) {
        double t = guess;
        for (int i = 0; i < 3; i++) {
            double[] s = sun(jd + t / 24);
            double c = (-Math.sin(Math.toRadians(below)) - Math.sin(s[0]) * Math.sin(lat)) / (Math.cos(s[0]) * Math.cos(lat));
            t = 12 - s[1] + side * Math.toDegrees(Math.acos(c)) / 15;
        }
        return t;
    }

    private static long[] base(long day) {
        double jd = day + 2440587.5 - lon / 360, adj = TZ / 60.0 - lon / 15;
        double asrAngle = 0, asr = 15;
        for (int i = 0; i < 3; i++) {
            double dec = sun(jd + asr / 24)[0];
            asrAngle = -Math.toDegrees(Math.atan(1 / (1 + Math.tan(Math.abs(lat - dec)))));
            asr = at(jd, asrAngle, asr, 1);
        }
        double[] h = {at(jd, 18.5, 5, -1), at(jd, .833, 6, -1), 12 - sun(jd + .5)[1], asr, at(jd, .833, 18, 1)};
        long[] out = new long[5];
        for (int i = 0; i < 5; i++) out[i] = day * 1440 - TZ + Math.round((h[i] + adj) * 60);
        return out;
    }

    /** The eight times of one day; Midnight and Sahar belong to the night that follows it. */
    static long[] of(long day) {
        long[] b = base(day);
        long m = b[4], night = base(day + 1)[0] - m;
        return new long[]{b[0], b[1], b[2], b[3], m, m + (isRamadan(day) ? 120 : 90),
                m + Math.round(night / 2.0), m + Math.round(night * 2 / 3.0)};
    }

    static final class State { String name, big; long time; }

    static State state(long now) {
        State s = new State();
        long today = day(now);
        for (long d = today - 1; d <= today + 1; d++) {
            long[] t = of(d);
            for (int i = 0; i < 8; i++) {
                long passed = now - t[i];
                if (passed > 0 && !(IS_PRAYER[i] && passed <= SHOW_PASSED)) continue;
                if (passed == 0 && !IS_PRAYER[i]) continue;
                s.name = NAMES[i];
                s.time = t[i];
                s.big = passed == 0 ? "0m" : passed > 0 ? "-" + passed + "m"
                        : String.format(Locale.US, "%dh%02d", -passed / 60, -passed % 60);
                return s;
            }
        }
        throw new IllegalStateException();
    }

    static String clock(long minute, boolean h24) {
        int m = (int) ((minute + TZ) % 1440), h = m / 60;
        return h24 ? String.format(Locale.US, "%02d:%02d", h, m % 60)
                : String.format(Locale.US, "%d:%02d %s", h % 12 == 0 ? 12 : h % 12, m % 60, h < 12 ? "AM" : "PM");
    }
}
