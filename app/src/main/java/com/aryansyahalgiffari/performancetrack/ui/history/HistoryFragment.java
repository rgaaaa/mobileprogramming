package com.aryansyahalgiffari.performancetrack.ui.history;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aryansyahalgiffari.performancetrack.R;
import com.aryansyahalgiffari.performancetrack.adapter.PerformanceAdapter;
import com.aryansyahalgiffari.performancetrack.data.AppDatabase;
import com.aryansyahalgiffari.performancetrack.data.Performance;

import java.text.SimpleDateFormat; // Import untuk format tanggal
import java.util.Date;             // Import untuk mengambil tanggal HP
import java.util.List;
import java.util.Locale;           // Import untuk mengatur bahasa tanggal

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private TextView tvHeaderDate; // 1. Deklarasikan TextView tanggal di sini

    public HistoryFragment() {
        super(R.layout.fragment_history);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        tvHeaderDate = view.findViewById(R.id.tvHeaderDate); // 2. Inisialisasi komponen sesuai ID di XML

        // 3. LOGIKA OTOMATISASI TANGGAL
        // "EEEE" = Nama Hari (Selasa), "dd" = Tanggal (21), "MMMM" = Nama Bulan (Juni), "yyyy" = Tahun (2026)
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        String tanggalHariIni = dateFormat.format(new Date());

        // Pasang hasil tanggal otomatis ke TextView header
        tvHeaderDate.setText(tanggalHariIni);


        // Atur LayoutManager untuk RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Ambil list data dari Room Database
        List<Performance> data = AppDatabase.getDatabase(requireContext())
                .performanceDao()
                .getAll();

        // Pasang data ke adapter
        PerformanceAdapter adapter = new PerformanceAdapter(data);
        recyclerView.setAdapter(adapter);

        // Logika menampilkan pesan kosong jika database tidak ada isinya
        if (data.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }
}