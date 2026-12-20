package dev.sprig.focus;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import static android.app.NotificationManager.*;

/** Only undo a filter that this app actually requested. */
final class FocusSilence {
    private static final String BEFORE="silenceBefore";
    private final NotificationManager manager;
    private final SharedPreferences prefs;

    FocusSilence(Context context, SharedPreferences prefs){
        manager=context.getSystemService(NotificationManager.class);
        this.prefs=prefs;
    }

    boolean access(){return manager.isNotificationPolicyAccessGranted();}
    boolean enabled(){return prefs.getBoolean("silenceFocus",false);}
    boolean ownsFilter(){return prefs.contains(BEFORE);}

    boolean start(){
        if(!enabled() || ownsFilter())return true;
        if(!access())return false;
        int before=manager.getCurrentInterruptionFilter();
        if(before==INTERRUPTION_FILTER_NONE || before==INTERRUPTION_FILTER_ALARMS)return true;
        if(before!=INTERRUPTION_FILTER_ALL && before!=INTERRUPTION_FILTER_PRIORITY)return false;
        prefs.edit().putInt(BEFORE,before).apply();
        try{
            manager.setInterruptionFilter(INTERRUPTION_FILTER_ALARMS);
            return true;
        }catch(SecurityException | IllegalArgumentException e){
            prefs.edit().remove(BEFORE).apply();
            return false;
        }
    }

    boolean stop(){
        if(!ownsFilter())return true;
        // Android 15+ manages a separate rule for this app. ALL releases only that rule.
        boolean separate=Build.VERSION.SDK_INT>=35;
        if(separate || manager.getCurrentInterruptionFilter()==INTERRUPTION_FILTER_ALARMS){
            if(!access())return false;
            try{
                manager.setInterruptionFilter(separate ? INTERRUPTION_FILTER_ALL :
                    prefs.getInt(BEFORE,INTERRUPTION_FILTER_ALL));
            }catch(SecurityException | IllegalArgumentException e){return false;}
        }
        prefs.edit().remove(BEFORE).apply();
        return true;
    }
}
