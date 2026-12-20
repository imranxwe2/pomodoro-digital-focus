package dev.sprig.focus;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import java.util.*;

final class Session {
    final SharedPreferences p;
    final Context c;
    final StatsStore stats;
    final FocusSilence silence;
    private ExitChallenge challenge;
    Session(Context context) {
        c = context.getApplicationContext();
        p = c.getSharedPreferences("focus",0);
        stats = new StatsStore(c);
        silence = new FocusSilence(c,p);
    }
    int boot() { return Settings.Global.getInt(c.getContentResolver(),Settings.Global.BOOT_COUNT,-1); }
    long duration() { return p.getInt("length",25)*60000L; }
    boolean pending() { return p.contains("end"); }
    boolean strict() { return p.getBoolean("strict",false); }
    long round(){return p.getLong("statsRound",0);}
    long left() {
        if (!pending()) return 0;
        if (p.getInt("boot",-2)!=boot())
            return Time.left(duration(),p.getLong("wall",0),System.currentTimeMillis());
        return Time.left(duration(),p.getLong("end",0),SystemClock.elapsedRealtime());
    }
    void begin(int min, boolean strict, Set<String> allowed, boolean rest) {
        long ms=min*60000L;
        long round=strict && !rest && !allowed.isEmpty() && p.getBoolean("statsEnabled",false)
            ? stats.begin(allowed) : 0;
        p.edit().putInt("length",min).putBoolean("strict",strict).putBoolean("rest",rest)
            .putLong("statsRound",round)
            .putStringSet("allowed",new HashSet<>(allowed)).putInt("boot",boot())
            .putLong("end",SystemClock.elapsedRealtime()+ms).putLong("wall",System.currentTimeMillis()+ms)
            .remove("finished").apply();
        if(!rest && !silence.start())
            android.widget.Toast.makeText(c,"Timer started without silencing. Check Do Not Disturb access.",android.widget.Toast.LENGTH_LONG).show();
        resume();
    }
    void resume() {
        if (!pending()) { silence.stop(); return; }
        if (left()==0) { finishIfExpired(); return; }
        if (p.getInt("boot",-2)!=boot())
            p.edit().putLong("end",SystemClock.elapsedRealtime()+left()).putInt("boot",boot()).apply();
        AlarmManager a=c.getSystemService(AlarmManager.class);
        long at=p.getLong("end",0);
        try {
            if (Build.VERSION.SDK_INT<31 || a.canScheduleExactAlarms())
                a.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,alarm());
            else a.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,alarm());
        } catch(SecurityException e) {
            a.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,alarm());
        }
        try { c.startForegroundService(new Intent(c,Countdown.class)); }
        catch(IllegalStateException | SecurityException ignored) { /* Alarm still handles expiration. */ }
    }
    PendingIntent alarm() {
        return PendingIntent.getBroadcast(c,1,new Intent(c,Wake.class).setAction(Wake.END),PendingIntent.FLAG_IMMUTABLE);
    }
    ExitChallenge startChallenge() {
        challenge=new ExitChallenge(new Random(),p.getLong("end",0));
        return challenge;
    }
    void endEarly(ExitChallenge attempt) {
        if(attempt==null || attempt!=challenge || !attempt.canEnd(p.getLong("end",0)))return;
        finish(left()==0);
    }
    void finishIfExpired() {
        if(left()==0)finish(true);
    }
    private void finish(boolean success) {
        challenge=null;
        if (!pending()) return;
        boolean rest=p.getBoolean("rest",false);
        silence.stop();
        if(Guard.connected!=null)Guard.connected.stopTracking();
        p.edit().remove("end").remove("wall").remove("allowed").remove("strict")
            .remove("statsRound")
            .putBoolean("finished",success && !rest).apply();
        c.getSystemService(AlarmManager.class).cancel(alarm());
        c.stopService(new Intent(c,Countdown.class));
        if (success) Countdown.done(c,rest);
    }
}

