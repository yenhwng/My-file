package com.example.myfile.view.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView;


import com.example.myfile.R;
import com.example.myfile.model.FileTypeItem;
import com.example.myfile.data.FileRepository;
import com.example.myfile.adapter.FileListAdapter;

import java.io.File;
import java.util.List;

public class FileListFragment extends Fragment {

    private String fileType;
    private List<File> originalFiles;
    private FileListAdapter adapter;

    // Phương thức khởi tạo Fragment với tham số
    public static FileListFragment newInstance(String fileType) {
        FileListFragment fragment = new FileListFragment();
        Bundle args = new Bundle();
        args.putString("fileType", fileType);
        fragment.setArguments(args);
        return fragment;
    }

    // Lấy đối số từ Bundle và gán cho biến toàn cục
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            fileType = getArguments().getString("fileType");
        }
        Log.d("FileListFragment","Recieved fileType: "+fileType);
    }

    // Inflate layout và khởi tạo RecyclerView
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_filelist, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_files);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (fileType == null) {
            fileType = "download";
        }
        originalFiles = getFilesByType(fileType);
        adapter = new FileListAdapter(originalFiles);
        recyclerView.setAdapter(adapter);

        adapter = new FileListAdapter(originalFiles);
        recyclerView.setAdapter(adapter);

        // Nếu fileType null, gán giá trị mặc định để tránh crash
        if (fileType == null) {
            fileType = "download";
        }


        SearchView searchView = view.findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterFiles(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterFiles(newText);
                return true;
            }
        });

        return view;
    }

    private void filterFiles(String query) {
        if (originalFiles == null || adapter == null) return;

        List<File> filteredList = new java.util.ArrayList<>();
        for (File file : originalFiles) {
            if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(file);
            }
        }

        adapter.updateData(filteredList);
    }


    // Hàm lọc file theo loại (bạn có thể sửa logic này tùy dự án)
    private List<File> getFilesByType(String fileType) {
        FileRepository fileRepository = new FileRepository();
        String basePath = "/storage/emulated/0/";

        switch (fileType.toLowerCase()) {
            case "download":
                return fileRepository.getFilesInDirectory(basePath + "Download");
            case "video":
                return fileRepository.getVideoFiles(basePath);
            case "image":
                return fileRepository.getImageFiles(basePath);
            case "document":
                return fileRepository.getDocumentFiles(basePath);
            case "audio":
                return fileRepository.getMusicFiles(basePath);
            case "zip":
                return fileRepository.getZipFiles(basePath);
            default:
                return fileRepository.getAllFiles(basePath);
        }
    }
}