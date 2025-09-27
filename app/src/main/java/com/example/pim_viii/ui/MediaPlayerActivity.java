package com.example.pim_viii.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pim_viii.R; // For layout ID R.layout.activity_media_player
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.util.Util;


public class MediaPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_MEDIA_URL = "extra_media_url";
    public static final String EXTRA_MEDIA_TITLE = "extra_media_title"; // Optional

    private PlayerView playerView;
    private ExoPlayer player;

    private String mediaUrl;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media_player); // Ensure this layout exists

        // Keep screen on while media is playing
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        playerView = findViewById(R.id.playerView);

        mediaUrl = getIntent().getStringExtra(EXTRA_MEDIA_URL);
        String mediaTitle = getIntent().getStringExtra(EXTRA_MEDIA_TITLE); // Optional: Use for action bar title

        if (mediaTitle != null && getSupportActionBar() != null) {
            getSupportActionBar().setTitle(mediaTitle);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show back button
        }


        if (mediaUrl == null || mediaUrl.isEmpty()) {
            // Handle error: No media URL provided
            // For example, show a Toast and finish the activity
            // Toast.makeText(this, "Media URL not found", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
    }

    private void initializePlayer() {
        if (mediaUrl == null) {
            return; // Should have been caught in onCreate
        }

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        // Construct a MediaItem.
        // For HTTP sources, ensure your URL is complete and accessible.
        // Also ensure your app has INTERNET permission.
        // The URL should ideally be the direct path to the media file,
        // e.g., "http://yourserver.com/path/to/video.mp4"
        // If your mediaUrl from Conteudo.getArquivoPath() is a relative path from your base API URL,
        // you might need to prepend Constants.BASE_URL if it's not already a full URL.
        // For example: Uri mediaUri = Uri.parse(com.example.pim_viii.utils.Constants.BASE_URL + mediaUrl);
        // However, if getArquivoPath() already returns a full URL (e.g. from S3 or other storage), use it directly.
        Uri mediaUri = Uri.parse(mediaUrl);
        MediaItem mediaItem = MediaItem.fromUri(mediaUri);

        player.setMediaItem(mediaItem);
        player.prepare();
        player.play(); // Autoplay
    }

    private void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Util.SDK_INT > 23) { // Android API level 24 and above
            initializePlayer();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi(); // Optional: For a more immersive experience
        if ((Util.SDK_INT <= 23 || player == null)) { // Android API level 23 and below, or if player was released
            initializePlayer();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (Util.SDK_INT <= 23) { // Android API level 23 and below
            releasePlayer();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (Util.SDK_INT > 23) { // Android API level 24 and above
            releasePlayer();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Go back to the previous activity
        return true;
    }

    private void hideSystemUi() {
        // Enables regular immersive mode.
        // For "lean back" mode, remove SYSTEM_UI_FLAG_IMMERSIVE.
        // Or for sticky immersive mode, replace it with SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE
                // Set the content to appear under the system bars so that the
                // content doesn't resize when the system bars hide and show.
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                // Hide the nav bar and status bar
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }
}
