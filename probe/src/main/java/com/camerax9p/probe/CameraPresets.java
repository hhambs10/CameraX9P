package com.camerax9p.probe;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/** Private, named snapshots with independent copies of imported LUTs. */
final class CameraPresets {
    private static final String PREFIX = "preset:";
    private final SharedPreferences prefs;
    private final File directory;

    CameraPresets(Context context) {
        prefs = context.getSharedPreferences("camera-presets-v1", Context.MODE_PRIVATE);
        directory = context.getFilesDir();
    }

    List<String> names() {
        List<String> names = new ArrayList<>();
        for (String key : prefs.getAll().keySet()) if (key.startsWith(PREFIX)) names.add(key.substring(PREFIX.length()));
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    String active() { return prefs.getString("active", null); }

    void select(String name) throws IOException {
        if (!prefs.edit().putString("active", name).commit()) throw new IOException("Could not set startup preset");
    }

    void save(String name, Bundle settings, File currentLut) throws JSONException, IOException {
        JSONObject data = new JSONObject();
        for (String key : settings.keySet()) data.put(key, settings.get(key));
        File previous = asset(name);
        if (currentLut.isFile()) {
            File snapshot = new File(directory, "preset-" + UUID.randomUUID() + ".cube");
            try {
                Files.copy(currentLut.toPath(), snapshot.toPath());
            } catch (IOException failure) {
                snapshot.delete();
                throw failure;
            }
            data.put("lutAsset", snapshot.getName());
        }
        // Commit metadata before releasing the previous snapshot.
        if (!prefs.edit().putString(PREFIX + name, data.toString()).putString("active", name).commit()) {
            throw new IOException("Could not save preset");
        }
        if (previous != null) previous.delete();
    }

    void remove(String name) throws JSONException, IOException {
        File previous = asset(name);
        SharedPreferences.Editor edit = prefs.edit().remove(PREFIX + name);
        if (name.equals(active())) edit.remove("active");
        if (!edit.commit()) throw new IOException("Could not delete preset");
        if (previous != null) previous.delete();
    }

    private File asset(String name) throws JSONException {
        String value = new JSONObject(prefs.getString(PREFIX + name, "{}")).optString("lutAsset");
        return value.matches("preset-[0-9a-f-]{36}\\.cube") ? new File(directory, value) : null;
    }

    Bundle load(String name, File currentLut) throws JSONException, IOException {
        String json = prefs.getString(PREFIX + name, null);
        if (json == null) throw new IOException("Missing preset");
        JSONObject data = new JSONObject(json);
        Bundle settings = new Bundle();
        for (var keys = data.keys(); keys.hasNext();) {
            String key = keys.next();
            Object value = data.get(key);
            if (value instanceof Boolean b) settings.putBoolean(key, b);
            else if (value instanceof String s) settings.putString(key, s);
            else if (key.equals("zoomRatio") || key.equals("manualFocus")) settings.putFloat(key, (float) data.getDouble(key));
            else if (key.equals("manualShutter") || key.equals("selectedShutter")) settings.putLong(key, data.getLong(key));
            else settings.putInt(key, data.getInt(key));
        }
        File snapshot = asset(name);
        if (snapshot == null) Files.deleteIfExists(currentLut.toPath());
        else {
            File staged = new File(directory, "restore-" + UUID.randomUUID() + ".cube");
            try {
                Files.copy(snapshot.toPath(), staged.toPath());
                Files.move(staged.toPath(), currentLut.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { staged.delete(); }
        }
        return settings;
    }
}
