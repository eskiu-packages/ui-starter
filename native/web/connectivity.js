// Connectivity on the web: the browser's online and offline events, as an emscripten library
// defining the externs of src/services/connectivity.esk. Module.uiEmit posts the state on the
// "connectivity" channel: at once when watching starts, then on each change.
mergeInto(LibraryManager.library, {
  connectivity_start: function() {
    // Not in a page (the build's prerender runs the first frame in Node): nothing to watch.
    if (Module.connectivityWatch || typeof window === 'undefined') return;
    const post = () => Module.uiEmit('connectivity', navigator.onLine ? 'online' : 'offline');
    Module.connectivityWatch = post;
    addEventListener('online', post);
    addEventListener('offline', post);
    post();
  },
  connectivity_stop: function() {
    if (!Module.connectivityWatch) return;
    removeEventListener('online', Module.connectivityWatch);
    removeEventListener('offline', Module.connectivityWatch);
    Module.connectivityWatch = null;
  },
});
