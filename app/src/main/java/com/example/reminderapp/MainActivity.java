package com.example.reminderapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText etTitle, etDescription, etTime, etPriority;
    private TextView tvLocationDisplay;
    private Button btnAddReminder, btnViewReminders;
    private android.widget.LinearLayout btnGetLocation;

    // Location Client
    private FusedLocationProviderClient fusedLocationClient;
    private String currentLocationString = "Location not set";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 1. Handle Window Insets (Edge-to-Edge support)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. Initialize UI elements
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        etPriority = findViewById(R.id.etPriority); // Roll No 33 Extra Field
        tvLocationDisplay = findViewById(R.id.tvLocationDisplay);

        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);

        // 3. Initialize Location Client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // 4. Set Button Click Listeners
        btnGetLocation.setOnClickListener(v -> fetchLocation());
        btnAddReminder.setOnClickListener(v -> saveReminderToDatabase());
        btnViewReminders.setOnClickListener(v -> openReminderListScreen());

        // 5. Schedule Background Notification (WorkManager)
        // Note: Android system minimum for PeriodicWork is 15 minutes.
        PeriodicWorkRequest reminderRequest = new PeriodicWorkRequest.Builder(
                ReminderWorker.class,
                15, TimeUnit.MINUTES)
                .build();

        WorkManager.getInstance(this).enqueue(reminderRequest);
    }

    private void fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            double lat = location.getLatitude();
                            double lon = location.getLongitude();

                            currentLocationString = lat + ", " + lon;
                            tvLocationDisplay.setText("Location: " + currentLocationString);

                            Toast.makeText(MainActivity.this, "GPS Coordinates Fetched!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Please turn on GPS and try again", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveReminderToDatabase() {
        String title = etTitle.getText().toString();
        String desc = etDescription.getText().toString();
        String time = etTime.getText().toString();
        String priority = etPriority.getText().toString();

        if (title.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please enter at least a title and time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to Database (ReminderDB_33)
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        boolean isInserted = dbHelper.insertReminder(title, desc, time, currentLocationString, priority);

        if (isInserted) {
            Toast.makeText(this, "Reminder Saved Successfully!", Toast.LENGTH_SHORT).show();
            // Clear fields for the next entry
            etTitle.setText("");
            etDescription.setText("");
            etTime.setText("");
            etPriority.setText("");
            tvLocationDisplay.setText("Location: Not Fetched");
            currentLocationString = "Location not set";
        } else {
            Toast.makeText(this, "Failed to save reminder.", Toast.LENGTH_LONG).show();
        }
    }

    private void openReminderListScreen() {
        Intent intent = new Intent(MainActivity.this, ReminderListActivity.class);
        startActivity(intent);
    }
}