package com.aryansyahalgiffari.performancetrack;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public class TTSHelper {

    private TextToSpeech tts;

    public TTSHelper(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.getDefault());
            }
        });
    }

    public void speak(String text) {
        // Ditambahkan kondisi if biar aman gak crash kalau objek tts-nya kosong
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    // INI YANG TAMBAHANNYA BIAR ERROR DI HOME FRAGMENT HILANG, YAN!
    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}