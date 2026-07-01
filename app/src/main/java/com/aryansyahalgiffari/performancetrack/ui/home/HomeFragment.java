package com.aryansyahalgiffari.performancetrack.ui.home;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.aryansyahalgiffari.performancetrack.R;
import com.aryansyahalgiffari.performancetrack.TTSHelper;
import com.aryansyahalgiffari.performancetrack.data.AppDatabase;
import com.aryansyahalgiffari.performancetrack.data.Performance;

import java.util.List;

public class HomeFragment extends Fragment {

    private CardView cardProfile;
    private TextView txtNama, txtFokus, txtPersentase, txtLastActivity;
    private ImageView progressCircle, waveView;

    // REVISI: Menambahkan deklarasi ImageView untuk menampung foto profil dinamis di dashboard
    private ImageView ivDashboardAvatar;

    private Button btnSpeak;
    private TTSHelper ttsHelper;
    private ObjectAnimator waveAnimation;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. Inisialisasi komponen UI
        cardProfile = view.findViewById(R.id.cardProfile);
        txtNama = view.findViewById(R.id.txtNama);
        txtFokus = view.findViewById(R.id.txtFokus);
        txtPersentase = view.findViewById(R.id.txtPersentase);
        txtLastActivity = view.findViewById(R.id.txtLastActivity);
        progressCircle = view.findViewById(R.id.progressCircle);
        waveView = view.findViewById(R.id.waveView);
        btnSpeak = view.findViewById(R.id.btnSpeak);

        // Inisialisasi ID ImageView avatar baru di dashboard
        ivDashboardAvatar = view.findViewById(R.id.ivDashboardAvatar);

        // 2. Inisialisasi TTSHelper
        ttsHelper = new TTSHelper(requireContext());

        // 3. Eksekusi Efek Animasi Masuk
        if (progressCircle != null) {
            progressCircle.setScaleX(0f);
            progressCircle.setScaleY(0f);
            progressCircle.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(700)
                    .start();
        }

        if (cardProfile != null) {
            cardProfile.setTranslationY(80f);
            cardProfile.animate()
                    .translationY(0f)
                    .setDuration(600)
                    .start();
        }

        // 4. Eksekusi Animasi Looping Ombak Bergerak
        if (waveView != null) {
            waveAnimation = ObjectAnimator.ofFloat(waveView, "translationX", -50f, 50f);
            waveAnimation.setDuration(2500);
            waveAnimation.setRepeatCount(ObjectAnimator.INFINITE);
            waveAnimation.setRepeatMode(ObjectAnimator.REVERSE);
            waveAnimation.setInterpolator(new LinearInterpolator());
            waveAnimation.start();
        }

        // 5. Ambil data profil dari SharedPreferences
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "Aryan");
        String focus = sharedPreferences.getString("focus", "Belum diatur");
        String imageUriString = sharedPreferences.getString("profile_image_uri", null);

        txtNama.setText("Halo " + name);

        // REVISI FIXED: Menghapus emoji orang angkat barbel agar layout bersih minimalis
        txtFokus.setText("Fokus: " + focus);

        // REVISI LOGIKA BINDING FOTO: Menyelaraskan foto dashboard secara real-time dengan halaman profil
        if (imageUriString != null) {
            try {
                Uri imageUri = Uri.parse(imageUriString);
                ivDashboardAvatar.setImageURI(imageUri);
                ivDashboardAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                ivDashboardAvatar.setImageTintList(null);
                ivDashboardAvatar.setPadding(0, 0, 0, 0); // Buang padding bawaan stickman
            } catch (Exception e) {
                setDefaultDashboardAvatar();
            }
        } else {
            setDefaultDashboardAvatar();
        }

        // 6. Ambil data dari Room Database secara aman
        List<Performance> list = null;
        try {
            list = AppDatabase.getDatabase(requireContext()).performanceDao().getAll();
        } catch (Exception e) {
            e.printStackTrace();
        }

        int total = (list != null) ? list.size() : 0;
        int sum = 0;

        if (list != null && !list.isEmpty()) {
            for (Performance p : list) {
                if (p != null) {
                    sum += p.getProgress();
                }
            }
        }

        int avg = (total == 0) ? 0 : (sum / total);
        txtPersentase.setText(avg + "%");

        if (list != null && !list.isEmpty()) {
            Performance last = list.get(0);
            if (last != null && last.activityName != null) {
                txtLastActivity.setText(last.activityName + " - " + last.getProgress() + "%");
            } else {
                txtLastActivity.setText("Belum ada aktivitas");
            }
        } else {
            txtLastActivity.setText("Belum ada aktivitas");
        }

        // Action tombol suara
        btnSpeak.setOnClickListener(v -> {
            String text = "Halo " + name +
                    ". Fokus kamu adalah " + focus +
                    ". Total aktivitas kamu adalah " + total +
                    ". Dengan rata-rata pencapaian " + avg + " persen.";

            ttsHelper.speak(text);
        });

        return view;
    }

    // HELPER METHOD UNTUK MENAMPILKAN ICON STICKMAN BAWAAN JIKA USER BELUM INPUT FOTO
    private void setDefaultDashboardAvatar() {
        ivDashboardAvatar.setImageResource(R.drawable.ic_person);
        ivDashboardAvatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int paddingPx = (int) (20 * getResources().getDisplayMetrics().density);
        ivDashboardAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
        ivDashboardAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#6A5AE0")));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (waveAnimation != null) {
            waveAnimation.cancel();
        }
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}