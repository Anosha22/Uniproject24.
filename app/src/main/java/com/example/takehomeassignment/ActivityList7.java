package com.example.takehomeassignment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;

public class ActivityList7 extends AppCompatActivity {
    private String filename;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list7);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView textViewEditTitle = findViewById(R.id.textViewMain);
        TextView textViewOutput = findViewById(R.id.textView2);
        ImageView imageView = findViewById(R.id.imageView3);
        filename = getIntent().getStringExtra("filename"); // Or however you're passing it

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String reader = extras.getString("reader");
            textViewEditTitle.setText(reader);
            String result = extras.getString("result");
            textViewOutput.setText(result);
            Uri uri = Uri.parse(extras.getString("uri"));
            imageView.setImageURI(uri);
        }

    }
    public void deleteButton(View view) {
        if (filename == null || filename.isEmpty()) {
            finish();
            return;
        }

        // Delete from "Storage/filename"
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Storage").child(filename);
        ref.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Also delete "example" from root
                DatabaseReference dbref = FirebaseDatabase.getInstance().getReference();
                dbref.child("example").removeValue();

                // Close the activity
                finish();
            } else {
                // Handle failure (optional)
                Toast.makeText(view.getContext(), "Failed to delete", Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void openActivity5(View view) {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            Intent intent = new Intent(this, EditActivity.class);
            intent.putExtra("reader", extras.getString("reader"));
            intent.putExtra("result", extras.getString("result"));
            intent.putExtra("imageUri", extras.getString("uri")); // 🔄 renamed key
            intent.putExtra("filename", extras.getString("filename")); // 🔄 renamed key
            startActivity(intent);
        }

    }
    public void cancelButton(View view) {
        finish();
    }

}