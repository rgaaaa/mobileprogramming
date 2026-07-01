package com.aryansyahalgiffari.performancetrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    EditText etName, etFocus;
    Button btnSave;

    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etName);
        etFocus = findViewById(R.id.etFocus);
        btnSave = findViewById(R.id.btnSave);

        sharedPreferences = getSharedPreferences("user_pref", MODE_PRIVATE);

        btnSave.setOnClickListener(v -> {

            String name = etName.getText().toString();
            String focus = etFocus.getText().toString();

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("name", name);
            editor.putString("focus", focus);
            editor.putBoolean("isLogin", true);
            editor.apply();

            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}