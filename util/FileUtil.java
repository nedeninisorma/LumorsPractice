package me.arzolk.practice.util;

import java.io.File;

public class FileUtil {
    public static void deleteWorldFolder(File folder) {
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        FileUtil.deleteWorldFolder(file);
                        continue;
                    }
                    file.delete();
                }
            }
            folder.delete();
        }
    }
}

