package com.example.scanningapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    Button b1;
    TextView t1;
    FirebaseAuth m;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_page);

        try {
            FirebaseApp.initializeApp(this);
            m = FirebaseAuth.getInstance();
        } catch (Exception e) {
        }
        
        b1 = findViewById(R.id.goToScan);
        t1 = findViewById(R.id.tvScanHistory);

        if (b1 != null) {
            b1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, Login.class));
                }
            });
        }

        if (t1 != null) {
            t1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Link to the specific Scan History Activity
                    startActivity(new Intent(MainActivity.this, ScanHistoryActivity.class));
                }
            });
        }
    }
}