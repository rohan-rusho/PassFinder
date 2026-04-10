package com.aappultra56projroh.passfinder;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.security.SecureRandom;

public class MainActivity extends AppCompatActivity {

    private EditText editTextLength;
    private Spinner spinnerDifficulty;
    private AppCompatButton btnGenerate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    private static final String DIFFICULTY_NORMAL = "Normal";
    private static final String DIFFICULTY_MEDIUM = "Medium";
    private static final String DIFFICULTY_HARD = "Hard";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextLength = findViewById(R.id.editTextLength);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Generated password will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        // Setup spinner
        String[] levels = {DIFFICULTY_NORMAL, DIFFICULTY_MEDIUM, DIFFICULTY_HARD};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, levels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);

        btnGenerate.setOnClickListener(v -> generatePassword());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void generatePassword() {
        String lengthStr = editTextLength.getText().toString().trim();
        String difficulty = spinnerDifficulty.getSelectedItem() != null
                ? spinnerDifficulty.getSelectedItem().toString().trim()
                : DIFFICULTY_NORMAL;

        if (lengthStr.isEmpty()) {
            Toast.makeText(this, "Enter password length.", Toast.LENGTH_SHORT).show();
            return;
        }

        int length;
        try {
            length = Integer.parseInt(lengthStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid password length.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (length < 4 || length > 50) {
            Toast.makeText(this, "Password length must be 4 to 50.", Toast.LENGTH_SHORT).show();
            return;
        }

        String chars = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String symbols = "!@#$%^&*()-_=+[]{}|;:,.<>?";

        String allowed;
        switch (difficulty.toLowerCase()) {
            case "medium":
                allowed = chars + upper + numbers;
                break;
            case "hard":
                allowed = chars + upper + numbers + symbols;
                break;
            default:
                allowed = chars + numbers;
        }

        resultText = generateRandomPassword(length, allowed);
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private String generateRandomPassword(int length, String allowedChars) {
        StringBuilder password = new StringBuilder();
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < length; i++) {
            int idx = random.nextInt(allowedChars.length());
            password.append(allowedChars.charAt(idx));
        }
        return password.toString();
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PassFinder Result", resultText);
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
        editTextLength.setText("");
        spinnerDifficulty.setSelection(0);
        resultText = "";
        textResult.setText("Generated password will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}