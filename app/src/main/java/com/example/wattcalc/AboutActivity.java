package com.example.wattcalc;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private static final String GITHUB_URL = "https://github.com/ajmlhakim10/WattCalc";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView textGithubLink =
                findViewById(R.id.textGithubLink);

        Button buttonBack =
                findViewById(R.id.buttonBackAbout);

        textGithubLink.setOnClickListener(v -> {

            if (GITHUB_URL.isEmpty()) {
                Toast.makeText(this,
                        "GitHub repository link not added yet",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(GITHUB_URL));

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this,
                        "No browser available",
                        Toast.LENGTH_SHORT).show();
            }
        });

        buttonBack.setOnClickListener(v -> finish());
    }
}
