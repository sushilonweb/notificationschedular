package com.example.notificationscheduler;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etDelayTime;
    private Button btnSchedule;
    private TextView tvStatus;
    private AlarmManager alarmManager;
    private PendingIntent pendingIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        etDelayTime = findViewById(R.id.etDelayTime);
        btnSchedule = findViewById(R.id.btnSchedule);
        tvStatus = findViewById(R.id.tvStatus);

        // Get AlarmManager system service
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Set button click listener
        btnSchedule.setOnClickListener(v -> scheduleNotification());
    }

    private void scheduleNotification() {
        // Get the input delay time
        String delayTimeStr = etDelayTime.getText().toString().trim();

        // Validate input
        if (delayTimeStr.isEmpty()) {
            Toast.makeText(this, "Please enter delay time", Toast.LENGTH_SHORT).show();
            tvStatus.setText("Error: Please enter a valid time");
            return;
        }

        try {
            // Convert string to integer (minutes)
            int delayMinutes = Integer.parseInt(delayTimeStr);

            // Validate delay is positive
            if (delayMinutes <= 0) {
                Toast.makeText(this, "Please enter a positive number", Toast.LENGTH_SHORT).show();
                tvStatus.setText("Error: Time must be greater than 0");
                return;
            }

            // Calculate delay in milliseconds
            long delayMillis = delayMinutes * 60 * 1000L;

            // Create intent for BroadcastReceiver
            Intent intent = new Intent(this, NotificationReceiver.class);
            intent.setAction("com.example.notificationscheduler.SHOW_NOTIFICATION");
            intent.putExtra("delay_time", String.valueOf(delayMinutes));

            // Create PendingIntent
            pendingIntent = PendingIntent.getBroadcast(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Schedule the alarm
            long triggerAtMillis = System.currentTimeMillis() + delayMillis;

            // Use setAndAllowWhileIdle for better reliability
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerAtMillis,
                            pendingIntent
                    );
                } else {
                    alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerAtMillis,
                            pendingIntent
                    );
                }
            } else {
                // Below Android 12
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                );
            }

            // Update status
            tvStatus.setText("✓ Notification scheduled!\nNotification will appear after " +
                    delayMinutes + " minute(s)");
            Toast.makeText(this, "Notification scheduled for " + delayMinutes + " minute(s)",
                    Toast.LENGTH_LONG).show();

            // Clear input field
            etDelayTime.setText("");

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            tvStatus.setText("Error: Invalid input");
        }
    }
}
