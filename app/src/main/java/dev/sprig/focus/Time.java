package dev.sprig.focus;

import java.util.Locale;

final class Time {
    static String display(long ms) {
        long s = (Math.max(0,ms)+999)/1000;
        return String.format(Locale.ROOT,"%02d:%02d",s/60,s%60);
    }
    static int minutes(double x, double y) {
        double turn = Math.atan2(x,-y)/(2*Math.PI);
        if (turn < 0) turn++;
        int m = (int)Math.round(turn*120);
        return m == 0 && x <= 0 ? 120 : Math.max(1,m);
    }
    static long left(long duration, long deadline, long now) {
        return Math.min(duration,Math.max(0,deadline-now));
    }
}
