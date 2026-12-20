package dev.sprig.focus;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Countdown extends Service {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Session session;
    private TextView bubble;
    private WindowManager wm;

    private static Notification.Builder notice(Context c,boolean done) {
        String channel=done?"bells":"sessions";
        NotificationManager n=c.getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel(channel,done?"Timer complete":"Ongoing session",
            done?NotificationManager.IMPORTANCE_HIGH:NotificationManager.IMPORTANCE_LOW));
        return new Notification.Builder(c,channel).setSmallIcon(R.drawable.timer).setColor(0xff166353)
            .setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE));
    }
    static void done(Context c,boolean rest) {
        c.getSystemService(NotificationManager.class).notify(2,notice(c,true).setAutoCancel(true)
            .setContentTitle(rest?"Break complete":"Focus complete")
            .setContentText(rest?"Ready for another round?":"Take a five-minute break.").build());
    }
    @Override public int onStartCommand(Intent i,int flags,int id) {
        session=new Session(this);
        long left=session.left();
        startForeground(1,notice(this,false).setOngoing(true)
            .setContentTitle(session.p.getBoolean("rest",false)?"Taking a break":"Focus in progress")
            .setWhen(System.currentTimeMillis()+left).setUsesChronometer(true).setChronometerCountDown(true).build());
        handler.removeCallbacks(tick);
        boolean visible=session.p.getBoolean("bubble",true) && Settings.canDrawOverlays(this);
        if(visible && bubble==null) showBubble();
        if(!visible) hideBubble();
        tick.run();
        return START_STICKY;
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void showBubble() {
        wm=getSystemService(WindowManager.class);
        TextView v=new TextView(this);
        v.setTextColor(Color.WHITE);
        v.setTextSize(12);
        v.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        v.setPadding(dp(9),dp(5),dp(9),dp(5));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(0xf0195046);
        bg.setCornerRadius(dp(24));
        v.setBackground(bg);
        WindowManager.LayoutParams params=new WindowManager.LayoutParams(-2,-2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.END;
        params.x=dp(12);
        params.y=dp(12);
        v.setOnClickListener(view->startActivity(new Intent(Countdown.this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
        v.setOnTouchListener(new View.OnTouchListener(){
            float x,y;
            int startX,startY;
            public boolean onTouch(View view,MotionEvent e) {
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    x=e.getRawX(); y=e.getRawY(); startX=params.x; startY=params.y;
                } else if(e.getAction()==MotionEvent.ACTION_MOVE){
                    params.x=Math.max(0,startX+Math.round((x-e.getRawX())*(v.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?-1:1)));
                    params.y=Math.max(0,startY+Math.round(e.getRawY()-y));
                    wm.updateViewLayout(v,params);
                } else if(e.getAction()==MotionEvent.ACTION_UP && Math.hypot(x-e.getRawX(),y-e.getRawY())<dp(5)){
                    view.performClick();
                }
                return true;
            }
        });
        try { wm.addView(v,params); bubble=v; }
        catch(WindowManager.BadTokenException | SecurityException ignored) {}
    }
    private final Runnable tick=new Runnable(){
        public void run(){
            long ms=session.left();
            if(ms==0){session.finishIfExpired(); stopSelf(); return;}
            if(bubble!=null) bubble.setText(Time.display(ms));
            handler.postDelayed(this,bubble==null?ms:(ms-1)%1000+1);
        }
    };
    @Override public IBinder onBind(Intent intent){return null;}
    @Override public void onDestroy(){
        handler.removeCallbacks(tick);
        hideBubble();
    }
    private void hideBubble(){
        if(bubble!=null && bubble.isAttachedToWindow()) wm.removeView(bubble);
        bubble=null;
        super.onDestroy();
    }
}

