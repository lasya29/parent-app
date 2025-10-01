package com.example.myapplication;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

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

public class AddAttendance extends AppCompatActivity {

    private Spinner spinnerStudents, spinnerCourses;
    private TextView tvSelectedDate;
    private RadioGroup radioGroupStatus;
    private Button btnSelectDate, btnAddAttendance;
    private ProgressBar progressBar;

    private ApiService apiService;
    private List<Student> students = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private Student selectedStudent;
    private String selectedDate = "";

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";                            

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_attendance);

        initializeViews();
        setupApiService();
        loadStudents();
        setupClickListeners();

        // Set today's date as default
        setTodayDate();
    }

    private void initializeViews() {
        spinnerStudents = findViewById(R.id.spinnerStudents);
        spinnerCourses = findViewById(R.id.spinnerCourses);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnAddAttendance = findViewById(R.id.btnAddAttendance);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupApiService() {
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

        apiService = retrofit.create(ApiService.class);
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);

        apiService.getStudentsForAttendance().enqueue(new Callback<StudentsResponse>() {
            @Override
            public void onResponse(Call<StudentsResponse> call, Response<StudentsResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    students = response.body().getStudents();
                    setupStudentSpinner();
                } else {
                    Toast.makeText(AddAttendance.this, "Failed to load students", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<StudentsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddAttendance.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupStudentSpinner() {
        List<String> studentNames = new ArrayList<>();
        studentNames.add("Select Student");
        for (Student student : students) {
            studentNames.add(student.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, studentNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStudents.setAdapter(adapter);

        spinnerStudents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedStudent = students.get(position - 1);
                    setupCourseSpinner();
                } else {
                    selectedStudent = null;
                    courses.clear();
                    setupCourseSpinner();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupCourseSpinner() {
        List<String> courseNames = new ArrayList<>();
        courseNames.add("Select Course");

        if (selectedStudent != null) {
            courses = selectedStudent.getCourses();
            for (Course course : courses) {
                courseNames.add(course.getName());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourses.setAdapter(adapter);
    }

    private void setTodayDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(calendar.getTime());

        SimpleDateFormat displaySdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        tvSelectedDate.setText(displaySdf.format(calendar.getTime()));
    }

    private void setupClickListeners() {
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnAddAttendance.setOnClickListener(v -> addAttendance());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(year, month, dayOfMonth);

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    selectedDate = sdf.format(selectedCalendar.getTime());

                    SimpleDateFormat displaySdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    tvSelectedDate.setText(displaySdf.format(selectedCalendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void addAttendance() {
        if (selectedStudent == null) {
            Toast.makeText(this, "Please select a student", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerCourses.getSelectedItemPosition() <= 0) {
            Toast.makeText(this, "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedRadioId = radioGroupStatus.getCheckedRadioButtonId();
        if (selectedRadioId == -1) {
            Toast.makeText(this, "Please select attendance status", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadio = findViewById(selectedRadioId);
        String status = selectedRadio.getText().toString();

        Course selectedCourse = courses.get(spinnerCourses.getSelectedItemPosition() - 1);

        // Create a detailed confirmation message
        String confirmMessage = String.format(
                "Mark %s as %s for %s on %s?",
                selectedStudent.getName(),
                status,
                selectedCourse.getName(),
                tvSelectedDate.getText().toString()
        );

        new AlertDialog.Builder(this)
                .setTitle("Confirm Attendance")
                .setMessage(confirmMessage)
                .setPositiveButton("Yes", (dialog, which) -> {
                    submitAttendance(selectedStudent.getId(), selectedCourse.getId(), selectedDate, status);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitAttendance(int studentId, int courseId, String date, String status) {
        AttendanceRequest request = new AttendanceRequest(studentId, courseId, date, status);

        progressBar.setVisibility(View.VISIBLE);
        btnAddAttendance.setEnabled(false);

        apiService.addAttendance(request).enqueue(new Callback<AttendanceResponse>() {
            @Override
            public void onResponse(Call<AttendanceResponse> call, Response<AttendanceResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAddAttendance.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(AddAttendance.this, "Attendance marked successfully", Toast.LENGTH_SHORT).show();

                    // Show success dialog with options
                    showSuccessDialog();
                } else {
                    String message = response.body() != null ? response.body().getMessage() : "Failed to add attendance";
                    Toast.makeText(AddAttendance.this, message, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AttendanceResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAddAttendance.setEnabled(true);
                Toast.makeText(AddAttendance.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Attendance Marked")
                .setMessage("Would you like to mark attendance for another course for the same student?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Only clear course and status selections, keep student and date
                    clearPartialSelections();
                })
                .setNegativeButton("Done", (dialog, which) -> {
                    // Reset entire form
                    resetForm();
                })
                .setCancelable(false)
                .show();
    }

    private void clearPartialSelections() {
        // Only clear course and status selections, keep student and date
        spinnerCourses.setSelection(0);
        radioGroupStatus.clearCheck();
    }

    private void resetForm() {
        spinnerStudents.setSelection(0);
        spinnerCourses.setSelection(0);
        radioGroupStatus.clearCheck();
        setTodayDate();
        selectedStudent = null;
        courses.clear();
    }

    // Quick action buttons for common scenarios
    private void showQuickActions() {
        if (selectedStudent != null && !courses.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Quick Actions")
                    .setItems(new CharSequence[]{"Mark All Present", "Mark All Absent"},
                            (dialog, which) -> {
                                String status = which == 0 ? "Present" : "Absent";
                                markAllCoursesAttendance(status);
                            })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void markAllCoursesAttendance(String status) {
        if (selectedStudent == null || courses.isEmpty()) {
            Toast.makeText(this, "Please select a student first", Toast.LENGTH_SHORT).show();
            return;
        }

        String confirmMessage = String.format(
                "Mark %s as %s for ALL %d courses on %s?",
                selectedStudent.getName(),
                status,
                courses.size(),
                tvSelectedDate.getText().toString()
        );

        new AlertDialog.Builder(this)
                .setTitle("Confirm Bulk Attendance")
                .setMessage(confirmMessage)
                .setPositiveButton("Yes", (dialog, which) -> {
                    submitBulkAttendance(status);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitBulkAttendance(String status) {
        progressBar.setVisibility(View.VISIBLE);
        btnAddAttendance.setEnabled(false);

        // Counter for tracking completion
        final int[] completedCount = {0};
        final int totalCourses = courses.size();

        for (Course course : courses) {
            AttendanceRequest request = new AttendanceRequest(
                    selectedStudent.getId(),
                    course.getId(),
                    selectedDate,
                    status
            );

            apiService.addAttendance(request).enqueue(new Callback<AttendanceResponse>() {
                @Override
                public void onResponse(Call<AttendanceResponse> call, Response<AttendanceResponse> response) {
                    completedCount[0]++;

                    if (completedCount[0] == totalCourses) {
                        progressBar.setVisibility(View.GONE);
                        btnAddAttendance.setEnabled(true);
                        Toast.makeText(AddAttendance.this,
                                "Bulk attendance marked for all courses", Toast.LENGTH_LONG).show();
                        resetForm();
                    }
                }

                @Override
                public void onFailure(Call<AttendanceResponse> call, Throwable t) {
                    completedCount[0]++;

                    if (completedCount[0] == totalCourses) {
                        progressBar.setVisibility(View.GONE);
                        btnAddAttendance.setEnabled(true);
                        Toast.makeText(AddAttendance.this,
                                "Some attendance entries failed. Please check and retry.", Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }

    // API interface and models
    public interface ApiService {
        @GET("get_students_for_attendance.php")
        Call<StudentsResponse> getStudentsForAttendance();

        @POST("add_attendance.php")
        Call<AttendanceResponse> addAttendance(@Body AttendanceRequest request);
    }

    public static class StudentsResponse {
        private String status;
        private List<Student> students;

        public String getStatus() { return status; }
        public List<Student> getStudents() { return students != null ? students : new ArrayList<>(); }
    }

    public static class Student {
        private int id;
        private String name;
        private List<Course> courses;

        public int getId() { return id; }
        public String getName() { return name; }
        public List<Course> getCourses() { return courses != null ? courses : new ArrayList<>(); }
    }

    public static class Course {
        private int id;
        private String name;

        public int getId() { return id; }
        public String getName() { return name; }
    }

    public static class AttendanceRequest {
        @SerializedName("student_id")
        private int studentId;
        @SerializedName("course_id")
        private int courseId;
        @SerializedName("attendance_date")
        private String attendanceDate;
        private String status;

        public AttendanceRequest(int studentId, int courseId, String attendanceDate, String status) {
            this.studentId = studentId;
            this.courseId = courseId;
            this.attendanceDate = attendanceDate;
            this.status = status;
        }
    }

    public static class AttendanceResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_attendance, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_quick_mark) {
            showQuickActions();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
