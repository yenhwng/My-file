package com.example.myfile.data;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;


public class FileRepository {


    public List<File> getFilesInDirectory(String path) {
        File directory = new File(path);
        List<File> files = new ArrayList<>();


        if (directory.exists() && directory.isDirectory()) {
            File[] fileArray = directory.listFiles();
            if (fileArray != null) {
                for (File f : fileArray) {
                    files.add(f);
                }
            }
        }


        return files;
    }


    public File getParentDirectory(String currentPath) {
        File file = new File(currentPath);
        return file.getParentFile();
    }

    public boolean renameFile(File file, String newName){
        File newFile = new File(file.getParent(), newName);
        return file.renameTo(newFile);
    }
    public void copyFile(File source, File dest) {
        try {
            if (source.isDirectory()) {
                dest.mkdirs();
                for (File file : source.listFiles()) {
                    copyFile(file, new File(dest, file.getName()));
                }
            } else {
                InputStream in = new FileInputStream(source);
                OutputStream out = new FileOutputStream(dest);


                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
                in.close();
                out.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void moveFile(File source, File dest) {
        copyFile(source, dest);
        deleteFile(source);
    }


    public void deleteFile(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteFile(child);
            }
        }
        file.delete();
    }
    private static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
    private static final String[] VIDEO_EXTENSIONS = {".mp4", ".avi", ".mkv", ".flv", ".mov", ".3gp"};
    private static final String[] MUSIC_EXTENSIONS = {".mp3", ".wav", ".aac", ".ogg", ".flac"};
    private static final String[] DOCUMENT_EXTENSIONS = {".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt"};
    private static final String[] ZIP_EXTENSIONS = {".zip", ".rar", ".7z", ".tar", ".gz"};

    // Trả về toàn bộ file trong thư mục (đệ quy)
    public List<File> getAllFiles(String path) {
        List<File> files = new ArrayList<>();
        File dir = new File(path);
        if (dir.exists() && dir.isDirectory()) {
            scanDirectory(dir, files);
        }
        return files;
    }

    // Trả về file ảnh
    public List<File> getImageFiles(String path) {
        return getFilesByExtensions(path, IMAGE_EXTENSIONS);
    }

    // Trả về file video
    public List<File> getVideoFiles(String path) {
        return getFilesByExtensions(path, VIDEO_EXTENSIONS);
    }

    // Trả về file nhạc
    public List<File> getMusicFiles(String path) {
        return getFilesByExtensions(path, MUSIC_EXTENSIONS);
    }

    // Trả về file tài liệu
    public List<File> getDocumentFiles(String path) {
        return getFilesByExtensions(path, DOCUMENT_EXTENSIONS);
    }

    // Trả về file nén
    public List<File> getZipFiles(String path) {
        return getFilesByExtensions(path, ZIP_EXTENSIONS);
    }


    // ======== HÀM HỖ TRỢ ========

    // Quét thư mục đệ quy và thêm file
    private void scanDirectory(File dir, List<File> fileList) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isFile()) {
                fileList.add(file);
            } else if (file.isDirectory()) {
                scanDirectory(file, fileList);
            }
        }
    }

    // Trả về file theo phần mở rộng
    private List<File> getFilesByExtensions(String path, String[] extensions) {
        List<File> matchedFiles = new ArrayList<>();
        List<File> allFiles = getAllFiles(path);
        for (File file : allFiles) {
            for (String ext : extensions) {
                if (file.getName().toLowerCase().endsWith(ext)) {
                    matchedFiles.add(file);
                    break;
                }
            }
        }
        return matchedFiles;
    }
}
