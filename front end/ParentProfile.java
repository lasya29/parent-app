package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class ParentProfile extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvAddress, tvRelationship;
    private RecyclerView recyclerViewStudents;
    private TextView tvNoStudents;
    private ProgressBar progressBar;
    private ImageView btnBack;
    private CardView cardNoStudents;
    private ApiService apiService;
    private StudentsAdapter studentsAdapter;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    private String parentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_profile);

        initializeViews();
        setupRecyclerView();
        setupBackButton();

        parentId = getIntent().getStringExtra("parent_id");
        apiService = getApiService();

        if (parentId != null) {
            loadParentProfile(parentId);
        } else {
            Toast.makeText(this, "Invalid parent ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvAddress = findViewById(R.id.tvAddress);
        tvRelationship = findViewById(R.id.tvRelationship);
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        tvNoStudents = findViewById(R.id.tvNoStudents);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        cardNoStudents = findViewById(R.id.cardNoStudents);
    }

    private void setupRecyclerView() {
        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(this));
        studentsAdapter = new StudentsAdapter();
        recyclerViewStudents.setAdapter(studentsAdapter);
    }

    private void setupBackButton() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadParentProfile(String id) {
        progressBar.setVisibility(View.VISIBLE);
        cardNoStudents.setVisibility(View.GONE);
        recyclerViewStudents.setVisibility(View.GONE);

        apiService.getParentProfile(id).enqueue(new Callback<ParentProfileResponse>() {
            @Override
            public void onResponse(Call<ParentProfileResponse> call, Response<ParentProfileResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    ParentProfileResponse profileResponse = response.body();
                    Parent parent = profileResponse.getParent();

                    // Display parent information
                    displayParentInfo(parent);

                    // Display students information
                    List<Student> students = profileResponse.getStudents();
                    if (students != null && !students.isEmpty()) {
                        cardNoStudents.setVisibility(View.GONE);
                        recyclerViewStudents.setVisibility(View.VISIBLE);
                        studentsAdapter.setStudents(students);
                    } else {
                        recyclerViewStudents.setVisibility(View.GONE);
                        cardNoStudents.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ParentProfile.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ParentProfileResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerViewStudents.setVisibility(View.GONE);
                cardNoStudents.setVisibility(View.VISIBLE);
                Toast.makeText(ParentProfile.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displayParentInfo(Parent parent) {
        if (parent != null) {
            tvName.setText(parent.getFull_name() != null ? parent.getFull_name() : "N/A");
            tvEmail.setText(parent.getEmail() != null ? parent.getEmail() : "N/A");
            tvPhone.setText(parent.getPhone() != null ? parent.getPhone() : "N/A");
            tvAddress.setText(parent.getAddress() != null ? parent.getAddress() : "N/A");
            tvRelationship.setText(parent.getRelationship() != null ?
                    parent.getRelationship().toUpperCase() : "N/A");
        }
    }

    private ApiService getApiService() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().create()))
                .build();

        return retrofit.create(ApiService.class);
    }

    // Modern RecyclerView Adapter for Students
    private static class StudentsAdapter extends RecyclerView.Adapter<StudentsAdapter.StudentViewHolder> {

        private List<Student> students = new ArrayList<>();

        public void setStudents(List<Student> students) {
            this.students = students;
            notifyDataSetChanged();
        }

        @Override
        public StudentViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_student_profile, parent, false);
            return new StudentViewHolder(view);
        }

        @Override
        public void onBindViewHolder(StudentViewHolder holder, int position) {
            Student student = students.get(position);
            holder.bind(student);
        }

        @Override
        public int getItemCount() {
            return students.size();
        }

        static class StudentViewHolder extends RecyclerView.ViewHolder {
            private TextView tvStudentName, tvStudentEmail, tvStudentPhone,
                    tvStudentDOB, tvStudentGender, tvStudentInitials;

            public StudentViewHolder(View itemView) {
                super(itemView);
                tvStudentName = itemView.findViewById(R.id.tvStudentName);
                tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
                tvStudentPhone = itemView.findViewById(R.id.tvStudentPhone);
                tvStudentDOB = itemView.findViewById(R.id.tvStudentDOB);
                tvStudentGender = itemView.findViewById(R.id.tvStudentGender);
                tvStudentInitials = itemView.findViewById(R.id.tvStudentInitials);
            }

            public void bind(Student student) {
                tvStudentName.setText(student.getFull_name() != null ? student.getFull_name() : "N/A");
                tvStudentEmail.setText(student.getEmail() != null ? student.getEmail() : "N/A");
                tvStudentPhone.setText(student.getPhone() != null ? student.getPhone() : "N/A");
                tvStudentDOB.setText(formatDate(student.getDate_of_birth()));
                tvStudentGender.setText(student.getGender() != null ?
                        student.getGender().toUpperCase() : "N/A");

                // Set initials for avatar
                String initials = getInitials(student.getFull_name());
                tvStudentInitials.setText(initials);
            }

            private String getInitials(String fullName) {
                if (fullName == null || fullName.trim().isEmpty()) {
                    return "?";
                }

                String[] parts = fullName.trim().split("\\s+");
                if (parts.length >= 2) {
                    return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
                } else {
                    return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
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
                return date != null ? date : "N/A";
            }
        }
    }

    // API interface for profile
    public interface ApiService {
        @GET("get_parent_profile.php")
        Call<ParentProfileResponse> getParentProfile(@Query("parent_id") String parentId);
    }

    // Profile Models (unchanged)
    public static class ParentProfileResponse {
        private String status;
        private String message;
        private Parent parent;
        private List<Student> students;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public Parent getParent() { return parent; }
        public List<Student> getStudents() { return students; }
    }

    public static class Parent {
        private String id;
        private String username;
        @SerializedName("full_name")
        private String full_name;
        private String email;
        private String phone;
        private String address;
        private String relationship;

        public String getId() { return id; }
        public String getUsername() { return username; }
        public String getFull_name() { return full_name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getRelationship() { return relationship; }
    }

    public static class Student {
        private String id;
        @SerializedName("full_name")
        private String full_name;
        private String email;
        private String phone;
        @SerializedName("date_of_birth")
        private String date_of_birth;
        private String gender;

        public String getId() { return id; }
        public String getFull_name() { return full_name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getDate_of_birth() { return date_of_birth; }
        public String getGender() { return gender; }
    }
}
