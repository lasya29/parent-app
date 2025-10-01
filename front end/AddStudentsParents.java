package com.example.myapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import java.util.Calendar;

public class AddStudentsParents extends AppCompatActivity {

    // Student fields
    private TextInputEditText etStudentName, etStudentEmail, etStudentPhone, etStudentDOB;
    private Spinner spinnerGender;

    // Parent fields
    private TextInputEditText etParentUsername, etParentPassword, etParentName,
            etParentEmail, etParentPhone, etParentAddress;
    private Spinner spinnerRelationship;

    private Button btnSubmitBoth;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_students_parents);

        initializeViews();
        setupSpinners();
        setupClickListeners();

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);
    }

    private void initializeViews() {
        // Student fields
        etStudentName = findViewById(R.id.etStudentName);
        etStudentEmail = findViewById(R.id.etStudentEmail);
        etStudentPhone = findViewById(R.id.etStudentPhone);
        etStudentDOB = findViewById(R.id.etStudentDOB);
        spinnerGender = findViewById(R.id.spinnerGender);

        // Parent fields
        etParentUsername = findViewById(R.id.etParentUsername);
        etParentPassword = findViewById(R.id.etParentPassword);
        etParentName = findViewById(R.id.etParentName);
        etParentEmail = findViewById(R.id.etParentEmail);
        etParentPhone = findViewById(R.id.etParentPhone);
        etParentAddress = findViewById(R.id.etParentAddress);
        spinnerRelationship = findViewById(R.id.spinnerRelationship);

        // Single submit button and progress
        btnSubmitBoth = findViewById(R.id.btnSubmitBoth);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupSpinners() {
        // Gender spinner
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(this,
                R.array.gender_array, android.R.layout.simple_spinner_item);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        // Relationship spinner
        ArrayAdapter<CharSequence> relationshipAdapter = ArrayAdapter.createFromResource(this,
                R.array.relationship_array, android.R.layout.simple_spinner_item);
        relationshipAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRelationship.setAdapter(relationshipAdapter);
    }

    private void setupClickListeners() {
        // Date picker for DOB
        etStudentDOB.setOnClickListener(v -> showDatePicker());

        // Single submit button
        btnSubmitBoth.setOnClickListener(v -> submitStudentAndParent());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedYear + "-" + String.format("%02d", selectedMonth + 1) + "-" + String.format("%02d", selectedDay);
                    etStudentDOB.setText(date);
                }, year, month, day);

        datePickerDialog.show();
    }

    private void submitStudentAndParent() {
        // Get student data
        String studentName = etStudentName.getText().toString().trim();
        String studentEmail = etStudentEmail.getText().toString().trim();
        String studentPhone = etStudentPhone.getText().toString().trim();
        String dob = etStudentDOB.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString().toLowerCase();

        // Get parent data
        String parentUsername = etParentUsername.getText().toString().trim();
        String parentPassword = etParentPassword.getText().toString().trim();
        String parentName = etParentName.getText().toString().trim();
        String parentEmail = etParentEmail.getText().toString().trim();
        String parentPhone = etParentPhone.getText().toString().trim();
        String parentAddress = etParentAddress.getText().toString().trim();
        String relationship = spinnerRelationship.getSelectedItem().toString();

        // Validate student data
        if (studentName.isEmpty() || studentEmail.isEmpty() || studentPhone.isEmpty() || dob.isEmpty()) {
            Toast.makeText(this, "Please fill all student fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate parent data
        if (parentUsername.isEmpty() || parentPassword.isEmpty() || parentName.isEmpty() ||
                parentEmail.isEmpty() || parentPhone.isEmpty()) {
            Toast.makeText(this, "Please fill all required parent fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress
        progressBar.setVisibility(View.VISIBLE);
        btnSubmitBoth.setEnabled(false);

        // Create combined request object
        StudentParentRequest request = new StudentParentRequest(
                new Student(studentName, studentEmail, studentPhone, dob, gender),
                new Parent(parentUsername, parentPassword, parentName, parentEmail, parentPhone, parentAddress, relationship)
        );

        // Make API call
        Call<ApiResponse> call = apiService.addStudentAndParent(request);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmitBoth.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(AddStudentsParents.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        clearAllFields();
                    } else {
                        Toast.makeText(AddStudentsParents.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(AddStudentsParents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSubmitBoth.setEnabled(true);
                Toast.makeText(AddStudentsParents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearAllFields() {
        // Clear student fields
        etStudentName.setText("");
        etStudentEmail.setText("");
        etStudentPhone.setText("");
        etStudentDOB.setText("");
        spinnerGender.setSelection(0);

        // Clear parent fields
        etParentUsername.setText("");
        etParentPassword.setText("");
        etParentName.setText("");
        etParentEmail.setText("");
        etParentPhone.setText("");
        etParentAddress.setText("");
        spinnerRelationship.setSelection(0);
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

    // Model Classes
    public static class Student {
        private String full_name;
        private String email;
        private String phone;
        private String dob;
        private String gender;

        public Student(String full_name, String email, String phone, String dob, String gender) {
            this.full_name = full_name;
            this.email = email;
            this.phone = phone;
            this.dob = dob;
            this.gender = gender;
        }

        // Getters
        public String getFull_name() { return full_name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getDob() { return dob; }
        public String getGender() { return gender; }
    }

    public static class Parent {
        private String username;
        private String password;
        private String full_name;
        private String email;
        private String phone;
        private String address;
        private String relationship;

        public Parent(String username, String password, String full_name, String email,
                      String phone, String address, String relationship) {
            this.username = username;
            this.password = password;
            this.full_name = full_name;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.relationship = relationship;
        }

        // Getters
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getFull_name() { return full_name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getRelationship() { return relationship; }
    }

    public static class StudentParentRequest {
        private Student student;
        private Parent parent;

        public StudentParentRequest(Student student, Parent parent) {
            this.student = student;
            this.parent = parent;
        }

        public Student getStudent() { return student; }
        public Parent getParent() { return parent; }
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    // API Service Interface
    public interface ApiService {
        @POST("add_student_parent.php")
        Call<ApiResponse> addStudentAndParent(@Body StudentParentRequest request);
    }
}
