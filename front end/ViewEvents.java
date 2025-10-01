package com.example.myapplication;

import android.annotation.SuppressLint;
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

public class ViewEvents extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View tvNoEvents;
    private EventsAdapter adapter;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_events);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewEvents);
        progressBar = findViewById(R.id.progressBar);
        tvNoEvents = findViewById(R.id.tvNoEvents);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventsAdapter();
        recyclerView.setAdapter(adapter);

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);

        // Load events
        loadEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload events when returning from edit screen
        loadEvents();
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

    private void loadEvents() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoEvents.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        Call<EventResponse> call = apiService.getEvents();
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(Call<EventResponse> call, Response<EventResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    EventResponse eventResponse = response.body();

                    if ("success".equals(eventResponse.getStatus())) {
                        List<Event> events = eventResponse.getEvents();

                        if (events != null && !events.isEmpty()) {
                            adapter.setEvents(events);
                            recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            tvNoEvents.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(ViewEvents.this, eventResponse.getMessage(), Toast.LENGTH_LONG).show();
                        tvNoEvents.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(ViewEvents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                    tvNoEvents.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvNoEvents.setVisibility(View.VISIBLE);
                Toast.makeText(ViewEvents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteEvent(int eventId, int position) {
        progressBar.setVisibility(View.VISIBLE);

        DeleteRequest deleteRequest = new DeleteRequest(eventId);
        Call<ApiResponse> call = apiService.deleteEvent(deleteRequest);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();

                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(ViewEvents.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        adapter.removeEvent(position);

                        // Check if no events left
                        if (adapter.getItemCount() == 0) {
                            tvNoEvents.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(ViewEvents.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(ViewEvents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewEvents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // RecyclerView Adapter
    private class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventViewHolder> {
        private List<Event> events = new ArrayList<>();

        public void setEvents(List<Event> events) {
            this.events = events;
            notifyDataSetChanged();
        }

        public void removeEvent(int position) {
            events.remove(position);
            notifyItemRemoved(position);
        }

        @Override
        public EventViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_event, parent, false);
            return new EventViewHolder(view);
        }

        @Override
        public void onBindViewHolder(EventViewHolder holder, int position) {
            Event event = events.get(position);
            holder.bind(event, position);
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        class EventViewHolder extends RecyclerView.ViewHolder {
            private TextView tvEventTitle, tvEventDescription, tvEventDate, tvEventTime,
                    tvEventLocation, tvEventStatus;
            private ImageView ivEventImage;
            private Button btnEdit, btnDelete; // ✅ Added btnEdit

            public EventViewHolder(View itemView) {
                super(itemView);
                tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
                tvEventDescription = itemView.findViewById(R.id.tvEventDescription);
                tvEventDate = itemView.findViewById(R.id.tvEventDate);
                tvEventTime = itemView.findViewById(R.id.tvEventTime);
                tvEventLocation = itemView.findViewById(R.id.tvEventLocation);
                tvEventStatus = itemView.findViewById(R.id.tvEventStatus);
                ivEventImage = itemView.findViewById(R.id.ivEventImage);
                btnEdit = itemView.findViewById(R.id.btnEdit); // ✅ Initialize Edit button
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }

            public void bind(Event event, int position) {
                tvEventTitle.setText(event.getTitle());
                tvEventDescription.setText(event.getDescription() == null || event.getDescription().isEmpty() ? "No description" : event.getDescription());
                tvEventDate.setText("📅 " + (event.getEvent_date() != null ? event.getEvent_date() : "N/A"));
                tvEventTime.setText("🕐 " + (event.getEvent_time() != null ? event.getEvent_time() : "N/A"));
                tvEventLocation.setText("📍 " + (event.getLocation() != null ? event.getLocation() : "N/A"));

                // Set status with appropriate styling
                String status = event.getStatus() != null ? event.getStatus() : "unknown";
                tvEventStatus.setText(status.toUpperCase());
                if ("upcoming".equals(status.toLowerCase())) {
                    tvEventStatus.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
                } else {
                    tvEventStatus.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                }

                // Load event image using Glide
                String imageUrl = event.getImage_url();
                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    ivEventImage.setVisibility(View.VISIBLE);

                    Glide.with(ViewEvents.this)
                            .load(imageUrl)
                            .apply(new RequestOptions()
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                                    .transform(new RoundedCorners(16)))
                            .into(ivEventImage);
                } else {
                    ivEventImage.setVisibility(View.GONE);
                }

                // ✅ Edit button click listener
                btnEdit.setOnClickListener(v -> {
                    Intent intent = new Intent(ViewEvents.this, EditEvent.class);
                    intent.putExtra("event_id", event.getId());
                    intent.putExtra("event_title", event.getTitle());
                    intent.putExtra("event_description", event.getDescription());
                    intent.putExtra("event_date", event.getEvent_date());
                    intent.putExtra("event_time", event.getEvent_time());
                    intent.putExtra("event_location", event.getLocation());
                    intent.putExtra("event_image_url", event.getImage_url());
                    intent.putExtra("event_status", event.getStatus());
                    startActivity(intent);
                });

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(ViewEvents.this)
                            .setTitle("Delete Event")
                            .setMessage("Are you sure you want to delete '" + event.getTitle() + "'?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                deleteEvent(event.getId(), position);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        }
    }

    // Model Classes
    public static class Event {
        private int id;
        private String title;
        private String description;
        @SerializedName("event_date")
        private String event_date;
        @SerializedName("event_time")
        private String event_time;
        private String location;
        @SerializedName("image_url")
        private String image_url;
        private String status;

        // Getters
        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getEvent_date() { return event_date; }
        public String getEvent_time() { return event_time; }
        public String getLocation() { return location; }
        public String getImage_url() { return image_url; }
        public String getStatus() { return status; }
    }

    public static class EventResponse {
        private String status;
        private String message;
        private List<Event> events;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<Event> getEvents() { return events; }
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
        @GET("view_events.php")
        Call<EventResponse> getEvents();

        @POST("delete_event.php")
        Call<ApiResponse> deleteEvent(@Body DeleteRequest deleteRequest);
    }
}
