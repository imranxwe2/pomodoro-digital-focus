package dev.sprig.focus;

import android.accessibilityservice.AccessibilityService;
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
        connected=this;
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if(session==null || !session.strict() || session.left()==0 || event.getPackageName()==null) return;
        String pkg=event.getPackageName().toString();
        if(essential.contains(pkg) || session.p.getStringSet("allowed",Collections.emptySet()).contains(pkg)) return;
        if(getPackageManager().getLaunchIntentForPackage(pkg)==null) return;
        performGlobalAction(GLOBAL_ACTION_HOME);
        long now=android.os.SystemClock.elapsedRealtime();
        if(now-last>2500) {
            Toast.makeText(this,"Outside your focus list  ·  "+Time.display(session.left()),Toast.LENGTH_SHORT).show();
            last=now;
        }
    }
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { connected=null; super.onDestroy(); }
}
