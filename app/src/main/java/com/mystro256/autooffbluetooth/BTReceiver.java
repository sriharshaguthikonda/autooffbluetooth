package com.mystro256.autooffbluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;

public class BTReceiver extends BroadcastReceiver {

    private static final String PREFS_NAME = "AutoOffPrefs";
    private static final String KEY_DELAY = "delaySeconds";

    @Override
    public void onReceive(Context context, Intent intent) {
        final BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter(); // Added 'final'
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            int[] profiles = {BluetoothProfile.A2DP, BluetoothProfile.HEADSET, BluetoothProfile.HEALTH};
            for (int profileId : profiles) {
                if (bluetoothAdapter.getProfileConnectionState(profileId) == BluetoothProfile.STATE_CONNECTED) {
                    return;
                }
            }
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            int delaySeconds = prefs.getInt(KEY_DELAY, 2);
            long delayMs = delaySeconds * 1000L;

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (bluetoothAdapter.isEnabled()) {
                        bluetoothAdapter.disable();
                    }
                }
            }, delayMs);
        }
    }
}
