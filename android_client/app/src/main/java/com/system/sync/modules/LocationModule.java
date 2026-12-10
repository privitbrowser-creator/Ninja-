package com.system.sync.modules;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

public class LocationModule {
    private final Context ctx;
    public LocationModule(Context c) { ctx = c; }

    public String last() {
        if (ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return "No Location Permission";
        }
        LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
        Location best = null;
        try {
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Exception ignored) {}
        
        if (best == null) return "No Location Found";
        return "Lat: " + best.getLatitude() + "\nLng: " + best.getLongitude() + "\nAccuracy: " + best.getAccuracy() + "m";
    }
}