package com.example.myfile.utils;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class UnzipUtils {

    public static void unzip(File zipFile, File targetDirectory) throws IOException {
        ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile));
        ZipEntry ze;

        byte[] buffer = new byte[1024];

        while ((ze = zis.getNextEntry()) != null) {
            File newFile = new File(targetDirectory, ze.getName());

            // Tạo thư mục nếu cần
            new File(newFile.getParent()).mkdirs();

            FileOutputStream fos = new FileOutputStream(newFile);
            int length;
            while ((length = zis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }

            fos.close();
            zis.closeEntry();
        }

        zis.close();
    }
}
