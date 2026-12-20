package dev.sprig.focus;

import android.content.*;
import java.util.*;

/** Local per-round totals. No window names, screen data or app-switch timeline. */
final class StatsStore {
    static final int LIMIT=30;
    private final SharedPreferences data;
    StatsStore(Context c){data=c.getSharedPreferences("app_usage",Context.MODE_PRIVATE);}

    long begin(Set<String> allowed) {
        long id=data.getLong("last",0)+1;
        SharedPreferences.Editor e=data.edit().putLong("last",id)
            .putLong("date."+id,System.currentTimeMillis())
            .putStringSet("apps."+id,new HashSet<>(allowed));
        long old=id-LIMIT;
        if(old>0){
            for(String pkg:apps(old))e.remove(old+"."+pkg);
            e.remove("date."+old).remove("apps."+old);
        }
        e.apply();
        return id;
    }
    private Set<String> apps(long id){
        return data.getStringSet("apps."+id,Collections.emptySet());
    }
    long latest(){return data.getLong("last",0);}
    long date(long id){return data.getLong("date."+id,0);}
    void save(long id,String pkg,long ms){
        if(id>0 && id==latest())data.edit().putLong(id+"."+pkg,ms).apply();
    }
    Map<String,Long> read(long id){
        Map<String,Long> result=new HashMap<>();
        for(String pkg:apps(id))result.put(pkg,data.getLong(id+"."+pkg,0));
        return result;
    }
    Map<String,Long> recent(){
        List<Map<String,Long>> rounds=new ArrayList<>();
        long last=latest();
        for(long i=last;i>Math.max(0,last-LIMIT);i--)rounds.add(read(i));
        return AppUsage.combine(rounds);
    }
    void clear(){data.edit().clear().apply();}
}
