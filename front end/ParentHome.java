package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class ParentHome extends AppCompatActivity {

    private TextView tvWelcome, tvTotalStudents, tvUpcomingEvents, tvTotalMarks, tvAverageGPA;
    private LinearLayout btnViewMarks, btnEvents, btnIndustryUpdates, btnAttendance; // Added btnAttendance
    private CardView cardAnalytics;
    private ProgressBar progressBarAnalytics;
    private LinearLayout ivProfileIcon;
    private Toolbar toolbar;

    private String parentId, parentName;
    private ApiService apiService;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_home);

        initializeViews();
        setupToolbar();
        setupClickListeners();

        // Get parent info from intent
        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        if (parentName != null) {
            tvWelcome.setText("Welcome back, " + parentName);
            setupProfileIcon(parentName);
        }

        // Initialize API service and load analytics
        apiService = getApiService();
        loadAnalytics();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvWelcome = findViewById(R.id.tvWelcome);
        ivProfileIcon = findViewById(R.id.ivProfileIcon);
        btnViewMarks = findViewById(R.id.btnViewMarks);
        btnEvents = findViewById(R.id.btnEvents);
        btnIndustryUpdates = findViewById(R.id.btnIndustryUpdates);
        btnAttendance = findViewById(R.id.btnAttendance); // Added attendance button initialization

        // Analytics views
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvUpcomingEvents = findViewById(R.id.tvUpcomingEvents);
        tvTotalMarks = findViewById(R.id.tvTotalMarks);
        tvAverageGPA = findViewById(R.id.tvAverageGPA);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        progressBarAnalytics = findViewById(R.id.progressBarAnalytics);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("EduConnect Parent");
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void setupProfileIcon(String name) {
        if (name != null && !name.isEmpty() && ivProfileIcon != null) {
            TextView profileText = ivProfileIcon.findViewById(R.id.tvProfileText);
            if (profileText != null) {
                profileText.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.parent_home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        } else if (id == R.id.action_refresh) {
            refreshAnalytics();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void setupClickListeners() {
        // Updated click listeners for LinearLayout buttons
        if (btnViewMarks != null) {
            btnViewMarks.setOnClickListener(v -> {
                Intent intent = new Intent(ParentHome.this, ParentMarks.class);
                intent.putExtra("parent_id", parentId);
                startActivity(intent);
            });
        }

        if (btnEvents != null) {
            btnEvents.setOnClickListener(v -> {
                Intent intent = new Intent(ParentHome.this, ParentEvents.class);
                intent.putExtra("parent_id", parentId);
                startActivity(intent);
            });
        }

        if (btnIndustryUpdates != null) {
            btnIndustryUpdates.setOnClickListener(v -> {
                Intent intent = new Intent(ParentHome.this, ParentIndustryUpdates.class);
                intent.putExtra("parent_id", parentId);
                startActivity(intent);
            });
        }

        // Added attendance button click listener
        if (btnAttendance != null) {
            btnAttendance.setOnClickListener(v -> {
                Intent intent = new Intent(ParentHome.this, ParentAttendance.class);
                intent.putExtra("parent_id", parentId);
                startActivity(intent);
            });
        }

        // Profile icon click - only way to access profile
        if (ivProfileIcon != null) {
            ivProfileIcon.setOnClickListener(v -> openProfile());
        }
    }

    private void openProfile() {
        Intent intent = new Intent(ParentHome.this, ParentProfile.class);
        intent.putExtra("parent_id", parentId);
        startActivity(intent);
    }

    private void refreshAnalytics() {
        loadAnalytics();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        // Clear any stored user data
        SharedPreferences sharedPrefs = getSharedPreferences("EduConnectPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.clear();
        editor.apply();

        // Show logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate back to role selection or login
        Intent intent = new Intent(ParentHome.this, RoleSelection.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadAnalytics() {
        if (parentId == null) {
            Log.e("ParentHome", "Parent ID is null");
            return;
        }

        Log.d("ParentHome", "Loading analytics for parent ID: " + parentId);
        progressBarAnalytics.setVisibility(View.VISIBLE);
        cardAnalytics.setVisibility(View.GONE);

        apiService.getParentAnalytics(parentId).enqueue(new Callback<AnalyticsResponse>() {
            @Override
            public void onResponse(Call<AnalyticsResponse> call, Response<AnalyticsResponse> response) {
                progressBarAnalytics.setVisibility(View.GONE);
                cardAnalytics.setVisibility(View.VISIBLE);

                Log.d("ParentHome", "Analytics response received");
                Log.d("ParentHome", "Response code: " + response.code());
                Log.d("ParentHome", "Response body: " + response.body());

                if (response.isSuccessful() && response.body() != null) {
                    Log.d("ParentHome", "Response status: " + response.body().getStatus());

                    if ("success".equals(response.body().getStatus())) {
                        Analytics analytics = response.body().getAnalytics();
                        Log.d("ParentHome", "Analytics data: " + analytics);
                        displayAnalytics(analytics);
                    } else {
                        Log.e("ParentHome", "Analytics API returned error status: " + response.body().getStatus());
                        displayDefaultAnalytics();
                    }
                } else {
                    Log.e("ParentHome", "Analytics response not successful or body is null");
                    displayDefaultAnalytics();
                }
            }

            @Override
            public void onFailure(Call<AnalyticsResponse> call, Throwable t) {
                Log.e("ParentHome", "Analytics API call failed: " + t.getMessage());
                progressBarAnalytics.setVisibility(View.GONE);
                cardAnalytics.setVisibility(View.VISIBLE);
                displayDefaultAnalytics();
            }
        });
    }

    private void displayAnalytics(Analytics analytics) {
        if (analytics != null) {
            tvTotalStudents.setText(String.valueOf(analytics.getTotalStudents()));
            tvUpcomingEvents.setText(String.valueOf(analytics.getUpcomingEvents()));
            tvTotalMarks.setText(String.valueOf(analytics.getTotalMarks()));
            // Display as percentage with % symbol
            tvAverageGPA.setText(String.format("%.1f%%", analytics.getAverageGpa()));
        } else {
            displayDefaultAnalytics();
        }
    }

    private void displayDefaultAnalytics() {
        tvTotalStudents.setText("0");
        tvUpcomingEvents.setText("0");
        tvTotalMarks.setText("0");
        tvAverageGPA.setText("0.0%");
    }

    private ApiService getApiService() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().create()))
                .build();

        return retrofit.create(ApiService.class);
    }

    // API Service interface
    public interface ApiService {
        @GET("get_parent_analytics.php")
        Call<AnalyticsResponse> getParentAnalytics(@Query("parent_id") String parentId);
    }

    // API response models
    public static class AnalyticsResponse {
        private String status;
        private String message;
        private Analytics analytics;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public Analytics getAnalytics() { return analytics; }
    }

    public static class Analytics {
        @SerializedName("total_students")
        private int totalStudents;
        @SerializedName("upcoming_events")
        private int upcomingEvents;
        @SerializedName("total_marks")
        private int totalMarks;
        @SerializedName("average_gpa")
        private double averageGpa;

        public int getTotalStudents() { return totalStudents; }
        public int getUpcomingEvents() { return upcomingEvents; }
        public int getTotalMarks() { return totalMarks; }
        public double getAverageGpa() { return averageGpa; }
    }
}
