package com.capcutlite.editor;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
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
        choose.setOnClickListener(
            v -> videoPicker.launch("video/*")
        );
        root.addView(choose);

        Button stop = new Button(this);
        stop.setText("वीडियो रोकें");
        stop.setOnClickListener(v -> {
            if (player != null) {
                player.pause();
                status.setText("वीडियो रुका हुआ है");
            }
        });
        root.addView(stop);

        player = new ExoPlayer.Builder(this).build();
        preview.setPlayer(player);

        setContentView(root);
    }

    private void playVideo(Uri uri) {
        if (player == null) return;

        status.setText("वीडियो लोड हो रहा है...");

        player.setMediaItem(MediaItem.fromUri(uri));
        player.prepare();
        player.play();

        status.setText("वीडियो चल रहा है");
        Toast.makeText(
            this,
            "Video Loaded",
            Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }

        super.onDestroy();
    }
}
