package com.example.scanningapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPassword extends AppCompatActivity {
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        
        auth = FirebaseAuth.getInstance();

        View btn = findViewById(R.id.btnSendReset);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                EditText et = findViewById(R.id.etForgotEmail);
                String email = (et != null) ? et.getText().toString().trim() : "";
                
                if (!email.isEmpty() && auth != null) {
                    auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                        Toast.makeText(this, "Check your email", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    // Redirect back to login anyway if empty or error
                    finish();
                }
            });
        }

        View back = findViewById(R.id.tvBackToLogin);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
    }
}