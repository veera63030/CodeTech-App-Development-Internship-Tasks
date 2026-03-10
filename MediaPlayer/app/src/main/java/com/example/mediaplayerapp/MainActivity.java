package com.example.mediaplayerapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.media.AudioManager;
import android.content.Context;

public class MainActivity extends AppCompatActivity implements AudioAdapter.OnAudioClickListener {

    private static final int PERMISSION_REQUEST_CODE = 100;
    
    private RecyclerView recyclerView;
    private AudioAdapter audioAdapter;
    private List<AudioFile> audioFiles;
    private List<AudioFile> filteredAudioFiles;
    
    private MediaPlayer mediaPlayer;
    private ImageButton btnPlay, btnPause, btnSkipNext, btnSkipPrevious;
    private SeekBar seekBar;
    private TextView tvCurrentTime, tvTotalTime, tvSongTitle;
    private EditText etSearch;
    
    private Handler handler;
    private int currentPosition = -1;
    private boolean isPlaying = false;

    private final AudioManager.OnAudioFocusChangeListener focusChangeListener = focusChange -> {
        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_GAIN:
                // YouTube/Instagram is closed!
                if (mediaPlayer != null) {
                    mediaPlayer.setVolume(1.0f, 1.0f); // Restore volume
                    if (isPlaying) {
                        mediaPlayer.start(); // This resumes the music
                    }
                }
                break;

            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                // YouTube/Instagram started!
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    // Notice we DON'T set isPlaying = false here.
                    // We keep it true so GAIN knows to resume.
                }
                break;

            case AudioManager.AUDIOFOCUS_LOSS:
                // Another music app started permanently
                pauseAudio();
                break;

            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                // Notification "ding" happened
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.setVolume(0.2f, 0.2f);
                }
                break;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        handler = new Handler();
        
        initializeViews();
        setupRecyclerView();
        setupSearchBar();
        
        if (checkPermission()) {
            loadAudioFiles();
        } else {
            requestPermission();
        }
        
        setupMediaControls();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);
        btnSkipNext = findViewById(R.id.btnSkipNext);
        btnSkipPrevious = findViewById(R.id.btnSkipPrevious);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        tvSongTitle = findViewById(R.id.tvSongTitle);
        etSearch = findViewById(R.id.etSearch);
    }

    private void setupRecyclerView() {
        audioFiles = new ArrayList<>();
        filteredAudioFiles = new ArrayList<>();
        audioAdapter = new AudioAdapter(filteredAudioFiles, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(audioAdapter);
    }

    private void setupSearchBar() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAudioFiles(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterAudioFiles(String query) {
        filteredAudioFiles.clear();
        
        if (query.isEmpty()) {
            filteredAudioFiles.addAll(audioFiles);
        } else {
            String lowerCaseQuery = query.toLowerCase(Locale.getDefault());
            for (AudioFile audioFile : audioFiles) {
                if (audioFile.getTitle().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery) ||
                    audioFile.getArtist().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    filteredAudioFiles.add(audioFile);
                }
            }
        }
        
        audioAdapter.notifyDataSetChanged();
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_AUDIO},
                    PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadAudioFiles();
            } else {
                Toast.makeText(this, "Permission denied. Cannot access audio files.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadAudioFiles() {
        audioFiles.clear();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA
        };
        
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        try (Cursor cursor = getContentResolver().query(uri, projection, selection, null,
                MediaStore.Audio.Media.TITLE + " ASC")) {

            if (cursor != null && cursor.moveToFirst()) {
                int idColumn = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
                int titleColumn = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
                int artistColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
                int durationColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
                int dataColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);

                do {
                    long id = cursor.getLong(idColumn);
                    String title = cursor.getString(titleColumn);
                    String artist = cursor.getString(artistColumn);
                    long duration = cursor.getLong(durationColumn);
                    String path = cursor.getString(dataColumn);

                    if (title == null) title = "Unknown";
                    if (artist == null) artist = "Unknown Artist";

                    audioFiles.add(new AudioFile(id, title, artist, duration, path));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading audio files", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        
        filteredAudioFiles.clear();
        filteredAudioFiles.addAll(audioFiles);
        audioAdapter.notifyDataSetChanged();
        
        if (audioFiles.isEmpty()) {
            Toast.makeText(this, "No audio files found on device", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupMediaControls() {
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playAudio();
            }
        });
        
        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseAudio();
            }
        });
        
        btnSkipNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                skipNext();
            }
        });
        
        btnSkipPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                skipPrevious();
            }
        });
        
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    @Override
    public void onAudioClick(int position) {
        currentPosition = getOriginalPosition(position);
        playAudioAtPosition(currentPosition);
    }

    private int getOriginalPosition(int filteredPosition) {
        if (filteredPosition < 0 || filteredPosition >= filteredAudioFiles.size()) {
            return 0;
        }
        AudioFile selectedFile = filteredAudioFiles.get(filteredPosition);
        return audioFiles.indexOf(selectedFile);
    }

    private void playAudioAtPosition(int position) {
        if (position < 0 || position >= audioFiles.size()) return;

        AudioFile audioFile = audioFiles.get(position);

        // 1. Initialize AudioManager
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        // 2. Request Focus
        int result = audioManager.requestAudioFocus(focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN);

        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Stop and release current player if it exists
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }

            mediaPlayer = new MediaPlayer();

            try {
                mediaPlayer.setDataSource(audioFile.getPath());
                mediaPlayer.prepare();
                mediaPlayer.start();
                isPlaying = true;

                // Update UI elements
                tvSongTitle.setText(audioFile.getTitle());
                seekBar.setMax(mediaPlayer.getDuration());
                tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));

                updateSeekBar();
                updatePlayPauseButtons();

                // Set listener for when the song finishes to play next
                mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        skipNext();
                    }
                });

                // Highlight the currently playing item in the list
                audioAdapter.setCurrentlyPlaying(position);

            } catch (IOException e) {
                Toast.makeText(this, "Error playing audio file", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "Cannot play audio: System denied focus", Toast.LENGTH_SHORT).show();
        }
    }

    private void playAudio() {
        if (mediaPlayer == null && !audioFiles.isEmpty()) {
            currentPosition = 0;
            playAudioAtPosition(0);
        } else if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            isPlaying = true;
            updatePlayPauseButtons();
            updateSeekBar();
        }
    }

    private void pauseAudio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
            updatePlayPauseButtons();

            // Give the "talking stick" back to the system
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            audioManager.abandonAudioFocus(focusChangeListener);
        }
    }

    private void skipNext() {
        if (audioFiles.isEmpty()) return;
        
        currentPosition++;
        if (currentPosition >= audioFiles.size()) {
            currentPosition = 0;
        }
        playAudioAtPosition(currentPosition);
    }

    private void skipPrevious() {
        if (audioFiles.isEmpty()) return;
        
        /*if (mediaPlayer != null && mediaPlayer.getCurrentPosition() > 3000) {
            mediaPlayer.seekTo(0);
            return;
        }*/
        
        currentPosition--;
        if (currentPosition < 0) {
            currentPosition = audioFiles.size() - 1;
        }
        playAudioAtPosition(currentPosition);
    }

    private void updateSeekBar() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isPlaying) {
                    try {
                        seekBar.setProgress(mediaPlayer.getCurrentPosition());
                        tvCurrentTime.setText(formatTime(mediaPlayer.getCurrentPosition()));
                        handler.postDelayed(this, 1000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }, 1000);
    }

    private void updatePlayPauseButtons() {
        if (isPlaying) {
            btnPlay.setVisibility(View.GONE);
            btnPause.setVisibility(View.VISIBLE);
        } else {
            btnPlay.setVisibility(View.VISIBLE);
            btnPause.setVisibility(View.GONE);
        }
    }

    private String formatTime(int milliseconds) {
        int seconds = (milliseconds / 1000) % 60;
        int minutes = (milliseconds / (1000 * 60)) % 60;
        int hours = (milliseconds / (1000 * 60 * 60));

        if (hours > 0) {
            return String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}
