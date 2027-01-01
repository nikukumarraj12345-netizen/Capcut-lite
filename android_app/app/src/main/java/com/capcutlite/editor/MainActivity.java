package com.capcutlite.editor;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.ArrayList;

public class MainActivity extends ComponentActivity {

    private ExoPlayer player;
    private PlayerView preview;
    private TextView status;
    private TextView chatMessages;
    private EditText messageInput;
    private ScrollView chatScroll;

    private ActivityResultLauncher<String> videoPicker;
    private ActivityResultLauncher<Intent> speechLauncher;

    private VoiceAssistant voiceAssistant;
    private GeminiAssistant geminiAssistant;

    private LinearLayout root;

    private final int BG = Color.rgb(15, 18, 28);
    private final int CARD = Color.rgb(31, 37, 52);
    private final int WHITE = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        voiceAssistant = new VoiceAssistant(this);
        geminiAssistant = new GeminiAssistant();

        videoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    playVideo(uri);
                    showEditorPage();
                }
            }
        );

        speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK &&
                    result.getData() != null) {

                    ArrayList<String> words =
                        result.getData().getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

                    if (words != null && !words.isEmpty()) {
                        String spoken = words.get(0);

                        if (messageInput != null) {
                            messageInput.setText(spoken);
                        } else {
                            voiceAssistant.speak("आपने कहा: " + spoken);
                        }
                    }
                }
            }
        );

        showDashboard();
    }

    private int dp(int value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density);
    }

    private LinearLayout createRoot() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(16));
        layout.setBackgroundColor(BG);
        return layout;
    }

    private TextView makeText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(WHITE);
        text.setTextSize(size);
        text.setGravity(Gravity.CENTER_VERTICAL);
        return text;
    }

    private Button makeButton(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CARD));
        return button;
    }

    private void addTitle(String heading, String subtitle) {
        TextView title = makeText(heading, 25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(8));
        root.addView(title);

        TextView sub = makeText(subtitle, 13);
        sub.setGravity(Gravity.CENTER);
        sub.setTextColor(Color.LTGRAY);
        root.addView(sub);
    }

    private void showDashboard() {
        messageInput = null;
        preview = null;

        root = createRoot();
        addTitle("CAPCUT LITE", "आपका वीडियो और AI क्रिएशन स्टूडियो");

        TextView welcome = makeText(
            "नमस्ते! आप क्या करना चाहते हैं?", 17);
        welcome.setPadding(0, dp(22), 0, dp(12));
        root.addView(welcome);

        addDashboardButton("AI PHOTO",
            "AI Photo फीचर खोलें", () -> showFeaturePage(
                "AI PHOTO",
                "यहाँ AI Photo बनाने और एडिट करने का फीचर जोड़ा जाएगा।",
                "AI Photo processing अभी तैयार नहीं है।"));

        addDashboardButton("AI VIDEO",
            "AI Video फीचर खोलें", () -> showFeaturePage(
                "AI VIDEO",
                "यहाँ AI Video बनाने और वीडियो effects का फीचर जोड़ा जाएगा।",
                "AI Video processing अभी तैयार नहीं है।"));

        addDashboardButton("AI CHAT",
            "AI से बातचीत करें", () -> showChatPage());

        addDashboardButton("VOICE ASSISTANT",
            "बोलकर बातचीत करें", () -> showVoicePage());

        addDashboardButton("VIDEO EDITOR",
            "वीडियो एडिट करें", () -> showEditorPage());

        addDashboardButton("MY PROJECTS",
            "अपने प्रोजेक्ट देखें", () -> showFeaturePage(
                "MY PROJECTS",
                "आपके सेव किए गए प्रोजेक्ट यहाँ दिखाई देंगे।",
                "Project saving और listing अभी जोड़ना बाकी है।"));

        setContentView(root);
    }

    private void addDashboardButton(
        String heading, String description, Runnable action) {

        Button button = makeButton(
            heading + "\n" + description);

        button.setTextSize(16);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(68));

        params.setMargins(0, dp(6), 0, dp(6));
        root.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    private void addBackButton() {
        Button back = makeButton("← वापस Dashboard पर");
        root.addView(back);
        back.setOnClickListener(v -> showDashboard());
    }

    private void showFeaturePage(
        String heading, String description, String note) {

        root = createRoot();
        addBackButton();
        addTitle(heading, description);

        TextView info = makeText(note, 16);
        info.setGravity(Gravity.CENTER);
        info.setPadding(dp(12), dp(30), dp(12), dp(30));
        root.addView(info);

        setContentView(root);
    }

    private void showVoicePage() {
        messageInput = null;
        root = createRoot();

        addBackButton();
        addTitle("VOICE ASSISTANT",
            "हिंदी में बोलकर बातचीत करें");

        TextView info = makeText(
            "माइक दबाकर बोलें। फोन की Speech Recognition सुविधा इस्तेमाल होगी।",
            16);
        info.setPadding(dp(8), dp(25), dp(8), dp(25));
        root.addView(info);

        Button mic = makeButton("🎙 बोलना शुरू करें");
        root.addView(mic);

        mic.setOnClickListener(v -> {
            try {
                speechLauncher.launch(
                    voiceAssistant.getSpeechIntent());
            } catch (Exception e) {
                Toast.makeText(this,
                    "Speech Recognition उपलब्ध नहीं है",
                    Toast.LENGTH_SHORT).show();
            }
        });

        Button test = makeButton("आवाज जाँचें");
        root.addView(test);
        test.setOnClickListener(v ->
            voiceAssistant.speak("नमस्ते, CapCut Lite Voice Assistant"));

        setContentView(root);
    }

    private void showChatPage() {
        root = createRoot();
        addBackButton();
        addTitle("AI CHAT", "AI Assistant से बातचीत करें");

        chatMessages = makeText(
            "AI Assistant\nअपना संदेश लिखें या बोलें।", 15);
        chatMessages.setGravity(Gravity.TOP);
        chatMessages.setPadding(dp(10), dp(10), dp(10), dp(10));

        chatScroll = new ScrollView(this);
        chatScroll.setFillViewport(true);
        chatScroll.addView(chatMessages);

        root.addView(chatScroll,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout chatRow = new LinearLayout(this);
        chatRow.setOrientation(LinearLayout.HORIZONTAL);
        chatRow.setGravity(Gravity.CENTER_VERTICAL);

        messageInput = new EditText(this);
        messageInput.setSingleLine(true);
        messageInput.setHint("यहाँ संदेश लिखें");
        messageInput.setTextColor(WHITE);
        messageInput.setHintTextColor(Color.LTGRAY);

        chatRow.addView(messageInput,
            new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button mic = makeButton("🎙");
        chatRow.addView(mic);
        mic.setOnClickListener(v ->
            speechLauncher.launch(voiceAssistant.getSpeechIntent()));

        Button send = makeButton("भेजें");
        chatRow.addView(send);
        send.setOnClickListener(v -> sendToAI());

        root.addView(chatRow);
        setContentView(root);
    }

    private void sendToAI() {
        if (messageInput == null) return;

        String message =
            messageInput.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this,
                "पहले संदेश लिखें या बोलें",
                Toast.LENGTH_SHORT).show();
            return;
        }

        messageInput.setText("");
        chatMessages.append("\n\nआप: " + message);

        geminiAssistant.sendMessage(message,
            new GeminiAssistant.Callback() {
                @Override
                public void onSuccess(String reply) {
                    runOnUiThread(() -> {
                        chatMessages.append("\nAI: " + reply);
                        chatScroll.post(() ->
                            chatScroll.fullScroll(
                                android.view.View.FOCUS_DOWN));
                        voiceAssistant.speak(reply);
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() ->
                        chatMessages.append("\nत्रुटि: " + error));
                }
            });
    }

    private void showEditorPage() {
        messageInput = null;
        root = createRoot();

        addBackButton();
        addTitle("VIDEO EDITOR",
            "वीडियो चुनें और Preview देखें");

        status = makeText("अपना वीडियो चुनें", 14);
        status.setPadding(0, dp(12), 0, dp(12));
        root.addView(status);

        Button choose = makeButton("वीडियो चुनें");
        root.addView(choose);
        choose.setOnClickListener(v ->
            videoPicker.launch("video/*"));

        preview = new PlayerView(this);
        preview.setUseController(true);
        preview.setBackgroundColor(Color.BLACK);

        root.addView(preview,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220)));

        if (player != null) {
            preview.setPlayer(player);
        }

        TextView note = makeText(
            "अभी इस पेज पर वीडियो चयन और Preview उपलब्ध हैं। " +
            "Trim, Split, Music, Text और Export जैसे editing tools " +
            "अगले चरण में जोड़ने होंगे।", 14);

        note.setPadding(0, dp(16), 0, dp(10));
        root.addView(note);

        Button editButton = makeButton("✂ Trim और Export खोलें");
        root.addView(editButton);
        editButton.setOnClickListener(v ->
            startActivity(new Intent(this, VideoEditorActivity.class)));

        setContentView(root);
    }

    private void playVideo(Uri uri) {
        releasePlayer();

        player = new ExoPlayer.Builder(this).build();

        if (preview != null) {
            preview.setPlayer(player);
        }

        player.setMediaItem(MediaItem.fromUri(uri));
        player.prepare();
        player.play();

        if (status != null) {
            status.setText("वीडियो चल रहा है");
        }

        Toast.makeText(this,
            "वीडियो लोड हो गया", Toast.LENGTH_SHORT).show();
    }

    private void releasePlayer() {
        if (preview != null) {
            preview.setPlayer(null);
        }

        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        releasePlayer();

        if (voiceAssistant != null) {
            voiceAssistant.release();
        }

        if (geminiAssistant != null) {
            geminiAssistant.shutdown();
        }
    }
}
