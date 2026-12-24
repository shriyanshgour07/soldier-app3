package com.shriyansh.soldier;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.*;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private TextView chat;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 60, 40, 40);
        root.setBackgroundColor(Color.rgb(227, 242, 253));

        TextView title = new TextView(this);
        title.setText("Welcome to Soldier\nby Shriyansh Gaur");
        title.setTextSize(24);
        title.setTextColor(Color.rgb(21, 101, 192));
        root.addView(title);

        chat = new TextView(this);
        chat.setTextSize(18);
        chat.setTextColor(Color.BLACK);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(chat);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        EditText input = new EditText(this);
        input.setHint("यहाँ लिखिए...");
        input.setTextColor(Color.BLACK);
        input.setHintTextColor(Color.GRAY);
        root.addView(input);

        root.addView(button("भेजें", v -> {
            String s = input.getText().toString().trim();
            if (!s.isEmpty()) { handle(s); input.setText(""); }
        }));
        root.addView(button("🎤 बोलिए", v -> listen()));
        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("hi", "IN"));
        });
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
    }

    private Button button(String text, android.view.View.OnClickListener click) {
        Button x = new Button(this);
        x.setText(text);
        x.setTextColor(Color.WHITE);
        x.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(233, 30, 99)));
        x.setOnClickListener(click);
        return x;
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        try { startActivityForResult(i, 2); }
        catch (ActivityNotFoundException e) { reply("इस फ़ोन में आवाज़ पहचानने वाली सेवा नहीं मिली"); }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 2 && res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) handle(r.get(0));
        }
    }

    private boolean has(String s, String... words) {
        for (String w : words) if (s.contains(w)) return true;
        return false;
    }

    private void handle(String said) {
        chat.append("\nआप: " + said);
        String s = said.toLowerCase(Locale.ROOT);
        if (has(s, "torch", "flashlight", "टॉर्च", "फ्लैशलाइट")) {
            torch(!has(s, "off", "band", "बंद", "ऑफ"));
        } else if (has(s, "battery", "बैटरी")) {
            BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
            reply("बैटरी " + bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + " प्रतिशत है बॉस");
        } else if (has(s, "time", "समय", "टाइम")) {
            reply("अभी " + new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()) + " हुए हैं");
        } else if (has(s, "whatsapp", "व्हाट्सएप", "व्हाट्सऐप")) {
            open("com.whatsapp");
        } else if (has(s, "search", "सर्च")) {
            String q = s.replace("search", "").replace("सर्च", "").replace("करो", "").trim();
            reply("ठीक है बॉस");
            view("https://www.google.com/search?q=" + Uri.encode(q));
        } else if (has(s, "youtube", "यूट्यूब")) {
            open("com.google.android.youtube");
        } else {
            reply("माफ़ करना बॉस, ये काम अभी मुझे नहीं आता");
        }
    }

    private void torch(boolean on) {
        try {
            CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
            for (String id : cm.getCameraIdList()) {
                Boolean flash = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    cm.setTorchMode(id, on);
                    reply("ठीक है बॉस");
                    return;
                }
            }
            reply("इस फ़ोन में टॉर्च नहीं मिली");
        } catch (Exception e) { reply("टॉर्च नहीं चल पाई"); }
    }

    private void open(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) { reply("ये ऐप फ़ोन में नहीं है"); return; }
        reply("ठीक है बॉस");
        startActivity(i);
    }

    private void view(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (ActivityNotFoundException e) { reply("ब्राउज़र नहीं मिला"); }
    }

    private void reply(String text) {
        chat.append("\nSoldier: " + text + "\n");
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "s");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
