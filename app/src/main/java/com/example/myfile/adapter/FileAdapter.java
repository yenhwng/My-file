package com.example.myfile.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myfile.R;
import com.example.myfile.model.MyFile;
import com.google.android.material.bottomsheet.BottomSheetDialog;


import java.util.ArrayList;
import java.util.List;


public class FileAdapter extends RecyclerView.Adapter<FileAdapter.FileViewHolder> {


    public interface OnItemClickListener {
        void onItemClick(MyFile file);
        void onRename(MyFile file);
        void onDelete(MyFile file);
        void onDetail(MyFile file);
        void onSelectionChanged(List<MyFile> selectedFiles);
        void onFileClicked(MyFile file);
    }


    private final List<MyFile> originalFiles = new ArrayList<>();
    private final List<MyFile> files = new ArrayList<>();
    private final List<MyFile> selectedFiles = new ArrayList<>();


    private OnItemClickListener listener;
    private boolean selectionMode = false;


    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }


    public void setData(List<MyFile> newFiles) {
        originalFiles.clear();
        files.clear();
        if (newFiles != null) {
            originalFiles.addAll(newFiles);
            files.addAll(newFiles);
        }
        notifyDataSetChanged();
    }


    public void filter(String keyword) {
        files.clear();
        if (keyword == null || keyword.trim().isEmpty()) {
            files.addAll(originalFiles);
        } else {
            String lowerKeyword = keyword.toLowerCase();
            for (MyFile file : originalFiles) {
                if (file.getName().toLowerCase().contains(lowerKeyword)) {
                    files.add(file);
                }
            }
        }
        notifyDataSetChanged();
    }
    @Override
    public int getItemViewType(int position){
        return viewType;
    }


    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewType == VIEW_TYPE_GRID) ? R.layout.item_file_grid : R.layout.item_file_list;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new FileViewHolder(view);




    }


    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        MyFile file = files.get(position);
        holder.nameText.setText(file.getName());


        holder.itemView.setOnLongClickListener(v -> {
            selectionMode = true;
            toggleSelection(file);
            listener.onSelectionChanged(selectedFiles);
            return true;
        });


        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                toggleSelection(file);
                listener.onSelectionChanged(selectedFiles);
            } else {
                listener.onItemClick(file);
            }
        });


//        holder.ivMore.setOnClickListener(v -> {
//            showPopupMenu(v, file, selectedFiles.size() <= 1);
//        });


        if (file.isDirectory()) {
            holder.icon.setImageResource(R.drawable.ic_folder);
        } else {
            holder.icon.setImageResource(R.drawable.ic_file);
        }


        // Highlight if selected
        if(selectedFiles.contains(file)){
            holder.itemView.setBackgroundColor(Color.LTGRAY);
        }else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }
    }


    private void showPopupMenu(View view, MyFile file, boolean isSingleSelection) {
        PopupMenu popup = new PopupMenu(view.getContext(), view);
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_file_item, popup.getMenu());


        MenuItem renameItem = popup.getMenu().findItem(R.id.action_rename);
        renameItem.setVisible(isSingleSelection);


        popup.setOnMenuItemClickListener(item -> {
            if (listener == null) return false;


            int id = item.getItemId();
            if (id == R.id.action_rename) {
                listener.onRename(file);
                return true;
            } else if (id == R.id.action_delete) {
                listener.onDelete(file);
                return true;
            } else if (id == R.id.action_details) {
                listener.onDetail(file);
                return true;
            } else if (id == R.id.action_copy) {
                // handle copy
                return true;
            } else if (id == R.id.action_move) {
                // handle move
                return true;
            }
            return false;
        });


        popup.show();
    }


    @Override
    public int getItemCount() {
        return files.size();
    }
    public void toggleSelection(MyFile file) {
        if (selectedFiles.contains(file)) {
            selectedFiles.remove(file);
        } else {
            selectedFiles.add(file);
        }
        notifyDataSetChanged();
    }


    public void clearSelection() {
        selectedFiles.clear();
        selectionMode = false;
        notifyDataSetChanged();
        if(listener!=null){
            listener.onSelectionChanged(selectedFiles);
        }
    }


    public List<MyFile> getSelectedFiles() {
        return selectedFiles;
    }






    static class FileViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        ImageView icon;


        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.fileName);
            icon = itemView.findViewById(R.id.fileIcon);
        }
    }




    public static final int VIEW_TYPE_LIST = 0;
    public static final int VIEW_TYPE_GRID = 1;
    private int viewType = VIEW_TYPE_LIST;


    public void setViewType(int type){
        this.viewType = type;
        notifyDataSetChanged();
    }


}
