package com.example.myfile.model;

import java.io.File;


public class MyFile {
    private String name; //tên file
    private String path; // đường dẫn file
    private boolean isDirectory; //có pha là thư mục không


    public MyFile(String name, String path, boolean isDirectory) {
        this.name = name;
        this.path = path;
        this.isDirectory = isDirectory;
    }
    public MyFile(File file) {
        this.name = file.getName();
        this.path = file.getAbsolutePath();
        this.isDirectory = file.isDirectory();
    }
    public String getName() { return name; }
    public String getPath() { return path; }
    public boolean isDirectory() { return isDirectory; }
}

