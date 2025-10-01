package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import java.util.Calendar;

public class AddEvents extends AppCompatActivity {

    private TextInputEditText etEventTitle, etEventDescription, etEventDate, etEventTime,
            etEventLocation, etEventImageUrl;
    private Spinner spinnerEventStatus;
    private Button btnAddEvent;
    private ProgressBar progressBar;
    private ApiService apiService;
    private static final String BASE_URL = "http://10.79.86.47/educonnect/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_events);

        initializeViews();
        setupSpinner();
        setupClickListeners();

        // Initialize API service
        apiService = getApiClient().create(ApiService.class);
    }

    private void initializeViews() {
        etEventTitle = findViewById(R.id.etEventTitle);
        etEventDescription = findViewById(R.id.etEventDescription);
        etEventDate = findViewById(R.id.etEventDate);
        etEventTime = findViewById(R.id.etEventTime);
        etEventLocation = findViewById(R.id.etEventLocation);
        etEventImageUrl = findViewById(R.id.etEventImageUrl);
        spinnerEventStatus = findViewById(R.id.spinnerEventStatus);
        btnAddEvent = findViewById(R.id.btnAddEvent);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.event_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEventStatus.setAdapter(statusAdapter);
    }

    private void setupClickListeners() {
        // Date picker
        etEventDate.setOnClickListener(v -> showDatePicker());

        // Time picker
        etEventTime.setOnClickListener(v -> showTimePicker());

        // Add event button
        btnAddEvent.setOnClickListener(v -> addEvent());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedYear + "-" + String.format("%02d", selectedMonth + 1) + "-" + String.format("%02d", selectedDay);
                    etEventDate.setText(date);
                }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    String time = String.format("%02d:%02d:00", selectedHour, selectedMinute);
                    etEventTime.setText(time);
                }, hour, minute, true);

        timePickerDialog.show();
    }

    private void addEvent() {
        String title = etEventTitle.getText().toString().trim();
        String description = etEventDescription.getText().toString().trim();
        String date = etEventDate.getText().toString().trim();
        String time = etEventTime.getText().toString().trim();
        String location = etEventLocation.getText().toString().trim();
        String imageUrl = etEventImageUrl.getText().toString().trim();
        String status = spinnerEventStatus.getSelectedItem().toString().toLowerCase();

        // Validate
        if (title.isEmpty() || description.isEmpty() || date.isEmpty() || time.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnAddEvent.setEnabled(false);

        Event event = new Event(title, description, date, time, location, imageUrl, status);
        Call<ApiResponse> call = apiService.addEvent(event);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnAddEvent.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if ("success".equals(apiResponse.getStatus())) {
                        Toast.makeText(AddEvents.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        clearFields();
                    } else {
                        Toast.makeText(AddEvents.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(AddEvents.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnAddEvent.setEnabled(true);
                Toast.makeText(AddEvents.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearFields() {
        etEventTitle.setText("");
        etEventDescription.setText("");
        etEventDate.setText("");
        etEventTime.setText("");
        etEventLocation.setText("");
        etEventImageUrl.setText("");
        spinnerEventStatus.setSelection(0);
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
    public static class Event {
        private String title;
        private String description;
        private String event_date;
        private String event_time;
        private String location;
        private String image_url;
        private String status;

        public Event(String title, String description, String event_date, String event_time,
                     String location, String image_url, String status) {
            this.title = title;
            this.description = description;
            this.event_date = event_date;
            this.event_time = event_time;
            this.location = location;
            this.image_url = image_url;
            this.status = status;
        }

        // Getters
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getEvent_date() { return event_date; }
        public String getEvent_time() { return event_time; }
        public String getLocation() { return location; }
        public String getImage_url() { return image_url; }
        public String getStatus() { return status; }
    }

    public static class ApiResponse {
        private String status;
        private String message;

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    // API Service Interface
    public interface ApiService {
        @POST("add_event.php")
        Call<ApiResponse> addEvent(@Body Event event);
    }
}
