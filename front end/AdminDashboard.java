package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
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

public class AdminDashboard extends AppCompatActivity implements View.OnClickListener {

    private LinearLayout cardCourses, cardParentsStudents, cardMarks, cardEvents, cardIndustryUpdates, cardAttendance;

    // Analytics Views
    private TextView tvTotalStudents, tvTotalParents, tvTotalCourses, tvTotalEvents;
    private ProgressBar progressAnalytics;
    private CardView cardAnalytics;

    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        initializeViews();
        setupClickListeners();

        // Initialize API and load analytics
        apiService = getApiService();
        loadAnalytics();
    }

    private void initializeViews() {
        // Analytics views
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalParents = findViewById(R.id.tvTotalParents);
        tvTotalCourses = findViewById(R.id.tvTotalCourses);
        tvTotalEvents = findViewById(R.id.tvTotalEvents);
        progressAnalytics = findViewById(R.id.progressAnalytics);
        cardAnalytics = findViewById(R.id.cardAnalytics);

        // Action cards
        cardCourses = findViewById(R.id.cardCourses);
        cardParentsStudents = findViewById(R.id.cardParentsStudents);
        cardMarks = findViewById(R.id.cardMarks);
        cardEvents = findViewById(R.id.cardEvents);
        cardIndustryUpdates = findViewById(R.id.cardIndustryUpdates);
        cardAttendance = findViewById(R.id.cardAttendance); // Added attendance card
    }

    private void setupClickListeners() {
        cardCourses.setOnClickListener(this);
        cardParentsStudents.setOnClickListener(this);
        cardMarks.setOnClickListener(this);
        cardEvents.setOnClickListener(this);
        cardIndustryUpdates.setOnClickListener(this);
        cardAttendance.setOnClickListener(this); // Added attendance click listener
    }

    @Override
    public void onClick(View v) {
        Intent intent;

        if (v.getId() == R.id.cardCourses) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Course Management")
                    .setItems(new CharSequence[]{"Add Course", "View/Delete Courses"},
                            (dialog, which) -> {
                                Intent courseIntent;
                                if (which == 0) {
                                    courseIntent = new Intent(AdminDashboard.this, MainActivity.class);
                                    startActivity(courseIntent);
                                } else {
                                    courseIntent = new Intent(AdminDashboard.this, ViewCourses.class);
                                    startActivity(courseIntent);
                                }
                            })
                    .show();

        } else if (v.getId() == R.id.cardParentsStudents) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Students & Parents Management")
                    .setItems(new CharSequence[]{"Add Student & Parent", "View/Edit/Delete"},
                            (dialog, which) -> {
                                Intent studentParentIntent;
                                if (which == 0) {
                                    studentParentIntent = new Intent(AdminDashboard.this, AddStudentsParents.class);
                                    startActivity(studentParentIntent);
                                } else {
                                    studentParentIntent = new Intent(AdminDashboard.this, ViewStudentsParents.class);
                                    startActivity(studentParentIntent);
                                }
                            })
                    .show();

        } else if (v.getId() == R.id.cardMarks) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Marks Management")
                    .setItems(new CharSequence[]{"Assign Course to Student", "Add/Update Marks"},
                            (dialog, which) -> {
                                Intent marksIntent;
                                if (which == 0) {
                                    marksIntent = new Intent(AdminDashboard.this, AssignCourseToStudent.class);
                                    startActivity(marksIntent);
                                } else {
                                    marksIntent = new Intent(AdminDashboard.this, AddMarksToStudentCourse.class);
                                    startActivity(marksIntent);
                                }
                            })
                    .show();

        } else if (v.getId() == R.id.cardAttendance) {
            // NEW: Attendance Management
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Attendance Management")
                    .setItems(new CharSequence[]{"Add Attendance", "View Attendance Reports"},
                            (dialog, which) -> {
                                Intent attendanceIntent;
                                if (which == 0) {
                                    // Add Attendance
                                    attendanceIntent = new Intent(AdminDashboard.this, AddAttendance.class);
                                    startActivity(attendanceIntent);
                                } else {
                                    // View Attendance Reports
                                    attendanceIntent = new Intent(AdminDashboard.this, ViewAttendance.class);
                                    startActivity(attendanceIntent);
                                }
                            })
                    .show();

        } else if (v.getId() == R.id.cardEvents) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Event Management")
                    .setItems(new CharSequence[]{"Add Event", "View/Edit/Delete Events"},
                            (dialog, which) -> {
                                Intent eventIntent;
                                if (which == 0) {
                                    eventIntent = new Intent(AdminDashboard.this, AddEvents.class);
                                    startActivity(eventIntent);
                                } else {
                                    eventIntent = new Intent(AdminDashboard.this, ViewEvents.class);
                                    startActivity(eventIntent);
                                }
                            })
                    .show();

        } else if (v.getId() == R.id.cardIndustryUpdates) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Industry Updates Management")
                    .setItems(new CharSequence[]{"Add Industry Update", "View/Edit/Delete Updates"},
                            (dialog, which) -> {
                                Intent updateIntent;
                                if (which == 0) {
                                    updateIntent = new Intent(AdminDashboard.this, AddIndustryUpdates.class);
                                    startActivity(updateIntent);
                                } else {
                                    updateIntent = new Intent(AdminDashboard.this, ViewIndustryUpdates.class);
                                    startActivity(updateIntent);
                                }
                            })
                    .show();
        }
    }

    private void loadAnalytics() {
        progressAnalytics.setVisibility(View.VISIBLE);
        cardAnalytics.setVisibility(View.GONE);

        apiService.getAdminAnalytics().enqueue(new Callback<AdminAnalyticsResponse>() {
            @Override
            public void onResponse(Call<AdminAnalyticsResponse> call, Response<AdminAnalyticsResponse> response) {
                progressAnalytics.setVisibility(View.GONE);
                cardAnalytics.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    AdminAnalytics analytics = response.body().getAnalytics();
                    displayAnalytics(analytics);
                } else {
                    displayDefaultAnalytics();
                }
            }

            @Override
            public void onFailure(Call<AdminAnalyticsResponse> call, Throwable t) {
                progressAnalytics.setVisibility(View.GONE);
                cardAnalytics.setVisibility(View.VISIBLE);
                displayDefaultAnalytics();
                Toast.makeText(AdminDashboard.this, "Failed to load analytics", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayAnalytics(AdminAnalytics analytics) {
        if (analytics != null) {
            tvTotalStudents.setText(String.valueOf(analytics.getTotalStudents()));
            tvTotalParents.setText(String.valueOf(analytics.getTotalParents()));
            tvTotalCourses.setText(String.valueOf(analytics.getTotalCourses()));
            tvTotalEvents.setText(String.valueOf(analytics.getTotalEvents()));
        } else {
            displayDefaultAnalytics();
        }
    }

    private void displayDefaultAnalytics() {
        tvTotalStudents.setText("0");
        tvTotalParents.setText("0");
        tvTotalCourses.setText("0");
        tvTotalEvents.setText("0");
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

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    Intent intent = new Intent(AdminDashboard.this, AdminLogin.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // API interface
    public interface ApiService {
        @GET("get_admin_analytics.php")
        Call<AdminAnalyticsResponse> getAdminAnalytics();
    }

    // Response models
    public static class AdminAnalyticsResponse {
        private String status;
        private String message;
        private AdminAnalytics analytics;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public AdminAnalytics getAnalytics() { return analytics; }
    }

    public static class AdminAnalytics {
        @SerializedName("total_students")
        private int totalStudents;
        @SerializedName("total_parents")
        private int totalParents;
        @SerializedName("total_courses")
        private int totalCourses;
        @SerializedName("total_events")
        private int totalEvents;

        public int getTotalStudents() { return totalStudents; }
        public int getTotalParents() { return totalParents; }
        public int getTotalCourses() { return totalCourses; }
        public int getTotalEvents() { return totalEvents; }
    }
}
