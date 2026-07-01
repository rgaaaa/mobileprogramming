package com.aryansyahalgiffari.performancetrack.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aryansyahalgiffari.performancetrack.R;
import com.aryansyahalgiffari.performancetrack.data.AppDatabase;
import com.aryansyahalgiffari.performancetrack.data.Performance;

import java.util.List;
import java.util.concurrent.Executors;

public class PerformanceAdapter extends RecyclerView.Adapter<PerformanceAdapter.ViewHolder> {

    private final List<Performance> performanceList;

    public PerformanceAdapter(List<Performance> performanceList) {
        this.performanceList = performanceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_performance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Performance data = performanceList.get(position);

        // 1. Mengikat data dasar
        holder.tvActivity.setText(data.activityName);
        holder.tvCategory.setText(data.category);
        holder.tvDate.setText(data.date);

        // 2. Mengikat Data Durasi & Target
        holder.tvDuration.setText("Duration: " + data.duration + " min");
        String satuan = (data.unit != null && !data.unit.trim().isEmpty()) ? " " + data.unit : "";
        holder.tvTargetDisplay.setText("Target: " + data.targetValue + satuan);

        // 3. Mengatur Progress Kemajuan
        int progressPercentage = data.getProgress();
        if (progressPercentage > 100) progressPercentage = 100;

        holder.progressBar.setProgress(progressPercentage);
        holder.tvProgress.setText(progressPercentage + "% Progress");

        // 4. ATUR LOGIKA IKON LINGKARAN BERDASARKAN VECTOR CUSTOM BARU
        if (data.category != null) {
            String categoryLower = data.category.toLowerCase();
            if (categoryLower.contains("sport")) {
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_sport); // Memanggil ikon runner
                holder.ivSubCategoryIcon.setImageResource(R.drawable.ic_target);
            } else if (categoryLower.contains("study") || categoryLower.contains("belajar")) {
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_study); // Memanggil ikon buku
                holder.ivSubCategoryIcon.setImageResource(R.drawable.ic_note);
            } else if (categoryLower.contains("work") || categoryLower.contains("kerja")) {
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_work); // Memanggil ikon tas kerja
                holder.ivSubCategoryIcon.setImageResource(R.drawable.ic_duration);
            } else {
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_others); // Memanggil ikon three dots
                holder.ivSubCategoryIcon.setImageResource(R.drawable.ic_calendar);
            }
        }

        // 5. Logika klik tombol View Note (Catatan)
        holder.btnViewNote.setOnClickListener(v -> {
            String catatan = data.note;
            if (catatan == null || catatan.trim().isEmpty()) {
                catatan = "Tidak ada catatan untuk aktivitas ini.";
            }
            Toast.makeText(v.getContext(), "Catatan:\n" + catatan, Toast.LENGTH_LONG).show();
        });

        // 6. LOGIKA KLIK TOMBOL EDIT HISTORY NYATA (DIALOG POP-UP)
        holder.btnEditHistory.setOnClickListener(v -> {
            showEditDialog(v.getContext(), data, position);
        });
    }

    // FUNGSI UNTUK MENAMPILKAN POP-UP DIALOG EDIT DATA ROOM
    private void showEditDialog(Context context, Performance data, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Progres: " + data.activityName);

        // Membuat layout input dinamis di dalam pop-up
        LinearLayout layoutInput = new LinearLayout(context);
        layoutInput.setOrientation(LinearLayout.VERTICAL);
        layoutInput.setPadding(50, 40, 50, 20);

        // Input untuk mengubah Nilai Capaian / Hasil saat ini
        TextView labelHasil = new TextView(context);
        labelHasil.setText("Capaian Saat Ini (Target: " + data.targetValue + ")");
        labelHasil.setPadding(0, 10, 0, 10);
        EditText inputResult = new EditText(context);
        inputResult.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        inputResult.setText(String.valueOf(data.resultValue));

        // Input untuk mengubah Catatan / Note
        TextView labelNote = new TextView(context);
        labelNote.setText("Ubah Catatan:");
        labelNote.setPadding(0, 30, 0, 10);
        EditText inputNote = new EditText(context);
        inputNote.setText(data.note);

        // Masukkan elemen input ke dalam layout pop-up
        layoutInput.addView(labelHasil);
        layoutInput.addView(inputResult);
        layoutInput.addView(labelNote);
        layoutInput.addView(inputNote);
        builder.setView(layoutInput);

        // Aksi ketika tombol "Simpan" diklik
        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String txtResult = inputResult.getText().toString().trim();
            String txtNote = inputNote.getText().toString().trim();

            if (!txtResult.isEmpty()) {
                int newResult = Integer.parseInt(txtResult);

                // Update data di dalam objek model lokal
                data.resultValue = newResult;
                data.note = txtNote;

                // Jalankan query update Room Database di Background Thread agar aplikasi tidak freeze
                Executors.newSingleThreadExecutor().execute(() -> {
                    AppDatabase.getDatabase(context).performanceDao().update(data);

                    // Kembalikan ke Main Thread untuk memperbarui antarmuka (UI) list
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        notifyItemChanged(position); // Segarkan card item ini secara real-time!
                        Toast.makeText(context, "Data riwayat berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                    });
                });
            } else {
                Toast.makeText(context, "Nilai capaian tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            }
        });

        // Aksi ketika tombol "Batal" diklik
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        // Munculkan dialog ke layar emulator
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public int getItemCount() {
        return performanceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvActivity, tvCategory, tvProgress, tvDate, tvDuration, tvTargetDisplay;
        ProgressBar progressBar;
        ImageView ivCategoryIcon, ivSubCategoryIcon;
        ImageButton btnViewNote, btnEditHistory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvActivity = itemView.findViewById(R.id.tvActivity);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvTargetDisplay = itemView.findViewById(R.id.tvTargetDisplay);
            progressBar = itemView.findViewById(R.id.progressBar);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            ivSubCategoryIcon = itemView.findViewById(R.id.ivSubCategoryIcon);
            btnViewNote = itemView.findViewById(R.id.btnViewNote);
            btnEditHistory = itemView.findViewById(R.id.btnEditHistory);
        }
    }
}