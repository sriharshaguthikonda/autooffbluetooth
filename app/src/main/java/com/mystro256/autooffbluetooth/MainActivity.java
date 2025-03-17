package com.mystro256.autooffbluetooth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    static final int DISABLE_BATTERY_OPTIMIZATION = 0;
    private static final String PREFS_NAME = "AutoOffPrefs";
    private static final String KEY_DELAY = "delaySeconds";
    private EditText delayInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        delayInput = findViewById(R.id.delayInput);
        Button setDelayButton = findViewById(R.id.setDelayButton);

        // Load saved delay
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int savedDelay = prefs.getInt(KEY_DELAY, 2);
        delayInput.setText(String.valueOf(savedDelay));

        // Set delay button
        setDelayButton.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            saveDelay();
        }
    });

        // Battery optimization
        PowerManager powMan = (PowerManager) getSystemService(POWER_SERVICE);
        String packageName = getPackageName();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                powMan.isIgnoringBatteryOptimizations(packageName)) {
            hideBatteryOptimization();
        }
    }

    private void saveDelay() {
        String delayText = delayInput.getText().toString();
        int delaySeconds = delayText.isEmpty() ? 2 : Integer.parseInt(delayText);
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt(KEY_DELAY, delaySeconds);
        editor.apply();
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == DISABLE_BATTERY_OPTIMIZATION && resultCode == RESULT_OK) {
            hideBatteryOptimization();
        }
    }

    private void hideBatteryOptimization() {
        TextView welcomeText = findViewById(R.id.WelcomeText);
        TextView batteryOptimizationText = findViewById(R.id.batteryOptimizationText);
        Button batteryOptimizationButton = findViewById(R.id.batteryOptimizationButton);

        welcomeText.setVisibility(View.VISIBLE);
        batteryOptimizationText.setVisibility(View.GONE);
        batteryOptimizationButton.setVisibility(View.GONE);
    }

    public void disableBatteryOptimization(View v) {
        Intent intent = new Intent();
        String packageName = getPackageName();
        intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
        intent.setData(Uri.parse("package:" + packageName));
        startActivityForResult(intent, DISABLE_BATTERY_OPTIMIZATION);
    }
}
