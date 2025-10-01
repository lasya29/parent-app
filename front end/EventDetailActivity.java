package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

public class EventDetailActivity extends AppCompatActivity {

    private ImageView ivEventImage, btnBack;
    private TextView tvEventTitle, tvEventDescription, tvEventDate, tvEventTime,
            tvEventLocation, tvEventStatus, tvEventFullDescription;

    private static final String TAG = "EventDetailActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        try {
            initializeViews();
            setupBackButton();
            loadEventDetails();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            finish(); // Close activity if initialization fails
        }
    }

    private void initializeViews() {
        ivEventImage = findViewById(R.id.ivEventImage);
        btnBack = findViewById(R.id.btnBack);
        tvEventTitle = findViewById(R.id.tvEventTitle);
        tvEventDescription = findViewById(R.id.tvEventDescription);
        tvEventDate = findViewById(R.id.tvEventDate);
        tvEventTime = findViewById(R.id.tvEventTime);
        tvEventLocation = findViewById(R.id.tvEventLocation);
        tvEventStatus = findViewById(R.id.tvEventStatus);
        tvEventFullDescription = findViewById(R.id.tvEventFullDescription);

        // Check if views are null and log which ones are missing
        if (ivEventImage == null) Log.e(TAG, "ivEventImage is null");
        if (btnBack == null) Log.e(TAG, "btnBack is null");
        if (tvEventTitle == null) Log.e(TAG, "tvEventTitle is null");
        if (tvEventDescription == null) Log.e(TAG, "tvEventDescription is null");
        if (tvEventDate == null) Log.e(TAG, "tvEventDate is null");
        if (tvEventTime == null) Log.e(TAG, "tvEventTime is null");
        if (tvEventLocation == null) Log.e(TAG, "tvEventLocation is null");
        if (tvEventStatus == null) Log.e(TAG, "tvEventStatus is null");
        if (tvEventFullDescription == null) Log.e(TAG, "tvEventFullDescription is null");
    }

    private void setupBackButton() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadEventDetails() {
        // Get event data from intent
        String title = getIntent().getStringExtra("event_title");
        String description = getIntent().getStringExtra("event_description");
        String date = getIntent().getStringExtra("event_date");
        String time = getIntent().getStringExtra("event_time");
        String location = getIntent().getStringExtra("event_location");
        String imageUrl = getIntent().getStringExtra("event_image_url");
        String status = getIntent().getStringExtra("event_status");

        // Set data to views with null checks
        if (title != null && tvEventTitle != null) {
            tvEventTitle.setText(title);
        }

        if (description != null) {
            if (tvEventDescription != null) {
                tvEventDescription.setText(description);
            }
            if (tvEventFullDescription != null) {
                tvEventFullDescription.setText(description);
            }
        }

        if (date != null && tvEventDate != null) {
            tvEventDate.setText(formatDate(date));
        }

        if (time != null && tvEventTime != null) {
            tvEventTime.setText(formatTime(time));
        }

        if (location != null && tvEventLocation != null) {
            tvEventLocation.setText(location);
        }

        // Set status with styling
        if (tvEventStatus != null) {
            if ("upcoming".equals(status)) {
                tvEventStatus.setText("UPCOMING EVENT");
                tvEventStatus.setBackgroundColor(0xFF27ae60);
            } else {
                tvEventStatus.setText("FINISHED EVENT");
                tvEventStatus.setBackgroundColor(0xFF95a5a6);
            }
        }

        // Load image
        if (ivEventImage != null && imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.placeholder_image)
                            .error(R.drawable.error_image))
                    .into(ivEventImage);
        }
    }

    private String formatDate(String date) {
        if (date != null && date.length() >= 10) {
            String[] parts = date.split("-");
            if (parts.length == 3) {
                String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                try {
                    int month = Integer.parseInt(parts[1]) - 1;
                    if (month >= 0 && month < months.length) {
                        return parts[2] + " " + months[month] + " " + parts[0];
                    }
                } catch (NumberFormatException e) {
                    return date;
                }
            }
        }
        return date;
    }

    private String formatTime(String time) {
        if (time != null && time.length() >= 5) {
            String[] parts = time.split(":");
            if (parts.length >= 2) {
                try {
                    int hour = Integer.parseInt(parts[0]);
                    int minute = Integer.parseInt(parts[1]);
                    String ampm = hour >= 12 ? "PM" : "AM";
                    if (hour > 12) hour -= 12;
                    if (hour == 0) hour = 12;
                    return String.format("%d:%02d %s", hour, minute, ampm);
                } catch (NumberFormatException e) {
                    return time;
                }
            }
        }
        return time;
    }
}
