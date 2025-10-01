package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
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

public class ViewAttendance extends AppCompatActivity {

    private Spinner spinnerStudents;
    private TextView tvStudentName, tvTotalDays, tvPresentDays, tvAbsentDays, tvAttendancePercentage;
    private RecyclerView recyclerViewAttendance;
    private ProgressBar progressBar;
    private CardView cardSummary, cardNoData;

    private ApiService apiService;
    private List<Student> students = new ArrayList<>();
    private AttendanceAdapter adapter;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance);

        initializeViews();
        setupApiService();
        setupRecyclerView();
        loadStudents();
    }

    private void initializeViews() {
        spinnerStudents = findViewById(R.id.spinnerStudents);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvTotalDays = findViewById(R.id.tvTotalDays);
        tvPresentDays = findViewById(R.id.tvPresentDays);
        tvAbsentDays = findViewById(R.id.tvAbsentDays);
        tvAttendancePercentage = findViewById(R.id.tvAttendancePercentage);
        recyclerViewAttendance = findViewById(R.id.recyclerViewAttendance);
        progressBar = findViewById(R.id.progressBar);
        cardSummary = findViewById(R.id.cardSummary);
        cardNoData = findViewById(R.id.cardNoData);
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

    private void setupRecyclerView() {
        recyclerViewAttendance.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter();
        recyclerViewAttendance.setAdapter(adapter);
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
                    Toast.makeText(ViewAttendance.this, "Failed to load students", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<StudentsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewAttendance.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
                    Student selectedStudent = students.get(position - 1);
                    loadAttendanceReport(selectedStudent.getId());
                } else {
                    hideAttendanceData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadAttendanceReport(int studentId) {
        progressBar.setVisibility(View.VISIBLE);
        cardSummary.setVisibility(View.GONE);
        recyclerViewAttendance.setVisibility(View.GONE);
        cardNoData.setVisibility(View.GONE);

        apiService.getAttendanceReport(studentId, null).enqueue(new Callback<AttendanceReportResponse>() {
            @Override
            public void onResponse(Call<AttendanceReportResponse> call, Response<AttendanceReportResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    AttendanceReportResponse reportResponse = response.body();
                    displayAttendanceReport(reportResponse);
                } else {
                    showNoDataCard();
                }
            }

            @Override
            public void onFailure(Call<AttendanceReportResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                showNoDataCard();
                Toast.makeText(ViewAttendance.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayAttendanceReport(AttendanceReportResponse response) {
        AttendanceSummary summary = response.getSummary();
        List<AttendanceRecord> records = response.getRecords();

        if (summary != null && summary.getTotalDays() > 0) {
            cardSummary.setVisibility(View.VISIBLE);
            recyclerViewAttendance.setVisibility(View.VISIBLE);
            cardNoData.setVisibility(View.GONE);

            tvStudentName.setText(summary.getFullName());
            tvTotalDays.setText(String.valueOf(summary.getTotalDays()));
            tvPresentDays.setText(String.valueOf(summary.getPresentDays()));
            tvAbsentDays.setText(String.valueOf(summary.getAbsentDays()));
            tvAttendancePercentage.setText(String.format("%.1f%%", summary.getAttendancePercentage()));

            adapter.setAttendanceRecords(records);
        } else {
            showNoDataCard();
        }
    }

    private void showNoDataCard() {
        cardSummary.setVisibility(View.GONE);
        recyclerViewAttendance.setVisibility(View.GONE);
        cardNoData.setVisibility(View.VISIBLE);
    }

    private void hideAttendanceData() {
        cardSummary.setVisibility(View.GONE);
        recyclerViewAttendance.setVisibility(View.GONE);
        cardNoData.setVisibility(View.GONE);
    }

    // RecyclerView Adapter
    private static class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

        private List<AttendanceRecord> records = new ArrayList<>();

        public void setAttendanceRecords(List<AttendanceRecord> records) {
            this.records = records != null ? records : new ArrayList<>();
            notifyDataSetChanged();
        }

        @Override
        public AttendanceViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_attendance_record, parent, false);
            return new AttendanceViewHolder(view);
        }

        @Override
        public void onBindViewHolder(AttendanceViewHolder holder, int position) {
            AttendanceRecord record = records.get(position);

            holder.tvDate.setText(record.getDate());
            holder.tvCourseName.setText(record.getCourseName() != null ? record.getCourseName() : "General");
            holder.tvStatus.setText(record.getStatus());

            // Set status color
            if ("Present".equals(record.getStatus())) {
                holder.tvStatus.setTextColor(0xFF27ae60);
                holder.tvStatusIcon.setText("✓");
                holder.tvStatusIcon.setTextColor(0xFF27ae60);
            } else {
                holder.tvStatus.setTextColor(0xFFe74c3c);
                holder.tvStatusIcon.setText("✗");
                holder.tvStatusIcon.setTextColor(0xFFe74c3c);
            }
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        static class AttendanceViewHolder extends RecyclerView.ViewHolder {
            TextView tvDate, tvCourseName, tvStatus, tvStatusIcon;

            public AttendanceViewHolder(View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvCourseName = itemView.findViewById(R.id.tvCourseName);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                tvStatusIcon = itemView.findViewById(R.id.tvStatusIcon);
            }
        }
    }

    // API interface and models
    public interface ApiService {
        @GET("get_students_for_attendance.php")
        Call<StudentsResponse> getStudentsForAttendance();

        @GET("get_attendance_report.php")
        Call<AttendanceReportResponse> getAttendanceReport(@Query("student_id") int studentId, @Query("course_id") Integer courseId);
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

        public int getId() { return id; }
        public String getName() { return name; }
    }

    public static class AttendanceReportResponse {
        private String status;
        private AttendanceSummary summary;
        private List<AttendanceRecord> records;

        public String getStatus() { return status; }
        public AttendanceSummary getSummary() { return summary; }
        public List<AttendanceRecord> getRecords() { return records != null ? records : new ArrayList<>(); }
    }

    public static class AttendanceSummary {
        @SerializedName("full_name")
        private String fullName;
        @SerializedName("total_days")
        private int totalDays;
        @SerializedName("present_days")
        private int presentDays;
        @SerializedName("absent_days")
        private int absentDays;
        @SerializedName("attendance_percentage")
        private double attendancePercentage;

        public String getFullName() { return fullName; }
        public int getTotalDays() { return totalDays; }
        public int getPresentDays() { return presentDays; }
        public int getAbsentDays() { return absentDays; }
        public double getAttendancePercentage() { return attendancePercentage; }
    }

    public static class AttendanceRecord {
        private String date;
        private String status;
        @SerializedName("course_name")
        private String courseName;

        public String getDate() { return date; }
        public String getStatus() { return status; }
        public String getCourseName() { return courseName; }
    }
}
