package dev.sprig.focus;

import android.app.*;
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
    AlertDialog exitDialog;
    final Runnable pulse=new Runnable(){
        public void run(){
            if(showingTimer!=session.pending()){draw(); return;}
            if(showingTimer){
                long ms=session.left();
                if(ms==0){session.finishIfExpired(); draw(); return;}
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
        if(Guard.connected!=null)Guard.connected.stopTracking();
        session.resume();
        if(p.getBoolean("requestSilence",false)){
            p.edit().remove("requestSilence").apply();
            if(session.silence.access())setSilence(true);
            else note("Do Not Disturb access was not granted. Silencing stays off.");
        }
        draw();
    }
    @Override protected void onPause(){ h.removeCallbacks(pulse); super.onPause(); }
    @Override protected void onDestroy(){
        if(exitDialog!=null)exitDialog.dismiss();
        super.onDestroy();
    }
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
        if(!showingTimer && exitDialog!=null) exitDialog.dismiss();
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
    String appName(String pkg){
        PackageManager pm=getPackageManager();
        try{return pm.getApplicationLabel(pm.getApplicationInfo(pkg,0)).toString();}
        catch(PackageManager.NameNotFoundException ignored){return "Removed app";}
    }
    void showAllowedApps(){
        Set<String> packages=new HashSet<>(p.getStringSet("allowed",Collections.emptySet()));
        if(packages.isEmpty()){
            card("Allowed apps","Only essentials are available this round.",WHITE,null);
            return;
        }
        LinearLayout list=column();
        round(list,WHITE,22);
        list.setPadding(dp(18),dp(15),dp(18),dp(15));
        add(list,text("Allowed apps",17,INK),0);
        add(body,list,14);
        new Thread(()->{
            List<String> names=new ArrayList<>();
            for(String pkg:packages)names.add(appName(pkg));
            names.sort(java.text.Collator.getInstance());
            runOnUiThread(()->{
                if(isDestroyed() || list.getParent()!=body)return;
                for(String name:names)add(list,text(name,15,GREEN),9);
            });
        }).start();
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
            add(body,button("End early",PEACH,this::askToEnd),18);
            if(session.strict())showAllowedApps();
            if(!p.getBoolean("rest",false))silenceSwitch();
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
        silenceSwitch();
        add(body,button("Start focus",GREEN,()->start(false)),16);
        if(wantsBubble()&&!Settings.canDrawOverlays(this))add(body,button("Enable floating timer",PAPER,this::overlay),4);
    }
    void setSilence(boolean enabled){
        p.edit().putBoolean("silenceFocus",enabled).apply();
        if(enabled && session.left()>0 && !p.getBoolean("rest",false) && !session.silence.start()){
            p.edit().putBoolean("silenceFocus",false).apply();
            note("Could not silence alerts. Check Android Do Not Disturb settings.");
        }
        if(!enabled && !session.silence.stop())note("Check Do Not Disturb in Android Settings.");
    }
    void silenceSwitch(){
        FocusSilence quiet=session.silence;
        LinearLayout panel=column();
        round(panel,WHITE,22);
        panel.setPadding(dp(16),dp(4),dp(16),dp(12));
        Switch toggle=new Switch(this);
        toggle.setText("Silence calls and notifications");
        toggle.setTextColor(INK);
        toggle.setTextSize(16);
        toggle.setSwitchPadding(dp(10));
        toggle.setMinHeight(dp(48));
        toggle.setChecked(quiet.enabled() && quiet.access());
        add(panel,toggle,0);
        String hint="During focus only. Alarms can still ring.";
        if(!quiet.access() && quiet.enabled())hint="Off until you grant Do Not Disturb access.";
        if(quiet.ownsFilter() && (!session.pending() || !quiet.enabled() || !quiet.access()))
            hint="Check Android Do Not Disturb. Pomodoro couldn't restore your settings.";
        add(panel,text(hint,14,MUTED),0);
        add(body,panel,10);
        toggle.setOnCheckedChangeListener((v,on)->{
            if(on && !quiet.access()){
                draw();
                confirm("Allow Do Not Disturb access?",
                    "Pomodoro uses alarms-only mode during focus, including timer-only rounds. Calls and notifications can arrive silently. You may miss urgent calls. Allow Pomodoro in Android Settings, then return here to enable the switch.",
                    "Open settings",()->{
                        p.edit().putBoolean("requestSilence",true).apply();
                        open(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
                    });
                return;
            }
            setSilence(on);
            draw();
        });
    }
    void askToEnd(){
        if(exitDialog!=null && exitDialog.isShowing())return;
        boolean rest=p.getBoolean("rest",false);
        exitDialog=new AlertDialog.Builder(this)
            .setTitle("Are you sure?")
            .setMessage("To end early, solve two calculations (0/2). The timer keeps running while you answer.")
            .setNegativeButton(rest?"Keep resting":"Keep focusing",null)
            .setPositiveButton("Continue",(dialog,which)->{
                if(session.left()==0){session.finishIfExpired();draw();return;}
                askMath(rest);
            }).show();
    }

    void askMath(boolean rest){
        ExitChallenge challenge=session.startChallenge();
        LinearLayout content=column();
        content.setPadding(dp(24),dp(12),dp(24),0);
        TextView prompt=text("",22,INK);
        prompt.setGravity(Gravity.CENTER);
        add(content,prompt,0);
        EditText input=new EditText(this);
        input.setHint("Your answer");
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setGravity(Gravity.CENTER);
        add(content,input,8);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("End early (0/2)").setView(content)
            .setNegativeButton(rest?"Keep resting":"Keep focusing",null)
            .setPositiveButton("Check",null).create();
        exitDialog=dialog;
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();
        input.requestFocus();
        Button submit=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Runnable showQuestion=()->{
            dialog.setTitle("End early ("+challenge.solved()+"/"+ExitChallenge.REQUIRED+")");
            prompt.setText(challenge.prompt()+" = ?");
            input.setError(null);
            input.setText("");
            submit.setText(challenge.solved()==0?"Check":"Check & end");
        };
        showQuestion.run();
        submit.setOnClickListener(v->{
            if(!dialog.isShowing())return;
            if(session.left()==0){session.finishIfExpired();draw();return;}
            if(!challenge.submit(input.getText().toString())){
                input.setError("Try again. The timer is still running.");
                input.selectAll();
                return;
            }
            if(challenge.solved()<ExitChallenge.REQUIRED){
                showQuestion.run();
                return;
            }
            dialog.dismiss();
            session.endEarly(challenge);
            if(!session.pending())note("2/2 correct · Session ended");
            draw();
        });
        input.setOnEditorActionListener((v,action,event)->{
            if(action!=android.view.inputmethod.EditorInfo.IME_ACTION_DONE)return false;
            submit.performClick();
            return true;
        });
    }
    void start(boolean rest){
        if(session.pending())return;
        if(strict&&!rest&&Guard.connected==null){access();return;}
        if(strict && !rest && !allowed.isEmpty() && !p.contains("statsEnabled")){
            new AlertDialog.Builder(this).setTitle("Track time in allowed apps?")
                .setMessage(StatsSection.DISCLOSURE+" You can change this in Sessions → Stats.")
                .setPositiveButton("Track time",(d,w)->{
                    p.edit().putBoolean("statsEnabled",true).apply();
                    start(false);
                }).setNegativeButton("Start without stats",(d,w)->{
                    p.edit().putBoolean("statsEnabled",false).apply();
                    start(false);
                }).show();
            return;
        }
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED && !p.getBoolean("asked",false)){
            p.edit().putBoolean("asked",true).apply();
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},12);
            pendingRest=rest;return;
        }
        if(wantsBubble() && !Settings.canDrawOverlays(this) && !p.getBoolean("overlayAsked",false)){
            new AlertDialog.Builder(this).setTitle("Show the floating timer?")
                .setMessage("To keep the countdown above other apps, open Display over other apps and allow Pomodoro. Return here and tap Start again. You can change this anytime in Settings.")
                .setPositiveButton("Open settings",(d,w)->overlay())
                .setNegativeButton("Start without it",(d,w)->{
                    p.edit().putBoolean("overlayAsked",true).apply();
                    start(rest);
                }).show();
            return;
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
        new StatsSection(this).render();
        add(body,text("Saved sessions",22,INK),22);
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
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing()||!wait.isShowing())return;
                wait.dismiss();
                showApps(pkgs,labels);
            });
        },"AppPicker").start();
    }
    void showApps(List<String> pkgs, Map<String,String> labels){
        Set<String> draft=new HashSet<>(allowed);
        draft.retainAll(pkgs);
        List<String> visible=new ArrayList<>();
        LinearLayout layout=column();
        layout.setPadding(dp(16),dp(8),dp(16),0);
        EditText search=new EditText(this);
        search.setSingleLine();
        search.setHint("Search apps");
        add(layout,search,0);
        TextView count=text("",14,GREEN);
        add(layout,count,6);
        ListView list=new ListView(this);
        list.setDivider(null);
        list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        layout.addView(list,new LinearLayout.LayoutParams(-1,Math.min(dp(390),getResources().getDisplayMetrics().heightPixels/2)));
        ArrayAdapter<String> rows=new ArrayAdapter<>(this,android.R.layout.simple_list_item_multiple_choice);
        list.setAdapter(rows);
        Runnable updateCount=()->count.setText((visible.isEmpty()?"No matches  ·  ":"")+draft.size()+" selected");
        Runnable filter=()->{
            String query=search.getText().toString().trim().toLowerCase(Locale.ROOT);
            visible.clear();
            list.clearChoices();
            rows.setNotifyOnChange(false);
            rows.clear();
            for(String pkg:pkgs){
                String name=labels.get(pkg);
                if(!name.toLowerCase(Locale.ROOT).contains(query))continue;
                visible.add(pkg);
                rows.add(name);
            }
            rows.notifyDataSetChanged();
            for(int i=0;i<visible.size();i++)
                if(draft.contains(visible.get(i)))list.setItemChecked(i,true);
            list.setSelection(0);
            updateCount.run();
        };
        list.setOnItemClickListener((parent,v,i,id)->{
            String pkg=visible.get(i);
            if(list.isItemChecked(i))draft.add(pkg);else draft.remove(pkg);
            updateCount.run();
        });
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable s){filter.run();}
        });
        filter.run();
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Allow during focus")
            .setView(layout).setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->{
                allowed=draft;
                p.edit().putStringSet("list",new HashSet<>(allowed)).apply();
                draw();
            }).create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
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
    boolean wantsBubble(){return p.getBoolean("bubble",true);}
    void setBubble(boolean enabled){
        p.edit().putBoolean("bubble",enabled).apply();
        if(session.pending())session.resume();
        draw();
        if(enabled&&!Settings.canDrawOverlays(this))overlay();
    }
    void access(){
        LinearLayout guide=column();
        guide.setPadding(dp(20),dp(12),dp(20),dp(12));
        add(guide,text("Digital Focus checks the package name when you switch apps during a focus session. Accessibility lets it return you Home for apps outside your list. Optional Stats stores allowed app time on this device. Screen contents are never read. You can disable the service anytime.",15,INK),0);
        add(guide,text("1. Open Accessibility",17,GREEN),16);
        add(guide,text("Look under Downloaded apps or Installed apps. Select Digital Focus, turn it on and confirm. Return here to start.",15,INK),4);
        add(guide,button("Agree and open Accessibility",GREEN,()->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))),10);
        add(guide,text("2. Seeing “App was denied access”?",17,GREEN),18);
        add(guide,text("Android may restrict apps installed from an APK. Only continue if you trust this app. Open App info, tap ⋮ at the top, choose Allow restricted settings if offered and confirm your identity. Return to step 1. Keep Play Protect on.",15,INK),4);
        add(guide,button("Open Pomodoro app info",MINT,()->open(forApp(Settings.ACTION_APPLICATION_DETAILS_SETTINGS))),10);
        add(guide,text("If the option is unavailable, you can still use the timer with Digital Focus off.",14,MUTED),12);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(guide);
        new AlertDialog.Builder(this).setTitle("Set up app blocking").setView(scroll)
            .setPositiveButton("Done",null).show();
    }
    String status(boolean active){return active?"   ·   On":"   ·   Off";}
    void settings(){
        silenceSwitch();
        boolean admin=Protection.enabled(this);
        if(admin)card("Uninstall protection · On",
            "Managed by Android. To deactivate, search for Device admin apps in your phone’s Settings and select Pomodoro uninstall protection.",MINT,null);
        else card("Uninstall protection · Off",
            "Tap to activate Device Admin. Once enabled, you can only deactivate it from Android Settings.",MINT,
            ()->open(Protection.activate(this)));
        Switch floating=new Switch(this);
        floating.setText("Floating timer");
        floating.setTextColor(INK);
        floating.setTextSize(17);
        floating.setPadding(dp(18),dp(14),dp(18),dp(14));
        round(floating,WHITE,22);
        floating.setChecked(wantsBubble());
        floating.setOnCheckedChangeListener((v,on)->setBubble(on));
        add(body,floating,12);
        if(wantsBubble()&&!Settings.canDrawOverlays(this))
            card("Allow display over other apps","Tap to open Android settings, choose Pomodoro and enable the overlay.",PEACH,this::overlay);
        else add(body,text(wantsBubble()?"Drag the countdown to move it. Tap to return.":"The countdown will stay inside Pomodoro and notifications.",14,MUTED),6);
        card("App blocking"+status(Guard.connected!=null),"Tap for setup and help with “App was denied access”.",WHITE,()->{
            access();
        });
        boolean exempt=getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName());
        card("Unrestricted battery"+status(exempt),"Choose All apps, then Pomodoro and Don’t optimize if timers are delayed.",WHITE,()->open(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        if(Build.VERSION.SDK_INT>=31)
            card("Precise alarms"+status(getSystemService(AlarmManager.class).canScheduleExactAlarms()),
                "For timely alerts when your phone is asleep.",WHITE,()->open(forApp(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)));
        card("Notifications"+status(getSystemService(NotificationManager.class).areNotificationsEnabled()),
            "Countdown and completion alerts.",WHITE,()->open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName())));
        boolean bootAllowed=checkSelfPermission(android.Manifest.permission.RECEIVE_BOOT_COMPLETED)==PackageManager.PERMISSION_GRANTED;
        boolean restricted=Build.VERSION.SDK_INT>=28 && getSystemService(ActivityManager.class).isBackgroundRestricted();
        card("Auto-start after reboot"+(!bootAllowed?" · Unavailable":restricted?" · Restricted":" · Enabled"),
            "An unfinished timer resumes after the first unlock. Tap for App info. If your phone limits startup, allow background activity and enable Auto-start if available.",
            restricted||!bootAllowed?PEACH:MINT,()->open(forApp(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)));
        if(!showingTimer)add(body,button("Stop background work & exit",PEACH,()->{
            if(session.pending())return;
            stopService(new Intent(this,Countdown.class));
            if(Guard.connected!=null)Guard.connected.disableSelf();
            getSystemService(NotificationManager.class).cancelAll();
            finishAndRemoveTask();
        }),14);
        add(body,text(showingTimer?"Exit is available after your round.":"Exiting disables the accessibility service. Uninstall protection stays as configured.",14,MUTED),10);
        card("☕  Buy me a coffee  ↗","Support Imran’s work on Pomodoro. Opens Buy Me a Coffee in your browser.",
            0xffffe8a7,()->{
                if(session.strict() && session.left()>0){
                    note("Open the support page after your focus session.");
                    return;
                }
                try{
                    startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.buymeacoffee.com/imranxwe2")));
                }catch(ActivityNotFoundException | SecurityException e){
                    note("No browser available. Visit buymeacoffee.com/imranxwe2");
                }
            });
        add(body,text("Pomodoro · Version "+BuildConfig.VERSION_NAME,14,MUTED),16);
    }
}

