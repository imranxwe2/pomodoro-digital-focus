package dev.sprig.focus;

import android.content.*;

public class Wake extends BroadcastReceiver {
    static final String END="dev.sprig.focus.END";
    @Override public void onReceive(Context c, Intent i) {
        if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || END.equals(i.getAction())) new Session(c).resume();
    }
}

