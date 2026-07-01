package com.aryansyahalgiffari.performancetrack.ui.profile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.aryansyahalgiffari.performancetrack.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvFocus, tvTotalActivity, tvAverageDuration, tvBestPerformance;
    private ImageView ivProfileAvatar;
    private CardView cardProfilePhoto;
    private MaterialButton btnEdit;

    // Launcher untuk menangani pemilihan gambar dari Galeri HP
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        // Berikan hak akses persisten terhadap URI agar gambar tidak hilang saat aplikasi direstart
                        requireContext().getContentResolver().takePersistableUriPermission(
                                imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        // Simpan URI gambar ke SharedPreferences
                        SharedPreferences pref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE);
                        pref.edit().putString("profile_image_uri", imageUri.toString()).apply();

                        // Pasang langsung ke ImageView avatar dan sesuaikan skalanya secara real-time
                        ivProfileAvatar.setImageURI(imageUri);
                        ivProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        ivProfileAvatar.setImageTintList(null);
                        ivProfileAvatar.setPadding(0, 0, 0, 0);
                    }
                }
            }
    );

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inisialisasi komponen UI
        tvName = view.findViewById(R.id.tvName);
        tvFocus = view.findViewById(R.id.tvFocus);
        tvTotalActivity = view.findViewById(R.id.tvTotalActivity);
        tvAverageDuration = view.findViewById(R.id.tvAverageDuration);
        tvBestPerformance = view.findViewById(R.id.tvBestPerformance);
        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar);
        cardProfilePhoto = view.findViewById(R.id.cardProfilePhoto);
        btnEdit = view.findViewById(R.id.btnEdit);

        // Aksi ketika lingkaran foto diklik -> Buka Galeri HP
        cardProfilePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        btnEdit.setOnClickListener(v -> EditProfileDialog());

        loadProfile();
    }

    private void loadProfile() {
        SharedPreferences pref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE);
        String name = pref.getString("name", "Aryan");
        String focus = pref.getString("focus", "Olahraga");
        String imageUriString = pref.getString("profile_image_uri", null);

        tvName.setText("Nama : " + name);
        tvFocus.setText("Fokus : " + focus);

        // REVISI LOGIKA BINDING GAMBAR (CUSTOM VS STICKMAN DEFAULT)
        if (imageUriString != null) {
            try {
                Uri imageUri = Uri.parse(imageUriString);
                ivProfileAvatar.setImageURI(imageUri);

                // Jika sukses pakai foto kustom, ubah ke centerCrop dan buang padding/tint bawaan stickman
                ivProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                ivProfileAvatar.setImageTintList(null);
                ivProfileAvatar.setPadding(0, 0, 0, 0);
            } catch (Exception e) {
                setDefaultAvatar();
            }
        } else {
            setDefaultAvatar();
        }

        // Nilai default visual
        tvTotalActivity.setText("Total Aktivitas: 147");
        tvAverageDuration.setText("Rata-rata Durasi: 45 Menit");
        tvBestPerformance.setText("Best Performa: 92%");
    }

    // HELPER METHOD UNTUK STATE ICON STICKMAN ANONIM DEFAULT
    private void setDefaultAvatar() {
        ivProfileAvatar.setImageResource(R.drawable.ic_person);
        ivProfileAvatar.setScaleType(ImageView.ScaleType.FIT_CENTER); // UBAH DI SINI

        // Set padding 32dp secara dinamis agar ukurannya pas di tengah lingkaran
        int paddingPx = (int) (32 * getResources().getDisplayMetrics().density);
        ivProfileAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

        ivProfileAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#6A5AE0")));
    }

    private void EditProfileDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        EditText etName = view.findViewById(R.id.etEditName);
        EditText etFocus = view.findViewById(R.id.etEditFocus);

        SharedPreferences pref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE);
        etName.setText(pref.getString("name", "Aryan"));
        etFocus.setText(pref.getString("focus", "Olahraga"));

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putString("name", etName.getText().toString());
                    editor.putString("focus", etFocus.getText().toString());
                    editor.apply();

                    loadProfile();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}