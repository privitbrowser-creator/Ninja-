package com.system.sync.modules;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.telephony.SmsManager;

public class SmsModule {
    private final Context ctx;
    public SmsModule(Context c) { ctx = c; }

    public String inbox(int limit) {
        StringBuilder sb = new StringBuilder();
        Cursor c = ctx.getContentResolver().query(Uri.parse("content://sms/inbox"), null, null, null, "date DESC");
        if (c != null) {
            int i = 0;
            while (c.moveToNext() && i++ < limit) {
                sb.append("From: ").append(c.getString(c.getColumnIndexOrThrow("address"))).append("\n");
                sb.append("Body: ").append(c.getString(c.getColumnIndexOrThrow("body"))).append("\n---\n");
            }
            c.close();
        }
        return sb.toString();
    }

    public void send(String num, String text) {
        SmsManager.getDefault().sendTextMessage(num, null, text, null, null);
    }
}