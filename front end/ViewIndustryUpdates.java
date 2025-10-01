package com.example.myapplication;

import android.app.AlertDialog;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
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

public class ViewIndustryUpdates extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View tvNoUpdates;
    private UpdatesAdapter adapter;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_industry_updates);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewUpdates);
        progressBar = findViewById(R.id.progressBar);
        tvNoUpdates = findViewById(R.id.tvNoUpdates);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UpdatesAdapter();
        recyclerView.setAdapter(adapter);

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);

        // Load updates
        loadIndustryUpdates();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload updates when returning from edit screen
        loadIndustryUpdates();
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

    private void loadIndustryUpdates() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoUpdates.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        Call<UpdateResponse> call = apiService.getIndustryUpdates();
        call.enqueue(new Callback<UpdateResponse>() {
            @Override
            public void onResponse(Call<UpdateResponse> call, Response<UpdateResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    UpdateResponse updateResponse = response.body();

                    if ("success".equals(updateResponse.getStatus())) {
                        List<IndustryUpdate> updates = updateResponse.getUpdates();

                        if (updates != null && !updates.isEmpty()) {
                            adapter.setUpdates(updates);
                            recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            tvNoUpdates.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(ViewIndustryUpdates.this, updateResponse.getMessage(), Toast.LENGTH_LONG).show();
                        tvNoUpdates.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ViewIndustryUpdates.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                    tvNoUpdates.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<UpdateResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvNoUpdates.setVisibility(View.VISIBLE);
                Toast.makeText(ViewIndustryUpdates.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteUpdate(int updateId, int position) {
        progressBar.setVisibility(View.VISIBLE);

        DeleteRequest deleteRequest = new DeleteRequest(updateId);
        Call<ApiResponse> call = apiService.deleteIndustryUpdate(deleteRequest);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();

                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(ViewIndustryUpdates.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        adapter.removeUpdate(position);

                        // Check if no updates left
                        if (adapter.getItemCount() == 0) {
                            tvNoUpdates.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(ViewIndustryUpdates.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(ViewIndustryUpdates.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewIndustryUpdates.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // RecyclerView Adapter
    private class UpdatesAdapter extends RecyclerView.Adapter<UpdatesAdapter.UpdateViewHolder> {
        private List<IndustryUpdate> updates = new ArrayList<>();

        public void setUpdates(List<IndustryUpdate> updates) {
            this.updates = updates;
            notifyDataSetChanged();
        }

        public void removeUpdate(int position) {
            updates.remove(position);
            notifyItemRemoved(position);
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
            holder.bind(update, position);
        }

        @Override
        public int getItemCount() {
            return updates.size();
        }

        class UpdateViewHolder extends RecyclerView.ViewHolder {
            private TextView tvUpdateTitle, tvUpdateContent, tvUpdateDate;
            private ImageView ivUpdateImage;
            private Button btnEdit, btnDelete;

            public UpdateViewHolder(View itemView) {
                super(itemView);
                tvUpdateTitle = itemView.findViewById(R.id.tvUpdateTitle);
                tvUpdateContent = itemView.findViewById(R.id.tvUpdateContent);
                tvUpdateDate = itemView.findViewById(R.id.tvUpdateDate);
                ivUpdateImage = itemView.findViewById(R.id.ivUpdateImage);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }

            public void bind(IndustryUpdate update, int position) {
                tvUpdateTitle.setText(update.getTitle());
                tvUpdateContent.setText(update.getContent());
                tvUpdateDate.setText((update.getCreated_at() != null ? update.getCreated_at() : "N/A"));

                // Load update image using Glide
                String imageUrl = update.getImage_url();
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    ivUpdateImage.setVisibility(View.VISIBLE);

                    Glide.with(ViewIndustryUpdates.this)
                            .load(imageUrl)
                            .apply(new RequestOptions()
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                                    .transform(new RoundedCorners(16)))
                            .into(ivUpdateImage);
                } else {
                    ivUpdateImage.setVisibility(View.GONE);
                }

                // Edit button click listener
                btnEdit.setOnClickListener(v -> {
                    Intent intent = new Intent(ViewIndustryUpdates.this, EditIndustryUpdate.class);
                    intent.putExtra("update_id", update.getId());
                    intent.putExtra("update_title", update.getTitle());
                    intent.putExtra("update_content", update.getContent());
                    intent.putExtra("update_image_url", update.getImage_url());
                    startActivity(intent);
                });

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(ViewIndustryUpdates.this)
                            .setTitle("Delete Industry Update")
                            .setMessage("Are you sure you want to delete '" + update.getTitle() + "'?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                deleteUpdate(update.getId(), position);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        }
    }

    // Model Classes
    public static class IndustryUpdate {
        private int id;
        private String title;
        private String content;
        @SerializedName("image_url")
        private String image_url;
        @SerializedName("created_at")
        private String created_at;

        // Getters
        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getContent() { return content; }
        public String getImage_url() { return image_url; }
        public String getCreated_at() { return created_at; }
    }

    public static class UpdateResponse {
        private String status;
        private String message;
        private List<IndustryUpdate> updates;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<IndustryUpdate> getUpdates() { return updates; }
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
        @GET("view_industry_updates.php")
        Call<UpdateResponse> getIndustryUpdates();

        @POST("delete_industry_update.php")
        Call<ApiResponse> deleteIndustryUpdate(@Body DeleteRequest deleteRequest);
    }
}
