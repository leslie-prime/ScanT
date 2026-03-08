package com.example.scanningapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SettingsActivity extends AppCompatActivity {

    EditText e1;
    EditText e2;
    Button b1;
    Button b2;
    FirebaseAuth m;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_settings);

        m = FirebaseAuth.getInstance();
        e1 = (EditText) findViewById(R.id.etUpdateName);
        e2 = (EditText) findViewById(R.id.etUpdateEmail);
        b1 = (Button) findViewById(R.id.btnUpdateProfile);
        b2 = (Button) findViewById(R.id.btnLogout);

        FirebaseUser user = m.getCurrentUser();

        // Load data from the "database" (SharedPreferences)
        SharedPreferences p = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        
        if (user != null) {
            String n = p.getString("name", user.getDisplayName());
            String e = p.getString("email", user.getEmail());
            
            if (n != null) e1.setText(n);
            if (e != null) e2.setText(e);
        }

        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String s1 = e1.getText().toString();
                String s2 = e2.getText().toString();

                if (s1.length() > 0 && s2.length() > 0) {
                    // Send to the "database" (SharedPreferences)
                    SharedPreferences.Editor ed = p.edit();
                    ed.putString("name", s1);
                    ed.putString("email", s2);
                    ed.commit();

                    Toast.makeText(SettingsActivity.this, "Sent to database!", 0).show();
                } else {
                    Toast.makeText(SettingsActivity.this, "Fill all!", 0).show();
                }
            }
        });

        b2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                m.signOut();
                Intent i = new Intent(SettingsActivity.this, Login.class);
                startActivity(i);
                finish();
            }
        });
    }
}