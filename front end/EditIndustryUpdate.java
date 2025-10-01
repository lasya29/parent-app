package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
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

public class EditIndustryUpdate extends AppCompatActivity {

    private TextInputEditText etUpdateTitle, etUpdateContent, etUpdateImageUrl;
    private Button btnUpdateIndustry;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    private int updateId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_industry_update);

        initializeViews();
        setupClickListeners();
        loadUpdateData();

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);
    }

    private void initializeViews() {
        etUpdateTitle = findViewById(R.id.etUpdateTitle);
        etUpdateContent = findViewById(R.id.etUpdateContent);
        etUpdateImageUrl = findViewById(R.id.etUpdateImageUrl);
        btnUpdateIndustry = findViewById(R.id.btnUpdateIndustry);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnUpdateIndustry.setOnClickListener(v -> updateIndustryUpdate());
    }

    private void loadUpdateData() {
        // Get data from intent
        Intent intent = getIntent();
        updateId = intent.getIntExtra("update_id", -1);
        String title = intent.getStringExtra("update_title");
        String content = intent.getStringExtra("update_content");
        String imageUrl = intent.getStringExtra("update_image_url");

        if (updateId == -1) {
            Toast.makeText(this, "Error: Invalid update data", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Populate fields
        etUpdateTitle.setText(title);
        etUpdateContent.setText(content);
        etUpdateImageUrl.setText(imageUrl != null ? imageUrl : "");
    }

    private void updateIndustryUpdate() {
        String title = etUpdateTitle.getText().toString().trim();
        String content = etUpdateContent.getText().toString().trim();
        String imageUrl = etUpdateImageUrl.getText().toString().trim();

        // Validate
        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpdateIndustry.setEnabled(false);

        UpdateRequest updateRequest = new UpdateRequest(updateId, title, content, imageUrl);
        Call<ApiResponse> call = apiService.updateIndustryUpdate(updateRequest);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnUpdateIndustry.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(EditIndustryUpdate.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        finish(); // Go back to previous activity
                    } else {
                        Toast.makeText(EditIndustryUpdate.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(EditIndustryUpdate.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnUpdateIndustry.setEnabled(true);
                Toast.makeText(EditIndustryUpdate.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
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
    public static class UpdateRequest {
        private int id;
        private String title;
        private String content;
        private String image_url;

        public UpdateRequest(int id, String title, String content, String image_url) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.image_url = image_url;
        }

        // Getters
        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getContent() { return content; }
        public String getImage_url() { return image_url; }
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    // API Service Interface
    public interface ApiService {
        @POST("edit_industry_update.php")
        Call<ApiResponse> updateIndustryUpdate(@Body UpdateRequest updateRequest);
    }
}
