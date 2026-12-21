package com.salah.reminder;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(PrayerCountdownPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
