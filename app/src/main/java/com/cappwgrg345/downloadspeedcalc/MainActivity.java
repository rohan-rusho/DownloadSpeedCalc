package com.cappwgrg345.downloadspeedcalc;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextFileSize, editTextMbps;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFileSize = findViewById(R.id.editTextFileSize);
        editTextMbps = findViewById(R.id.editTextMbps);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDownloadTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDownloadTime() {
        String fileSizeStr = editTextFileSize.getText().toString().trim();
        String mbpsStr = editTextMbps.getText().toString().trim();

        if (fileSizeStr.isEmpty() || mbpsStr.isEmpty()) {
            Toast.makeText(this, "Enter file size and Mbps.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double fileSizeMB = Double.parseDouble(fileSizeStr);
            double mbps = Double.parseDouble(mbpsStr);

            if (fileSizeMB <= 0 || mbps <= 0) {
                resultText = "Values must be positive!";
            } else {
                // 1 MB = 8 Megabits, Download time (seconds) = (fileSizeMB * 8) / mbps
                double downloadTimeSec = (fileSizeMB * 8.0) / mbps;
                int minutes = (int)(downloadTimeSec / 60);
                int seconds = (int)(downloadTimeSec % 60);
                resultText = String.format("Download time: %d min %d sec", minutes, seconds);
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DownloadSpeedCalc Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextFileSize.setText("");
        editTextMbps.setText("");
        resultText = "";
        textResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}