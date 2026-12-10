package com.system.sync.modules;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ShellModule {
    private final Context ctx;
    public ShellModule(Context c) { ctx = c; }

    public String run(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", cmd});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            BufferedReader e = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) sb.append(l).append("\n");
            while ((l = e.readLine()) != null) sb.append(l).append("\n");
            p.waitFor();
            return sb.toString();
        } catch (Exception ex) {
            return "ERR: " + ex.getMessage();
        }
    }
}