package com.example.scanningapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class document extends AppCompatActivity {

    RecyclerView rv;
    TextView tvTitle;
    DocAdapter adapter;
    String sessionTitle, userId;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document);

        rv = findViewById(R.id.rvScannedImages);
        tvTitle = findViewById(R.id.sessionTitle);

        sessionTitle = getIntent().getStringExtra("SESSION_TITLE");
        userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) userId = "local_guest";
        
        tvTitle.setText(sessionTitle);
        prefs = getSharedPreferences("ScanPrefs_" + userId, Context.MODE_PRIVATE);
        
        loadDocuments();
    }

    void loadDocuments() {
        List<DocumentItem> docs = new ArrayList<>();
        String docList = prefs.getString("docs_" + sessionTitle, "");
        Set<String> hiddenIds = prefs.getStringSet("hidden_docs", new HashSet<>());
        
        if (!docList.isEmpty()) {
            for (String id : docList.split(",")) {
                if (hiddenIds.contains(id)) continue;
                Set<String> uris = prefs.getStringSet("uris_" + id, new HashSet<>());
                String pdfUri = prefs.getString("pdf_" + id, "");
                if (!uris.isEmpty() || !pdfUri.isEmpty()) {
                    docs.add(new DocumentItem(id, new ArrayList<>(uris), pdfUri));
                }
            }
        }

        adapter = new DocAdapter(docs, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }

    private void openPdf(String pdfUriString) {
        try {
            Uri uri = Uri.parse(pdfUriString);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open PDF with..."));
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found or error opening file", Toast.LENGTH_SHORT).show();
        }
    }

    class DocumentItem {
        String id;
        List<String> uris;
        String pdfUri;
        DocumentItem(String id, List<String> uris, String pdfUri) { 
            this.id = id; 
            this.uris = uris; 
            this.pdfUri = pdfUri;
        }
    }

    class DocAdapter extends RecyclerView.Adapter<DocAdapter.VH> {
        List<DocumentItem> items;
        document act;
        DocAdapter(List<DocumentItem> items, document act) { this.items = items; this.act = act; }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            LinearLayout l = new LinearLayout(p.getContext());
            l.setOrientation(LinearLayout.VERTICAL);
            l.setPadding(24, 24, 24, 48);
            return new VH(l);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int p) {
            DocumentItem item = items.get(p);
            h.layout.removeAllViews();
            
            LinearLayout headerLayout = new LinearLayout(act);
            headerLayout.setOrientation(LinearLayout.HORIZONTAL);
            headerLayout.setPadding(16, 0, 0, 16);

            TextView tvId = new TextView(act);
            tvId.setText("Document " + item.id);
            tvId.setTextColor(Color.WHITE);
            tvId.setTextSize(18);
            headerLayout.addView(tvId);

            if (item.pdfUri != null && !item.pdfUri.isEmpty()) {
                TextView tvOpenPdf = new TextView(act);
                tvOpenPdf.setText(" [OPEN PDF]");
                tvOpenPdf.setTextColor(Color.parseColor("#FFE91E63"));
                tvOpenPdf.setTextSize(16);
                tvOpenPdf.setPadding(20, 0, 0, 0);
                tvOpenPdf.setOnClickListener(v -> act.openPdf(item.pdfUri));
                headerLayout.addView(tvOpenPdf);
            }

            h.layout.addView(headerLayout);

            for (String s : item.uris) {
                CardView card = new CardView(act);
                card.setRadius(12);
                card.setCardElevation(20);
                card.setUseCompatPadding(true);
                
                ImageView img = new ImageView(act);
                img.setImageURI(Uri.parse(s));
                img.setAdjustViewBounds(true);
                img.setBackgroundColor(Color.WHITE);
                img.setPadding(12, 12, 12, 12);

                ColorMatrix matrix = new ColorMatrix();
                matrix.setSaturation(0); 
                float contrast = 2.5f; 
                float brightness = -50f; 
                matrix.set(new float[] {
                    contrast, 0, 0, 0, brightness,
                    0, contrast, 0, 0, brightness,
                    0, 0, contrast, 0, brightness,
                    0, 0, 0, 1, 0
                });
                img.setColorFilter(new ColorMatrixColorFilter(matrix));
                
                card.addView(img);
                h.layout.addView(card);

                img.setOnLongClickListener(v -> {
                    AlertDialog.Builder b = new AlertDialog.Builder(act);
                    b.setTitle("Actions").setItems(new String[]{"Share", "Delete"}, (d, w) -> {
                        if (w == 1) { 
                            Set<String> hidden = new HashSet<>(prefs.getStringSet("hidden_docs", new HashSet<>()));
                            hidden.add(item.id);
                            prefs.edit().putStringSet("hidden_docs", hidden).commit();
                            loadDocuments();
                        } else if (w == 0) {
                            if (item.pdfUri != null && !item.pdfUri.isEmpty()) {
                                Intent share = new Intent(Intent.ACTION_SEND);
                                share.setType("application/pdf");
                                share.putExtra(Intent.EXTRA_STREAM, Uri.parse(item.pdfUri));
                                act.startActivity(Intent.createChooser(share, "Share PDF"));
                            } else {
                                Toast.makeText(act, "No PDF to share", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }).show();
                    return true;
                });
            }
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder { 
            LinearLayout layout; 
            VH(View v) { super(v); layout = (LinearLayout) v; } 
        }
    }
}