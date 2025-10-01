package com.example.myapplication; // Replace with your actual package name

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;

import java.util.ArrayList;
import java.util.List;

public class ViewCourses extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvNoCourses;
    private CoursesAdapter adapter;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/"; // Update with your URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_courses);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewCourses);
        progressBar = findViewById(R.id.progressBar);
        tvNoCourses = findViewById(R.id.tvNoCourses);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CoursesAdapter();
        recyclerView.setAdapter(adapter);

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);

        // Load courses
        loadCourses();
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

    private void loadCourses() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoCourses.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        Call<CourseResponse> call = apiService.getCourses();
        call.enqueue(new Callback<CourseResponse>() {
            @Override
            public void onResponse(Call<CourseResponse> call, Response<CourseResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    CourseResponse courseResponse = response.body();

                    if ("success".equals(courseResponse.getStatus())) {
                        List<Course> courses = courseResponse.getCourses();

                        if (courses != null && !courses.isEmpty()) {
                            adapter.setCourses(courses);
                            recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            tvNoCourses.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(ViewCourses.this, courseResponse.getMessage(), Toast.LENGTH_LONG).show();
                        tvNoCourses.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ViewCourses.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                    tvNoCourses.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<CourseResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvNoCourses.setVisibility(View.VISIBLE);
                Toast.makeText(ViewCourses.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteCourse(int courseId, int position) {
        progressBar.setVisibility(View.VISIBLE);

        DeleteRequest deleteRequest = new DeleteRequest(courseId);
        Call<ApiResponse> call = apiService.deleteCourse(deleteRequest);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();

                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(ViewCourses.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        adapter.removeCourse(position);

                        // Check if no courses left
                        if (adapter.getItemCount() == 0) {
                            tvNoCourses.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(ViewCourses.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(ViewCourses.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewCourses.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // RecyclerView Adapter
    private class CoursesAdapter extends RecyclerView.Adapter<CoursesAdapter.CourseViewHolder> {
        private List<Course> courses = new ArrayList<>();

        public void setCourses(List<Course> courses) {
            this.courses = courses;
            notifyDataSetChanged();
        }

        public void removeCourse(int position) {
            courses.remove(position);
            notifyItemRemoved(position);
        }

        @Override
        public CourseViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_course, parent, false);
            return new CourseViewHolder(view);
        }

        @Override
        public void onBindViewHolder(CourseViewHolder holder, int position) {
            Course course = courses.get(position);
            holder.bind(course, position);
        }

        @Override
        public int getItemCount() {
            return courses.size();
        }

        class CourseViewHolder extends RecyclerView.ViewHolder {
            private TextView tvCourseName, tvDescription, tvYear;
            private Button btnDelete;

            public CourseViewHolder(View itemView) {
                super(itemView);
                tvCourseName = itemView.findViewById(R.id.tvCourseName);
                tvDescription = itemView.findViewById(R.id.tvDescription);
                tvYear = itemView.findViewById(R.id.tvYear);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }

            public void bind(Course course, int position) {
                tvCourseName.setText(course.getCourseName());
                tvDescription.setText(course.getDescription().isEmpty() ? "No description" : course.getDescription());
                tvYear.setText("Year: " + course.getYear());

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(ViewCourses.this)
                            .setTitle("Delete Course")
                            .setMessage("Are you sure you want to delete '" + course.getCourseName() + "'?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                deleteCourse(course.getId(), position);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        }
    }

    // Model Classes
    public static class Course {
        private int id;
        @SerializedName("course_name")
        private String courseName;
        private String description;
        private int year;

        // Getters
        public int getId() { return id; }
        public String getCourseName() { return courseName; }
        public String getDescription() { return description; }
        public int getYear() { return year; }

        // Setters
        public void setId(int id) { this.id = id; }
        public void setCourseName(String courseName) { this.courseName = courseName; }
        public void setDescription(String description) { this.description = description; }
        public void setYear(int year) { this.year = year; }
    }

    public static class CourseResponse {
        private String status;
        private String message;
        private List<Course> courses;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<Course> getCourses() { return courses; }

        public void setStatus(String status) { this.status = status; }
        public void setMessage(String message) { this.message = message; }
        public void setCourses(List<Course> courses) { this.courses = courses; }
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }

        public void setStatus(String status) { this.status = status; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class DeleteRequest {
        private int id;

        public DeleteRequest(int id) {
            this.id = id;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
    }

    // API Service Interface - FIXED
    public interface ApiService {
        @GET("view_courses.php")
        Call<CourseResponse> getCourses();

        @POST("delete_course.php")
        Call<ApiResponse> deleteCourse(@Body DeleteRequest deleteRequest);
    }
}
