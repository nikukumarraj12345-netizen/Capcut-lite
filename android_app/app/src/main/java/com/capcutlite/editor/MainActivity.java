package com.capcutlite.editor;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.widget.EditText;
import android.widget.ScrollView;
import java.util.ArrayList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends ComponentActivity {

    private ExoPlayer player;
    private PlayerView preview;
    private TextView status;
    private ActivityResultLauncher<String> videoPicker;
    private ActivityResultLauncher<Intent> speechLauncher;
    private VoiceAssistant voiceAssistant;
    private GeminiAssistant geminiAssistant;
    private TextView chatMessages;
    private EditText messageInput;
    private ScrollView chatScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        videoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    playVideo(uri);
                }
            }
        );

        voiceAssistant = new VoiceAssistant(this);
        geminiAssistant = new GeminiAssistant();

        speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK &&
                    result.getData() != null) {
                    ArrayList<String> words =
                        result.getData().getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS
                        );
                    if (words != null && !words.isEmpty()) {
                        messageInput.setText(words.get(0));
                    }
                }
            }
        );

        getWindow().setStatusBarColor(Color.rgb(10, 14, 25));
        getWindow().setNavigationBarColor(Color.rgb(10, 14, 25));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 18, 16, 16);
        root.setBackgroundColor(Color.rgb(10, 14, 25));

        TextView heading = new TextView(this);
        heading.setText("CAPCUT LITE");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(25);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(8, 12, 8, 16);
        root.addView(heading);

        status = new TextView(this);
        status.setText("अपना वीडियो चुनें");
        status.setTextColor(Color.rgb(0, 220, 210));
        status.setTextSize(15);
        status.setGravity(Gravity.CENTER);
        status.setPadding(8, 8, 8, 12);
        root.addView(status);

        preview = new PlayerView(this);
        preview.setBackgroundColor(Color.BLACK);
        preview.setUseController(true);

        LinearLayout.LayoutParams previewParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
            );
        previewParams.setMargins(0, 8, 0, 16);
        root.addView(preview, previewParams);

        Button choose = new Button(this);
        choose.setText("वीडियो चुनें");
        choose.setOnClickListener(v -> videoPicker.launch("video/*"));
        root.addView(choose);

        TextView aiTitle = new TextView(this);
        aiTitle.setText("AI ASSISTANT");
        aiTitle.setTextColor(Color.WHITE);
        aiTitle.setTextSize(18);
        aiTitle.setPadding(8, 12, 8, 8);
        root.addView(aiTitle);

        chatMessages = new TextView(this);
        chatMessages.setTextColor(Color.WHITE);
        chatMessages.setText("नमस्ते! अपना सवाल लिखें या बोलें।");
        chatMessages.setPadding(10, 8, 10, 8);

        chatScroll = new ScrollView(this);
        chatScroll.addView(chatMessages);
        root.addView(chatScroll,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 110
            ));

        LinearLayout chatRow = new LinearLayout(this);
        chatRow.setOrientation(LinearLayout.HORIZONTAL);

        messageInput = new EditText(this);
        messageInput.setSingleLine(true);
        messageInput.setHint("यहाँ संदेश लिखें");
        messageInput.setTextColor(Color.WHITE);
        messageInput.setHintTextColor(Color.LTGRAY);
        chatRow.addView(messageInput,
            new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button micButton = new Button(this);
        micButton.setText("बोलें");
        micButton.setOnClickListener(v ->
            speechLauncher.launch(voiceAssistant.getSpeechIntent()));
        chatRow.addView(micButton);

        Button sendButton = new Button(this);
        sendButton.setText("भेजें");
        sendButton.setOnClickListener(v -> sendToAI());
        chatRow.addView(sendButton);

        root.addView(chatRow);

        setContentView(root);
    }

    private void sendToAI() {
        String message = messageInput.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "पहले संदेश लिखें या बोलें",
                Toast.LENGTH_SHORT).show();
            return;
        }

        messageInput.setText("");
        chatMessages.append("\\n\\nआप: " + message);

        geminiAssistant.sendMessage(message,
            new GeminiAssistant.Callback() {
                @Override
                public void onSuccess(String reply) {
                    runOnUiThread(() -> {
                        chatMessages.append("\\nAI: " + reply);
                        chatScroll.post(() ->
                            chatScroll.fullScroll(android.view.View.FOCUS_DOWN));
                        voiceAssistant.speak(reply);
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() ->
                        chatMessages.append("\\nत्रुटि: " + error));
                }
            });
    }

    private void playVideo(Uri uri) {
        releasePlayer();
        player = new ExoPlayer.Builder(this).build();
        preview.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(uri));
        player.prepare();
        player.play();
        status.setText("वीडियो चल रहा है");
        Toast.makeText(this, "वीडियो लोड हो गया", Toast.LENGTH_SHORT).show();
    }

    private void releasePlayer() {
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
        if (voiceAssistant != null) voiceAssistant.release();
        if (geminiAssistant != null) geminiAssistant.shutdown();
    }
}
