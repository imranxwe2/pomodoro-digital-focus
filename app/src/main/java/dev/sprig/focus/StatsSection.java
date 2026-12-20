package dev.sprig.focus;

import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.*;
import java.text.DateFormat;
import java.util.*;
import static dev.sprig.focus.MainActivity.*;

final class StatsSection {
    static final String DISCLOSURE="During Digital Focus, Accessibility estimates how long each allowed app is on screen. Only the session date, selected apps and time totals for the last 30 tracked rounds are saved on this device. No screen contents are read or shared.";
    private final MainActivity a;
    private final StatsStore store;
    private final LinearLayout panel;
    private final long last;
    private final int count;
    private final DateFormat date=DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT);

    StatsSection(MainActivity activity){
        a=activity;
        store=a.session.stats;
        last=store.latest();
        count=(int)Math.min(last,StatsStore.LIMIT);
        panel=a.column();
    }

    void render(){
        LinearLayout heading=a.row();
        heading.addView(a.text("Stats",22,INK),new LinearLayout.LayoutParams(0,-2,1));
        heading.addView(a.button("Manage",PAPER,this::manage));
        a.add(a.body,heading,6);
        a.round(panel,WHITE,22);
        panel.setPadding(a.dp(16),a.dp(14),a.dp(16),a.dp(16));
        a.add(a.body,panel,2);
        boolean enabled=a.p.getBoolean("statsEnabled",false);
        if(!enabled){
            a.add(panel,a.text("Track foreground time in allowed apps during Digital Focus. Breaks and timer-only rounds are excluded.",14,MUTED),0);
            a.add(panel,a.button("Enable app stats",MINT,this::manage),10);
        }else if(last==0){
            a.add(panel,a.text("No app time yet",18,INK),0);
            a.add(panel,a.text("Start a Digital Focus session with at least one allowed app. Your time in each app will appear here.",14,MUTED),5);
        }
        if(last==0)return;
        LinearLayout results=a.column();
        a.add(panel,results,enabled?0:16);
        show(results,a.session.round()==last?last:0,false);
    }

    private String label(long id){
        if(id==0)return count==1?"All tracked sessions":"Last "+count+" sessions";
        String prefix=id==a.session.round()?"Current · ":id==last?"Latest · ":"";
        return prefix+date.format(new Date(store.date(id)));
    }
    private void select(LinearLayout results,long id){
        String[] labels=new String[count+1];
        labels[0]=label(0);
        for(int i=1;i<=count;i++)labels[i]=label(last-i+1);
        new AlertDialog.Builder(a).setTitle("View app time")
            .setSingleChoiceItems(labels,id==0?0:(int)(last-id+1),(d,i)->{
                d.dismiss();
                show(results,i==0?0:last-i+1,false);
            }).setNegativeButton("Cancel",null).show();
    }

    private String name(String pkg){
        PackageManager pm=a.getPackageManager();
        try{return pm.getApplicationLabel(pm.getApplicationInfo(pkg,0)).toString();}
        catch(PackageManager.NameNotFoundException ignored){return "Removed app";}
    }

    private void show(LinearLayout results,long id,boolean expanded){
        results.removeAllViews();
        a.add(results,a.button(label(id)+"  ▾",MINT,()->select(results,id)),0);
        Map<String,Long> totals=id==0?store.recent():store.read(id);
        long total=0;
        for(long ms:totals.values())total+=ms;
        a.add(results,a.text(AppUsage.duration(total),28,INK),12);
        a.add(results,a.text("Estimated time in allowed apps",14,MUTED),0);
        List<String> apps=new ArrayList<>(totals.keySet());
        apps.sort(Comparator.<String>comparingLong(totals::get).reversed().thenComparing(String::compareTo));
        int visible=expanded?apps.size():Math.min(4,apps.size());
        for(int i=0;i<visible;i++){
            String pkg=apps.get(i);
            long ms=totals.get(pkg);
            LinearLayout row=a.row();
            TextView app=a.text(name(pkg),16,INK);
            app.setSingleLine();
            app.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(app,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(a.text(AppUsage.duration(ms),15,GREEN));
            a.add(results,row,14);
            ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
            bar.setMax(1000);
            bar.setProgress(total==0?0:(int)(ms*1000/total));
            bar.setImportantForAccessibility(ProgressBar.IMPORTANT_FOR_ACCESSIBILITY_NO);
            a.add(results,bar,2);
        }
        if(apps.size()>4)a.add(results,a.button(expanded?"Show less":"Show all "+apps.size()+" apps",PAPER,
            ()->show(results,id,!expanded)),8);
        if(a.session.round()!=0 && Guard.connected==null)
            a.add(results,a.text("Tracking paused. Reconnect Accessibility in Settings.",14,MUTED),10);
    }

    private void manage(){
        boolean enabled=a.p.getBoolean("statsEnabled",false);
        AlertDialog.Builder dialog=new AlertDialog.Builder(a).setTitle("App usage stats")
            .setMessage(DISCLOSURE+(enabled?" Turning tracking off keeps your history.":" Tracking starts with your next eligible round."))
            .setNegativeButton("Cancel",null)
            .setPositiveButton(enabled?"Turn off":"Enable",(d,w)->{
                if(enabled)stop();
                a.p.edit().putBoolean("statsEnabled",!enabled).apply();
                a.draw();
            });
        if(last>0)dialog.setNeutralButton("Clear history",(d,w)->a.confirm("Clear app stats?",
            "Delete all recorded times and stop tracking this round. Saved sessions will stay.","Clear",()->{
                stop();
                store.clear();
                a.draw();
            }));
        dialog.show();
    }
    private void stop(){
        if(Guard.connected!=null)Guard.connected.stopTracking();
        a.p.edit().remove("statsRound").apply();
    }
}
