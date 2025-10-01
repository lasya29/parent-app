package com.example.myapplication;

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

public class AddIndustryUpdates extends AppCompatActivity {

    private TextInputEditText etUpdateTitle, etUpdateContent, etUpdateImageUrl;
    private Button btnAddUpdate;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_industry_updates);

        initializeViews();
        setupClickListeners();

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);
    }

    private void initializeViews() {
        etUpdateTitle = findViewById(R.id.etUpdateTitle);
        etUpdateContent = findViewById(R.id.etUpdateContent);
        etUpdateImageUrl = findViewById(R.id.etUpdateImageUrl);
        btnAddUpdate = findViewById(R.id.btnAddUpdate);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnAddUpdate.setOnClickListener(v -> addIndustryUpdate());
    }

    private void addIndustryUpdate() {
        String title = etUpdateTitle.getText().toString().trim();
        String content = etUpdateContent.getText().toString().trim();
        String imageUrl = etUpdateImageUrl.getText().toString().trim();

        // Validate
        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnAddUpdate.setEnabled(false);

        IndustryUpdate update = new IndustryUpdate(title, content, imageUrl);
        Call<ApiResponse> call = apiService.addIndustryUpdate(update);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAddUpdate.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(AddIndustryUpdates.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        clearFields();
                    } else {
                        Toast.makeText(AddIndustryUpdates.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(AddIndustryUpdates.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAddUpdate.setEnabled(true);
                Toast.makeText(AddIndustryUpdates.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearFields() {
        etUpdateTitle.setText("");
        etUpdateContent.setText("");
        etUpdateImageUrl.setText("");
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
    public static class IndustryUpdate {
        private String title;
        private String content;
        private String image_url;

        public IndustryUpdate(String title, String content, String image_url) {
            this.title = title;
            this.content = content;
            this.image_url = image_url;
        }

        // Getters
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
        @POST("add_industry_update.php")
        Call<ApiResponse> addIndustryUpdate(@Body IndustryUpdate update);
    }
}
