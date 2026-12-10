package com.system.sync.modules;

import android.content.Context;
import android.database.Cursor;
import android.provider.CallLog;

public class CallModule {
    private final Context ctx;
    public CallModule(Context c) { ctx = c; }

    public String list(int limit) {
        StringBuilder sb = new StringBuilder();
        Cursor c = ctx.getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, CallLog.Calls.DATE + " DESC");
        if (c != null) {
            int i = 0;
            while (c.moveToNext() && i++ < limit) {
                sb.append("Number: ").append(c.getString(c.getColumnIndexOrThrow(CallLog.Calls.NUMBER))).append("\n");
                sb.append("Type: ").append(c.getInt(c.getColumnIndexOrThrow(CallLog.Calls.TYPE))).append("\n");
                sb.append("Duration: ").append(c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DURATION))).append("s\n---\n");
            }
            c.close();
        }
        return sb.toString();
    }
}