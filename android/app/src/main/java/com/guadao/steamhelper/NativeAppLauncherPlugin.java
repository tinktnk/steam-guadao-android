package com.guadao.steamhelper;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "NativeAppLauncher")
public class NativeAppLauncherPlugin extends Plugin {

    @PluginMethod
    public void openApp(PluginCall call) {
        String packageName = call.getString("packageName", "");
        String fallbackUrl = call.getString("fallbackUrl", "");
        String copyText = call.getString("copyText", "");

        Context context = getContext();

        // Copy item name to system clipboard so user can paste directly into search
        if (copyText != null && !copyText.isEmpty()) {
            try {
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    ClipData clip = ClipData.newPlainText("SteamGuadaoItem", copyText);
                    clipboard.setPrimaryClip(clip);
                }
            } catch (Exception ignored) {
                // Non-fatal clipboard failure
            }
        }

        JSObject result = new JSObject();

        // 1. Try launching installed target app directly by package name
        if (packageName != null && !packageName.isEmpty()) {
            try {
                PackageManager pm = context.getPackageManager();
                Intent launchIntent = pm.getLaunchIntentForPackage(packageName);
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(launchIntent);
                    result.put("launched", true);
                    result.put("mode", "app");
                    call.resolve(result);
                    return;
                }
            } catch (Exception ignored) {
                // Fall through to browser fallback URL
            }
        }

        // 2. Fallback to opening URL via ACTION_VIEW (browser or deep-link handler)
        if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
            try {
                Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl));
                viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(viewIntent);
                result.put("launched", true);
                result.put("mode", "web");
                call.resolve(result);
                return;
            } catch (Exception e) {
                call.reject("Failed to open fallback URL: " + e.getMessage());
                return;
            }
        }

        result.put("launched", false);
        result.put("mode", "none");
        call.resolve(result);
    }
}
