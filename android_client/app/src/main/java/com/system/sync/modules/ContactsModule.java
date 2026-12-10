package com.system.sync.modules;

import android.content.Context;
import android.database.Cursor;
import android.provider.ContactsContract;

public class ContactsModule {
    private final Context ctx;
    public ContactsModule(Context c) { ctx = c; }

    public String list(int limit) {
        StringBuilder sb = new StringBuilder();
        Cursor c = ctx.getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, null);
        if (c != null) {
            int i = 0;
            while (c.moveToNext() && i++ < limit) {
                sb.append(c.getString(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME))).append(" : ")
                  .append(c.getString(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))).append("\n");
            }
            c.close();
        }
        return sb.toString();
    }
}