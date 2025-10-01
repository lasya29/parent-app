package com.example.myapplication; // Replace with your actual package name

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etCourseName, etDescription, etYear;
    private Button btnAddCourse;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/"; // ✅ Fixed - ends with /

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        etCourseName = findViewById(R.id.etCourseName);
        etDescription = findViewById(R.id.etDescription);
        etYear = findViewById(R.id.etYear);
        btnAddCourse = findViewById(R.id.btnAddCourse);
        progressBar = findViewById(R.id.progressBar);

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);

        btnAddCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCourse();
            }
        });
    }

    // API Client method
    private Retrofit getApiClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().create()))
                .build();
    }

    private void addCourse() {
        String courseName = etCourseName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();

        // Validate input
        if (courseName.isEmpty()) {
            etCourseName.setError("Course name is required");
            etCourseName.requestFocus();
            return;
        }

        if (yearStr.isEmpty()) {
            etYear.setError("Year is required");
            etYear.requestFocus();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
            if (year <= 0) {
                etYear.setError("Please enter a valid year");
                etYear.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etYear.setError("Please enter a valid year");
            etYear.requestFocus();
            return;
        }

        // Show progress bar
        progressBar.setVisibility(View.VISIBLE);
        btnAddCourse.setEnabled(false);

        // Create course object
        Course course = new Course(courseName, description, year);

        // Make API call
        Call<ApiResponse> call = apiService.addCourse(course);
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAddCourse.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();

                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(MainActivity.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        clearFields();
                    } else {
                        Toast.makeText(MainActivity.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAddCourse.setEnabled(true);
                Toast.makeText(MainActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearFields() {
        etCourseName.setText("");
        etDescription.setText("");
        etYear.setText("");
    }

    // Inner Classes

    // Course Model Class
    public static class Course {
        private String course_name;
        private String description;
        private int year;

        public Course(String course_name, String description, int year) {
            this.course_name = course_name;
            this.description = description;
            this.year = year;
        }

        // Getters and Setters
        public String getCourse_name() {
            return course_name;
        }

        public void setCourse_name(String course_name) {
            this.course_name = course_name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getYear() {
            return year;
        }

        public void setYear(int year) {
            this.year = year;
        }
    }

    // API Response Model Class
    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // API Service Interface
    public interface ApiService {
        @POST("add_course.php") // ✅ This is the endpoint, not part of base URL
        Call<ApiResponse> addCourse(@Body Course course);
    }
}
