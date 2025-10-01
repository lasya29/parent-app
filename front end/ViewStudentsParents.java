package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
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
import retrofit2.http.GET;
import retrofit2.http.POST;
import java.util.ArrayList;
import java.util.List;

public class ViewStudentsParents extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View tvNoData;
    private StudentsParentsAdapter adapter;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_students_parents);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewStudentsParents);
        progressBar = findViewById(R.id.progressBar);
        tvNoData = findViewById(R.id.tvNoData);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentsParentsAdapter();
        recyclerView.setAdapter(adapter);

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);

        // Load data
        loadStudentsParents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload data when returning from edit screen
        loadStudentsParents();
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

    private void loadStudentsParents() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoData.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        Call<StudentsParentsResponse> call = apiService.getStudentsParents();
        call.enqueue(new Callback<StudentsParentsResponse>() {
            @Override
            public void onResponse(Call<StudentsParentsResponse> call, Response<StudentsParentsResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    StudentsParentsResponse dataResponse = response.body();

                    if ("success".equals(dataResponse.getStatus())) {
                        List<StudentParentData> data = dataResponse.getData();

                        if (data != null && !data.isEmpty()) {
                            adapter.setData(data);
                            recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            tvNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(ViewStudentsParents.this, dataResponse.getMessage(), Toast.LENGTH_LONG).show();
                        tvNoData.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ViewStudentsParents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                    tvNoData.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<StudentsParentsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvNoData.setVisibility(View.VISIBLE);
                Toast.makeText(ViewStudentsParents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteStudent(int studentId, int position) {
        progressBar.setVisibility(View.VISIBLE);

        DeleteRequest deleteRequest = new DeleteRequest(studentId);
        Call<ApiResponse> call = apiService.deleteStudent(deleteRequest);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();

                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(ViewStudentsParents.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        adapter.removeData(position);

                        // Check if no data left
                        if (adapter.getItemCount() == 0) {
                            tvNoData.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(ViewStudentsParents.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(ViewStudentsParents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewStudentsParents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // RecyclerView Adapter
    private class StudentsParentsAdapter extends RecyclerView.Adapter<StudentsParentsAdapter.DataViewHolder> {
        private List<StudentParentData> dataList = new ArrayList<>();

        public void setData(List<StudentParentData> dataList) {
            this.dataList = dataList;
            notifyDataSetChanged();
        }

        public void removeData(int position) {
            dataList.remove(position);
            notifyItemRemoved(position);
        }

        @Override
        public DataViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_student_parent, parent, false);
            return new DataViewHolder(view);
        }

        @Override
        public void onBindViewHolder(DataViewHolder holder, int position) {
            StudentParentData data = dataList.get(position);
            holder.bind(data, position);
        }

        @Override
        public int getItemCount() {
            return dataList.size();
        }

        class DataViewHolder extends RecyclerView.ViewHolder {
            private TextView tvStudentName, tvStudentEmail, tvStudentPhone, tvStudentDOB, tvStudentGender,
                    tvParentName, tvParentEmail, tvParentPhone, tvParentRelationship;
            private Button btnEditStudent, btnDeleteStudent;

            public DataViewHolder(View itemView) {
                super(itemView);
                // Student fields
                tvStudentName = itemView.findViewById(R.id.tvStudentName);
                tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
                tvStudentPhone = itemView.findViewById(R.id.tvStudentPhone);
                tvStudentDOB = itemView.findViewById(R.id.tvStudentDOB);
                tvStudentGender = itemView.findViewById(R.id.tvStudentGender);

                // Parent fields
                tvParentName = itemView.findViewById(R.id.tvParentName);
                tvParentEmail = itemView.findViewById(R.id.tvParentEmail);
                tvParentPhone = itemView.findViewById(R.id.tvParentPhone);
                tvParentRelationship = itemView.findViewById(R.id.tvParentRelationship);

                // Buttons
                btnEditStudent = itemView.findViewById(R.id.btnEditStudent);
                btnDeleteStudent = itemView.findViewById(R.id.btnDeleteStudent);
            }

            public void bind(StudentParentData data, int position) {
                // Bind student data
                tvStudentName.setText(data.getStudent_name());
                tvStudentEmail.setText("📧 " + data.getStudent_email());
                tvStudentPhone.setText("📱 " + data.getStudent_phone());
                tvStudentDOB.setText("📅 " + data.getStudent_dob());
                tvStudentGender.setText("👤 " + data.getStudent_gender().toUpperCase());

                // Bind parent data
                tvParentName.setText(data.getParent_name());
                tvParentEmail.setText("📧 " + data.getParent_email());
                tvParentPhone.setText("📱 " + data.getParent_phone());
                tvParentRelationship.setText("👨‍👩‍👧‍👦 " + data.getParent_relationship());

                // Edit button click listener
                btnEditStudent.setOnClickListener(v -> {
                    Intent intent = new Intent(ViewStudentsParents.this, EditStudentParent.class);
                    intent.putExtra("student_id", data.getStudent_id());
                    intent.putExtra("student_name", data.getStudent_name());
                    intent.putExtra("student_email", data.getStudent_email());
                    intent.putExtra("student_phone", data.getStudent_phone());
                    intent.putExtra("student_dob", data.getStudent_dob());
                    intent.putExtra("student_gender", data.getStudent_gender());
                    intent.putExtra("parent_id", data.getParent_id());
                    intent.putExtra("parent_username", data.getParent_username());
                    intent.putExtra("parent_name", data.getParent_name());
                    intent.putExtra("parent_email", data.getParent_email());
                    intent.putExtra("parent_phone", data.getParent_phone());
                    intent.putExtra("parent_address", data.getParent_address());
                    intent.putExtra("parent_relationship", data.getParent_relationship());
                    startActivity(intent);
                });

                btnDeleteStudent.setOnClickListener(v -> {
                    new AlertDialog.Builder(ViewStudentsParents.this)
                            .setTitle("Delete Student & Parent")
                            .setMessage("Are you sure you want to delete '" + data.getStudent_name() + "' and related parent data?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                deleteStudent(data.getStudent_id(), position);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        }
    }

    // Model Classes
    public static class StudentParentData {
        @SerializedName("student_id")
        private int student_id;
        @SerializedName("student_name")
        private String student_name;
        @SerializedName("student_email")
        private String student_email;
        @SerializedName("student_phone")
        private String student_phone;
        @SerializedName("student_dob")
        private String student_dob;
        @SerializedName("student_gender")
        private String student_gender;
        @SerializedName("parent_id")
        private int parent_id;
        @SerializedName("parent_username")
        private String parent_username;
        @SerializedName("parent_name")
        private String parent_name;
        @SerializedName("parent_email")
        private String parent_email;
        @SerializedName("parent_phone")
        private String parent_phone;
        @SerializedName("parent_address")
        private String parent_address;
        @SerializedName("parent_relationship")
        private String parent_relationship;

        // Getters
        public int getStudent_id() { return student_id; }
        public String getStudent_name() { return student_name; }
        public String getStudent_email() { return student_email; }
        public String getStudent_phone() { return student_phone; }
        public String getStudent_dob() { return student_dob; }
        public String getStudent_gender() { return student_gender; }
        public int getParent_id() { return parent_id; }
        public String getParent_username() { return parent_username; }
        public String getParent_name() { return parent_name; }
        public String getParent_email() { return parent_email; }
        public String getParent_phone() { return parent_phone; }
        public String getParent_address() { return parent_address; }
        public String getParent_relationship() { return parent_relationship; }
    }

    public static class StudentsParentsResponse {
        private String status;
        private String message;
        private List<StudentParentData> data;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<StudentParentData> getData() { return data; }
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    public static class DeleteRequest {
        private int id;

        public DeleteRequest(int id) {
            this.id = id;
        }

        public int getId() { return id; }
    }

    // API Service Interface
    public interface ApiService {
        @GET("view_students_parents.php")
        Call<StudentsParentsResponse> getStudentsParents();

        @POST("delete_student_parent.php")
        Call<ApiResponse> deleteStudent(@Body DeleteRequest deleteRequest);
    }
}
