package io.github.ryysel.greattv;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import java.util.ArrayList;
import java.util.List;

/** Notification access is used only for active media sessions; notification bodies are never read or stored. */
public final class MediaNow extends NotificationListenerService {
    static final class Track {
        final String title, artist;
        final boolean playing;
        final MediaController controller;
        final boolean canToggle;
        Track(String title, String artist, boolean playing, MediaController controller, PlaybackState state) {
            this.title = title; this.artist = artist; this.playing = playing;
            this.controller = controller;
            canToggle = supports(state, playing);
        }
        private static boolean supports(PlaybackState state, boolean playing) {
            long action = playing ? PlaybackState.ACTION_PAUSE : PlaybackState.ACTION_PLAY;
            return (state.getActions() & action) != 0;
        }
        boolean fromReceiver() {
            return HomeApps.isAirPlayReceiver(controller.getPackageName());
        }
        boolean toggleReceiver() {
            if (!fromReceiver() || !canToggle) return false;
            try {
                PlaybackState current = controller.getPlaybackState();
                if (current == null || !supports(current, playing)) return false;
                if (playing && (current.getState() == PlaybackState.STATE_PLAYING || current.getState() == PlaybackState.STATE_BUFFERING))
                    controller.getTransportControls().pause();
                else if (!playing && current.getState() == PlaybackState.STATE_PAUSED)
                    controller.getTransportControls().play();
                else return false;
                return true;
            } catch (IllegalStateException | SecurityException ignored) { return false; }
        }
    }
    interface Listener { void changed(Track track); }

    // The service and HomeActivity share :home. Only observe while both are available.
    private static MediaNow connected;
    private static Listener listener;
    private static Subscription subscription;

    static void watch(Listener next) {
        if (subscription != null) {
            subscription.close();
            subscription = null;
        }
        listener = next;
        if (next != null) {
            next.changed(null);
            if (connected != null) subscription = new Subscription(connected);
        }
    }

    static void unwatch(Listener previous) {
        if (listener == previous) watch(null);
    }

    @Override public void onListenerConnected() {
        connected = this;
        watch(listener);
    }

    @Override public void onListenerDisconnected() {
        if (connected == this) {
            connected = null;
            watch(listener);
        }
    }

    @Override public void onDestroy() {
        if (connected == this) onListenerDisconnected();
        super.onDestroy();
    }

    private static final class Subscription {
        final HandlerThread thread = new HandlerThread("home-media");
        final Handler worker;
        final Handler main = new Handler(Looper.getMainLooper());
        final MediaSessionManager manager;
        final List<MediaController> controllers = new ArrayList<>();
        private boolean closed;
        final MediaSessionManager.OnActiveSessionsChangedListener sessions = this::replace;
        final MediaController.Callback callback = new MediaController.Callback() {
            @Override public void onMetadataChanged(MediaMetadata m) { publish(); }
            @Override public void onPlaybackStateChanged(PlaybackState s) { publish(); }
        };

        Subscription(Context c) {
            manager = c.getSystemService(MediaSessionManager.class);
            ComponentName name = new ComponentName(c, MediaNow.class);
            thread.start();
            worker = new Handler(thread.getLooper());
            worker.post(() -> {
                try {
                    if (manager == null) return;
                    manager.addOnActiveSessionsChangedListener(sessions, name, worker);
                    replace(manager.getActiveSessions(name));
                } catch (SecurityException | IllegalStateException ignored) { replace(null); }
            });
        }

        void replace(List<MediaController> current) {
            if (closed) return;
            for (MediaController c : controllers) c.unregisterCallback(callback);
            controllers.clear();
            if (current != null) {
                controllers.addAll(current);
                for (MediaController c : controllers) c.registerCallback(callback, worker);
            }
            publish();
        }

        void publish() {
            Track track = read(controllers);
            main.post(() -> {
                if (subscription == this && listener != null) listener.changed(track);
            });
        }

        void close() {
            worker.post(() -> {
                closed = true;
                try {
                    if (manager != null) manager.removeOnActiveSessionsChangedListener(sessions);
                } catch (SecurityException ignored) {
                    // Notification access can be revoked while HOME is visible.
                } finally {
                    for (MediaController c : controllers) c.unregisterCallback(callback);
                    controllers.clear();
                    thread.quitSafely();
                }
            });
        }
    }

    private static Track read(List<MediaController> controllers) {
        try {
            Track paused = null;
            for (MediaController controller : controllers) {
                PlaybackState state = controller.getPlaybackState();
                MediaMetadata meta = controller.getMetadata();
                if (state == null || meta == null) continue;
                boolean playing = state.getState() == PlaybackState.STATE_PLAYING
                        || state.getState() == PlaybackState.STATE_BUFFERING;
                if (!playing && state.getState() != PlaybackState.STATE_PAUSED) continue;
                String title = meta.getString(MediaMetadata.METADATA_KEY_TITLE);
                if (title == null || title.trim().isEmpty()) title = meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
                if (title == null || title.trim().isEmpty()) continue;
                String artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST);
                if (artist == null) artist = "";
                Track track = new Track(title, artist, playing, controller, state);
                if (playing) return track;
                if (paused == null) paused = track;
            }
            return paused;
        } catch (SecurityException | IllegalStateException ignored) {
            return null; // No access: no fake/last-launched 'now playing' information.
        }
    }
}
