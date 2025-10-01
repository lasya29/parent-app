package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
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

public class EditStudentParent extends AppCompatActivity {

    // Student fields
    private TextInputEditText etStudentName, etStudentEmail, etStudentPhone, etStudentDOB;
    private Spinner spinnerGender;

    // Parent fields
    private TextInputEditText etParentUsername, etParentName, etParentEmail, etParentPhone, etParentAddress;
    private Spinner spinnerRelationship;

    private Button btnUpdateStudentParent;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    private int studentId, parentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student_parent);

        initializeViews();
        setupSpinners();
        setupClickListeners();
        loadData();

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
        etParentName = findViewById(R.id.etParentName);
        etParentEmail = findViewById(R.id.etParentEmail);
        etParentPhone = findViewById(R.id.etParentPhone);
        etParentAddress = findViewById(R.id.etParentAddress);
        spinnerRelationship = findViewById(R.id.spinnerRelationship);

        btnUpdateStudentParent = findViewById(R.id.btnUpdateStudentParent);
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

        // Update button
        btnUpdateStudentParent.setOnClickListener(v -> updateStudentParent());
    }

    private void loadData() {
        // Get data from intent
        Intent intent = getIntent();
        studentId = intent.getIntExtra("student_id", -1);
        parentId = intent.getIntExtra("parent_id", -1);

        if (studentId == -1 || parentId == -1) {
            Toast.makeText(this, "Error: Invalid data", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Populate student fields
        etStudentName.setText(intent.getStringExtra("student_name"));
        etStudentEmail.setText(intent.getStringExtra("student_email"));
        etStudentPhone.setText(intent.getStringExtra("student_phone"));
        etStudentDOB.setText(intent.getStringExtra("student_dob"));

        // Set gender spinner
        String gender = intent.getStringExtra("student_gender");
        if (gender != null) {
            ArrayAdapter<CharSequence> genderAdapter = (ArrayAdapter<CharSequence>) spinnerGender.getAdapter();
            String capitalizedGender = gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase();
            int position = genderAdapter.getPosition(capitalizedGender);
            if (position >= 0) {
                spinnerGender.setSelection(position);
            }
        }

        // Populate parent fields
        etParentUsername.setText(intent.getStringExtra("parent_username"));
        etParentName.setText(intent.getStringExtra("parent_name"));
        etParentEmail.setText(intent.getStringExtra("parent_email"));
        etParentPhone.setText(intent.getStringExtra("parent_phone"));
        etParentAddress.setText(intent.getStringExtra("parent_address"));

        // Set relationship spinner
        String relationship = intent.getStringExtra("parent_relationship");
        if (relationship != null) {
            ArrayAdapter<CharSequence> relationshipAdapter = (ArrayAdapter<CharSequence>) spinnerRelationship.getAdapter();
            int position = relationshipAdapter.getPosition(relationship);
            if (position >= 0) {
                spinnerRelationship.setSelection(position);
            }
        }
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

    private void updateStudentParent() {
        // Get student data
        String studentName = etStudentName.getText().toString().trim();
        String studentEmail = etStudentEmail.getText().toString().trim();
        String studentPhone = etStudentPhone.getText().toString().trim();
        String dob = etStudentDOB.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString().toLowerCase();

        // Get parent data
        String parentUsername = etParentUsername.getText().toString().trim();
        String parentName = etParentName.getText().toString().trim();
        String parentEmail = etParentEmail.getText().toString().trim();
        String parentPhone = etParentPhone.getText().toString().trim();
        String parentAddress = etParentAddress.getText().toString().trim();
        String relationship = spinnerRelationship.getSelectedItem().toString();

        // Validate
        if (studentName.isEmpty() || studentEmail.isEmpty() || studentPhone.isEmpty() || dob.isEmpty() ||
                parentUsername.isEmpty() || parentName.isEmpty() || parentEmail.isEmpty() || parentPhone.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpdateStudentParent.setEnabled(false);

        UpdateStudentParentRequest request = new UpdateStudentParentRequest(
                studentId, studentName, studentEmail, studentPhone, dob, gender,
                parentId, parentUsername, parentName, parentEmail, parentPhone, parentAddress, relationship
        );

        Call<ApiResponse> call = apiService.updateStudentParent(request);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnUpdateStudentParent.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(EditStudentParent.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        finish(); // Go back to previous activity
                    } else {
                        Toast.makeText(EditStudentParent.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(EditStudentParent.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnUpdateStudentParent.setEnabled(true);
                Toast.makeText(EditStudentParent.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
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

    // Model Classes
    public static class UpdateStudentParentRequest {
        private int student_id;
        private String student_name;
        private String student_email;
        private String student_phone;
        private String student_dob;
        private String student_gender;
        private int parent_id;
        private String parent_username;
        private String parent_name;
        private String parent_email;
        private String parent_phone;
        private String parent_address;
        private String parent_relationship;

        public UpdateStudentParentRequest(int student_id, String student_name, String student_email,
                                          String student_phone, String student_dob, String student_gender,
                                          int parent_id, String parent_username, String parent_name,
                                          String parent_email, String parent_phone, String parent_address,
                                          String parent_relationship) {
            this.student_id = student_id;
            this.student_name = student_name;
            this.student_email = student_email;
            this.student_phone = student_phone;
            this.student_dob = student_dob;
            this.student_gender = student_gender;
            this.parent_id = parent_id;
            this.parent_username = parent_username;
            this.parent_name = parent_name;
            this.parent_email = parent_email;
            this.parent_phone = parent_phone;
            this.parent_address = parent_address;
            this.parent_relationship = parent_relationship;
        }

        // Getters (if needed)
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    // API Service Interface
    public interface ApiService {
        @POST("edit_student_parent.php")
        Call<ApiResponse> updateStudentParent(@Body UpdateStudentParentRequest request);
    }
}
