package com.example.scanningapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;

public class ScanHistoryActivity extends AppCompatActivity {

    LinearLayout historyList;
    SharedPreferences p;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_history);

        historyList = findViewById(R.id.historyList);
        
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            p = getSharedPreferences("ScanPrefs_" + uid, Context.MODE_PRIVATE);
            loadHistory();
        }
    }

    void loadHistory() {
        String h = p.getString("group_history_list", "");
        if (h.isEmpty()) return;

        String[] sessions = h.split("\\|");

        for (String session : sessions) {
            if (session.contains(": ")) {
                // Extract "MMM dd, HH:mm" from "Session: MMM dd, HH:mm"
                String dateTime = session.substring(session.indexOf(": ") + 2);
                
                TextView tv = new TextView(this);
                tv.setText(dateTime);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                tv.setTextColor(Color.WHITE);
                tv.setTypeface(null, Typeface.BOLD);
                tv.setGravity(Gravity.CENTER_VERTICAL);
                tv.setPadding(64, 60, 64, 60);
                tv.setBackgroundResource(R.drawable.bg_social_button);
                tv.setElevation(8f);
                
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(0, 0, 0, 32);
                tv.setLayoutParams(lp);

                tv.setOnClickListener(v -> {
                    Intent intent = new Intent(this, viewdocument.class);
                    intent.putExtra("FILTER_SESSION", session); // Filter by the specific session title
                    intent.putExtra("USER_ID", uid);
                    startActivity(intent);
                });
                
                historyList.addView(tv);
            }
        }
    }
}