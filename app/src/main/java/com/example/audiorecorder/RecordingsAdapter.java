package com.example.audiorecorder;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class RecordingsAdapter extends RecyclerView.Adapter<RecordingsAdapter.ViewHolder> {

    private final List<File> recordings;
    private final Context context;
    private MediaPlayer mediaPlayer;

    public RecordingsAdapter(Context context, List<File> recordings) {
        this.context = context;
        this.recordings = recordings;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recording, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        File file = recordings.get(position);
        holder.fileName.setText(file.getName());

        holder.btnPlayPause.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
                holder.btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            } else {
                mediaPlayer = MediaPlayer.create(context, Uri.fromFile(file));
                if (mediaPlayer != null) {
                    mediaPlayer.setOnCompletionListener(mp -> {
                        holder.btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
                        mp.release();
                        mediaPlayer = null;
                    });
                    mediaPlayer.start();
                    holder.btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
                } else {
                    Toast.makeText(context, "Cannot play file", Toast.LENGTH_SHORT).show();
                }
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (file.delete()) {
                recordings.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Recording deleted", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnRename.setOnClickListener(v -> showRenameDialog(file, position));

        holder.btnShare.setOnClickListener(v -> {
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".provider", file);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("audio/mp3");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(intent, "Share Recording"));
        });
    }

    private void showRenameDialog(File file, int position) {
        EditText input = new EditText(context);
        input.setText(file.getName().replace(".mp3", ""));
        new AlertDialog.Builder(context)
                .setTitle("Rename Recording")
                .setView(input)
                .setPositiveButton("Rename", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        File newFile = new File(file.getParent(), newName + ".mp3");
                        if (file.renameTo(newFile)) {
                            recordings.set(position, newFile);
                            notifyItemChanged(position);
                            Toast.makeText(context, "Renamed successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Rename failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return recordings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView fileName;
        ImageButton btnPlayPause, btnDelete, btnRename, btnShare;

        public ViewHolder(View itemView) {
            super(itemView);
            fileName = itemView.findViewById(R.id.fileName);
            btnPlayPause = itemView.findViewById(R.id.btnPlayPause);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnRename = itemView.findViewById(R.id.btnRename);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
    }
}
