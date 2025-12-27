package com.example.myfile.view.fragments;

import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfile.R;
import com.example.myfile.adapter.FileTypeAdapter;
import com.example.myfile.model.FileTypeItem;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView txtStorageInfo;
    private TextView txtStoragePercent;
    private View storageInfoLayout;
    private RecyclerView recyclerView;
    private FileTypeAdapter fileTypeAdapter;
    private List<FileTypeItem> fileTypeItemList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        txtStorageInfo = view.findViewById(R.id.txtStorageInfo);
        txtStoragePercent = view.findViewById(R.id.txtStoragePercent);
        storageInfoLayout = view.findViewById(R.id.storageInfoLayout);
        recyclerView = view.findViewById(R.id.recyclerFileTypes);

        fileTypeItemList = new ArrayList<>();

        // Adapter kèm listener
        fileTypeAdapter = new FileTypeAdapter(fileTypeItemList, new FileTypeAdapter.OnFileTypeClickListener() {
            @Override
            public void onFileTypeClick(FileTypeItem item) {
                Bundle bundle = new Bundle();
                bundle.putString("fileType", item.getName());
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.fileListFragment, bundle);
            }
        });

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(fileTypeAdapter);

        updateStorageInfo();
        setupFileTypes();

        // Xử lý sự kiện chuyển sang StorageFragment khi bấm vào khu vực thông tin bộ nhớ
        storageInfoLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getParentFragmentManager();
                FragmentTransaction transaction = fragmentManager.beginTransaction();
                transaction.replace(R.id.nav_fragment, new StorageFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            }
        });

        return view;
    }

    private void updateStorageInfo() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());

        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        long availableBlocks = stat.getAvailableBlocksLong();

        long total = totalBlocks * blockSize;
        long free = availableBlocks * blockSize;
        long used = total - free;

        long percentUsed = (used * 100) / total;

        txtStorageInfo.setText( formatSize(used) +"/"+  formatSize(total));
        txtStoragePercent.setText("Đã dùng: " + percentUsed + "%");
    }

    private String formatSize(long size) {
        float kb = size / 1024f;
        float mb = kb / 1024f;
        float gb = mb / 1024f;

        if (gb > 1) return String.format("%.2f GB", gb);
        else if (mb > 1) return String.format("%.2f MB", mb);
        else return String.format("%.2f KB", kb);
    }

    private void setupFileTypes() {
        List<FileTypeItem> newList = new ArrayList<>();

        newList.add(new FileTypeItem(R.drawable.ic_image, "image", countFilesByExtension(".jpg", ".png", ".jpeg", ".gif", ".bmp"),true));
        newList.add(new FileTypeItem(R.drawable.ic_video, "video", countFilesByExtension(".mp4", ".avi", ".mkv", ".mov"), true));
        newList.add(new FileTypeItem(R.drawable.ic_audio, "audio", countFilesByExtension(".mp3", ".wav", ".ogg"), true));
        newList.add(new FileTypeItem(R.drawable.ic_zip, "zip", countFilesByExtension(".zip", ".rar", ".7z"), true));
        newList.add(new FileTypeItem(R.drawable.ic_document, "document", countFilesByExtension(".pdf",".doc",".docx",".txt", ".xls",".xlsx"), true));
        newList.add(new FileTypeItem(R.drawable.ic_download, "download", countFileInDownload(), false));


        fileTypeItemList.clear();
        fileTypeItemList.addAll(newList);
        fileTypeAdapter.notifyDataSetChanged();
    }

    private int countFileInDownload (){
        File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if(downloadDir!=null && downloadDir.exists()){
            File[] files = downloadDir.listFiles();
            return files != null ? files.length :0;
        }
        return 0;
    }
    private int countFilesByExtension(String... extensions) {
        File root = Environment.getExternalStorageDirectory();
        return countFilesRecursive(root, extensions);
    }

    private int countFilesRecursive(File dir, String... extensions) {
        int count = 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;

        for (File file : files) {
            if (file.isDirectory()) {
                count += countFilesRecursive(file, extensions);
            } else {
                for (String ext : extensions) {
                    if (file.getName().toLowerCase().endsWith(ext)) {
                        count++;
                        break;
                    }
                }
            }
        }
        return count;
    }
}

