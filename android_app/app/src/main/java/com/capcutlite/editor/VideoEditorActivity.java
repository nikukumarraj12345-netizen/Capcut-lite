package com.capcutlite.editor;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.media3.transformer.Transformer;
import androidx.media3.transformer.EditedMediaItem;
import androidx.media3.transformer.Composition;
import androidx.media3.transformer.ExportResult;
import androidx.media3.transformer.ExportException;

import android.os.Bundle;
import android.os.Environment;
import android.net.Uri;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.*;
import java.io.File;

public class VideoEditorActivity extends ComponentActivity {
    private ExoPlayer player;
    private PlayerView playerView;
    private Uri videoUri;
    private EditText startInput, endInput;
    private TextView status;
    private Button exportButton;
    private Transformer transformer;
    private ActivityResultLauncher<String> picker;

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(15);
        t.setPadding(dp(5), dp(8), dp(5), dp(8));
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(Color.rgb(43,93,180)));
        return b;
    }

    private EditText edit(String value) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(value);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setInputType( android.text.InputType.TYPE_CLASS_NUMBER |
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(15,18,28));
        getWindow().setNavigationBarColor(Color.rgb(15,18,28));

        picker = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    videoUri = uri;
                    playVideo(uri);
                }
            });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(12),dp(16),dp(16));
        root.setBackgroundColor(Color.rgb(15,18,28));

        TextView heading = text("CAPCUT LITE — VIDEO EDITOR");
        heading.setTextSize(20);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(heading);

        status = text("पहले अपना वीडियो चुनें");
        root.addView(status);

        Button choose = button("वीडियो चुनें");
        root.addView(choose);
        choose.setOnClickListener(v -> picker.launch("video/*"));

        playerView = new PlayerView(this);
        playerView.setUseController(true);
        root.addView(playerView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(220)));

        root.addView(text("Start Time (सेकंड)"));
        startInput = edit("0");
        root.addView(startInput);

        root.addView(text("End Time (सेकंड)"));
        endInput = edit("10");
        root.addView(endInput);

        exportButton = button("Trim करके MP4 Export करें");
        root.addView(exportButton);
        exportButton.setOnClickListener(v -> exportVideo());

        Button back = button("वापस");
        root.addView(back);
        back.setOnClickListener(v -> finish());

        setContentView(root);
    }

    private void playVideo(Uri uri) {
        if (player != null) {
            playerView.setPlayer(null);
            player.release();
        }
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(uri));
        player.prepare();
        player.play();
        status.setText("वीडियो लोड हो गया");
    }

    private void exportVideo() {
        if (videoUri == null) {
            status.setText("पहले वीडियो चुनें");
            return;
        }

        final double start, end;
        try {
            start = Double.parseDouble(startInput.getText().toString().trim());
            end = Double.parseDouble(endInput.getText().toString().trim());
        } catch (Exception e) {
            status.setText("समय सही नंबर में डालें");
            return;
        }

        if (start < 0 || end <= start) {
            status.setText("End Time, Start Time से बड़ा होना चाहिए");
            return;
        }

        if (player != null && player.getDuration() > 0 &&
            end * 1000 > player.getDuration()) {
            status.setText("End Time वीडियो की अवधि से ज्यादा है");
            return;
        }

        File folder = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        if (folder == null || (!folder.exists() && !folder.mkdirs())) {
            status.setText("Export फ़ोल्डर नहीं बन पाया");
            return;
        }

        File output = new File(folder,
            "CapCut_Trim_" + System.currentTimeMillis() + ".mp4");

        MediaItem item = new MediaItem.Builder()
            .setUri(videoUri)
            .setClippingConfiguration(
                new MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs((long)(start * 1000))
                    .setEndPositionMs((long)(end * 1000))
                    .build())
            .build();

        EditedMediaItem edited = new EditedMediaItem.Builder(item).build();
        exportButton.setEnabled(false);
        status.setText("वीडियो Export हो रहा है...");

        transformer = new Transformer.Builder(this)
            .addListener(new Transformer.Listener() {
                @Override
                public void onCompleted(
                    Composition composition, ExportResult result) {
                    runOnUiThread(() -> {
                        exportButton.setEnabled(true);
                        status.setText("Export पूरा!\n" +
                            output.getAbsolutePath());
                    });
                }

                @Override
                public void onError(
                    Composition composition, ExportResult result,
                    ExportException exception) {
                    runOnUiThread(() -> {
                        exportButton.setEnabled(true);
                        status.setText("Export Error: " +
                            exception.getMessage());
                    });
                }
            }).build();

        try {
            transformer.start(edited, output.getAbsolutePath());
        } catch (Exception e) {
            exportButton.setEnabled(true);
            status.setText("Export शुरू नहीं हुआ: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            playerView.setPlayer(null);
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
