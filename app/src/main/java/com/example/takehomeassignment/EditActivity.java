package com.example.takehomeassignment;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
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

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;

public class EditActivity extends AppCompatActivity {
    String reader;
    String result;
    Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            reader = extras.getString("reader");
            EditText editText = findViewById(R.id.textViewEditTitle);
            editText.setText(reader);

            result = extras.getString("result");
            EditText resultText = findViewById(R.id.textViewOutput);
            resultText.setText(result);

            String imageUriString = extras.getString("imageUri");
            if (imageUriString != null) {
                imageUri = Uri.parse(imageUriString);
                ImageView imageView = findViewById(R.id.imageViewEdit);
                imageView.setImageURI(imageUri);
            }

        }

    }

    public void SaveList(View view) {
        EditText editText = findViewById(R.id.textViewEditTitle);
        TextView resultText = findViewById(R.id.textViewOutput);

        String updatedReader = editText.getText().toString();
        String updatedResult = resultText.getText().toString();

        DatabaseReference dbref = FirebaseDatabase.getInstance().getReference("Storage");
        String currentDateTime = LocalDateTime.now().toString();
        String key = currentDateTime.replaceAll("\\D+", "");

        Bitmap bitmap = getBitmapFromUri(imageUri);
        saveImageToGallery(bitmap, key, EditActivity.this);

        dbref.child(key).child("reader").setValue(updatedReader);
        dbref.child(key).child("result").setValue(updatedResult);
        dbref.child(key).child("filename").setValue(key);

        Toast.makeText(EditActivity.this, "Saved updated entry!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(EditActivity.this, listViewActivity.class);
        intent.putExtra("reader", updatedReader);
        intent.putExtra("result", updatedResult);
        intent.putExtra("imageURI", imageUri.toString());
        startActivity(intent);

    }

    private void saveImageToGallery(Bitmap bitmap, String fileName, Context
            context) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES);
        Uri imageUri =
                context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        try {
            OutputStream outputStream =
                    context.getContentResolver().openOutputStream(imageUri);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.flush();
            outputStream.close();
            Log.d("SAVE_GALLERY", "Image saved to gallery: " +
                    imageUri.toString());
        } catch (IOException e) {
            Log.e("SAVE_GALLERY", "Error saving image", e);
        }
    }
    private Bitmap getBitmapFromUri(Uri uri) {
        try {
            ImageDecoder.Source source =
                    ImageDecoder.createSource(getContentResolver(), uri);
            Bitmap bitmap = ImageDecoder.decodeBitmap(source);
            return bitmap;
        } catch (IOException e) {
            Log.e("URI_TO_BITMAP", "Failed to load image", e);
            return null;
        }
    }

}