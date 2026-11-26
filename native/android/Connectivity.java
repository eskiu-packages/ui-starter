// Connectivity on Android: ConnectivityManager's default network callback (it needs
// ACCESS_NETWORK_STATE, in ui.toml). connectivity.c calls start and stop; the state goes to
// the "connectivity" channel as "online" or "offline": at once on start, then on each change.
package org.example.starter;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import org.eskiu.ui.UiActivity;

public final class Connectivity {
    private static ConnectivityManager.NetworkCallback callback;

    public static void setup() {}

    public static void start() {
        Activity activity = UiActivity.current();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (callback != null) return;
            ConnectivityManager manager = (ConnectivityManager)activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return;
            // The state now: the callback says nothing while there is no network.
            UiActivity.emit("connectivity", online(manager.getNetworkCapabilities(manager.getActiveNetwork())) ? "online" : "offline");
            callback = new ConnectivityManager.NetworkCallback() {
                @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                    UiActivity.emit("connectivity", online(capabilities) ? "online" : "offline");
                }
                @Override public void onLost(Network network) { UiActivity.emit("connectivity", "offline"); }
            };
            manager.registerDefaultNetworkCallback(callback);
        });
    }

    public static void stop() {
        Activity activity = UiActivity.current();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (callback == null) return;
            ConnectivityManager manager = (ConnectivityManager)activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager != null) manager.unregisterNetworkCallback(callback);
            callback = null;
        });
    }

    // A network that reaches the internet (validated: not a captive portal's).
    private static boolean online(NetworkCapabilities capabilities) {
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}
