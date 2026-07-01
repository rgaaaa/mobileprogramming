package com.aryansyahalgiffari.performancetrack.ui.add;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aryansyahalgiffari.performancetrack.R;
import com.aryansyahalgiffari.performancetrack.data.AppDatabase;
import com.aryansyahalgiffari.performancetrack.data.Performance;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AddFragment extends Fragment {

    private EditText etActivity, etUnit, etNote;
    private ChipGroup chipGroupCategory;
    private SeekBar sbDuration;

    // REVISI FIXED: Diubah menjadi EditText agar bisa diketik langsung oleh user tanpa pegel
    private EditText etDurationValue, etTarget, etResult;

    private ImageButton btnTargetMinus, btnTargetPlus, btnResultMinus, btnResultPlus;
    private MaterialButton btnSave, btnVoice;

    // Menjaga sinkronisasi state dari listener text watcher agar tidak loop tak terbatas
    private boolean isUpdatingDuration = false;

    public AddFragment() {
        super(R.layout.fragment_add);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Inisialisasi Komponen Sesuai XML Baru
        etActivity = view.findViewById(R.id.etActivity);
        etUnit = view.findViewById(R.id.etUnit);
        etNote = view.findViewById(R.id.etNote);

        chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        sbDuration = view.findViewById(R.id.sbDuration);

        // Menghubungkan ke EditText baru hasil revisi XML
        etDurationValue = view.findViewById(R.id.etDurationValue);
        etTarget = view.findViewById(R.id.etTarget);
        etResult = view.findViewById(R.id.etResult);

        btnTargetMinus = view.findViewById(R.id.btnTargetMinus);
        btnTargetPlus = view.findViewById(R.id.btnTargetPlus);
        btnResultMinus = view.findViewById(R.id.btnResultMinus);
        btnResultPlus = view.findViewById(R.id.btnResultPlus);

        btnSave = view.findViewById(R.id.btnSave);
        btnVoice = view.findViewById(R.id.btnVoice);

        // 2. LOGIKA SINKRONISASI DUA ARAH: SEEKBAR KE EDITTEXT DURASI
        sbDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    isUpdatingDuration = true;
                    etDurationValue.setText(String.valueOf(progress));
                    isUpdatingDuration = false;
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // LOGIKA SINKRONISASI DUA ARAH: KETIKAN EDITTEXT DURASI KE SEEKBAR
        etDurationValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isUpdatingDuration && !s.toString().trim().isEmpty()) {
                    try {
                        int progress = Integer.parseInt(s.toString().trim());
                        if (progress <= 180) { // Maksimal progress SeekBar kamu
                            sbDuration.setProgress(progress);
                        } else {
                            // Batasi jika user mengetik melebihi angka 180
                            sbDuration.setProgress(180);
                            etDurationValue.setText("180");
                            etDurationValue.setSelection(etDurationValue.getText().length());
                        }
                    } catch (NumberFormatException e) {
                        sbDuration.setProgress(0);
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 3. Logika Tombol Plus-Minus Target (Membaca langsung dari text agar sinkron dengan ketikan)
        btnTargetMinus.setOnClickListener(v -> {
            String currentText = etTarget.getText().toString().trim();
            int currentVal = currentText.isEmpty() ? 0 : Integer.parseInt(currentText);
            if (currentVal > 1) {
                etTarget.setText(String.valueOf(currentVal - 1));
            }
        });
        btnTargetPlus.setOnClickListener(v -> {
            String currentText = etTarget.getText().toString().trim();
            int currentVal = currentText.isEmpty() ? 0 : Integer.parseInt(currentText);
            etTarget.setText(String.valueOf(currentVal + 1));
        });

        // 4. Logika Tombol Plus-Minus Hasil (Membaca langsung dari text agar sinkron dengan ketikan)
        btnResultMinus.setOnClickListener(v -> {
            String currentText = etResult.getText().toString().trim();
            int currentVal = currentText.isEmpty() ? 0 : Integer.parseInt(currentText);
            if (currentVal > 0) {
                etResult.setText(String.valueOf(currentVal - 1));
            }
        });
        btnResultPlus.setOnClickListener(v -> {
            String currentText = etResult.getText().toString().trim();
            int currentVal = currentText.isEmpty() ? 0 : Integer.parseInt(currentText);
            etResult.setText(String.valueOf(currentVal + 1));
        });

        // 5. Trigger Klik Utama
        btnSave.setOnClickListener(v -> saveData());

        btnVoice.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            startActivityForResult(intent, 100);
        });
    }

    private void saveData() {
        String activity = etActivity.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        String txtDuration = etDurationValue.getText().toString().trim();
        String txtTargetVal = etTarget.getText().toString().trim();
        String txtResultVal = etResult.getText().toString().trim();

        // Ambil kategori termasuk opsi chip "Lainnya"
        String category = "";
        int checkedChipId = chipGroupCategory.getCheckedChipId();
        if (checkedChipId == R.id.chipSport) {
            category = "Sport";
        } else if (checkedChipId == R.id.chipStudy) {
            category = "Study";
        } else if (checkedChipId == R.id.chipWork) {
            category = "Work";
        } else if (checkedChipId == R.id.chipOthers) {
            category = "Lainnya";
        }

        // Validasi Input Dasar
        if (activity.isEmpty()) {
            etActivity.setError("Nama aktivitas wajib diisi");
            return;
        }

        if (category.isEmpty()) {
            Toast.makeText(requireContext(), "Silakan pilih kategori terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi pengisian angka kustom dari user
        if (txtDuration.isEmpty() || txtTargetVal.isEmpty() || txtResultVal.isEmpty()) {
            Toast.makeText(requireContext(), "Durasi, Target, dan Hasil tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        int durationValue = Integer.parseInt(txtDuration);
        int targetValue = Integer.parseInt(txtTargetVal);
        int achievementValue = Integer.parseInt(txtResultVal);

        // Validasi logika bisnis (Hasil tidak boleh lebih besar dari target)
        if (achievementValue > targetValue) {
            Toast.makeText(requireContext(), "Hasil tidak boleh lebih besar dari target", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        // Simpan ke Room Database
        Performance performance = new Performance(
                activity,
                category,
                durationValue,
                targetValue,
                achievementValue,
                unit,
                note,
                date
        );

        AppDatabase.getDatabase(requireContext())
                .performanceDao()
                .insert(performance);

        Toast.makeText(requireContext(), "Data tersimpan", Toast.LENGTH_SHORT).show();
        clearForm();
    }

    private void clearForm() {
        etActivity.setText("");
        etUnit.setText("");
        etNote.setText("");
        chipGroupCategory.clearCheck();
        sbDuration.setProgress(45);

        // Reset form ke nilai default awal bawaan aplikasi
        etDurationValue.setText("45");
        etTarget.setText("2");
        etResult.setText("1");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == getActivity().RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String text = result.get(0);
                etActivity.setText(text);
            }
        }
    }
}