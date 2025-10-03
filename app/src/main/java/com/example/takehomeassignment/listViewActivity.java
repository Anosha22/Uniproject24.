package com.example.takehomeassignment;

import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class listViewActivity extends AppCompatActivity {
    String reader = "No reader available";
    String result = "No result available";
    String filename;
    Uri uri = Uri.EMPTY;
    List<MLKITresult> mlKitResults = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_view);

        ListView listView = findViewById(R.id.listView);
        MLKitAdapter adapter = new MLKitAdapter(listViewActivity.this, R.layout.list_item, mlKitResults);
        listView.setAdapter(adapter);

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Storage");

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                mlKitResults.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    String filename = data.child("filename").getValue(String.class);
                    String reader = data.child("reader").getValue(String.class);
                    String result = data.child("result").getValue(String.class);

                    try {
                        Uri imageUri = loadImageFromGallery(filename + ".png");
                        if (imageUri != null) {
                            MLKITresult res = new MLKITresult(reader, result, imageUri);
                            mlKitResults.add(res);
                        }
                    } catch (IOException e) {
                        e.printStackTrace(); // or log it
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle error
            }
        });
        listView.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int
                            position, long id) {
                        MLKITresult res = mlKitResults.get(position);
                        Intent intent = new Intent(view.getContext(),
                                ActivityList7.class);
                        intent.putExtra("reader", res.getReader());
                        intent.putExtra("result", res.getResult());
                        intent.putExtra("uri", res.getImageUri().toString());
                        startActivity(intent);
                    }
                });
    }


    private Uri loadImageFromGallery(String filename) throws IOException {
        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME};
        String selection = MediaStore.Images.Media.DISPLAY_NAME + "=?";
        String[] selectionArgs = {filename};
        try (Cursor cursor = getContentResolver().query(uri, projection,
                selection, selectionArgs, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                long imageId = cursor.getLong(idColumn);
                Uri imageUri = ContentUris.withAppendedId(uri, imageId);
                return imageUri;
            }
        }
        return null;
    }
}