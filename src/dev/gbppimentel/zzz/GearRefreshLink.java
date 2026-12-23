package dev.gbppimentel.zzz;

import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.SystemClock;
import java.net.SocketTimeoutException;
import java.util.concurrent.RejectedExecutionException;
import org.json.JSONObject;

/**
 * A manual recheck uses the account's existing serial worker and limits.
 * Loading and errors are transient notifications, never new cached gear.
 * Ready follows receive(state) and carries the successful section timestamp
 * even when HoYoLAB still reports the same items. The deadline includes queue
 * time and cooldown. A timed-out response can never replace a saved build.
 */
final class GearRefreshLink {
    private static final String TIMEOUT = "Gear refresh timed out. Saved gear kept.";
    private static final String OFFLINE = "Connection unavailable. Saved gear kept.";
    private final MainActivity app;
    private Pending pending;

    GearRefreshLink(MainActivity app) { this.app = app; }

    private final class Pending {
        final String id, token, uid = app.uid, server = app.server, key;
        final JSONObject account = app.state;
        final long deadline = SystemClock.elapsedRealtime() + GearRefreshPolicy.TIMEOUT_MS;
        volatile boolean cancelled;
        final Runnable timeout = () -> complete(this, null, TIMEOUT, 0);

        Pending(String id, String token) {
            this.id = id;
            this.token = token;
            key = "agent:" + id;
        }

        boolean current() {
            return account == app.state && uid.equals(app.uid) && server.equals(app.server)
                    && GearRefreshPolicy.linked(uid, server, account);
        }

        int remaining() { return (int)Math.max(0, deadline - SystemClock.elapsedRealtime()); }
    }

    private boolean online() {
        ConnectivityManager manager = app.getSystemService(ConnectivityManager.class);
        NetworkCapabilities caps = manager == null ? null : manager.getNetworkCapabilities(manager.getActiveNetwork());
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void signal(Pending job, String status, long at, String message, long retry) {
        if (!app.ready || app.isFinishing() || app.isDestroyed() || job.account != app.state) return;
        JSONObject event = new JSONObject();
        app.put(event, "agentId", job.id);
        app.put(event, "requestId", job.token);
        app.put(event, "uid", job.uid);
        app.put(event, "status", status);
        app.put(event, "at", at);
        app.put(event, "message", message);
        app.put(event, "retryAfterMs", Math.max(0, retry));
        app.web.evaluateJavascript("window.gearRefresh && window.gearRefresh(" + event + ")", null);
    }

    void request(String id, String token) {
        if (!GearRefreshPolicy.validRequest(id, token) || !app.ready || !app.active) return;
        if (pending != null && pending.token.equals(token) && pending.id.equals(id)) return;
        Pending job = new Pending(id, token);
        signal(job, "loading", 0, "", 0);
        if (pending != null) {
            signal(job, "error", 0, "A gear refresh is already running.", 0);
            return;
        }
        if (!job.current() || app.worker.isShutdown()) {
            signal(job, "error", 0, "Connect your linked HoYoLAB account first.", 0);
            return;
        }
        pending = job;
        app.handler.postDelayed(job.timeout, GearRefreshPolicy.TIMEOUT_MS);
        app.busy = true;
        app.jobs.incrementAndGet();
        try {
            app.worker.execute(() -> {
                try { fetch(job); }
                finally { app.finishJob(); }
            });
        } catch (RejectedExecutionException e) {
            app.finishJob();
            complete(job, null, "Gear refresh unavailable.", 0);
        }
    }

    private long cooldown(Pending job) {
        return GearRefreshPolicy.waitMs(Api.LIMITS, app.fastPolicy, job.key, System.currentTimeMillis());
    }

    private void fetch(Pending job) {
        try {
            if (job.cancelled) return;
            long delay = cooldown(job);
            if (delay > 0 && delay <= GearRefreshPolicy.COOLDOWN_MS && delay < job.remaining()) {
                Thread.sleep(delay);
                delay = cooldown(job);
            }
            if (job.cancelled) return;
            if (delay != 0) {
                fail(job, delay < 0 ? "Verify your HoYoLAB account first." : "HoYoLAB refresh is cooling down.", delay);
                return;
            }
            if (job.remaining() < 1000) { fail(job, TIMEOUT, 0); return; }
            if (!job.current() || app.prefs.getBoolean("loginChanged", false)) {
                fail(job, "The linked account changed.", 0);
                return;
            }
            if (!online()) { fail(job, OFFLINE, 0); return; }
            Api api = new Api(app, job.uid, job.server);
            if (api.cookies.isEmpty()) { fail(job, "Sign in to HoYoLAB again.", 0); return; }
            if (job.cancelled || job.remaining() == 0) return;
            JSONObject data = api.freshAgent(job.id, job.remaining());
            app.fastPolicy.success(job.key, System.currentTimeMillis(), GearRefreshPolicy.COOLDOWN_MS);
            if (!GearRefreshPolicy.validDetails(job.id, data)) {
                fail(job, "HoYoLAB did not return this agent's gear. Saved gear kept.", cooldown(job));
                return;
            }
            app.runOnUiThread(() -> complete(job, data, "", 0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail(job, "Gear refresh interrupted.", 0);
        } catch (Exception e) {
            Api.Failure failure = e instanceof Api.Failure ? (Api.Failure)e : null;
            int code = failure == null ? 0 : failure.code;
            long retry = failure == null ? 0 : failure.retryAfter;
            app.fastPolicy.failure(System.currentTimeMillis(), Api.authFailure(code) ? 0 : code, retry);
            String message = e instanceof SocketTimeoutException ? TIMEOUT
                    : Api.authFailure(code) ? "Sign in to HoYoLAB again."
                    : AuthRecovery.verification(code) ? "Verify your HoYoLAB account first."
                    : code == 10102 ? "Enable Battle Records in HoYoLAB."
                    : code == 429 ? "HoYoLAB refresh is cooling down."
                    : failure == null ? OFFLINE : "HoYoLAB could not refresh this agent. Saved gear kept.";
            fail(job, message, cooldown(job));
        }
    }

    private void fail(Pending job, String message, long retry) {
        app.runOnUiThread(() -> complete(job, null, message, retry));
    }

    private void complete(Pending job, JSONObject data, String message, long retry) {
        if (pending != job) return;
        pending = null;
        job.cancelled = true;
        app.handler.removeCallbacks(job.timeout);
        if (!app.active || !job.current() || app.prefs.getBoolean("loginChanged", false)) {
            signal(job, "error", 0, "Gear refresh interrupted.", 0);
        } else if (data == null || job.remaining() == 0) {
            signal(job, "error", 0, data == null ? message : TIMEOUT, retry);
        } else {
            app.lastRequest = System.currentTimeMillis();
            synchronized (app) {
                app.section(job.key, "ready", data, null);
                long at = app.sections().optJSONObject(job.key).optLong("at");
                signal(job, "ready", at, "", 0);
            }
        }
    }

    void paused() {
        if (pending != null) complete(pending, null, "Gear refresh interrupted.", 0);
    }
}
