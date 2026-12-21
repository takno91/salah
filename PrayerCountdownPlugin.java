package com.salah.reminder;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "PrayerCountdown")
public class PrayerCountdownPlugin extends Plugin {

    @PluginMethod
    public void update(PluginCall call) {
        String items = call.getString("items", "[]");
        Countdown.save(getContext(), items);
        Countdown.refresh(getContext());
        call.resolve();
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Countdown.stop(getContext());
        call.resolve();
    }
}
