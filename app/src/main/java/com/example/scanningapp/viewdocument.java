package com.example.scanningapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanner;
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class viewdocument extends AppCompatActivity {

    private ActivityResultLauncher<IntentSenderRequest> scannerLauncher;
    private LinearLayout scanGroupsContainer;
    private SharedPreferences sharedPrefs;
    private FirebaseAuth mAuth;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viewdocument);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            uid = mAuth.getCurrentUser().getUid();
        } else {
            uid = getIntent().getStringExtra("USER_ID");
        }
        
        if (uid == null) {
            uid = "local_guest";
        }

        scanGroupsContainer = (LinearLayout) findViewById(R.id.scanGroupsContainer);
        sharedPrefs = getSharedPreferences("ScanPrefs_" + uid, Context.MODE_PRIVATE);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        scannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartIntentSenderForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    GmsDocumentScanningResult scanningResult =
                            GmsDocumentScanningResult.fromActivityResultIntent(result.getData());
                    if (scanningResult != null) {
                        handleScanResult(scanningResult);
                    }
                }
            }
        );

        GmsDocumentScannerOptions options = new GmsDocumentScannerOptions.Builder()
                .setGalleryImportAllowed(false)
                .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF, GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
                .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                .build();

        GmsDocumentScanner scanner = GmsDocumentScanning.getClient(options);

        FloatingActionButton fabCamera = (FloatingActionButton) findViewById(R.id.fabCamera);
        if (fabCamera != null) {
            fabCamera.setOnClickListener(v -> {
                scanner.getStartScanIntent(this)
                    .addOnSuccessListener(intentSender -> 
                        scannerLauncher.launch(new IntentSenderRequest.Builder(intentSender).build()))
                    .addOnFailureListener(e -> 
                        Toast.makeText(this, "Scanner failed: " + e.getMessage(), 0).show());
            });
        }
        
        loadPreviousGroups();
    }

    private void handleScanResult(GmsDocumentScanningResult result) {
        long currentTime = System.currentTimeMillis();
        // Create a new session title EVERY SINGLE TIME a scan is performed
        String currentGroupTitle = "Session: " + new SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()).format(new Date());
        
        // Save to history list
        String history = sharedPrefs.getString("group_history_list", "");
        if (history.isEmpty()) history = currentGroupTitle;
        else history = currentGroupTitle + "|" + history;
        
        sharedPrefs.edit()
                .putString("group_history_list", history)
                .apply();
                
        addGroupToUI(currentGroupTitle);

        String docId = "DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        String docList = currentGroupTitle + ":" + docId; // Just this one doc for this fresh session

        String pdfUri = "";
        if (result.getPdf() != null) {
            pdfUri = result.getPdf().getUri().toString();
        }

        Set<String> uris = new HashSet<>();
        for (GmsDocumentScanningResult.Page page : result.getPages()) {
            uris.add(page.getImageUri().toString());
        }
        
        sharedPrefs.edit()
                .putLong("last_scan_time", currentTime)
                .putString("docs_" + currentGroupTitle, docId) // Map session to this specific docId
                .putString("pdf_" + docId, pdfUri)
                .putStringSet("uris_" + docId, uris)
                .apply();
        
        Toast.makeText(this, "PDF saved: " + docId, 0).show();
    }

    private void addGroupToUI(String title) {
        TextView groupHeader = new TextView(this);
        groupHeader.setText(title);
        groupHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        groupHeader.setTextColor(Color.WHITE);
        groupHeader.setPadding(48, 56, 48, 56);
        groupHeader.setBackgroundResource(R.drawable.bg_social_button); 
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        groupHeader.setLayoutParams(params);

        groupHeader.setOnClickListener(v -> {
            Intent intent = new Intent(this, document.class);
            intent.putExtra("SESSION_TITLE", title);
            intent.putExtra("USER_ID", uid);
            startActivity(intent);
        });

        groupHeader.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Session Options")
                .setItems(new String[]{"Delete from view"}, (dialog, which) -> {
                    if (which == 0) {
                        Set<String> hidden = new HashSet<>(sharedPrefs.getStringSet("dismissed_sessions", new HashSet<>()));
                        hidden.add(title);
                        sharedPrefs.edit().putStringSet("dismissed_sessions", hidden).apply();
                        scanGroupsContainer.removeView(groupHeader);
                        Toast.makeText(this, "Header hidden", 0).show();
                    }
                })
                .show();
            return true;
        });

        scanGroupsContainer.addView(groupHeader, 0);
    }

    private void loadPreviousGroups() {
        String history = sharedPrefs.getString("group_history_list", "");
        Set<String> dismissed = sharedPrefs.getStringSet("dismissed_sessions", new HashSet<>());
        
        if (!history.isEmpty()) {
            String[] titles = history.split("\\|");
            for (int i = titles.length - 1; i >= 0; i--) {
                if (!dismissed.contains(titles[i])) {
                    addGroupToUI(titles[i]);
                }
            }
        }
    }
}