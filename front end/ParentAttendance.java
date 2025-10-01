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

public class ParentAttendance extends AppCompatActivity {

    private RecyclerView recyclerViewAttendance;
    private ProgressBar progressBar;
    private CardView cardNoData;
    private ImageView btnBack;
    private AttendanceAdapter adapter;

    private ApiService apiService;
    private String parentId;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_attendance);

        initializeViews();
        setupApiService();
        setupRecyclerView();
        setupBackButton();

        parentId = getIntent().getStringExtra("parent_id");
        if (parentId != null && !parentId.isEmpty()) {
            loadAttendanceData();
        } else {
            Toast.makeText(this, "Invalid Parent ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        recyclerViewAttendance = findViewById(R.id.recyclerViewAttendance);
        progressBar = findViewById(R.id.progressBar);
        cardNoData = findViewById(R.id.cardNoData);
        btnBack = findViewById(R.id.btnBack);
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

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadAttendanceData() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerViewAttendance.setVisibility(View.GONE);
        cardNoData.setVisibility(View.GONE);

        apiService.getParentAttendance(parentId).enqueue(new Callback<ParentAttendanceResponse>() {
            @Override
            public void onResponse(Call<ParentAttendanceResponse> call, Response<ParentAttendanceResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<StudentAttendance> attendanceList = response.body().getAttendance();

                    if (attendanceList != null && !attendanceList.isEmpty()) {
                        recyclerViewAttendance.setVisibility(View.VISIBLE);
                        cardNoData.setVisibility(View.GONE);
                        adapter.setAttendanceData(attendanceList);
                    } else {
                        recyclerViewAttendance.setVisibility(View.GONE);
                        cardNoData.setVisibility(View.VISIBLE);
                    }
                } else {
                    recyclerViewAttendance.setVisibility(View.GONE);
                    cardNoData.setVisibility(View.VISIBLE);
                    Toast.makeText(ParentAttendance.this, "Failed to load attendance data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ParentAttendanceResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerViewAttendance.setVisibility(View.GONE);
                cardNoData.setVisibility(View.VISIBLE);
                Toast.makeText(ParentAttendance.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // RecyclerView Adapter
    private static class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

        private List<StudentAttendance> attendanceList = new ArrayList<>();

        public void setAttendanceData(List<StudentAttendance> attendanceList) {
            this.attendanceList = attendanceList != null ? attendanceList : new ArrayList<>();
            notifyDataSetChanged();
        }

        @Override
        public AttendanceViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_student_attendance, parent, false);
            return new AttendanceViewHolder(view);
        }

        @Override
        public void onBindViewHolder(AttendanceViewHolder holder, int position) {
            StudentAttendance attendance = attendanceList.get(position);

            holder.tvStudentName.setText(attendance.getStudentName());
            holder.tvTotalDays.setText(String.valueOf(attendance.getTotalDays()));
            holder.tvPresentDays.setText(String.valueOf(attendance.getPresentDays()));
            holder.tvAbsentDays.setText(String.valueOf(attendance.getAbsentDays()));
            holder.tvAttendancePercentage.setText(String.format("%.1f%%", attendance.getAttendancePercentage()));

            // Set progress bar
            holder.progressAttendance.setProgress((int) attendance.getAttendancePercentage());

            // Set color based on attendance percentage
            double percentage = attendance.getAttendancePercentage();
            if (percentage >= 90) {
                holder.tvAttendancePercentage.setTextColor(0xFF27ae60); // Green
            } else if (percentage >= 75) {
                holder.tvAttendancePercentage.setTextColor(0xFFf39c12); // Orange
            } else {
                holder.tvAttendancePercentage.setTextColor(0xFFe74c3c); // Red
            }

            // Set student icon
            holder.tvStudentIcon.setText(getStudentIcon(attendance.getStudentName()));
        }

        @Override
        public int getItemCount() {
            return attendanceList.size();
        }

        private String getStudentIcon(String studentName) {
            if (studentName != null && !studentName.isEmpty()) {
                return String.valueOf(studentName.charAt(0)).toUpperCase();
            }
            return "S";
        }

        static class AttendanceViewHolder extends RecyclerView.ViewHolder {
            TextView tvStudentName, tvTotalDays, tvPresentDays, tvAbsentDays, tvAttendancePercentage, tvStudentIcon;
            ProgressBar progressAttendance;

            public AttendanceViewHolder(View itemView) {
                super(itemView);
                tvStudentName = itemView.findViewById(R.id.tvStudentName);
                tvTotalDays = itemView.findViewById(R.id.tvTotalDays);
                tvPresentDays = itemView.findViewById(R.id.tvPresentDays);
                tvAbsentDays = itemView.findViewById(R.id.tvAbsentDays);
                tvAttendancePercentage = itemView.findViewById(R.id.tvAttendancePercentage);
                tvStudentIcon = itemView.findViewById(R.id.tvStudentIcon);
                progressAttendance = itemView.findViewById(R.id.progressAttendance);
            }
        }
    }

    // API interface and models
    public interface ApiService {
        @GET("get_parent_attendance.php")
        Call<ParentAttendanceResponse> getParentAttendance(@Query("parent_id") String parentId);
    }

    public static class ParentAttendanceResponse {
        private String status;
        private List<StudentAttendance> attendance;

        public String getStatus() { return status; }
        public List<StudentAttendance> getAttendance() { return attendance != null ? attendance : new ArrayList<>(); }
    }

    public static class StudentAttendance {
        @SerializedName("student_id")
        private int studentId;
        @SerializedName("student_name")
        private String studentName;
        @SerializedName("total_days")
        private int totalDays;
        @SerializedName("present_days")
        private int presentDays;
        @SerializedName("absent_days")
        private int absentDays;
        @SerializedName("attendance_percentage")
        private double attendancePercentage;

        public int getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public int getTotalDays() { return totalDays; }
        public int getPresentDays() { return presentDays; }
        public int getAbsentDays() { return absentDays; }
        public double getAttendancePercentage() { return attendancePercentage; }
    }
}