package com.salah.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class CountdownReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Countdown.refresh(context);
    }
}
