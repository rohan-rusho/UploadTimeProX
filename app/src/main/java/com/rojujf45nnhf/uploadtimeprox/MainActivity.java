package com.rojujf45nnhf.uploadtimeprox;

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

    private EditText editTextFileSize, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFileSize = findViewById(R.id.editTextFileSize);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Upload time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateUploadTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateUploadTime() {
        String fileSizeStr = editTextFileSize.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (fileSizeStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter both file size and speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        double fileSizeMB, speedMbps;
        try {
            fileSizeMB = Double.parseDouble(fileSizeStr);
            speedMbps = Double.parseDouble(speedStr);
        } catch (Exception e) {
            Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fileSizeMB <= 0 || speedMbps <= 0) {
            resultText = "File size and speed must be positive numbers.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        double speedMBps = speedMbps / 8.0;
        double uploadTimeSec = fileSizeMB / speedMBps;

        int hours = (int) (uploadTimeSec / 3600);
        int minutes = (int) ((uploadTimeSec % 3600) / 60);
        int seconds = (int) (uploadTimeSec % 60);

        resultText = String.format("Estimated upload time:\n%dh %dm %ds", hours, minutes, seconds);

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("UploadTimeProX Result", resultText);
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
        editTextSpeed.setText("");
        resultText = "";
        textResult.setText("Upload time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}