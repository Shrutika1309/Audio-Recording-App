package com.example.audiorecorder;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE = 100;
    private MediaRecorder mediaRecorder;
    private String outputFilePath;
    private boolean isRecording = false;
    private boolean isPaused = false;

    private ImageButton btnRecord, btnPause, btnStop;
    private RecyclerView recordingsRecyclerView;
    private RecordingsAdapter recordingsAdapter;
    private List<File> recordingsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRecord = findViewById(R.id.btnRecord);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);
        recordingsRecyclerView = findViewById(R.id.recordingsRecyclerView);

        setupRecyclerView();
        requestPermissionsIfNeeded();

        btnRecord.setOnClickListener(v -> {
            if (!isRecording && hasPermissions()) {
                startRecording();
            }
        });

        btnPause.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && mediaRecorder != null && isRecording && !isPaused) {
                mediaRecorder.pause();
                isPaused = true;
                Toast.makeText(this, "Recording paused", Toast.LENGTH_SHORT).show();
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && mediaRecorder != null && isPaused) {
                mediaRecorder.resume();
                isPaused = false;
                Toast.makeText(this, "Recording resumed", Toast.LENGTH_SHORT).show();
            }
        });

        btnStop.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording();
            }
        });
    }

    private void setupRecyclerView() {
        recordingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadRecordings();
        recordingsAdapter = new RecordingsAdapter(this, recordingsList);
        recordingsRecyclerView.setAdapter(recordingsAdapter);
    }

    private void loadRecordings() {
        File dir = getExternalFilesDir("AudioRecordings");
        if (dir != null && dir.exists()) {
            File[] files = dir.listFiles();
            recordingsList.clear();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) recordingsList.add(file);
                }
            }
        }
    }

    private void startRecording() {
        File dir = getExternalFilesDir("AudioRecordings");
        if (dir != null && !dir.exists()) dir.mkdirs();

        outputFilePath = new File(dir, "recording_" + System.currentTimeMillis() + ".mp3").getAbsolutePath();

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mediaRecorder.setOutputFile(outputFilePath);

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            isPaused = false;
            Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show();
        } catch (IOException | IllegalStateException e) {
            Toast.makeText(this, "Recording failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }

    private void stopRecording() {
        try {
            mediaRecorder.stop();
        } catch (RuntimeException e) {
            Toast.makeText(this, "Stop failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        mediaRecorder.release();
        mediaRecorder = null;
        isRecording = false;
        isPaused = false;

        Toast.makeText(this, "Recording saved", Toast.LENGTH_SHORT).show();
        loadRecordings();
        recordingsAdapter.notifyDataSetChanged();
    }

    private boolean hasPermissions() {
        boolean recordAudio = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        boolean writeStorage = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        return recordAudio && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || writeStorage);
    }

    private void requestPermissionsIfNeeded() {
        List<String> permissions = new ArrayList<>();
        if (!hasPermissions()) {
            permissions.add(Manifest.permission.RECORD_AUDIO);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
            ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        for (int result : grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission denied. App cannot function.", Toast.LENGTH_LONG).show();
                return;
            }
        }
        Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show();
    }
}
