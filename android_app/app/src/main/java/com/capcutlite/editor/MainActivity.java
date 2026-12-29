package com.capcutlite.editor;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.SeekBar;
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

    private TextView timeLabel;
private SeekBar timeline;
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
        choose.setOnClickListener(v -> videoPicker.launch("video/*"));
        root.addView(choose);
Button play = new Button(this);
play.setText("▶ वीडियो चलाएँ");
play.setOnClickListener(v -> {
    if (player != null) player.play();
});
root.addView(play);

Button pause = new Button(this);
pause.setText("Ⅱ वीडियो रोकें");
pause.setOnClickListener(v -> {
    if (player != null) player.pause();
});
root.addView(pause);
      
        setContentView(root);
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
    }
}
