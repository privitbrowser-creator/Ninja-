package com.system.sync.modules;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class FileModule {
    private final Context ctx;
    public FileModule(Context c) { ctx = c; }

    public String list(String path) {
        File f = new File(path);
        File[] files = f.listFiles();
        if (files == null) return "Cannot access directory (Permission Denied)";
        StringBuilder sb = new StringBuilder();
        for (File x : files) {
            sb.append(x.isDirectory() ? "[D] " : "[F] ").append(x.getName()).append(" | ").append(x.length()).append(" bytes\n");
        }
        return sb.toString();
    }

    public byte[] download(String path) {
        try {
            File f = new File(path);
            byte[] buffer = new byte[(int) f.length()];
            FileInputStream fis = new FileInputStream(f);
            fis.read(buffer);
            fis.close();
            return buffer;
        } catch (Exception e) {
            return null;
        }
    }
}