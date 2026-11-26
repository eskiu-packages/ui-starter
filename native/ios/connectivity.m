// Connectivity on iOS: Network.framework's path monitor, defining the externs of
// src/services/connectivity.esk. The monitor reports the current path when it starts and
// each change after; the state goes to the "connectivity" channel as "online" or "offline"
// (ui_native_emit takes it to the UI thread).
#import <Network/Network.h>
#import "ui_native.h"

static nw_path_monitor_t monitor;

void connectivity_start(void) {
    if (monitor) return;
    monitor = nw_path_monitor_create();
    nw_path_monitor_set_queue(monitor, dispatch_get_main_queue());
    nw_path_monitor_set_update_handler(monitor, ^(nw_path_t path) {
        ui_native_emit("connectivity", nw_path_get_status(path) == nw_path_status_satisfied ? "online" : "offline");
    });
    nw_path_monitor_start(monitor);
}

void connectivity_stop(void) {
    if (!monitor) return;
    nw_path_monitor_cancel(monitor);
    monitor = nil;
}
