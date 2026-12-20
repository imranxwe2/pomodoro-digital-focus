package dev.sprig.focus;

import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int INK=0xff173c34, GREEN=0xff136656, MINT=0xffd7f2df, PAPER=0xfffafaf4,
        MUTED=0xff536861, PEACH=0xffffe0d4, WHITE=Color.WHITE;
    Session session;
    SharedPreferences p;
    LinearLayout root,body;
    Dial dial;
    int page,minutes;
    boolean strict;
    Set<String> allowed;
    final Handler h=new Handler(Looper.getMainLooper());
    boolean showingTimer;
    final Runnable pulse=new Runnable(){
        public void run(){
            if(showingTimer!=session.pending()){draw(); return;}
            if(showingTimer){
                long ms=session.left();
                if(ms==0){session.finish(true); draw(); return;}
                if(page==0) dial.render(ms,session.duration(),p.getBoolean("rest",false)?"BREAK":"FOCUSING",false);
                h.postDelayed(this,(ms-1)%1000+1);
            }
        }
    };

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        session=new Session(this);
        p=session.p;
        minutes=p.getInt("minutes",25);
        strict=p.getBoolean("digital",false);
        allowed=new HashSet<>(p.getStringSet("list",Collections.emptySet()));
        page=b==null?0:b.getInt("page");
        root=column();
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i.consumeSystemWindowInsets();
        });
        setContentView(root);
    }
    @Override protected void onSaveInstanceState(Bundle b){ super.onSaveInstanceState(b); b.putInt("page",page); }
    @Override protected void onResume(){
        super.onResume();
        if(session.pending()) session.resume();
        draw();
    }
    @Override protected void onPause(){ h.removeCallbacks(pulse); super.onPause(); }
    @Override public void onBackPressed(){ if(page!=0){page=0;draw();} else super.onBackPressed(); }
    int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    LinearLayout column(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        return l;
    }
    LinearLayout row(){
        LinearLayout l=new LinearLayout(this);
        l.setGravity(Gravity.CENTER);
        return l;
    }
    void add(LinearLayout l,View v,int gap){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(gap);
        l.addView(v,lp);
    }
    void share(LinearLayout l,View v){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(3),0,dp(3),0);
        l.addView(v,lp);
    }
    TextView text(String s,int size,int color){
        TextView v=new TextView(this);
        v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        if(size>=16)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return v;
    }
    void round(View v,int color,int radius){
        GradientDrawable g=new GradientDrawable();
        g.setCornerRadius(dp(radius));g.setColor(color);v.setBackground(g);
    }
    TextView button(String s,int bg,Runnable action){
        TextView t=text(s,bg==GREEN?18:15,bg==GREEN?WHITE:GREEN);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        t.setMinHeight(dp(bg==GREEN?58:48));
        t.setPadding(dp(6),dp(7),dp(6),dp(7));
        round(t,bg,32);
        t.setOnClickListener(v->action.run());
        return t;
    }
    void card(String title,String detail,int color,Runnable action){
        LinearLayout l=column();round(l,color,22);
        l.setPadding(dp(18),dp(15),dp(18),dp(15));
        add(l,text(title,17,INK),0);
        add(l,text(detail,14,MUTED),4);
        if(action!=null) l.setOnClickListener(v->action.run());
        add(body,l,10);
    }
    void note(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void draw(){
        h.removeCallbacks(pulse);
        showingTimer=session.pending();
        root.removeAllViews();
        ScrollView scroll=new ScrollView(this);
        body=column();
        body.setPadding(dp(20),dp(18),dp(20),dp(20));
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();
        nav.setPadding(dp(10),dp(8),dp(10),dp(10));
        String[] tabs={"Timer","Sessions","Settings"};
        for(int i=0;i<3;i++){
            int index=i;
            share(nav,button(tabs[i],page==i?MINT:PAPER,()->{page=index;draw();}));
        }
        add(root,nav,0);
        add(body,text("P O M O D O R O",12,GREEN),0);
        add(body,text(page==0?"Digital Focus":tabs[page],31,INK),3);
        if(page==0) timer();
        else if(page==1) sessions();
        else settings();
        if(showingTimer) h.post(pulse);
    }
    void change(int m){
        minutes=Math.max(1,Math.min(120,m));
        p.edit().putInt("minutes",minutes).apply();
        dial.render(minutes*60000L,7200000,"DRAG TO SET",true);
    }
    void timer(){
        if(!showingTimer && p.getBoolean("finished",false))
            card("Nicely done!   •   Take 5 minutes","Start a break with all apps available.",PEACH,()->start(true));
        dial=new Dial(this);
        int height=Math.max(dp(236),Math.min(dp(318),getResources().getDisplayMetrics().heightPixels*39/100));
        body.addView(dial,new LinearLayout.LayoutParams(-1,height));
        if(showingTimer){
            dial.render(session.left(),session.duration(),"",false);
            if(session.strict()) card(Guard.connected==null?"Blocking disconnected":"Digital Focus is on",
                Guard.connected==null?"Tap to reconnect in Accessibility.":p.getStringSet("allowed",Collections.emptySet()).size()+" selected apps plus essentials. Your list is fixed for this round.",
                Guard.connected==null?PEACH:MINT,Guard.connected==null?this::access:null);
            else card("All apps available","This round is timer only.",MINT,null);
            add(body,button("End early",PEACH,()->confirm("End this round?","The timer and any active restrictions will stop.","End round",()->{
                session.finish(false);draw();
            })),18);
            return;
        }
        change(minutes);
        LinearLayout presets=row();
        for(int m:new int[]{-1,25,50,1})
            share(presets,button(m==-1?"−1":m==1?"+1":m+" min",WHITE,()->change(m<=1?minutes+m:m)));
        add(body,presets,0);
        card("Digital Focus     "+(strict?"ON":"OFF"),strict?"Only selected apps and essentials can open.":"Timer only. Tap to restrict distracting apps.",strict?MINT:WHITE,()->{
            strict=!strict;p.edit().putBoolean("digital",strict).apply();draw();
        });
        if(strict)add(body,button("Allowed apps  ·  "+allowed.size()+" selected   ›",WHITE,this::picker),8);
        add(body,button("Start focus",GREEN,()->start(false)),16);
        if(!Settings.canDrawOverlays(this))add(body,button("Enable floating timer",PAPER,this::overlay),4);
    }
    void start(boolean rest){
        if(session.pending())return;
        if(strict&&!rest&&Guard.connected==null){access();return;}
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED && !p.getBoolean("asked",false)){
            p.edit().putBoolean("asked",true).apply();
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},12);
            pendingRest=rest;return;
        }
        session.begin(rest?5:minutes,strict&&!rest,allowed,rest);
        draw();
    }
    boolean pendingRest;
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){
        super.onRequestPermissionsResult(code,permissions,grants);
        if(code==12)start(pendingRest);
    }
    void sessions(){
        add(body,text("Set the timer and app list on the Timer tab, then save them together here.",15,MUTED),10);
        if(showingTimer)card("Session in progress","Finish this round to load another session.",MINT,null);
        else add(body,button("Save current setup   ·   "+minutes+" min",GREEN,this::save),18);
        Set<String> names=new TreeSet<>(p.getStringSet("names",Collections.emptySet()));
        for(String name:names){
            String key="preset."+name;
            int m=p.getInt(key+".m",25);
            boolean on=p.getBoolean(key+".s",false);
            Set<String> list=p.getStringSet(key+".a",Collections.emptySet());
            card(name,m+" min   ·   "+(on?list.size()+" allowed + essentials":"Timer only")+"\nTap to load, hold to delete",WHITE,()->{
                if(showingTimer){note("Finish your current round first.");return;}
                minutes=m;strict=on;allowed=new HashSet<>(list);
                p.edit().putBoolean("digital",on).putStringSet("list",new HashSet<>(list)).apply();
                page=0;draw();
            });
            body.getChildAt(body.getChildCount()-1).setOnLongClickListener(v->{
                confirm("Delete "+name+"?","Your current timer stays the same.","Delete",()->{
                    names.remove(name);
                    p.edit().putStringSet("names",names).remove(key+".m").remove(key+".s").remove(key+".a").apply();draw();
                });return true;
            });
        }
    }
    void save(){
        EditText field=new EditText(this);field.setSingleLine();field.setHint("e.g. Deep work");
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(36)});
        new AlertDialog.Builder(this).setTitle("Name your session").setView(field)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String name=field.getText().toString().trim();
                if(name.isEmpty()){note("Enter a name to save.");return;}
                Set<String> names=new HashSet<>(p.getStringSet("names",Collections.emptySet()));
                Runnable write=()->{
                    String key="preset."+name;
                    names.add(name);
                    p.edit().putStringSet("names",names).putInt(key+".m",minutes)
                        .putBoolean(key+".s",strict).putStringSet(key+".a",new HashSet<>(allowed)).apply();
                    draw();
                };
                if(names.contains(name))confirm("Replace "+name+"?","This updates its time and allowed apps.","Replace",write);
                else write.run();
            }).show();
    }

    void picker(){
        PackageManager pm=getPackageManager();
        TextView loading=text("Loading apps…",16,MUTED);
        loading.setPadding(dp(24),dp(24),dp(24),dp(24));
        AlertDialog wait=new AlertDialog.Builder(this).setView(loading).show();
        new Thread(()->{
            Map<String,String> labels=new HashMap<>();
            Set<String> essential=Guard.essentials(this);
            for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
                String pkg=r.activityInfo.packageName;
                if(!essential.contains(pkg))labels.put(pkg,r.loadLabel(pm).toString());
            }
            List<String> pkgs=new ArrayList<>(labels.keySet());
            pkgs.sort(Comparator.comparing(labels::get,String.CASE_INSENSITIVE_ORDER));
            String[] items=new String[pkgs.size()];
            boolean[] selected=new boolean[items.length];
            for(int i=0;i<items.length;i++){
                String pkg=pkgs.get(i);
                items[i]=labels.get(pkg)+"\n"+pkg;
                selected[i]=allowed.contains(pkg);
            }
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing()||!wait.isShowing())return;
                wait.dismiss();
                new AlertDialog.Builder(this).setTitle("Allow during focus")
                    .setMultiChoiceItems(items,selected,(d,i,on)->selected[i]=on)
                    .setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->{
                        allowed.clear();
                        for(int i=0;i<items.length;i++)if(selected[i])allowed.add(pkgs.get(i));
                        p.edit().putStringSet("list",new HashSet<>(allowed)).apply();draw();
                    }).show();
            });
        },"AppPicker").start();
    }
    void confirm(String title,String details,String accept,Runnable action){
        new AlertDialog.Builder(this).setTitle(title).setMessage(details).setNegativeButton("Cancel",null)
            .setPositiveButton(accept,(d,w)->action.run()).show();
    }
    void open(Intent i){
        try{startActivity(i);}
        catch(ActivityNotFoundException | SecurityException e){note("This setting is unavailable on this device.");}
    }
    Intent forApp(String action){return new Intent(action,Uri.parse("package:"+getPackageName()));}
    void overlay(){open(forApp(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));}
    void access(){
        confirm("Allow Digital Focus to check app changes?",
            "The Accessibility service receives window changes and checks the app package name during Digital Focus. It sends you Home when an unlisted launcher app opens. Home, Settings, phone and system tools stay available.\n\nNo screen contents are read. App activity is never logged or shared. You can disable the service anytime in Accessibility.",
            "Agree and open settings",()->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    }
    String status(boolean active){return active?"   ·   On":"   ·   Off";}
    void settings(){
        boolean admin=Protection.enabled(this);
        card("Uninstall protection"+status(admin),admin?
            "Device Admin is active. Tap to deactivate before uninstalling.":
            "Open Android’s Device Admin screen. Deactivation is required before uninstalling.",MINT,()->{
                if(!admin)open(Protection.activate(this));
                else confirm("Turn off uninstall protection?","Android will remove Device Admin access.","Deactivate",()->{
                    getSystemService(DevicePolicyManager.class).removeActiveAdmin(Protection.id(this));
                    h.postDelayed(()->{if(!isDestroyed())draw();},700);
                });
            });
        card("Floating timer"+status(Settings.canDrawOverlays(this)),"Allow display over other apps. Drag the bubble to move it or tap to return.",WHITE,this::overlay);
        card("App blocking"+status(Guard.connected!=null),"Accessibility access for Digital Focus. Home, phone, Settings and essential system tools stay available.",WHITE,()->{
            if(Guard.connected==null)access();else open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });
        boolean exempt=getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName());
        card("Unrestricted battery"+status(exempt),"Choose All apps, then Pomodoro and Don’t optimize if timers are delayed.",WHITE,()->open(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        if(Build.VERSION.SDK_INT>=31)
            card("Precise alarms"+status(getSystemService(AlarmManager.class).canScheduleExactAlarms()),
                "For timely alerts when your phone is asleep.",WHITE,()->open(forApp(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)));
        card("Notifications"+status(getSystemService(NotificationManager.class).areNotificationsEnabled()),
            "Countdown and completion alerts.",WHITE,()->open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName())));
        card("Restart recovery","An unfinished timer resumes after the phone restarts and is unlocked.",MINT,null);
        if(!showingTimer)add(body,button("Stop background work & exit",PEACH,()->{
            if(session.pending())return;
            stopService(new Intent(this,Countdown.class));
            if(Guard.connected!=null)Guard.connected.disableSelf();
            getSystemService(NotificationManager.class).cancelAll();
            finishAndRemoveTask();
        }),14);
        add(body,text(showingTimer?"Exit is available after your round.":"Exiting disables the accessibility service. Uninstall protection stays as configured.",14,MUTED),10);
    }
}

