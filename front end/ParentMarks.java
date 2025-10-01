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

public class ParentMarks extends AppCompatActivity {

    private RecyclerView recyclerViewMarks;
    private ProgressBar progressBar, progressOverallGPA;
    private TextView tvStudentName, tvStudentId, tvOverallGPA, tvSubjectCount;
    private CardView cardNoMarks;
    private ImageView btnBack;
    private MarksAdapter adapter;

    private ApiService apiService;

    private String parentId;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_marks);

        initializeViews();
        setupRecyclerView();
        setupBackButton();

        parentId = getIntent().getStringExtra("parent_id");
        apiService = getApiService();

        if (parentId != null && !parentId.isEmpty()) {
            fetchMarksForParent(parentId);
        } else {
            Toast.makeText(this, "Invalid Parent ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        recyclerViewMarks = findViewById(R.id.recyclerViewMarks);
        progressBar = findViewById(R.id.progressBar);
        progressOverallGPA = findViewById(R.id.progressOverallGPA);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvOverallGPA = findViewById(R.id.tvOverallGPA);
        tvSubjectCount = findViewById(R.id.tvSubjectCount);
        cardNoMarks = findViewById(R.id.cardNoMarks);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        recyclerViewMarks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MarksAdapter();
        recyclerViewMarks.setAdapter(adapter);
    }

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private void fetchMarksForParent(String parentId) {
        progressBar.setVisibility(View.VISIBLE);
        cardNoMarks.setVisibility(View.GONE);
        recyclerViewMarks.setVisibility(View.GONE);

        apiService.getMarksForParent(parentId).enqueue(new Callback<MarksResponse>() {
            @Override
            public void onResponse(Call<MarksResponse> call, Response<MarksResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<Mark> marks = response.body().getMarks();

                    if (marks != null && !marks.isEmpty()) {
                        cardNoMarks.setVisibility(View.GONE);
                        recyclerViewMarks.setVisibility(View.VISIBLE);
                        adapter.setMarks(marks);

                        updateStudentInfo(marks);
                    } else {
                        recyclerViewMarks.setVisibility(View.GONE);
                        cardNoMarks.setVisibility(View.VISIBLE);
                    }
                } else {
                    recyclerViewMarks.setVisibility(View.GONE);
                    cardNoMarks.setVisibility(View.VISIBLE);
                    Toast.makeText(ParentMarks.this, "Failed to load marks", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MarksResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerViewMarks.setVisibility(View.GONE);
                cardNoMarks.setVisibility(View.VISIBLE);
                Toast.makeText(ParentMarks.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStudentInfo(List<Mark> marks) {
        if (!marks.isEmpty()) {
            Mark firstMark = marks.get(0);
            tvStudentName.setText(firstMark.getStudent_name());
            tvStudentId.setText("ID: " + firstMark.getStudent_id());

            // Enhanced dynamic calculation using Indian 10-point CGPA system
            double totalCGPA = 0;
            double totalPercentage = 0;
            int validSubjects = 0;

            for (Mark mark : marks) {
                if (mark.getMarks_percentage() != null) {
                    double percentage = mark.getMarks_percentage();
                    double cgpa = getCGPA(percentage);

                    totalCGPA += cgpa;
                    totalPercentage += percentage;
                    validSubjects++;
                }
            }

            if (validSubjects > 0) {
                double averageCGPA = totalCGPA / validSubjects;
                double averagePercentage = totalPercentage / validSubjects;

                tvOverallGPA.setText(String.format("%.2f", averageCGPA));
                progressOverallGPA.setProgress((int) averagePercentage);

                if (tvSubjectCount != null) {
                    tvSubjectCount.setText(validSubjects + " Subject" + (validSubjects > 1 ? "s" : ""));
                }
            } else {
                tvOverallGPA.setText("N/A");
                progressOverallGPA.setProgress(0);
                if (tvSubjectCount != null) {
                    tvSubjectCount.setText("0 Subjects");
                }
            }
        }
    }

    // Indian 10-point CGPA system
    private double getCGPA(double percentage) {
        if (percentage >= 90) return 10.0;      // O (Outstanding)
        else if (percentage >= 80) return 9.0;  // A+ (Excellent)
        else if (percentage >= 70) return 8.0;  // A (Very Good)
        else if (percentage >= 60) return 7.0;  // B+ (Good)
        else if (percentage >= 55) return 6.0;  // B (Above Average)
        else if (percentage >= 50) return 5.0;  // C (Average)
        else if (percentage >= 45) return 4.0;  // P (Pass)
        else if (percentage >= 40) return 3.0;  // D (Below Average)
        else return 0.0; // F (Fail)
    }

    // Helper method to get grade letter for Indian system
    private String getIndianGrade(double percentage) {
        if (percentage >= 90) return "O";        // Outstanding
        else if (percentage >= 80) return "A+";  // Excellent
        else if (percentage >= 70) return "A";   // Very Good
        else if (percentage >= 60) return "B+";  // Good
        else if (percentage >= 55) return "B";   // Above Average
        else if (percentage >= 50) return "C";   // Average
        else if (percentage >= 45) return "P";   // Pass
        else if (percentage >= 40) return "D";   // Below Average
        else return "F"; // Fail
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

    // RecyclerView Adapter with Indian grading system
    private class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.MarkViewHolder> {

        private List<Mark> marks = new ArrayList<>();

        public void setMarks(List<Mark> marks) {
            this.marks = marks;
            notifyDataSetChanged();
        }

        @Override
        public MarkViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_subject_mark, parent, false);
            return new MarkViewHolder(view);
        }

        @Override
        public void onBindViewHolder(MarkViewHolder holder, int position) {
            Mark mark = marks.get(position);

            holder.tvSubjectName.setText(mark.getCourse_name());

            if (mark.getMarks_percentage() != null) {
                double percentage = mark.getMarks_percentage();

                holder.tvAssessmentType.setText("Final Score: " + String.format("%.1f", percentage) + "/100");
                holder.tvPercentage.setText("(" + Math.round(percentage) + "%)");

                // Set progress
                holder.progressSubject.setProgress((int) Math.round(percentage));

                // Set Indian grade based on percentage
                String grade = getIndianGrade(percentage);
                holder.tvGrade.setText(grade);

                // Set grade color for Indian system
                holder.tvGrade.setTextColor(getIndianGradeColor(percentage));
            } else {
                holder.tvAssessmentType.setText("Score: Not Available");
                holder.tvPercentage.setText("(N/A)");
                holder.progressSubject.setProgress(0);
                holder.tvGrade.setText("N/A");
                holder.tvGrade.setTextColor(0xFF95a5a6);
            }

            // Set subject icon
            holder.tvSubjectIcon.setText(getSubjectIcon(mark.getCourse_name()));
        }

        @Override
        public int getItemCount() {
            return marks.size();
        }

        private int getIndianGradeColor(double percentage) {
            if (percentage >= 90) return 0xFF27ae60;      // Green for Outstanding
            else if (percentage >= 80) return 0xFF2ecc71; // Light Green for Excellent
            else if (percentage >= 70) return 0xFF3498db; // Blue for Very Good
            else if (percentage >= 60) return 0xFF9b59b6; // Purple for Good
            else if (percentage >= 50) return 0xFFf39c12; // Orange for Average/Above Average
            else if (percentage >= 40) return 0xFFe67e22; // Dark Orange for Pass/Below Average
            else return 0xFFe74c3c; // Red for Fail
        }

        private String getSubjectIcon(String courseName) {
            if (courseName == null) return "📖";

            String lowerCourseName = courseName.toLowerCase();
            if (lowerCourseName.contains("computer") || lowerCourseName.contains("cse")) {
                return "💻";
            } else if (lowerCourseName.contains("math") || lowerCourseName.contains("mathematics")) {
                return "📐";
            } else if (lowerCourseName.contains("physics")) {
                return "⚛️";
            } else if (lowerCourseName.contains("english") || lowerCourseName.contains("literature")) {
                return "📚";
            } else if (lowerCourseName.contains("chemistry")) {
                return "🧪";
            } else if (lowerCourseName.contains("biology")) {
                return "🧬";
            } else if (lowerCourseName.contains("data") || lowerCourseName.contains("science")) {
                return "📊";
            } else if (lowerCourseName.contains("dsa") || lowerCourseName.contains("algorithm")) {
                return "🔢";
            } else {
                return "📖";
            }
        }

        class MarkViewHolder extends RecyclerView.ViewHolder {
            TextView tvSubjectName, tvAssessmentType, tvPercentage, tvGrade, tvSubjectIcon;
            ProgressBar progressSubject;

            public MarkViewHolder(View itemView) {
                super(itemView);
                tvSubjectName = itemView.findViewById(R.id.tvSubjectName);
                tvAssessmentType = itemView.findViewById(R.id.tvAssessmentType);
                tvPercentage = itemView.findViewById(R.id.tvPercentage);
                tvGrade = itemView.findViewById(R.id.tvGrade);
                tvSubjectIcon = itemView.findViewById(R.id.tvSubjectIcon);
                progressSubject = itemView.findViewById(R.id.progressSubject);
            }
        }
    }

    // API interface and models remain the same
    public interface ApiService {
        @GET("get_marks_for_parent.php")
        Call<MarksResponse> getMarksForParent(@Query("parent_id") String parentId);
    }

    public static class MarksResponse {
        private String status;
        private String message;
        private List<Mark> marks;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<Mark> getMarks() { return marks; }
    }

    public static class Mark {
        @SerializedName("student_id")
        private String student_id;
        @SerializedName("student_name")
        private String student_name;
        @SerializedName("course_id")
        private String course_id;
        @SerializedName("course_name")
        private String course_name;
        @SerializedName("marks_percentage")
        private Double marks_percentage;

        public String getStudent_id() { return student_id; }
        public String getStudent_name() { return student_name; }
        public String getCourse_id() { return course_id; }
        public String getCourse_name() { return course_name; }
        public Double getMarks_percentage() { return marks_percentage; }
    }
}
