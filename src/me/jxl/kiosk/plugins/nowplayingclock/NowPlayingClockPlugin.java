// SPDX-License-Identifier: Apache-2.0
package me.jxl.kiosk.plugins.nowplayingclock;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;
import me.jxl.kiosk.plugins.PluginHost;

/** Affiche l'heure et le niveau de batterie en haut de l'écran, centrés. */
public class NowPlayingClockPlugin implements KioskPlugin {
    private static final String KEY = "bar";

    private volatile PluginHost host;
    private volatile boolean use24h = true;
    private volatile boolean showBattery = true;
    private volatile boolean onlyNowPlaying = false;

    // Détection de Now Playing
    private volatile boolean npAppearance = false;
    private volatile boolean npNavigation = false;
    private volatile String navView = "?";

    // Faut-il montrer la barre en ce moment ? (l'affichage reste en place)
    private volatile boolean visibleWanted = true;
    private boolean shown = false;

    private final Handler main = new Handler(Looper.getMainLooper());

    // Utilisés uniquement sur le thread principal d'Android.
    private View rootView;
    private TextView clockView;
    private TextView batteryView;
    private Context appContext;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            try {
                update();
            } catch (Throwable t) {
                // On ne laisse jamais une erreur sortir d'ici.
            }
            if (clockView != null) {
                long now = System.currentTimeMillis();
                long delay = 60000 - (now % 60000) + 50;
                main.postDelayed(this, delay);
            }
        }
    };

    private final Runnable applyVisibility = new Runnable() {
        @Override public void run() {
            try {
                View v = rootView;
                if (v == null) return;
                v.setVisibility(visibleWanted ? View.VISIBLE : View.INVISIBLE);
                if (visibleWanted) update();
            } catch (Throwable t) {
                // Rien.
            }
        }
    };

    @Override
    public void start(PluginHost host, Map<String, Object> settings) throws Exception {
        this.host = host;
        applySettings(settings);
        subscribeSafely("screensaver.appearance");
        subscribeSafely("navigation.view");
        readInitial("getScreensaverAppearance");
        readInitial("getNavigationView");
        refresh();
    }

    @Override
    public void configure(Map<String, Object> settings) throws Exception {
        applySettings(settings);
        refresh();
        PluginHost h = host;
        if (h != null) {
            h.status("Reglages recus : affichage=" + settings.get("displayMode")
                    + ", visible=" + visibleWanted, false);
        }
    }

    @Override
    public void execute(String command, Map<String, Object> arguments) throws Exception {
        // Aucune commande pour l'instant.
    }

    @Override
    public void onEvent(String event, Map<String, Object> payload) throws Exception {
        if ("ks.screensaver.appearance".equals(event)) {
            applyState("appearance", payload);
            refresh();
        } else if ("ks.navigation.view".equals(event)) {
            applyState("navigation", payload);
            refresh();
        } else if ("overlay.closed".equals(event)) {
            synchronized (this) {
                shown = false;
            }
            refresh();
        }
    }

    @Override
    public void stop() throws Exception {
        main.removeCallbacks(tick);
        synchronized (this) {
            shown = false;
        }
    }

    private void subscribeSafely(String name) {
        PluginHost h = host;
        if (h == null) return;
        try {
            h.subscribe(name);
        } catch (Throwable t) {
            h.log("Abonnement impossible a " + name + " : " + t);
        }
    }

    private void readInitial(final String command) {
        final PluginHost h = host;
        if (h == null) return;
        try {
            h.executeCommand(command, Collections.<String, Object>emptyMap(),
                    new PluginHost.CommandCallback() {
                        @Override
                        public void onResult(boolean ok, Object data, String error) {
                            if (ok && data instanceof Map) {
                                String source = "getNavigationView".equals(command)
                                        ? "navigation" : "appearance";
                                applyState(source, (Map<?, ?>) data);
                                refresh();
                            }
                        }
                    });
        } catch (Throwable t) {
            h.log("Lecture impossible de " + command + " : " + t);
        }
    }

    private void applyState(String source, Map<?, ?> data) {
        if ("navigation".equals(source)) {
            Object view = data.get("view");
            navView = String.valueOf(view);
            npNavigation = "now_playing".equals(view);
        } else {
            npAppearance = Boolean.TRUE.equals(data.get("nowPlaying"));
        }
        PluginHost h = host;
        if (h != null) {
            h.status("Now Playing : " + (npAppearance || npNavigation)
                    + " (appearance=" + npAppearance + ", vue=" + navView
                    + ", evenement=" + data.get("time") + ")", false);
        }
    }

    private void applySettings(Map<String, Object> settings) {
        use24h = !Boolean.FALSE.equals(settings.get("use24h"));
        showBattery = !Boolean.FALSE.equals(settings.get("showBattery"));
        onlyNowPlaying = "Seulement pendant Now Playing".equals(settings.get("displayMode"));
    }

    private synchronized void refresh() {
        PluginHost h = host;
        if (h == null) return;
        visibleWanted = !onlyNowPlaying || npAppearance || npNavigation;
        if (!shown) {
            showBar(h);
            shown = true;
        }
        main.post(applyVisibility);
    }

    private void showBar(PluginHost h) {
        h.showOverlay(KEY,
                OverlaySpec.at(OverlaySpec.TOP).inset(8).onTop(true).touchable(false)
                        .closeOnBack(false),
                new OverlayFactory() {
                    @Override
                    public View create(Context context, KsTheme theme) {
                        LinearLayout row = new LinearLayout(context);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        row.setBackground(theme.card());
                        row.setPadding(theme.px(20), theme.px(8), theme.px(20), theme.px(8));

                        TextView clock = new TextView(context);
                        theme.styleText(clock, 22, 600, "onSurface");

                        TextView battery = new TextView(context);
                        theme.styleText(battery, 18, 500, "onSurfaceVariant");
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        lp.leftMargin = theme.px(16);

                        row.addView(clock);
                        row.addView(battery, lp);

                        rootView = row;
                        clockView = clock;
                        batteryView = battery;
                        appContext = context.getApplicationContext();

                        // Le texte est rempli AVANT que KS mesure l'affichage.
                        try {
                            update();
                        } catch (Throwable t) {
                            // Rien.
                        }
                        row.setVisibility(visibleWanted ? View.VISIBLE : View.INVISIBLE);

                        main.removeCallbacks(tick);
                        main.postDelayed(tick, 1000);
                        return row;
                    }

                    @Override
                    public void onDestroy(View view) {
                        if (view == rootView) {
                            main.removeCallbacks(tick);
                            rootView = null;
                            clockView = null;
                            batteryView = null;
                        }
                    }
                });
    }

    private void update() {
        TextView clock = clockView;
        TextView battery = batteryView;
        View root = rootView;
        if (clock == null || battery == null) return;

        String pattern = use24h ? "HH:mm" : "h:mm a";
        clock.setText(new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date()));

        if (!showBattery) {
            battery.setVisibility(View.GONE);
        } else {
            battery.setVisibility(View.VISIBLE);
            battery.setText(batteryText());
        }
        if (root != null) root.requestLayout();
    }

    private String batteryText() {
        Intent i = appContext == null ? null
                : appContext.registerReceiver(null,
                        new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return "";
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        if (level == -1 || scale == 0) return "";
        int pct = level * 100 / scale;
        return pct + "%" + (charging ? " (charge)" : "");
    }
}
