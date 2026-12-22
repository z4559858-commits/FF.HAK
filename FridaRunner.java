package com.xneon.ffxmod;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class FridaRunner {
    private final Context ctx;
    private static final String SCRIPT = "/sdcard/ff_master.js";
    private static final String PKG = "com.dts.freefireth";

    public FridaRunner(Context c) { this.ctx = c; }

    public void run(String feature, boolean on) {
        String cmd;
        if ("off".equals(feature)) {
            cmd = "pkill -f frida";
        } else {
            cmd = String.format(
                "frida -U -n %s -l %s --no-pause -e 'rpc.exports.%s(%s)'",
                PKG, SCRIPT, feature, on);
        }
        exec(cmd);
    }

    private void exec(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) sb.append(l).append("\n");
            p.waitFor();
            android.util.Log.d("FFXmod", sb.toString());
        } catch (Exception e) {
            android.util.Log.e("FFXmod", "exec fail", e);
        }
    }
}
