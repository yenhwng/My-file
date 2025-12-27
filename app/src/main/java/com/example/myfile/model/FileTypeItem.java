package com.example.myfile.model;

import java.io.File;

public class FileTypeItem {
    private int iconResId;
    private String name;
    private int count;
    private boolean isDirectory;


    public FileTypeItem(int iconResId, String name, int count, boolean isDirectory) {
        this.iconResId = iconResId;
        this.name = name;
        this.count = count;
        this.isDirectory = isDirectory;
    }



    public int getIconResId() {
        return iconResId;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public boolean isDirectory() {
        return isDirectory;
    }


}
