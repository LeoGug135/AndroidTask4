package com.example.androidtask4;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class PhotoPickerActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView placeholder;
    private Button btnPick;

    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_photo_picker);
        SystemBarInsets.apply(findViewById(R.id.photoPickerRoot));
        setTitle("实验一：图片选择");

        imageView = findViewById(R.id.imageView);
        placeholder = findViewById(R.id.placeholder);
        btnPick = findViewById(R.id.btnPick);

        pickMedia = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        imageView.setImageURI(uri);
                        placeholder.setVisibility(View.GONE);
                        btnPick.setText("重新选择");
                    } else {
                        Toast.makeText(this, "未选择图片", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnPick.setOnClickListener(v -> {
            PickVisualMediaRequest request =
                    new PickVisualMediaRequest.Builder()
                            .setMediaType(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE
                            )
                            .build();
            pickMedia.launch(request);
        });
    }
}
