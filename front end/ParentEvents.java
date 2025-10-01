package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;

public class ParentEvents extends AppCompatActivity {

    private RecyclerView recyclerViewEvents;
    private ProgressBar progressBar;
    private TextView tvNoEvents;
    private CardView cardNoEvents;
    private ImageView btnBack;
    private Spinner spinnerStatus;
    private Button btnSelectDate, btnResetFilters;
    private TextView tvSelectedDate;
    private EventsAdapter adapter;

    private ApiService apiService;
    private String parentId;
    private String selectedDate = "";
    private String selectedStatus = "All";
    private List<Event> allEvents = new ArrayList<>();

    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_events);

        initializeViews();
        setupRecyclerView();
        setupBackButton();
        setupFilters();

        parentId = getIntent().getStringExtra("parent_id");
        apiService = getApiService();

        fetchEvents();
    }

    private void initializeViews() {
        recyclerViewEvents = findViewById(R.id.recyclerViewEvents);
        progressBar = findViewById(R.id.progressBar);
        tvNoEvents = findViewById(R.id.tvNoEvents);
        cardNoEvents = findViewById(R.id.cardNoEvents);
        btnBack = findViewById(R.id.btnBack);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnResetFilters = findViewById(R.id.btnResetFilters);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
    }

    private void setupRecyclerView() {
        recyclerViewEvents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventsAdapter();
        recyclerViewEvents.setAdapter(adapter);
    }

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupFilters() {
        // Setup status spinner
        String[] statusOptions = {"All", "Upcoming", "Finished"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = statusOptions[position];
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Setup date picker button
        btnSelectDate.setOnClickListener(v -> showDatePicker());

        // Setup reset filters button
        btnResetFilters.setOnClickListener(v -> resetFilters());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedDate = selectedYear + "-" + String.format("%02d", selectedMonth + 1) + "-" + String.format("%02d", selectedDay);
                    tvSelectedDate.setText("Selected: " + selectedDate);
                    tvSelectedDate.setVisibility(View.VISIBLE);
                    applyFilters();
                }, year, month, day);

        datePickerDialog.show();
    }

    private void resetFilters() {
        selectedDate = "";
        selectedStatus = "All";
        spinnerStatus.setSelection(0);
        tvSelectedDate.setVisibility(View.GONE);
        applyFilters();
    }

    private void applyFilters() {
        if (allEvents.isEmpty()) return;

        List<Event> filteredEvents = new ArrayList<>();

        for (Event event : allEvents) {
            boolean matchesStatus = selectedStatus.equals("All") ||
                    selectedStatus.toLowerCase().equals(event.getStatus());

            boolean matchesDate = selectedDate.isEmpty() ||
                    selectedDate.equals(event.getEvent_date());

            if (matchesStatus && matchesDate) {
                filteredEvents.add(event);
            }
        }

        if (filteredEvents.isEmpty()) {
            recyclerViewEvents.setVisibility(View.GONE);
            cardNoEvents.setVisibility(View.VISIBLE);
        } else {
            cardNoEvents.setVisibility(View.GONE);
            recyclerViewEvents.setVisibility(View.VISIBLE);
            adapter.setEvents(filteredEvents);
        }
    }

    private void fetchEvents() {
        progressBar.setVisibility(View.VISIBLE);
        cardNoEvents.setVisibility(View.GONE);
        recyclerViewEvents.setVisibility(View.GONE);

        apiService.getEvents().enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse(Call<EventsResponse> call, Response<EventsResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    allEvents = response.body().getEvents();

                    if (allEvents != null && !allEvents.isEmpty()) {
                        applyFilters(); // Apply current filters
                    } else {
                        recyclerViewEvents.setVisibility(View.GONE);
                        cardNoEvents.setVisibility(View.VISIBLE);
                    }
                } else {
                    recyclerViewEvents.setVisibility(View.GONE);
                    cardNoEvents.setVisibility(View.VISIBLE);
                    Toast.makeText(ParentEvents.this, "Failed to load events", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<EventsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerViewEvents.setVisibility(View.GONE);
                cardNoEvents.setVisibility(View.VISIBLE);
                Toast.makeText(ParentEvents.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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

    // Helper method to validate image URLs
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

    // Modern Adapter with Click Handling, Image Loading, and URL Validation
    private static class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventViewHolder> {

        private List<Event> events = new ArrayList<>();

        public void setEvents(List<Event> events) {
            this.events = events;
            notifyDataSetChanged();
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

            holder.tvEventTitle.setText(event.getTitle());
            holder.tvEventDescription.setText(event.getDescription());
            holder.tvEventTime.setText(formatTime(event.getEvent_time()));
            holder.tvEventLocation.setText(event.getLocation());

            // Format and set date for badge
            String[] dateParts = event.getEvent_date().split("-");
            if (dateParts.length == 3) {
                try {
                    holder.tvEventDay.setText(dateParts[2]);
                    String[] months = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN",
                            "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
                    int monthIndex = Integer.parseInt(dateParts[1]) - 1;
                    if (monthIndex >= 0 && monthIndex < months.length) {
                        holder.tvEventMonth.setText(months[monthIndex]);
                    }
                } catch (NumberFormatException e) {
                    holder.tvEventDay.setText("--");
                    holder.tvEventMonth.setText("---");
                }
            }

            // Set status styling
            if ("upcoming".equals(event.getStatus())) {
                holder.tvEventStatus.setText("UPCOMING");
                holder.tvEventStatus.setBackgroundColor(0xFF27ae60);
            } else {
                holder.tvEventStatus.setText("FINISHED");
                holder.tvEventStatus.setBackgroundColor(0xFF95a5a6);
            }

            // Hide admin buttons for parent view
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);

            // Fixed image loading with proper URL validation
            String imageUrl = event.getImage_url();
            if (isValidImageUrl(imageUrl)) {
                holder.ivEventImage.setVisibility(View.VISIBLE);

                Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.placeholder_image)
                                .error(R.drawable.placeholder_image)) // Use placeholder on error
                        .into(holder.ivEventImage);
            } else {
                // Hide image or show placeholder when URL is invalid
                holder.ivEventImage.setVisibility(View.GONE);
                // Alternative: show placeholder instead of hiding
                // holder.ivEventImage.setImageResource(R.drawable.placeholder_image);
            }

            // Add click listener for event details
            holder.itemView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(holder.itemView.getContext(), EventDetailActivity.class);
                    intent.putExtra("event_title", event.getTitle());
                    intent.putExtra("event_description", event.getDescription());
                    intent.putExtra("event_date", event.getEvent_date());
                    intent.putExtra("event_time", event.getEvent_time());
                    intent.putExtra("event_location", event.getLocation());
                    intent.putExtra("event_image_url", event.getImage_url());
                    intent.putExtra("event_status", event.getStatus());
                    holder.itemView.getContext().startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(holder.itemView.getContext(), "Error opening event details", Toast.LENGTH_SHORT).show();
                    android.util.Log.e("EventClick", "Error opening detail: " + e.getMessage());
                }
            });
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        // Helper method to format time
        private String formatTime(String time) {
            if (time != null && time.length() >= 5) {
                String[] parts = time.split(":");
                if (parts.length >= 2) {
                    try {
                        int hour = Integer.parseInt(parts[0]);
                        int minute = Integer.parseInt(parts[1]);
                        String ampm = hour >= 12 ? "PM" : "AM";
                        if (hour > 12) hour -= 12;
                        if (hour == 0) hour = 12;
                        return String.format("%d:%02d %s", hour, minute, ampm);
                    } catch (NumberFormatException e) {
                        return time;
                    }
                }
            }
            return time;
        }

        static class EventViewHolder extends RecyclerView.ViewHolder {
            TextView tvEventTitle, tvEventDescription, tvEventTime, tvEventLocation,
                    tvEventStatus, tvEventDay, tvEventMonth, tvEventDate;
            ImageView ivEventImage;
            Button btnEdit, btnDelete;

            public EventViewHolder(View itemView) {
                super(itemView);
                tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
                tvEventDescription = itemView.findViewById(R.id.tvEventDescription);
                tvEventTime = itemView.findViewById(R.id.tvEventTime);
                tvEventLocation = itemView.findViewById(R.id.tvEventLocation);
                tvEventStatus = itemView.findViewById(R.id.tvEventStatus);
                tvEventDay = itemView.findViewById(R.id.tvEventDay);
                tvEventMonth = itemView.findViewById(R.id.tvEventMonth);
                tvEventDate = itemView.findViewById(R.id.tvEventDate);
                ivEventImage = itemView.findViewById(R.id.ivEventImage);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }

    // API Service interface
    public interface ApiService {
        @GET("get_events.php")
        Call<EventsResponse> getEvents();
    }

    // API response models
    public static class EventsResponse {
        private String status;
        private String message;
        private List<Event> events;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public List<Event> getEvents() { return events; }
    }

    public static class Event {
        private String id;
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

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getEvent_date() { return event_date; }
        public String getEvent_time() { return event_time; }
        public String getLocation() { return location; }
        public String getImage_url() { return image_url; }
        public String getStatus() { return status; }
    }
}
