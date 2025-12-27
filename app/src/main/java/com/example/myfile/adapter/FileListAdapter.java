package com.example.myfile.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myfile.R;

import java.io.File;
import java.util.List;


public class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.ViewHolder> {


    private List<File> files;


    public FileListAdapter(List<File> files) {
        this.files = files;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file_type, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        File file = files.get(position);
        holder.txtFileName.setText(file.getName());

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            int count = (children != null) ? children.length : 0;
            holder.txtCount.setVisibility(View.VISIBLE);
            holder.txtCount.setText(count + " items");
            holder.icon.setImageResource(R.drawable.ic_folder);
        } else {
            holder.txtCount.setVisibility(View.GONE);  // Ẩn số item nếu là file

            String name = file.getName().toLowerCase();
            if (name.endsWith(".jpg") || name.endsWith(".png") || name.endsWith(".jpeg")) {
                holder.icon.setImageResource(R.drawable.ic_image);
            } else if (name.endsWith(".mp4") || name.endsWith(".mkv")) {
                holder.icon.setImageResource(R.drawable.ic_video);
            } else if (name.endsWith(".pdf") || name.endsWith(".docx") || name.endsWith(".txt")) {
                holder.icon.setImageResource(R.drawable.ic_document);
            } else if (name.endsWith(".zip") || name.endsWith(".rar")) {
                holder.icon.setImageResource(R.drawable.ic_zip);
            } else {
                holder.icon.setImageResource(R.drawable.ic_file);
            }
        }

        holder.itemView.setOnClickListener(v -> openFile(v.getContext(), file));
    }



    @Override
    public int getItemCount() {
        return files.size();
    }


    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtFileName;
        TextView txtCount;
        ImageView icon;


        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtFileName = itemView.findViewById(R.id.txtName);
            txtCount = itemView.findViewById(R.id.txtCount);
            icon = itemView.findViewById(R.id.imgIcon);
        }
    }

    private void openFile(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            String mime = getMimeType(file.getName());

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Can't open", Toast.LENGTH_SHORT).show();
        }
    }

    private String getMimeType(String filename) {
        String ext = MimeTypeMap.getFileExtensionFromUrl(filename);
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
    }
    public void updateData(List<File> newFiles) {
        this.files = newFiles;
        notifyDataSetChanged();
    }
}
