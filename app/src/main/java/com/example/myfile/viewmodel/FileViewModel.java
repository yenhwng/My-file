package com.example.myfile.viewmodel;


import android.os.Environment;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.myfile.data.FileRepository;
import com.example.myfile.model.MyFile;


import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class FileViewModel extends ViewModel { //kế thừa từ ViewModel
    // biến chứa danh sách các file
    // MutableLiveData cho phép tự độngcập nhật khi dữ liệu thay đổi
    private final MutableLiveData<List<MyFile>> fileList = new MutableLiveData<>();
    private FileRepository fileRepository = new FileRepository();
    private String currentPath;
    // lấy danh sách file nhưng liveData không thay đổi đc
    public LiveData<List<MyFile>> getFileList() {
        return fileList;
    }


    //tải file (nhập đường dẫn vào)


    public void loadFiles(String path) {
        currentPath = path;
        File directory = new File(path);
        File[] files = directory.listFiles();


        List<MyFile> myFiles = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                myFiles.add(new MyFile(file));
            }
        }


        fileList.postValue(myFiles); // Cập nhật LiveData để Fragment nhận được
    }




    public String getCurrentPath() {
        return currentPath;
    }


    public boolean canGoBack() {
        return currentPath != null && !currentPath.equals(Environment.getExternalStorageDirectory().getPath());
    }


    public void goToParentFolder() {
        if (canGoBack()) {
            File parent = new File(currentPath).getParentFile();
            if (parent != null) {
                loadFiles(parent.getPath());
            }
        }
    }




    public void searchFiles(String query) {
        if (query == null || query.trim().isEmpty()) {
            // Nếu chuỗi tìm kiếm trống → trả về danh sách gốc
            loadFiles(currentPath);
            return;
        }


        File[] files = new File(currentPath).listFiles();
        List<MyFile> result = new ArrayList<>();


        if (files != null) {
            for (File file : files) {
                if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                    result.add(new MyFile(file.getName(), file.getAbsolutePath(), file.isDirectory()));
                }
            }
        }


        fileList.setValue(result);
    }
    public void copyFile(File source, File dest) {
        fileRepository.copyFile(source, dest);
    }


    public void moveFile(File source, File dest) {
        fileRepository.moveFile(source, dest);
    }


}