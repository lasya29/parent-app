package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.*;
import java.util.*;

public class AddMarksToStudentCourse extends AppCompatActivity {

    private Spinner spinnerStudents, spinnerCourses;
    private TextInputEditText etMarksPercentage;
    private Button btnAddMarks;
    private ProgressBar progressBar;
    private ApiService apiService;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    private List<StudentItem> studentsList = new ArrayList<>();
    private List<StudentCourseItem> studentCoursesList = new ArrayList<>();
    private StudentCourseItem selectedStudentCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_marks_to_student_course);

        spinnerStudents = findViewById(R.id.spinnerStudents);
        spinnerCourses = findViewById(R.id.spinnerCourses);
        etMarksPercentage = findViewById(R.id.etMarksPercentage);
        btnAddMarks = findViewById(R.id.btnAddMarks);
        progressBar = findViewById(R.id.progressBar);

        apiService = getApiClient().create(ApiService.class);

        loadStudents();

        spinnerStudents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!studentsList.isEmpty()) {
                    int studentId = studentsList.get(position).getId();
                    loadCoursesForStudent(studentId);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerCourses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!studentCoursesList.isEmpty() && position >= 0) {
                    selectedStudentCourse = studentCoursesList.get(position);
                    // Pre-fill marks if exists
                    Double marks = selectedStudentCourse.getMarks_percentage();
                    if (marks != null) etMarksPercentage.setText(String.valueOf(marks));
                    else etMarksPercentage.setText("");
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddMarks.setOnClickListener(v -> addMarksToStudentCourse());
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getStudents().enqueue(new Callback<StudentListResponse>() {
            @Override
            public void onResponse(Call<StudentListResponse> call, Response<StudentListResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null &&
                        "success".equals(response.body().getStatus())) {
                    studentsList = response.body().getStudents();
                    String[] names = new String[studentsList.size()];
                    for (int i = 0; i < studentsList.size(); i++)
                        names[i] = studentsList.get(i).getFull_name();
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(AddMarksToStudentCourse.this,
                            android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerStudents.setAdapter(adapter);
                } else {
                    Toast.makeText(AddMarksToStudentCourse.this, "Failed to load students", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<StudentListResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddMarksToStudentCourse.this, "Network error: " + t, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCoursesForStudent(int studentId) {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getStudentCourses(studentId).enqueue(new Callback<StudentCourseListResponse>() {
            @Override
            public void onResponse(Call<StudentCourseListResponse> call, Response<StudentCourseListResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    studentCoursesList = response.body().getStudentCourses();
                    if (studentCoursesList.isEmpty()) {
                        Toast.makeText(AddMarksToStudentCourse.this, "No courses assigned to this student.", Toast.LENGTH_SHORT).show();
                        spinnerCourses.setAdapter(null);
                        etMarksPercentage.setText("");
                        selectedStudentCourse = null;
                    } else {
                        String[] items = new String[studentCoursesList.size()];
                        for (int i = 0; i < studentCoursesList.size(); i++) {
                            StudentCourseItem sci = studentCoursesList.get(i);
                            items[i] = sci.getCourse_name();
                        }
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(AddMarksToStudentCourse.this,
                                android.R.layout.simple_spinner_item, items);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerCourses.setAdapter(adapter);

                        // Optionally select first item and prefill marks
                        if (!studentCoursesList.isEmpty()) {
                            spinnerCourses.setSelection(0);
                            StudentCourseItem first = studentCoursesList.get(0);
                            Double marks = first.getMarks_percentage();
                            selectedStudentCourse = first;
                            etMarksPercentage.setText(marks != null ? String.valueOf(marks) : "");
                        }
                    }
                } else {
                    Toast.makeText(AddMarksToStudentCourse.this, "Failed to load courses for student", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<StudentCourseListResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddMarksToStudentCourse.this, "Network error: " + t, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addMarksToStudentCourse() {
        if (selectedStudentCourse == null) {
            Toast.makeText(this, "Select a student and their course.", Toast.LENGTH_SHORT).show();
            return;
        }
        String marksText = etMarksPercentage.getText().toString().trim();
        if (marksText.isEmpty()) {
            Toast.makeText(this, "Please enter marks percentage", Toast.LENGTH_SHORT).show();
            return;
        }
        double marksPercentage;
        try {
            marksPercentage = Double.parseDouble(marksText);
            if (marksPercentage < 0 || marksPercentage > 100) {
                Toast.makeText(this, "Marks percentage must be between 0 and 100", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnAddMarks.setEnabled(false);
        AddMarksRequest request = new AddMarksRequest(selectedStudentCourse.getStudent_id(),
                selectedStudentCourse.getCourse_id(), marksPercentage);

        apiService.addMarksToStudentCourse(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAddMarks.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    Toast.makeText(AddMarksToStudentCourse.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    if ("success".equals(apiResponse.getStatus())) {
                        // Refresh marks in UI
                        int studentIndex = spinnerStudents.getSelectedItemPosition();
                        if (studentIndex >= 0)
                            loadCoursesForStudent(studentsList.get(studentIndex).getId());
                    }
                } else {
                    Toast.makeText(AddMarksToStudentCourse.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAddMarks.setEnabled(true);
                Toast.makeText(AddMarksToStudentCourse.this, "Network error: " + t, Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- Retrofit Setup ---

    private Retrofit getApiClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();
        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().create()))
                .build();
    }

    // --- Models and API definitions ---

    public static class StudentItem {
        private int id;
        @SerializedName("full_name") private String full_name;
        public int getId() { return id; }
        public String getFull_name() { return full_name; }
    }

    public static class StudentCourseItem {
        private int id;
        @SerializedName("student_id") private int student_id;
        @SerializedName("course_id") private int course_id;
        @SerializedName("course_name") private String course_name;
        @SerializedName("marks_percentage") private Double marks_percentage;
        public int getStudent_id() { return student_id; }
        public int getCourse_id() { return course_id; }
        public String getCourse_name() { return course_name; }
        public Double getMarks_percentage() { return marks_percentage; }
    }

    public static class StudentListResponse {
        private String status;
        private List<StudentItem> students;
        public String getStatus() { return status; }
        public List<StudentItem> getStudents() { return students; }
    }

    public static class StudentCourseListResponse {
        private String status;
        @SerializedName("student_courses")
        private List<StudentCourseItem> student_courses;
        public String getStatus() { return status; }
        public List<StudentCourseItem> getStudentCourses() { return student_courses; }
    }

    public static class AddMarksRequest {
        private int student_id;
        private int course_id;
        private double marks_percentage;
        public AddMarksRequest(int student_id, int course_id, double marks_percentage) {
            this.student_id = student_id;
            this.course_id = course_id;
            this.marks_percentage = marks_percentage;
        }
    }

    public static class ApiResponse {
        private String status;
        private String message;
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    public interface ApiService {
        @GET("get_students.php")
        Call<StudentListResponse> getStudents();

        @GET("get_student_courses.php")
        Call<StudentCourseListResponse> getStudentCourses(
                @Query("student_id") int studentId
        );

        @POST("add_marks_to_student_course.php")
        Call<ApiResponse> addMarksToStudentCourse(@Body AddMarksRequest request);
    }
}
