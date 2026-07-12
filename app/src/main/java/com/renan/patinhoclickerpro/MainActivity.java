package com.renan.patinhoclickerpro;

import android.app.Activity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity implements DuckGameView.AudioController {
    private DuckGameView gameView;
    private MediaPlayer musicPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        musicPlayer = MediaPlayer.create(this, R.raw.duck_breeze_loop);
        if (musicPlayer != null) {
            musicPlayer.setLooping(true);
        }

        gameView = new DuckGameView(this, this);
        setContentView(gameView);
        setMusicVolume(gameView.getSavedMusicVolume());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (musicPlayer != null && gameView != null && gameView.getSavedMusicVolume() > 0f) {
            musicPlayer.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.saveGame();
        if (musicPlayer != null && musicPlayer.isPlaying()) musicPlayer.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (musicPlayer != null) {
            musicPlayer.release();
            musicPlayer = null;
        }
    }

    @Override
    public void setMusicVolume(float value) {
        float safe = Math.max(0f, Math.min(1f, value));
        if (musicPlayer != null) {
            musicPlayer.setVolume(safe * 0.55f, safe * 0.55f);
            if (safe <= 0.001f) {
                if (musicPlayer.isPlaying()) musicPlayer.pause();
            } else if (!musicPlayer.isPlaying()) {
                musicPlayer.start();
            }
        }
    }
}
