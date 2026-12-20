package dev.sprig.focus;

import java.util.*;

/** Session-relative times only. A foreground interval never survives a process restart. */
final class AppUsage {
    final Map<String,Long> totals=new HashMap<>();
    private String active;
    private long since;

    AppUsage(Map<String,Long> saved) {
        totals.putAll(saved);
    }
    String foreground(){ return active; }

    // Returns the package whose accumulated time changed, for incremental saves.
    String change(String next, long elapsed) {
        if(!totals.containsKey(next))next=null;
        if(Objects.equals(next,active))return null;
        String changed=checkpoint(elapsed);
        active=next;
        since=elapsed;
        return changed;
    }
    String checkpoint(long elapsed) {
        if(active==null || elapsed<=since)return null;
        totals.put(active,totals.get(active)+(elapsed-since));
        since=elapsed;
        return active;
    }
    static Map<String,Long> combine(Collection<Map<String,Long>> rounds) {
        Map<String,Long> sum=new HashMap<>();
        for(Map<String,Long> round:rounds)
            round.forEach((pkg,ms)->sum.merge(pkg,ms,Long::sum));
        return sum;
    }
    static String duration(long ms) {
        if(ms>0 && ms<1000)return "<1s";
        long seconds=ms/1000;
        if(seconds<60)return seconds+"s";
        String hours=seconds<3600?"":seconds/3600+"h ";
        return hours+seconds/60%60+"m "+seconds%60+"s";
    }
}
