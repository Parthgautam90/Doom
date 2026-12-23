package com.doom.a15;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.*;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView status, transcript;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(8,8,8));
        getWindow().setNavigationBarColor(Color.rgb(8,8,8));
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setSpeechRate(0.88f);
                tts.setPitch(0.72f);
                speak("DOOM activated. All systems ready.");
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { status.setText("LISTENING"); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { status.setText("PROCESSING"); }
                public void onError(int e) { status.setText("STANDBY"); }
                public void onResults(Bundle b) {
                    ArrayList<String> matches=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if(matches!=null && !matches.isEmpty()) handleCommand(matches.get(0));
                    status.setText("STANDBY");
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28,48,28,28);
        root.setBackgroundColor(Color.rgb(8,8,8));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("DOOM");
        title.setTextColor(Color.rgb(255,35,55));
        title.setTextSize(42);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("A15 EDITION  //  AI SYSTEM");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(12);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        TextView orb = new TextView(this);
        orb.setText("◉");
        orb.setTextColor(Color.rgb(255,35,55));
        orb.setTextSize(100);
        orb.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1,0,1);
        root.addView(orb, op);

        status = new TextView(this);
        status.setText("STANDBY");
        status.setTextColor(Color.rgb(255,70,80));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        transcript = new TextView(this);
        transcript.setText("Tap LISTEN and say a command.");
        transcript.setTextColor(Color.WHITE);
        transcript.setGravity(Gravity.CENTER);
        transcript.setPadding(8,22,8,22);
        root.addView(transcript);

        Button listen = button("LISTEN");
        listen.setOnClickListener(v -> startListening());
        root.addView(listen, new LinearLayout.LayoutParams(-1,58));

        Button stop = button("SHUT UP  /  STOP SPEECH");
        stop.setOnClickListener(v -> { if(tts!=null) tts.stop(); status.setText("SPEECH STOPPED"); });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,58);
        sp.topMargin=12;
        root.addView(stop,sp);

        TextView note = new TextView(this);
        note.setText("Android speech service required. Always-on Hey DOOM is not included in this prototype.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(11);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0,22,0,0);
        root.addView(note);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(135,12,25)));
        return b;
    }

    private void startListening() {
        if (recognizer == null) { status.setText("Speech recognition unavailable"); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7); return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        try { recognizer.startListening(i); }
        catch(Exception e) { status.setText("Could not start listening"); }
    }

    private void handleCommand(String raw) {
        String s=raw.toLowerCase(Locale.ROOT);
        transcript.setText("YOU: " + raw);
        if (s.contains("shut up") || s.contains("stop speaking") || s.contains("चुप")) {
            if(tts!=null) tts.stop();
            status.setText("SPEECH STOPPED");
            return;
        }
        if (s.contains("youtube")) {
            launch("com.google.android.youtube", "Opening YouTube.");
        } else if (s.contains("whatsapp")) {
            launch("com.whatsapp", "Opening WhatsApp.");
        } else if (s.contains("instagram")) {
            launch("com.instagram.android", "Opening Instagram.");
        } else if (s.contains("time") || s.contains("समय")) {
            String time = new java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            speak("The time is " + time);
        } else if (s.contains("date") || s.contains("तारीख")) {
            String date = new java.text.SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(new Date());
            speak("Today is " + date);
        } else {
            speak("I heard you say " + raw + ". This command is not configured yet.");
        }
    }

    private void launch(String pkg, String message) {
        speak(message);
        Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
        if(i!=null) startActivity(i); else speak("That app is not installed.");
    }
    private void speak(String text) {
        if(tts!=null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "DOOM_UTTERANCE");
    }
    @Override protected void onDestroy() {
        if(recognizer!=null) recognizer.destroy();
        if(tts!=null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}