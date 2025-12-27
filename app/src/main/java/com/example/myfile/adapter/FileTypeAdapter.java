package com.example.myfile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myfile.R;
import com.example.myfile.model.FileTypeItem;


import java.util.List;


public class FileTypeAdapter extends RecyclerView.Adapter<FileTypeAdapter.ViewHolder> {
    public interface OnFileTypeClickListener {
        void onFileTypeClick(FileTypeItem item);
    }


    private List<FileTypeItem> list;
    private OnFileTypeClickListener listener;


    public FileTypeAdapter(List<FileTypeItem> list, OnFileTypeClickListener listener) {
        this.list = list;
        this.listener = listener;
    }




    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file_type, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull FileTypeAdapter.ViewHolder holder, int position) {
        FileTypeItem item = list.get(position);
        holder.imgIcon.setImageResource(item.getIconResId());
        holder.txtName.setText(item.getName());

        if (item.isDirectory()) {
            holder.txtCount.setVisibility(View.VISIBLE);
            holder.txtCount.setText(String.valueOf(item.getCount()));
        } else {
            holder.txtCount.setVisibility(View.GONE); // Ẩn nếu là file
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFileTypeClick(item);
            }
        });
    }






    @Override
    public int getItemCount() {
        return list.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtName, txtCount;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtName = itemView.findViewById(R.id.txtName);
            txtCount = itemView.findViewById(R.id.txtCount);
        }
    }
}