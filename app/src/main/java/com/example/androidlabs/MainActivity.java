package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    private ImageView catImage;
    private ProgressBar progressBar;
    private CatImages task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImage = findViewById(R.id.catImage);
        progressBar = findViewById(R.id.progressBar);

        task = new CatImages();
        task.execute("https://cataas.com/cat?json=true");
    }

    private class CatImages
            extends AsyncTask<String, Integer, String> {

        private Bitmap bitmap;

        @Override
        protected String doInBackground(String... urls) {

            while (!isCancelled()) {
                try {
                    URLConnection connection =
                            new URL(urls[0]).openConnection();

                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);

                    String json;

                    try (Scanner scanner = new Scanner(
                            connection.getInputStream(), "UTF-8")) {

                        scanner.useDelimiter("\\A");
                        json = scanner.next();
                    }

                    JSONObject cat = new JSONObject(json);

                    String id = cat.getString("id");
                    String imageUrl = cat.getString("url");

                    File file = new File(getFilesDir(), id);

                    // Check local storage before downloading.
                    if (file.exists()) {
                        bitmap = BitmapFactory.decodeFile(
                                file.getAbsolutePath());

                        Log.d("Lab6", "Loaded from storage: " + id);
                    } else {
                        URLConnection imageConnection =
                                new URL(imageUrl).openConnection();

                        imageConnection.setConnectTimeout(10000);
                        imageConnection.setReadTimeout(10000);

                        try (InputStream input =
                                     imageConnection.getInputStream()) {

                            bitmap = BitmapFactory.decodeStream(input);
                        }

                        if (bitmap != null) {
                            try (FileOutputStream output =
                                         new FileOutputStream(file)) {

                                bitmap.compress(
                                        Bitmap.CompressFormat.PNG,
                                        100, output);
                            }

                            Log.d("Lab6", "Downloaded: " + id);
                        }
                    }

                    if (bitmap == null) {
                        file.delete();
                        Thread.sleep(1000);
                        continue;
                    }

                    // Display the image and update the timer.
                    for (int i = 0; i <= 100
                            && !isCancelled(); i++) {

                        publishProgress(i);
                        Thread.sleep(50);
                    }

                } catch (InterruptedException e) {
                    break;

                } catch (Exception e) {
                    Log.e("Lab6", "Image retrieval failed", e);

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException interrupted) {
                        break;
                    }
                }
            }

            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progressBar.setProgress(values[0]);

            if (values[0] == 0) {
                catImage.setImageBitmap(bitmap);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (task != null) {
            task.cancel(true);
        }

        super.onDestroy();
    }
}
