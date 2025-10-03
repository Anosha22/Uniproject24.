package com.example.takehomeassignment;

import static androidx.activity.result.ActivityResultCallerKt.registerForActivityResult;

import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
//import com.google.firebase.database.core.Context;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.util.List;

public class frontAct2 extends AppCompatActivity {
    String reader;

    private static final int REQUEST_PERMISSION = 3000;
    private Uri imageFileUri;
    private ImageView imageView;
    private TextView textViewOutput;

    private TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_front_act2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageView = findViewById(R.id.imageView3);
        textViewOutput = findViewById(R.id.textView2);



        ImageView imageView = findViewById(R.id.imageView3);
        textView = findViewById(R.id.textViewMain);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            reader = extras.getString("reader");
            if (reader.equals("barcode")) {
                imageView.setImageResource(R.drawable.barcode);
                textView.setText("barcode Reader");
            } else if (reader.equals("content")) {
                imageView.setImageResource(R.drawable.content);
                textView.setText("content  Reader");
            } else if (reader.equals("Text")) {
                imageView.setImageResource(R.drawable.text);
                textView.setText("text Reader");
            }
        }
        textView.setText("Get Image from Camera or Gallery");
        textViewOutput.setText("Tap OPEN CAMERA or LOAD IMAGE to get an image for analysis");

    }

    public void openCamera(View view) {
        if (checkPermission() == false)
            return;
        Intent takePhotoIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        imageFileUri =
                getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new
                        ContentValues());
        takePhotoIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageFileUri);
        activityResultLauncher.launch(takePhotoIntent);
    }
    public void loadImage(View view) {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        activityResultLauncher.launch(galleryIntent);
    }

    ActivityResultLauncher<Intent> activityResultLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if (result.getResultCode() == RESULT_OK) {
                                if (result.getData() != null &&
                                        result.getData().getData() != null)
                                    imageFileUri = result.getData().getData();
                                imageView.setImageURI(imageFileUri);
                                // Add code for ML Kit below this line
                                textViewOutput.setText("");
                                InputImage image = null;
                                try {
                                    image = InputImage.fromFilePath(getBaseContext(), imageFileUri);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                if (image != null) {
                                    if ("barcode".equals(reader)) {
                                        processImageFromBarcodeReader(image);
                                    } else if ("content".equals(reader)) {
                                        processImageFromContentReader(image);
                                    } else if ("Text".equals(reader)) {
                                        processImageFromTextReader(image);
                                    }
                                }
                            }
                        }
                    });
    public void processImageFromBarcodeReader(InputImage image) {
        BarcodeScannerOptions options =
                new BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build();
        BarcodeScanner scanner = BarcodeScanning.getClient(options);
        Task<List<Barcode>> result = scanner.process(image)
                .addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                    @Override
                    public void onSuccess(List<Barcode> barcodes) {
                        textViewOutput.append(Html.fromHtml("<font color='navy'><b>Detected barcode:</b></font><br>", Html.FROM_HTML_MODE_LEGACY));
                        String result = "";
                        for (Barcode barcode : barcodes) {
                            result = barcode.getRawValue();
                            textViewOutput.append(result + "\n");
                        }
                        if (result.length() < 2) {
                            textViewOutput.append(" Barcode not found.\n");
                        }
                        TextView textView = findViewById(R.id.textViewMain);
                        textView.setText("Barcode Reader");
                        Button button = findViewById(R.id.cancelBtn);
                        button.setVisibility(View.VISIBLE);

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        textViewOutput.setText("Failed");


                    }
                });
    }

    public void openActivity5(View view) {
        Intent intent = new Intent(frontAct2.this, EditActivity.class);
        intent.putExtra("reader", textView.getText().toString());
        intent.putExtra("result", textViewOutput.getText().toString());
        intent.putExtra("imageUri", imageFileUri.toString());
        startActivity(intent);

    }

//    public void openListView(View view) {
////        TextView textView = findViewById(R.id.textViewEditTitle);
//        Intent intent = new Intent(frontAct2.this, EditActivity.class);
//        intent.putExtra("reader", reader);
////        intent.putExtra("result", textViewOutput.getText().toString());
//        startActivity(intent);
//    }

    public void processImageFromContentReader(InputImage image) {
        ImageLabeler labeler = ImageLabeling.getClient(
                ImageLabelerOptions.DEFAULT_OPTIONS);
        labeler.process(image)
                .addOnSuccessListener(
                        new OnSuccessListener<List<ImageLabel>>() {
                            @Override
                            public void onSuccess(List<ImageLabel> labels) {
                                if (labels.size() == 0) {
                                    textViewOutput.append("Nothing found in the image\n");
                                    return;
                                }
                                textViewOutput.append(Html.fromHtml("<fontcolor='navy'><b>Detected image content:</b></font><br>",Html.FROM_HTML_MODE_LEGACY));
                                int counter = 1;
                                for (ImageLabel label : labels) {
                                    String result = label.getText();
                                    float confidence = label.getConfidence();
                                    textViewOutput.append(" " +
                                            counter + ". " + result +
                                            " (" + String.format("%.1f", confidence * 100.0f) +
                                            "% confidence)\n");
                                    counter++;
                                }
                                TextView textView = findViewById(R.id.textViewMain);
                                textView.setText("Content Reader");
                                Button button = findViewById(R.id.cancelBtn);
                                button.setVisibility(View.VISIBLE);
                            }
                        })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        textViewOutput.setText("Failed");
                    }
                });
    }
    public void processImageFromTextReader(InputImage image) {
        TextRecognizer recognizer =
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        Task<Text> result =
                recognizer.process(image)
                        .addOnSuccessListener(new OnSuccessListener<Text>() {
                            @Override
                            public void onSuccess(Text visionText) {
                                textViewOutput.append(Html.fromHtml("<fontcolor='navy'><b>Detected text:</b></font><br>", Html.FROM_HTML_MODE_LEGACY));
// Task completed successfully
                                String result = visionText.getText();
                                if (result.length() > 1)
                                    textViewOutput.append(" " + result + "\n");
                                else
                                    textViewOutput.append(" No text found.\n");

                                TextView textView = findViewById(R.id.textViewMain);
                                textView.setText("Text Reader");
                                Button button = findViewById(R.id.cancelBtn);
                                button.setVisibility(View.VISIBLE);

                            }
                        })
                        .addOnFailureListener(
                                new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
// Task failed with an exception
                                        textViewOutput.setText("Failed");
                                    }
                                });
    }
    private boolean checkPermission () {
        String permission = android.Manifest.permission.CAMERA;
        boolean grantCamera = ContextCompat.checkSelfPermission(this, permission) ==
                PackageManager.PERMISSION_GRANTED;
        if (!grantCamera) {
            ActivityCompat.requestPermissions(this, new String[]{permission},
                    frontAct2.REQUEST_PERMISSION);
        }
        return grantCamera;
    }

}

