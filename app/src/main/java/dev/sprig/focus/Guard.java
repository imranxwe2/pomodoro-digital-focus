package dev.sprig.focus;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import java.util.*;

public class Guard extends AccessibilityService {
    static Guard connected;
    private Session session;
    private Set<String> essential;
    private long last;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private AppUsage usage;
    private long trackedRound;
    private String keyboard;
    private boolean listening;
    private final BroadcastReceiver screenOff=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent intent){stopTracking();}
    };
    private boolean unlocked(){
        return getSystemService(PowerManager.class).isInteractive()
            && !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    private void save(String changed){
        if(changed!=null)session.stats.save(trackedRound,changed,usage.totals.get(changed));
    }
    private final Runnable checkpoint=new Runnable(){
        public void run(){
            if(usage==null || trackedRound!=session.round())return;
            long left=session.left();
            if(left==0 || !unlocked()){stopTracking();return;}
            save(usage.checkpoint(session.duration()-left));
            handler.postDelayed(this,Math.min(left,30000L));
        }
    };
    void stopTracking(){
        handler.removeCallbacks(checkpoint);
        if(usage!=null && trackedRound==session.round())
            save(usage.change(null,session.duration()-session.left()));
        usage=null;
    }
    private void track(String pkg,boolean allowed){
        long id=session.round();
        if(id==0 || pkg.equals(keyboard))return;
        if(!allowed || !unlocked()){stopTracking();return;}
        if(usage==null || trackedRound!=id){
            trackedRound=id;
            usage=new AppUsage(session.stats.read(id));
        }
        if(pkg.equals(usage.foreground()))return;
        long left=session.left();
        save(usage.change(pkg,session.duration()-left));
        handler.removeCallbacks(checkpoint);
        if(usage.foreground()!=null)handler.postDelayed(checkpoint,Math.min(left,30000L));
    }
    static Set<String> essentials(Context c) {
        Set<String> result=new HashSet<>(Arrays.asList(c.getPackageName(),"android","com.android.systemui",
            "com.android.settings","com.android.phone","com.android.server.telecom","com.android.incallui",
            "com.android.emergency","com.android.permissioncontroller","com.google.android.permissioncontroller"));
        PackageManager pm=c.getPackageManager();
        for(Intent i:new Intent[]{new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                new Intent(Settings.ACTION_SETTINGS),new Intent(Intent.ACTION_DIAL)}) {
            ResolveInfo r=pm.resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
            if(r!=null) result.add(r.activityInfo.packageName);
        }
        TelecomManager tm=c.getSystemService(TelecomManager.class);
        if(tm!=null) result.add(tm.getDefaultDialerPackage());
        String ime=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
        if(ime!=null) result.add(ime.split("/")[0]);
        return result;
    }
    @Override protected void onServiceConnected() {
        session=new Session(this);
        essential=essentials(this);
        String ime=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
        keyboard=ime==null?null:ime.split("/")[0];
        if(!listening){
            registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF));
            listening=true;
        }
        connected=this;
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if(session==null || !session.strict() || session.left()==0 || event.getPackageName()==null) return;
        String pkg=event.getPackageName().toString();
        boolean allowed=session.p.getStringSet("allowed",Collections.emptySet()).contains(pkg);
        track(pkg,allowed && !essential.contains(pkg));
        if(essential.contains(pkg) || allowed) return;
        if(getPackageManager().getLaunchIntentForPackage(pkg)==null) return;
        performGlobalAction(GLOBAL_ACTION_HOME);
        long now=android.os.SystemClock.elapsedRealtime();
        if(now-last>2500) {
            Toast.makeText(this,"Outside your focus list  ·  "+Time.display(session.left()),Toast.LENGTH_SHORT).show();
            last=now;
        }
    }
    @Override public void onInterrupt() {stopTracking();}
    @Override public boolean onUnbind(Intent intent){
        stopTracking();
        if(connected==this) connected=null;
        return super.onUnbind(intent);
    }
    @Override public void onDestroy() {
        stopTracking();
        if(listening)unregisterReceiver(screenOff);
        if(connected==this)connected=null;
        super.onDestroy();
    }
}
