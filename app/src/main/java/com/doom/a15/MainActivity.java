package com.doom.a15;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import java.util.*;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView status, transcript;
    private LinearLayout root, content;
    private float savedBrightness = 0.65f;
    private final int bg = Color.rgb(8,8,10), red = Color.rgb(235,28,48);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildHome();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setSpeechRate(0.86f);
                tts.setPitch(0.66f);
                tts.setLanguage(new Locale("en", "IN"));
                speak("DOOM activated. All systems ready.");
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { if(status!=null) status.setText("LISTENING"); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { if(status!=null) status.setText("PROCESSING"); }
                public void onError(int e) { if(status!=null) status.setText("STANDBY"); }
                public void onResults(Bundle b) {
                    ArrayList<String> m=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if(m!=null && !m.isEmpty()) handleCommand(m.get(0));
                    if(status!=null) status.setText("STANDBY");
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
    }

    private void buildHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(dp(20),dp(24),dp(20),dp(18));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("DOOM");
        title.setTextColor(red);
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("DOOM OS  //  TACTICAL HOME");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(10);
        sub.setLetterSpacing(0.16f);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        DoomMask mask = new DoomMask(this);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1,dp(245));
        mp.topMargin=dp(14);
        root.addView(mask,mp);
        TextView clock = label(new java.text.SimpleDateFormat("hh:mm",Locale.getDefault()).format(new Date()));
        clock.setTextColor(Color.WHITE); clock.setTextSize(34); clock.setTypeface(null,Typeface.BOLD); clock.setGravity(Gravity.CENTER);
        root.addView(clock);
        TextView date = label(new java.text.SimpleDateFormat("EEEE, dd MMMM",Locale.getDefault()).format(new Date()));
        date.setTextColor(Color.LTGRAY); date.setGravity(Gravity.CENTER); root.addView(date);

        status = new TextView(this);
        status.setText("●  SYSTEM STANDBY");
        status.setTextColor(Color.rgb(255,75,85));
        status.setTextSize(13);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0,dp(10),0,dp(4));
        root.addView(status);

        transcript = new TextView(this);
        transcript.setText("Awaiting command...");
        transcript.setTextColor(Color.WHITE);
        transcript.setTextSize(13);
        transcript.setGravity(Gravity.CENTER);
        transcript.setPadding(dp(8),dp(8),dp(8),dp(12));
        root.addView(transcript);

        Button listen = button("◉   ACTIVATE VOICE");
        listen.setOnClickListener(v -> startListening());
        root.addView(listen, new LinearLayout.LayoutParams(-1,dp(54)));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        Button control = button("APP DRAWER");
        Button notices = button("CONTROL CENTRE");
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0,dp(52),1);
        half.setMargins(0,dp(12),dp(5),0);
        nav.addView(control,half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0,dp(52),1);
        half2.setMargins(dp(5),dp(12),0,0);
        nav.addView(notices,half2);
        root.addView(nav);
        control.setOnClickListener(v -> showAppDrawer());
        notices.setOnClickListener(v -> showControlCentre());

        Button stop = button("STOP VOICE  /  SHUT UP");
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,dp(48));
        sp.topMargin=dp(9);
        root.addView(stop,sp);
        stop.setOnClickListener(v -> { if(tts!=null) tts.stop(); status.setText("SPEECH STOPPED"); });
        TextView foot = new TextView(this);
        foot.setText("HOME  •  APPS  •  CONTROL  •  VOICE");
        foot.setTextColor(Color.GRAY);
        foot.setTextSize(9);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,dp(12),0,0);
        root.addView(foot);
    }


    private void showAppDrawer() {
        pageStart("APP DRAWER", "ALL INSTALLED APPLICATIONS");
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(getPackageManager()).toString(), b.loadLabel(getPackageManager()).toString()));
        for (ResolveInfo app : apps) {
            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(12),dp(10),dp(12),dp(10));
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.rgb(25,24,28)); shape.setCornerRadius(dp(12)); shape.setStroke(dp(1),Color.rgb(90,25,35)); item.setBackground(shape);
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(app.loadIcon(getPackageManager())); } catch(Exception ignored) {}
            item.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
            TextView name = label(app.loadLabel(getPackageManager()).toString());
            name.setTextColor(Color.WHITE); name.setTextSize(15); name.setPadding(dp(12),0,0,0);
            item.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            item.setOnClickListener(v -> {
                try { Intent launch = getPackageManager().getLaunchIntentForPackage(app.activityInfo.packageName); if (launch != null) startActivity(launch); } catch(Exception ignored) {}
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
            p.setMargins(0,dp(5),0,dp(5)); list.addView(item,p);
        }
        if (apps.isEmpty()) list.addView(label("No launchable apps were found."));
        scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addBack();
    }

    private void showControlCentre() {
        pageStart("CONTROL CENTRE", "QUICK SYSTEM SHORTCUTS");
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        addTileRow(grid, "WI-FI / INTERNET", "Open connectivity settings", () -> openSettings(Settings.ACTION_WIFI_SETTINGS));
        addTileRow(grid, "BLUETOOTH", "Manage paired devices", () -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        addTileRow(grid, "AIRPLANE MODE", "Open network settings", () -> openSettings(Settings.ACTION_WIRELESS_SETTINGS));
        addTileRow(grid, "DISPLAY BRIGHTNESS", "Adjust DOOM screen brightness", null);
        SeekBar bright = new SeekBar(this);
        bright.setMax(100); bright.setProgress((int)(savedBrightness*100));
        bright.setProgressTintList(android.content.res.ColorStateList.valueOf(red));
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s,int p,boolean u) {
                savedBrightness=Math.max(0.05f,p/100f);
                android.view.WindowManager.LayoutParams lp=getWindow().getAttributes();
                lp.screenBrightness=savedBrightness; getWindow().setAttributes(lp);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        grid.addView(bright);
        addTileRow(grid, "MEDIA VOLUME", "Adjust phone media volume", null);
        SeekBar volume = new SeekBar(this);
        AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
        volume.setMax(am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        volume.setProgress(am.getStreamVolume(AudioManager.STREAM_MUSIC));
        volume.setProgressTintList(android.content.res.ColorStateList.valueOf(red));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s,int p,boolean u) { if(u) am.setStreamVolume(AudioManager.STREAM_MUSIC,p,0); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        grid.addView(volume);
        ScrollView scroll=new ScrollView(this); scroll.addView(grid);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addBack();
        note("Android restricts apps from silently toggling some system radios. These tiles open the official settings screens.");
    }

    private void showNotifications() {
        pageStart("NOTIFICATIONS", "PRIVACY-FIRST MODE");
        TextView message = label("Notification reading is disabled in this build. DOOM does not request access to WhatsApp, Instagram, OTPs, or other app notifications.");
        message.setTextColor(Color.WHITE);
        message.setTextSize(15);
        message.setPadding(dp(12),dp(24),dp(12),dp(24));
        root.addView(message, new LinearLayout.LayoutParams(-1,0,1));
        addBack();
    }

    private void pageStart(String heading,String subheading) {
        root.removeAllViews();
        TextView h=label("DOOM  /  "+heading); h.setTextColor(red); h.setTextSize(23); h.setTypeface(null,Typeface.BOLD); h.setGravity(Gravity.CENTER);
        root.addView(h);
        TextView s=label(subheading); s.setGravity(Gravity.CENTER); root.addView(s);
    }
    private void addBack() {
        Button b=button("←  BACK TO DOOM");
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50)); p.topMargin=dp(10); root.addView(b,p);
        b.setOnClickListener(v -> buildHome());
    }
    private void addTileRow(LinearLayout parent,String title,String sub,Runnable action) {
        LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL); tile.setPadding(dp(14),dp(10),dp(14),dp(10));
        GradientDrawable d=new GradientDrawable(); d.setColor(Color.rgb(25,24,28)); d.setCornerRadius(dp(13)); d.setStroke(dp(1),Color.rgb(90,25,35)); tile.setBackground(d);
        TextView a=label(title); a.setTextColor(Color.WHITE); a.setTypeface(null,Typeface.BOLD); tile.addView(a);
        TextView b=label(sub); b.setTextColor(Color.LTGRAY); tile.addView(b);
        if(action!=null) tile.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(9); parent.addView(tile,p);
    }
    private void note(String s) { TextView t=label(s); t.setTextColor(Color.GRAY); t.setTextSize(10); root.addView(t); }
    private TextView label(String s) { TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.LTGRAY); t.setTextSize(12); t.setPadding(dp(4),dp(5),dp(4),dp(5)); return t; }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    private Button button(String text) {
        Button b=new Button(this); b.setText(text); b.setTextColor(Color.WHITE); b.setTextSize(12);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(125,12,28))); return b;
    }
    private void openSettings(String action) { try { startActivity(new Intent(action)); } catch(Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); } }

    private void startListening() {
        if(recognizer==null) { status.setText("SPEECH RECOGNITION UNAVAILABLE"); return; }
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7); return; }
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN"); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);
        try { recognizer.startListening(i); } catch(Exception e) { status.setText("COULD NOT START LISTENING"); }
    }
    private void handleCommand(String raw) {
        String s=raw.toLowerCase(Locale.ROOT); transcript.setText("YOU: "+raw);
        if(s.contains("shut up")||s.contains("stop speaking")||s.contains("चुप")) { if(tts!=null) tts.stop(); status.setText("SPEECH STOPPED"); return; }
        if(s.contains("youtube")) launch("com.google.android.youtube","Opening YouTube.");
        else if(s.contains("whatsapp")) launch("com.whatsapp","Opening WhatsApp.");
        else if(s.contains("instagram")) launch("com.instagram.android","Opening Instagram.");
        else if(s.contains("control centre")||s.contains("control center")) showControlCentre();
        else if(s.contains("notification")) showNotifications();
        else if(s.contains("time")||s.contains("समय")) speak("The time is "+new java.text.SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date()));
        else if(s.contains("date")||s.contains("तारीख")) speak("Today is "+new java.text.SimpleDateFormat("dd MMMM yyyy",Locale.getDefault()).format(new Date()));
        else speak("I heard you say "+raw+". This command is not configured yet.");
    }
    private void launch(String pkg,String message) { speak(message); Intent i=getPackageManager().getLaunchIntentForPackage(pkg); if(i!=null) startActivity(i); else speak("That app is not installed."); }
    private void speak(String text) {
        if(tts==null) return;
        boolean hindi=text.matches("(?s).*[ऀ-ॿ].*");
        tts.setLanguage(hindi?new Locale("hi","IN"):new Locale("en","IN"));
        tts.setPitch(0.66f); tts.setSpeechRate(0.86f);
        tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"DOOM_UTTERANCE");
    }
    @Override protected void onDestroy() {
        if(recognizer!=null) recognizer.destroy();
        if(tts!=null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    private class DoomMask extends View {
        private final Paint p=new Paint(3);
        DoomMask(android.content.Context c) { super(c); }
        protected void onDraw(Canvas c) {
            super.onDraw(c); float w=getWidth(), h=getHeight(); c.save(); c.translate(w/2f,h/2f);
            p.setShader(new RadialGradient(0,0,w*.48f,new int[]{Color.rgb(75,12,24),Color.rgb(18,12,17),bg},null,Shader.TileMode.CLAMP));
            c.drawCircle(0,0,w*.43f,p); p.setShader(null);
            Path helmet=new Path(); helmet.moveTo(-w*.30f,-h*.22f); helmet.lineTo(-w*.22f,-h*.39f); helmet.lineTo(0,-h*.46f); helmet.lineTo(w*.22f,-h*.39f); helmet.lineTo(w*.30f,-h*.22f); helmet.lineTo(w*.25f,h*.25f); helmet.lineTo(0,h*.43f); helmet.lineTo(-w*.25f,h*.25f); helmet.close();
            p.setColor(Color.rgb(34,35,40)); p.setStyle(Paint.Style.FILL); c.drawPath(helmet,p);
            p.setColor(red); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(3)); c.drawPath(helmet,p); p.setStyle(Paint.Style.FILL);
            Path visor=new Path(); visor.moveTo(-w*.24f,-h*.17f); visor.lineTo(-w*.13f,-h*.27f); visor.lineTo(w*.13f,-h*.27f); visor.lineTo(w*.24f,-h*.17f); visor.lineTo(w*.12f,-h*.04f); visor.lineTo(-w*.12f,-h*.04f); visor.close();
            p.setShader(new LinearGradient(-w*.2f,0,w*.2f,0,new int[]{Color.rgb(120,8,22),Color.rgb(255,50,65),Color.rgb(120,8,22)},null,Shader.TileMode.CLAMP)); c.drawPath(visor,p); p.setShader(null);
            p.setColor(Color.rgb(180,185,195)); Path nose=new Path(); nose.moveTo(0,-h*.02f); nose.lineTo(-w*.07f,h*.18f); nose.lineTo(0,h*.22f); nose.lineTo(w*.07f,h*.18f); nose.close(); c.drawPath(nose,p);
            p.setColor(Color.rgb(16,17,21)); c.drawRoundRect(-w*.15f,h*.25f,w*.15f,h*.34f,dp(5),dp(5),p);
            p.setColor(red); c.drawRect(-w*.08f,h*.29f,w*.08f,h*.30f,p);
            p.setColor(Color.rgb(130,130,140)); p.setStrokeWidth(dp(2)); c.drawLine(-w*.30f,-h*.1f,-w*.24f,h*.25f,p); c.drawLine(w*.30f,-h*.1f,w*.24f,h*.25f,p);
            c.restore();
        }
    }
}