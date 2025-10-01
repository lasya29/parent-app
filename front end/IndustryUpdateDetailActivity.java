package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

public class IndustryUpdateDetailActivity extends AppCompatActivity {

    private ImageView ivUpdateImage, btnBack;
    private TextView tvUpdateTitle, tvUpdateContent, tvUpdateDate, tvUpdateCategory;

    private static final String TAG = "IndustryUpdateDetail";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_industry_update_detail);

        try {
            initializeViews();
            setupBackButton();
            loadUpdateDetails();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            finish();
        }
    }

    private void initializeViews() {
        ivUpdateImage = findViewById(R.id.ivUpdateImage);
        btnBack = findViewById(R.id.btnBack);
        tvUpdateTitle = findViewById(R.id.tvUpdateTitle);
        tvUpdateContent = findViewById(R.id.tvUpdateContent);
        tvUpdateDate = findViewById(R.id.tvUpdateDate);
        tvUpdateCategory = findViewById(R.id.tvUpdateCategory);

        // Check if views are null and log which ones are missing
        if (ivUpdateImage == null) Log.e(TAG, "ivUpdateImage is null");
        if (btnBack == null) Log.e(TAG, "btnBack is null");
        if (tvUpdateTitle == null) Log.e(TAG, "tvUpdateTitle is null");
        if (tvUpdateContent == null) Log.e(TAG, "tvUpdateContent is null");
        if (tvUpdateDate == null) Log.e(TAG, "tvUpdateDate is null");
        if (tvUpdateCategory == null) Log.e(TAG, "tvUpdateCategory is null");
    }

    private void setupBackButton() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadUpdateDetails() {
        // Get update data from intent
        String title = getIntent().getStringExtra("update_title");
        String content = getIntent().getStringExtra("update_content");
        String date = getIntent().getStringExtra("update_date");
        String imageUrl = getIntent().getStringExtra("update_image_url");

        // Set data to views with null checks
        if (title != null && tvUpdateTitle != null) {
            tvUpdateTitle.setText(title);
        }

        if (content != null && tvUpdateContent != null) {
            tvUpdateContent.setText(content);
        }

        if (date != null && tvUpdateDate != null) {
            tvUpdateDate.setText("Published: " + formatDate(date));
        }

        // Set category based on title
        if (tvUpdateCategory != null) {
            tvUpdateCategory.setText(getCategory(title));
        }

        // Load image with validation
        if (ivUpdateImage != null && isValidImageUrl(imageUrl)) {
            Glide.with(this)
                    .load(imageUrl)
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.placeholder_image)
                            .error(R.drawable.placeholder_image))
                    .into(ivUpdateImage);
        } else if (ivUpdateImage != null) {
            ivUpdateImage.setImageResource(R.drawable.placeholder_image);
        }
    }

    private String formatDate(String date) {
        if (date != null && date.length() >= 10) {
            String[] parts = date.split("-");
            if (parts.length == 3) {
                String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                try {
                    int month = Integer.parseInt(parts[1]) - 1;
                    if (month >= 0 && month < months.length) {
                        return parts[2] + " " + months[month] + " " + parts[0];
                    }
                } catch (NumberFormatException e) {
                    return date.substring(0, 10);
                }
            }
        }
        return date != null ? date : "Recent";
    }

    private String getCategory(String title) {
        if (title == null) return "Industry News";

        String lowerTitle = title.toLowerCase();
        if (lowerTitle.contains("ai") || lowerTitle.contains("artificial intelligence")) {
            return "AI & Technology";
        } else if (lowerTitle.contains("internship") || lowerTitle.contains("job")) {
            return "Career Opportunities";
        } else if (lowerTitle.contains("education") || lowerTitle.contains("learning")) {
            return "Education";
        } else if (lowerTitle.contains("startup") || lowerTitle.contains("business")) {
            return "Business";
        } else {
            return "Industry News";
        }
    }

    private boolean isValidImageUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        if (url.trim().length() == 1) {
            return false;
        }

        String trimmedUrl = url.trim().toLowerCase();
        if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            return true;
        }

        if (trimmedUrl.startsWith("file://") || trimmedUrl.startsWith("/")) {
            return true;
        }

        if (trimmedUrl.endsWith(".jpg") || trimmedUrl.endsWith(".jpeg") ||
                trimmedUrl.endsWith(".png") || trimmedUrl.endsWith(".gif") ||
                trimmedUrl.endsWith(".webp")) {
            return true;
        }

        return false;
    }
}
