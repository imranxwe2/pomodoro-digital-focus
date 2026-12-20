package dev.sprig.focus;

import java.util.*;

public class AppUsageChecks {
    private static void check(boolean pass,String detail){
        if(!pass)throw new AssertionError(detail);
    }
    public static void main(String[] args){
        AppUsage first=new AppUsage(Map.of("reader",0L,"notes",0L,"unused",0L));
        first.change("reader",1000);
        first.change("reader",4000);
        first.checkpoint(6000);
        first.change("notes",11000);
        first.change("blocked",15000);
        first.change("reader",25000);
        first.change(null,30000);
        first.change(null,35000);
        check(first.totals.equals(Map.of("reader",15000L,"notes",4000L,"unused",0L)),"switching or duplicate events");
        AppUsage restored=new AppUsage(first.totals);
        restored.change("notes",45000);
        restored.change(null,50000);
        check(restored.totals.get("notes")==9000L,"restart gap counted");
        AppUsage second=new AppUsage(Map.of("reader",0L,"music",0L));
        second.change("reader",0);
        second.change("music",5000);
        second.change(null,6000);
        check(AppUsage.combine(List.of(restored.totals,second.totals)).equals(
            Map.of("reader",20000L,"notes",9000L,"unused",0L,"music",1000L)),"per-app totals");
        check(AppUsage.duration(0).equals("0s") && AppUsage.duration(10).equals("<1s")
            && AppUsage.duration(61000).equals("1m 1s") && AppUsage.duration(3661000).equals("1h 1m 1s"),"format");
        Random random=new Random(27);
        String[] windows={"a","b","blocked",null};
        AppUsage test=new AppUsage(Map.of("a",0L,"b",0L));
        long elapsed=0,a=0,b=0;
        for(int i=0;i<10000;i++){
            String window=windows[random.nextInt(4)];
            test.change(window,elapsed);
            int delta=random.nextInt(10000);
            if(random.nextBoolean())test.checkpoint(elapsed+delta/2);
            if("a".equals(window))a+=delta;
            if("b".equals(window))b+=delta;
            elapsed+=delta;
        }
        test.change(null,elapsed);
        check(test.totals.equals(Map.of("a",a,"b",b)),"foreground time drift");
        System.out.println("App totals, exclusions, restart gaps, summaries and 10,000 window changes passed.");
    }
}
