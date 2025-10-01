package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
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

public class ParentIndustryUpdates extends AppCompatActivity {

    private RecyclerView recyclerViewUpdates;
    private ProgressBar progressBar;
    private CardView cardNoUpdates;
    private ImageView btnBack;
    private UpdatesAdapter adapter;

    private ApiService apiService;

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_industry_updates);

        initializeViews();
        setupRecyclerView();
        setupBackButton();

        apiService = getApiService();
        fetchIndustryUpdates();
    }

    private void initializeViews() {
        recyclerViewUpdates = findViewById(R.id.recyclerViewUpdates);
        progressBar = findViewById(R.id.progressBar);
        cardNoUpdates = findViewById(R.id.cardNoUpdates);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        recyclerViewUpdates.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UpdatesAdapter();
        recyclerViewUpdates.setAdapter(adapter);
    }

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void fetchIndustryUpdates() {
        progressBar.setVisibility(View.VISIBLE);
        cardNoUpdates.setVisibility(View.GONE);
        recyclerViewUpdates.setVisibility(View.GONE);

        apiService.getIndustryUpdates().enqueue(new Callback<IndustryUpdatesResponse>() {
            @Override
            public void onResponse(Call<IndustryUpdatesResponse> call, Response<IndustryUpdatesResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<IndustryUpdate> updates = response.body().getUpdates();

                    if (updates != null && !updates.isEmpty()) {
                        cardNoUpdates.setVisibility(View.GONE);
                        recyclerViewUpdates.setVisibility(View.VISIBLE);
                        adapter.setUpdates(updates);
                    } else {
                        recyclerViewUpdates.setVisibility(View.GONE);
                        cardNoUpdates.setVisibility(View.VISIBLE);
                    }
                } else {
                    recyclerViewUpdates.setVisibility(View.GONE);
                    cardNoUpdates.setVisibility(View.VISIBLE);
                    Toast.makeText(ParentIndustryUpdates.this, "Failed to load updates", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<IndustryUpdatesResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerViewUpdates.setVisibility(View.GONE);
                cardNoUpdates.setVisibility(View.VISIBLE);
                Toast.makeText(ParentIndustryUpdates.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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

    // Helper method to validate image URLs (same as in ParentEvents)
    private static boolean isValidImageUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        // Check if it's a single character (like "b" which caused the error)
        if (url.trim().length() == 1) {
            return false;
        }

        // Check if it starts with http/https for web URLs
        String trimmedUrl = url.trim().toLowerCase();
        if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            return true;
        }

        // Check if it's a valid file path
        if (trimmedUrl.startsWith("file://") || trimmedUrl.startsWith("/")) {
            return true;
        }

        // Additional checks for common image extensions
        if (trimmedUrl.endsWith(".jpg") || trimmedUrl.endsWith(".jpeg") ||
                trimmedUrl.endsWith(".png") || trimmedUrl.endsWith(".gif") ||
                trimmedUrl.endsWith(".webp")) {
            return true;
        }

        return false;
    }

    // Modern RecyclerView Adapter with Image Loading and Click Handling
    private static class UpdatesAdapter extends RecyclerView.Adapter<UpdatesAdapter.UpdateViewHolder> {

        private List<IndustryUpdate> updates = new ArrayList<>();

        public void setUpdates(List<IndustryUpdate> updates) {
            this.updates = updates;
            notifyDataSetChanged();
        }

        @Override
        public UpdateViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_industry_update, parent, false);
            return new UpdateViewHolder(view);
        }

        @Override
        public void onBindViewHolder(UpdateViewHolder holder, int position) {
            IndustryUpdate update = updates.get(position);

            // Bind data to your existing item_industry_update.xml views
            holder.tvUpdateTitle.setText(update.getTitle());
            holder.tvUpdateContent.setText(update.getContent());
            holder.tvUpdateDate.setText("Published: " + formatDate(update.getCreated_at()));

            // Hide admin buttons for parent view
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);

            // Fixed image loading with proper URL validation
            String imageUrl = update.getImage_url();
            if (isValidImageUrl(imageUrl)) {
                holder.ivUpdateImage.setVisibility(View.VISIBLE);

                // Use Glide to load the image
                Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.placeholder_image)
                                .error(R.drawable.placeholder_image))
                        .into(holder.ivUpdateImage);
            } else {
                // Hide image when URL is invalid
                holder.ivUpdateImage.setVisibility(View.GONE);
                // Alternative: show placeholder instead of hiding
                // holder.ivUpdateImage.setImageResource(R.drawable.placeholder_image);
            }

            // Add click listener for update details (optional)
            holder.itemView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(holder.itemView.getContext(), IndustryUpdateDetailActivity.class);
                    intent.putExtra("update_title", update.getTitle());
                    intent.putExtra("update_content", update.getContent());
                    intent.putExtra("update_date", update.getCreated_at());
                    intent.putExtra("update_image_url", update.getImage_url());
                    holder.itemView.getContext().startActivity(intent);
                } catch (Exception e) {
                    // If detail activity doesn't exist, just show a toast
                    Toast.makeText(holder.itemView.getContext(), "Opening: " + update.getTitle(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            return updates.size();
        }

        private String formatDate(String createdAt) {
            if (createdAt != null && createdAt.length() >= 10) {
                String[] parts = createdAt.split("-");
                if (parts.length >= 3) {
                    try {
                        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                        int month = Integer.parseInt(parts[1]) - 1;
                        if (month >= 0 && month < months.length) {
                            return parts[2] + " " + months[month] + " " + parts[0];
                        }
                    } catch (NumberFormatException e) {
                        return createdAt.substring(0, 10);
                    }
                }
                return createdAt.substring(0, 10);
            }
            return "Recent";
        }

        static class UpdateViewHolder extends RecyclerView.ViewHolder {
            TextView tvUpdateTitle, tvUpdateContent, tvUpdateDate;
            ImageView ivUpdateImage;
            Button btnEdit, btnDelete;

            public UpdateViewHolder(View itemView) {
                super(itemView);
                tvUpdateTitle = itemView.findViewById(R.id.tvUpdateTitle);
                tvUpdateContent = itemView.findViewById(R.id.tvUpdateContent);
                tvUpdateDate = itemView.findViewById(R.id.tvUpdateDate);
                ivUpdateImage = itemView.findViewById(R.id.ivUpdateImage);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }

    // API Service interface
    public interface ApiService {
        @GET("get_industry_updates.php")
        Call<IndustryUpdatesResponse> getIndustryUpdates();
    }

    // API response models
    public static class IndustryUpdatesResponse {
        private String status;
        private String message;
        private List<IndustryUpdate> updates;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<IndustryUpdate> getUpdates() { return updates; }
    }

    public static class IndustryUpdate {
        private String id;
        private String title;
        private String content;
        @SerializedName("image_url")
        private String image_url;
        @SerializedName("created_at")
        private String created_at;
        @SerializedName("updated_at")
        private String updated_at;

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getContent() { return content; }
        public String getImage_url() { return image_url; }
        public String getCreated_at() { return created_at; }
        public String getUpdated_at() { return updated_at; }
    }
}
