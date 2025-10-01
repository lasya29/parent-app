package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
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
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AssignCourseToStudent extends AppCompatActivity {

    private static final String TAG = "AssignCourseToStudent";

    private Spinner spinnerStudents;
    private Spinner spinnerCourses;
    private Button btnAssignCourse;
    private ProgressBar progressBar;
    private ApiService apiService;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    private List<StudentItem> studentsList = new ArrayList<>();
    private List<CourseItem> coursesList = new ArrayList<>();
    private Set<String> assignedCourseIdsForSelectedStudent = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_course_to_student);

        spinnerStudents = findViewById(R.id.spinnerStudents);
        spinnerCourses = findViewById(R.id.spinnerCourses);
        btnAssignCourse = findViewById(R.id.btnAssignCourse);
        progressBar = findViewById(R.id.progressBar);

        apiService = getApiService();

        loadStudents();
        loadCourses();

        setupListeners();
    }

    private void setupListeners() {
        spinnerStudents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && studentsList != null && position < studentsList.size()) {
                    String studentId = studentsList.get(position).getId();
                    fetchAssignedCoursesForStudent(studentId);
                } else {
                    assignedCourseIdsForSelectedStudent.clear();
                    updateAssignButtonState();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                assignedCourseIdsForSelectedStudent.clear();
                updateAssignButtonState();
            }
        });

        spinnerCourses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateAssignButtonState();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updateAssignButtonState();
            }
        });

        btnAssignCourse.setOnClickListener(v -> assignCourseToStudent());
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getStudents().enqueue(new Callback<StudentListResponse>() {
            @Override
            public void onResponse(Call<StudentListResponse> call, Response<StudentListResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    studentsList = response.body().getStudents();
                    if (studentsList != null && !studentsList.isEmpty()) {
                        populateStudentSpinner();
                    } else {
                        Toast.makeText(AssignCourseToStudent.this, "No students found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AssignCourseToStudent.this, "Failed to load students.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<StudentListResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AssignCourseToStudent.this, "Network error: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Error loading students", t);
            }
        });
    }

    private void loadCourses() {
        apiService.getCourses().enqueue(new Callback<CourseListResponse>() {
            @Override
            public void onResponse(Call<CourseListResponse> call, Response<CourseListResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    coursesList = response.body().getCourses();
                    if (coursesList != null && !coursesList.isEmpty()) {
                        populateCourseSpinner();
                    } else {
                        Toast.makeText(AssignCourseToStudent.this, "No courses found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AssignCourseToStudent.this, "Failed to load courses.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<CourseListResponse> call, Throwable t) {
                Toast.makeText(AssignCourseToStudent.this, "Network error: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Error loading courses", t);
            }
        });
    }

    private void populateStudentSpinner() {
        try {
            String[] names = new String[studentsList.size()];
            for (int i = 0; i < studentsList.size(); i++) {
                names[i] = studentsList.get(i).getFull_name();
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerStudents.setAdapter(adapter);
        } catch (Exception e) {
            Log.e(TAG, "Error populating student spinner", e);
            Toast.makeText(this, "Failed to display students", Toast.LENGTH_SHORT).show();
        }
    }

    private void populateCourseSpinner() {
        try {
            String[] names = new String[coursesList.size()];
            for (int i = 0; i < coursesList.size(); i++) {
                names[i] = coursesList.get(i).getCourse_name();
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCourses.setAdapter(adapter);
        } catch (Exception e) {
            Log.e(TAG, "Error populating course spinner", e);
            Toast.makeText(this, "Failed to display courses", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchAssignedCoursesForStudent(String studentId) {
        assignedCourseIdsForSelectedStudent.clear();

        apiService.getStudentCourses(studentId).enqueue(new Callback<StudentCourseListResponse>() {
            @Override
            public void onResponse(Call<StudentCourseListResponse> call, Response<StudentCourseListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getStudentCourses() != null) {
                    for (StudentCourseItem sci : response.body().getStudentCourses()) {
                        assignedCourseIdsForSelectedStudent.add(sci.getCourse_id());
                    }
                }
                updateAssignButtonState();
            }
            @Override
            public void onFailure(Call<StudentCourseListResponse> call, Throwable t) {
                updateAssignButtonState();
                Log.e(TAG, "Error fetching assigned courses for student", t);
            }
        });
    }

    private void updateAssignButtonState() {
        int studentPos = spinnerStudents.getSelectedItemPosition();
        int coursePos = spinnerCourses.getSelectedItemPosition();

        if (studentPos < 0 || coursePos < 0 || studentPos >= studentsList.size() || coursePos >= coursesList.size()) {
            btnAssignCourse.setEnabled(false);
            btnAssignCourse.setText("Select student and course");
            return;
        }

        String selectedCourseId = coursesList.get(coursePos).getId();
        boolean isAlreadyAssigned = assignedCourseIdsForSelectedStudent.contains(selectedCourseId);

        btnAssignCourse.setEnabled(!isAlreadyAssigned);
        btnAssignCourse.setText(isAlreadyAssigned ? "Course Already Assigned" : "Assign Course");
    }

    private void assignCourseToStudent() {
        int studentPos = spinnerStudents.getSelectedItemPosition();
        int coursePos = spinnerCourses.getSelectedItemPosition();

        if (studentPos < 0 || coursePos < 0) {
            Toast.makeText(this, "Please select both student and course", Toast.LENGTH_SHORT).show();
            return;
        }

        String studentId = studentsList.get(studentPos).getId();
        String courseId = coursesList.get(coursePos).getId();

        if (assignedCourseIdsForSelectedStudent.contains(courseId)) {
            Toast.makeText(this, "This course is already assigned to the selected student.", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnAssignCourse.setEnabled(false);

        AssignCourseRequest request = new AssignCourseRequest(studentId, courseId);

        apiService.assignCourseToStudent(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAssignCourse.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AssignCourseToStudent.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    if ("success".equalsIgnoreCase(response.body().getStatus())) {
                        fetchAssignedCoursesForStudent(studentId); // refresh assigned courses for UI update
                    }
                } else {
                    Toast.makeText(AssignCourseToStudent.this, "Failed to assign course: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAssignCourse.setEnabled(true);
                Toast.makeText(AssignCourseToStudent.this, "Network error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error assigning course", t);
            }
        });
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

    // ===== API Service interface =====
    public interface ApiService {

        @GET("get_students.php")
        Call<StudentListResponse> getStudents();

        @GET("get_courses.php")
        Call<CourseListResponse> getCourses();

        @GET("get_student_courses.php")
        Call<StudentCourseListResponse> getStudentCourses(@Query("student_id") String studentId);

        @POST("assign_course_to_student.php")
        Call<ApiResponse> assignCourseToStudent(@Body AssignCourseRequest request);
    }

    // ===== Model Classes =====
    public static class StudentItem {
        @SerializedName("id")
        private String id;

        @SerializedName("full_name")
        private String full_name;

        public String getId() {
            return id;
        }

        public String getFull_name() {
            return full_name;
        }
    }

    public static class CourseItem {
        @SerializedName("id")
        private String id;

        @SerializedName("course_name")
        private String course_name;

        public String getId() {
            return id;
        }

        public String getCourse_name() {
            return course_name;
        }
    }

    public static class StudentCourseItem {
        @SerializedName("id")
        private String id;

        @SerializedName("student_id")
        private String student_id;

        @SerializedName("course_id")
        private String course_id;

        public String getId() {
            return id;
        }

        public String getStudent_id() {
            return student_id;
        }

        public String getCourse_id() {
            return course_id;
        }
    }

    public static class AssignCourseRequest {
        private String student_id;
        private String course_id;

        public AssignCourseRequest(String student_id, String course_id) {
            this.student_id = student_id;
            this.course_id = course_id;
        }
    }

    public static class StudentListResponse {
        @SerializedName("status")
        private String status;

        @SerializedName("message")
        private String message;

        @SerializedName("students")
        private List<StudentItem> students;

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public List<StudentItem> getStudents() {
            return students;
        }
    }

    public static class CourseListResponse {
        @SerializedName("status")
        private String status;

        @SerializedName("message")
        private String message;

        @SerializedName("courses")
        private List<CourseItem> courses;

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public List<CourseItem> getCourses() {
            return courses;
        }
    }

    public static class StudentCourseListResponse {
        @SerializedName("status")
        private String status;

        @SerializedName("message")
        private String message;

        @SerializedName("student_courses")
        private List<StudentCourseItem> student_courses;

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public List<StudentCourseItem> getStudentCourses() {
            return student_courses;
        }
    }

    public static class ApiResponse {
        @SerializedName("status")
        private String status;

        @SerializedName("message")
        private String message;

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }
    }
}
