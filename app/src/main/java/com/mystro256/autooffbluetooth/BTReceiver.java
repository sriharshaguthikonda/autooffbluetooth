package com.mystro256.autooffbluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import androidx.core.os.HandlerCompat;
import android.os.Looper;

public class BTReceiver extends BroadcastReceiver {

    private static final String PREFS_NAME = "AutoOffPrefs";
    private static final String KEY_DELAY = "delaySeconds";

    @Override
    public void onReceive(Context context, Intent intent) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            int[] profiles = {BluetoothProfile.A2DP, BluetoothProfile.HEADSET, BluetoothProfile.HEALTH};
            for (int profileId : profiles) {
                if (bluetoothAdapter.getProfileConnectionState(profileId) == BluetoothProfile.STATE_CONNECTED) {
                    return; // Exit if any device is connected
                }
            }
            // No devices connected, disable Bluetooth after a delay
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            int delaySeconds = prefs.getInt(KEY_DELAY, 2); // Default to 2 seconds
            long delayMs = delaySeconds * 1000L; // Convert to milliseconds

            Handler handler = HandlerCompat.createAsync(Looper.getMainLooper());
            handler.postDelayed(() -> {
                if (bluetoothAdapter.isEnabled()) { // Double-check before disabling
                    bluetoothAdapter.disable();
                }
            }, delayMs);
        }
    }
}
