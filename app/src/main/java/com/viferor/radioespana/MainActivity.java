package com.viferor.radioespana;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.Intent;
import android.webkit.CookieManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.content.SharedPreferences;
import android.webkit.ValueCallback;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.graphics.Bitmap;
import org.json.JSONObject;
import android.view.Window;
import android.view.View;
import android.content.Context;

public class MainActivity extends Activity {
    private static final String START_URL = "https://radiosviferor.vercel.app/";
    private static final String APP_HOST = "radiosviferor.vercel.app";
    public static final String EXTRA_PODCAST_FEED_URL = "podcastFeedUrl";
    static final String ACTION_OPEN_AUDIO = "com.viferor.radioespana.OPEN_AUDIO";
    private volatile String pendingOpenAudio;
    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final int FILE_SAVE_REQUEST = 1002;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1003;
    private static final int MUSIC_PERMISSION_REQUEST = 1004;
    private static final String PREF_MUSIC_PERMISSION_ASKED = "music_permission_asked";
    private static final String NOTIFICATION_CHANNEL_ID = "general";
    private static final String PREFS_NAME = "radio_viferor_prefs";
    private static final String PREF_PODCAST_SUBS = "podcast_subscriptions_json";
    private static final String PREF_PLAYBACK_SECTION = "playback_section";
    /** Orden de reproducción que trae un intent del widget/notificación («play», «next»…). */
    static final String EXTRA_MEDIA_ACTION = "mediaAction";
    private String pendingMediaAction;
    private PodcastMediaController podcastMediaController;
    private static MainActivity activeInstance;

    private WebView webView;
    // El puente «Android» solo responde mientras el WebView muestra la app.
    private volatile boolean bridgeTrusted = false;
    private ValueCallback<Uri[]> filePathCallback;
    private String pendingSaveContent;
    private String pendingSaveMime;
    private MusicDeleter musicDeleter;
    private AudioOutputWatcher audioOutput;
    private MusicEditor musicEditor;
    // Motor nativo de «Mi música» (1.17): ExoPlayer en vez de los <audio> del WebView.
    private NativeMusic nativeMusic;
    // «Buscar canciones nuevas» y refresco automático de «Mi música» (1.18).
    private MusicScanner musicScanner;
    // Descargas de podcasts para escuchar sin conexión (1.19).
    private PodcastDownloads podcastDownloads;
    private android.net.ConnectivityManager.NetworkCallback netCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activeInstance = this;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        createNotificationChannel();
        PodcastNotificationScheduler.schedule(this);
        podcastMediaController = PodcastMediaController.get(this);
        musicDeleter = new MusicDeleter(this, js -> { if (webView != null) webView.post(() -> webView.evaluateJavascript(js, null)); });
        audioOutput = new AudioOutputWatcher(this, js -> { if (webView != null && bridgeTrusted) webView.post(() -> webView.evaluateJavascript(js, null)); });
        audioOutput.start();
        musicEditor = new MusicEditor(this, js -> { if (webView != null) webView.post(() -> webView.evaluateJavascript(js, null)); });
        nativeMusic = new NativeMusic(this, js -> { if (webView != null && bridgeTrusted) webView.evaluateJavascript(js, null); });
        musicScanner = new MusicScanner(this, js -> { if (webView != null && bridgeTrusted) webView.evaluateJavascript(js, null); });
        musicScanner.startWatching();
        podcastDownloads = new PodcastDownloads(this);
        watchNetwork();
        setupWebView(START_URL);
        // Los fallos al leer los archivos de música se apuntan en el registro de errores de la
        // web (Ajustes → Registro de errores), que es donde se ve el porqué de un corte.
        LocalMusic.setDiag((what, detail) -> {
            if (webView == null || !bridgeTrusted) return;
            final String js = "try{window.logError&&window.logError('MUSIC_IO'," + JSONObject.quote(what)
                    + ",''," + JSONObject.quote(detail) + ");}catch(e){}";
            webView.post(() -> { if (webView != null) webView.evaluateJavascript(js, null); });
        });
        String initialAction = getIntent() == null ? null : getIntent().getAction();
        if (initialAction != null) webView.postDelayed(() -> handleMediaControlAction(initialAction), 1500);
        // El widget (y la notificación) pueden pedir «reproduce»: se espera a que la web esté
        // cargada y entonces se manda la orden, en vez de a ciegas a los 1,5 s.
        setPendingMediaAction(getIntent());
        handleNotificationIntent(getIntent());
        if (!handleOpenAudioIntent(getIntent())) handleWidgetOpenIntent(getIntent());
        // El widget cambia sus botones según la app esté abierta o no (ver WidgetProvider).
        WidgetProvider.updateAll(this);
    }

    /** ¿Está la app abierta (con su reproductor)? El widget lo usa para no abrirla sin necesidad. */
    static boolean isAlive() {
        MainActivity a = activeInstance;
        return a != null && a.webView != null && !a.isFinishing();
    }

    /**
     * Abre la aplicación pidiendo que empiece a sonar. La música y la radio las reproduce la
     * web, que vive dentro de esta pantalla: sin app no hay reproductor, así que el widget
     * abre la app en vez de quedarse en un botón que no hace nada.
     */
    static boolean startWithMediaAction(Context context, String action) {
        try {
            Intent i = new Intent(context, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(EXTRA_MEDIA_ACTION, action);
            String sec = PodcastMediaController.sectionOfAction(action);
            if (sec != null) i.putExtra("openSection", sec);
            context.startActivity(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Guarda la orden que trae el intent (widget/notificación) y la manda cuando la web esté. */
    private void setPendingMediaAction(Intent intent) {
        if (intent == null) return;
        String action = intent.getStringExtra(EXTRA_MEDIA_ACTION);
        intent.removeExtra(EXTRA_MEDIA_ACTION);
        if (action == null) {
            String a = intent.getAction();
            if (a != null && a.startsWith("com.viferor.radioespana.WIDGET_")) action = a;
        }
        if (action == null) return;
        pendingMediaAction = action;
        deliverPendingMediaAction(0);
    }

    /**
     * Manda la orden pendiente en cuanto la web tiene sus funciones listas (al abrir la app
     * fría, los scripts tardan un par de segundos). Se manda UNA sola vez: «siguiente» dos
     * veces saltaría dos canciones.
     */
    private void deliverPendingMediaAction(int attempt) {
        if (webView == null || pendingMediaAction == null) return;
        if (!bridgeTrusted) {
            if (attempt < 25) webView.postDelayed(() -> deliverPendingMediaAction(attempt + 1), 400);
            return;
        }
        // Los botones de sección (📻 🎙️ 🎵) necesitan viferorReproducirSeccion; los demás, los
        // controles de siempre.
        String ready = PodcastMediaController.sectionOfAction(pendingMediaAction) != null
                ? "window.viferorReproducirSeccion" : "window.viferorNativeMusicPlay";
        webView.evaluateJavascript(
                "(function(){try{return !!(" + ready + ");}catch(e){return false;}})()",
                r -> {
                    if ("true".equals(r)) {
                        String action = pendingMediaAction;
                        pendingMediaAction = null;
                        if (action != null) handleMediaControlAction(action);
                    } else if (attempt < 25 && webView != null) {
                        webView.postDelayed(() -> deliverPendingMediaAction(attempt + 1), 400);
                    }
                });
    }

    private void setupWebView(String url) {
        webView = new AudioWebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setDatabaseEnabled(true);
        settings.setSupportMultipleWindows(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setUserAgentString(settings.getUserAgentString() + " RadiosViferor/" + appVersionName());

        webView.setWebViewClient(new AppWebViewClient());
        // El proceso del WebView (que es el que reproduce) mantiene prioridad alta
        // aunque la app no se vea, para que Android no lo mate antes que al resto.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try { webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false); } catch (Exception ignored) {}
        }
        webView.addJavascriptInterface(new AndroidBridge(), "Android");
        webView.setWebChromeClient(new RadioChromeClient());
        // Sin conexión: se abre con lo último que se guardó (la web y sus scripts), para poder
        // escuchar los episodios descargados. Al volver la red se deja como siempre.
        if (!isOnline()) settings.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        webView.loadUrl(url);
    }

    @Override
    protected void onDestroy() {
        if (activeInstance == this) activeInstance = null;
        if (audioOutput != null) audioOutput.stop();
        if (musicScanner != null) musicScanner.stopWatching();
        if (netCallback != null) {
            try {
                ((android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE)).unregisterNetworkCallback(netCallback);
            } catch (Exception ignored) {}
            netCallback = null;
        }
        if (nativeMusic != null) {
            try { nativeMusic.release(); } catch (Exception ignored) {}
            nativeMusic = null;
        }
        // La reproducción vive en la web, dentro de esta pantalla: al cerrarse la app ya no
        // suena nada, así que se para el servicio, se quita la notificación y el widget
        // vuelve a mostrar «reproducir».
        try {
            MediaPlaybackService.stop(this);
            android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(PodcastMediaController.NOTIFICATION_ID);
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                    .putBoolean("widget_playing", false)
                    .putString("widget_subtitle", "Sin reproducción").apply();
            WidgetProvider.updateAll(this);
        } catch (Exception ignored) {}
        pendingMediaAction = null;
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            try { webView.loadUrl("about:blank"); } catch (Exception ignored) {}
            try { webView.stopLoading(); } catch (Exception ignored) {}
            try { webView.destroy(); } catch (Exception ignored) {}
            webView = null;
        }
        if (podcastMediaController != null) {
            try { podcastMediaController.release(); } catch (Exception ignored) {}
            podcastMediaController = null;
        }
        super.onDestroy();
    }

    public static boolean dispatchMediaActionToActive(String action) {
        MainActivity a = activeInstance;
        if (a == null || a.webView == null) return false;
        a.runOnUiThread(() -> a.handleMediaControlAction(action));
        return true;
    }

    private String appVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "0";
        }
    }

    static boolean isAppUrl(String url) {
        try {
            Uri u = Uri.parse(url);
            return "https".equalsIgnoreCase(u.getScheme()) && APP_HOST.equalsIgnoreCase(u.getHost());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Solo se navega dentro de la app. Cualquier otro enlace se abre fuera (navegador,
     * app correspondiente), para que una página ajena nunca tenga acceso al puente.
     */
    /**
     * WebView que no se da por "oculto" mientras suena algo. Al pasar la app a segundo
     * plano Android manda GONE a la ventana; Chromium marca la pagina como oculta,
     * baja la prioridad del renderer y rehace el audio, lo que provoca un corte breve.
     * Mientras el servicio de reproduccion esta activo ignoramos ese cambio.
     */
    static class AudioWebView extends WebView {
        AudioWebView(Context context) { super(context); }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            if (visibility != View.VISIBLE && MediaPlaybackService.isRunning()) return;
            super.onWindowVisibilityChanged(visibility);
        }
    }

    private class AppWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (!request.isForMainFrame()) return false;
            return handleNavigation(request.getUrl() == null ? "" : request.getUrl().toString());
        }

        @SuppressWarnings("deprecation")
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return handleNavigation(url);
        }

        /**
         * Si Android mata el proceso del WebView (falta de memoria), por defecto se
         * cerraba la app entera. Ahora se crea un WebView nuevo y se reanuda lo que
         * estaba sonando.
         */
        @Override
        public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
            recreateWebView(true);
            return true;
        }

        /** «Mi música»: biblioteca, audio y carátulas del móvil (ver LocalMusic). */
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri u = request == null ? null : request.getUrl();
            if (u != null && "https".equalsIgnoreCase(u.getScheme()) && APP_HOST.equalsIgnoreCase(u.getHost())
                    && u.getPath() != null && u.getPath().startsWith(LocalMusic.PREFIX)) {
                return LocalMusic.handle(MainActivity.this, u, request.getRequestHeaders());
            }
            if (u != null && "https".equalsIgnoreCase(u.getScheme()) && APP_HOST.equalsIgnoreCase(u.getHost())
                    && u.getPath() != null && u.getPath().startsWith(PodcastDownloads.PREFIX) && podcastDownloads != null) {
                return podcastDownloads.handle(u, request.getRequestHeaders());
            }
            return super.shouldInterceptRequest(view, request);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            // La página empieza de cero (recarga, actualización, WebView recreado): la música
            // nativa que sonaba ya no tiene quien la lleve. La web la retomará si toca.
            if (nativeMusic != null) nativeMusic.stopAll();
            bridgeTrusted = isAppUrl(url);
            super.onPageStarted(view, url, favicon);
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            bridgeTrusted = isAppUrl(url);
            super.doUpdateVisitedHistory(view, url, isReload);
        }
    }

    private void recreateWebView(boolean autoResume) {
        runOnUiThread(() -> {
            try {
                if (webView != null) {
                    android.view.ViewGroup parent = (android.view.ViewGroup) webView.getParent();
                    if (parent != null) parent.removeView(webView);
                    try { webView.destroy(); } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
            webView = null;
            bridgeTrusted = false;
            setupWebView(autoResume ? START_URL + "?autoresume=1" : START_URL);
        });
    }

    private boolean handleNavigation(String url) {
        if (isAppUrl(url)) return false;
        if ("about:blank".equals(url)) return false;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private class RadioChromeClient extends WebChromeClient {
        @Override
        public boolean onShowFileChooser(WebView view,
                                         ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(null);
            }
            filePathCallback = callback;

            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "application/json",
                    "text/json",
                    "text/plain",
                    "text/xml",
                    "application/xml",
                    "application/octet-stream"
            });

            try {
                startActivityForResult(intent, FILE_CHOOSER_REQUEST);
            } catch (Exception e) {
                // Some Android file managers do not advertise application/json.
                intent.setType("*/*");
                startActivityForResult(intent, FILE_CHOOSER_REQUEST);
            }
            return true;
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        setPendingMediaAction(intent);
        handleNotificationIntent(intent);
        if (!handleOpenAudioIntent(intent)) handleWidgetOpenIntent(intent);
    }

    /** Audio o lista M3U abiertos desde otra app (ver OpenAudioActivity). */
    private boolean handleOpenAudioIntent(Intent intent) {
        if (intent == null || !ACTION_OPEN_AUDIO.equals(intent.getAction()) || intent.getData() == null) return false;
        final Uri uri = intent.getData();
        final String type = intent.getType();
        intent.setAction(Intent.ACTION_MAIN); // que no se repita al girar la pantalla
        new Thread(() -> {
            String json;
            try {
                json = ExternalAudio.describe(this, uri, type).toString();
            } catch (Exception e) {
                json = "{\"error\":" + JSONObject.quote(String.valueOf(e.getMessage())) + "}";
            }
            final String j = json;
            runOnUiThread(() -> {
                pendingOpenAudio = j;
                deliverOpenAudio(0);
            });
        }, "open-audio").start();
        return true;
    }

    /** Se entrega cuando la web está lista (si no, la web lo recoge con takeOpenedAudio). */
    private void deliverOpenAudio(int attempt) {
        final String j = pendingOpenAudio;
        if (j == null || webView == null) return;
        if (!bridgeTrusted) {
            if (attempt < 40) webView.postDelayed(() -> deliverOpenAudio(attempt + 1), 500);
            return;
        }
        webView.evaluateJavascript("(function(){if(!window.viferorOpenAudio)return 'no';window.viferorOpenAudio(" + j + ");return 'ok';})()", r -> {
            if ("\"ok\"".equals(r)) {
                if (j.equals(pendingOpenAudio)) pendingOpenAudio = null;
            } else if (attempt < 40) webView.postDelayed(() -> deliverOpenAudio(attempt + 1), 500);
        });
    }

    /**
     * El widget pide abrir una sección concreta («openSection»). Solo se cambia de pestaña
     * cuando el intent lo pide de verdad: antes, al abrir la app desde el icono, también se
     * «recordaba» la última sección (y dos veces, a los 1,8 s y a los 3,5 s), así que si
     * estabas en Música y tocabas Radios, la app te devolvía a Música. Ahora la última
     * pestaña la restaura la propia web (window.viferorIrAPestana solo se usa aquí).
     */
    private void handleWidgetOpenIntent(Intent intent) {
        if (intent == null || webView == null) return;
        if (!intent.hasExtra("openSection")) return;
        String section = intent.getStringExtra("openSection");
        intent.removeExtra("openSection");
        if (section == null || section.isEmpty()) return;
        deliverSection(section, 0);
    }

    /** Pide a la web que cambie de pestaña y reintenta mientras la web no esté lista. */
    private void deliverSection(String section, int attempt) {
        if (webView == null) return;
        String js = "(function(){try{return !!(window.viferorIrAPestana&&window.viferorIrAPestana("
                + JSONObject.quote(section) + "));}catch(e){return false;}})()";
        webView.evaluateJavascript(js, r -> {
            if (!"true".equals(r) && attempt < 6 && webView != null) {
                webView.postDelayed(() -> deliverSection(section, attempt + 1), 700);
            }
        });
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent == null) return;
        String feedUrl = intent.getStringExtra(EXTRA_PODCAST_FEED_URL);
        // Compatibilidad con notificaciones creadas por versiones anteriores.
        if (feedUrl == null || feedUrl.isEmpty()) feedUrl = intent.getStringExtra("podcastEpisodeUrl");
        if (feedUrl == null || feedUrl.isEmpty() || webView == null) return;
        final String js = "window.openPodcastFromNotification && window.openPodcastFromNotification(" + JSONObject.quote(feedUrl) + ");";
        webView.postDelayed(() -> { if (webView != null) webView.evaluateJavascript(js, null); }, 1200);
        intent.removeExtra(EXTRA_PODCAST_FEED_URL);
        intent.removeExtra("podcastEpisodeUrl");
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // La WebView y sus elementos multimedia se mantienen vivos al girar el dispositivo.
    }


    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                NotificationChannel channel = new NotificationChannel(
                        NOTIFICATION_CHANNEL_ID,
                        "Cuídate a tu ritmo",
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription("Notificaciones de Cuídate a tu ritmo");
                nm.createNotificationChannel(channel);
            }
        }
    }

    private boolean areNotificationsEnabledNative() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            // areNotificationsEnabled() was introduced in API 24.
            // Keep minSdk 23 and treat API 23 as enabled here; Android 6
            // does not expose a per-app notification switch through this API.
            return true;
        }
        NotificationManager nm = getSystemService(NotificationManager.class);
        return nm == null || nm.areNotificationsEnabled();
    }

    private void notifyWebNotificationPermission(boolean granted) {
        if (webView == null) return;
        String js = "window.onAndroidNotificationPermissionResult && window.onAndroidNotificationPermissionResult(" + (granted ? "true" : "false") + ");";
        webView.post(() -> webView.evaluateJavascript(js, null));
    }

    private void requestNotificationPermissionNative() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                notifyWebNotificationPermission(true);
                return;
            }
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
        } else {
            openNotificationSettingsNative();
        }
    }

    private void openNotificationSettingsNative() {
        try {
            Intent intent = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(intent);
        } catch (Exception e) {
            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }

    public void evalPodcastJavascript(String js) {
        if (webView != null) webView.post(() -> webView.evaluateJavascript(js, null));
    }

    public void handleMediaControlAction(String action) {
        if (action == null) return;
        String section = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(PREF_PLAYBACK_SECTION, "radio");
        // Podcasts y música comparten controles; cambia el nombre de las funciones web.
        String p = "music".equalsIgnoreCase(section) ? "Music" : "podcast".equalsIgnoreCase(section) ? "Podcast" : null;
        switch (action) {
            case PodcastMediaController.ACTION_WIDGET_PLAY:
                evalPodcastJavascript(p != null ? fn(p, "Play", "") : "window.viferorNativeRadioPlay&&window.viferorNativeRadioPlay();"); break;
            case PodcastMediaController.ACTION_WIDGET_PAUSE:
                evalPodcastJavascript(p != null ? fn(p, "Pause", "") : "window.viferorNativeRadioPause&&window.viferorNativeRadioPause();"); break;
            case PodcastMediaController.ACTION_WIDGET_BACK: if (p != null) evalPodcastJavascript(fn(p, "Seek", "-15")); break;
            case PodcastMediaController.ACTION_WIDGET_FORWARD: if (p != null) evalPodcastJavascript(fn(p, "Seek", "30")); break;
            case PodcastMediaController.ACTION_WIDGET_PREV: if (p != null) evalPodcastJavascript(fn(p, "Previous", "")); break;
            case PodcastMediaController.ACTION_WIDGET_NEXT: if (p != null) evalPodcastJavascript(fn(p, "Next", "")); break;
            default: {
                // Botones 📻 🎙️ 🎵 del widget: que suene esa sección (lo último que sonó en ella).
                String sec = PodcastMediaController.sectionOfAction(action);
                if (sec != null) evalPodcastJavascript("window.viferorReproducirSeccion&&window.viferorReproducirSeccion(" + JSONObject.quote(sec) + ");");
                break;
            }
        }
    }

    static String fn(String section, String name, String arg) {
        String f = "window.viferorNative" + section + name;
        return f + "&&" + f + "(" + arg + ");";
    }

    private void notifyWebMusicPermission(boolean granted) {
        if (webView == null) return;
        String js = "window.onAndroidMusicPermission && window.onAndroidMusicPermission(" + (granted ? "true" : "false") + ");";
        webView.post(() -> webView.evaluateJavascript(js, null));
    }

    private void openAppSettingsNative() {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception ignored) {}
    }

    /** ¿Hay conexión a internet de verdad (no solo Wi-Fi sin salida)? */
    private boolean isOnline() {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            android.net.Network n = cm.getActiveNetwork();
            if (n == null) return false;
            android.net.NetworkCapabilities c = cm.getNetworkCapabilities(n);
            return c != null && c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception e) {
            return true;
        }
    }

    /** Al volver la conexión, el WebView deja de usar solo lo guardado. */
    private void watchNetwork() {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            netCallback = new android.net.ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(android.net.Network network) {
                    runOnUiThread(() -> {
                        if (webView != null) webView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
                    });
                }
            };
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) cm.registerDefaultNetworkCallback(netCallback);
            else cm.registerNetworkCallback(new android.net.NetworkRequest.Builder()
                    .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), netCallback);
        } catch (Exception ignored) {}
    }

    private class AndroidBridge {
        // ---- Descargas de podcasts (APK 1.19+) ----
        @JavascriptInterface
        public int podDownloadVersion() {
            return bridgeTrusted ? PodcastDownloads.API_VERSION : 0;
        }

        @JavascriptInterface
        public String podDownload(String key, String url, String title, String podcast, boolean wifiOnly) {
            if (!bridgeTrusted || podcastDownloads == null) return "No disponible";
            return podcastDownloads.start(key, url, title, podcast, wifiOnly);
        }

        @JavascriptInterface
        public String podDownloads() {
            if (!bridgeTrusted || podcastDownloads == null) return "[]";
            return podcastDownloads.listJson();
        }

        @JavascriptInterface
        public void podDeleteDownload(String key) {
            if (!bridgeTrusted || podcastDownloads == null) return;
            podcastDownloads.remove(key);
        }

        @JavascriptInterface
        public String podStorage() {
            if (!bridgeTrusted || podcastDownloads == null) return "{}";
            return podcastDownloads.storageJson();
        }

        @JavascriptInterface
        public void setPlaybackSection(String section) {
            if (!bridgeTrusted) return;
            String safe = "podcast".equalsIgnoreCase(section) ? "podcast" : "music".equalsIgnoreCase(section) ? "music" : "radio";
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().putString(PREF_PLAYBACK_SECTION, safe).apply();
        }

        /** Sección en la que sonaba algo la última vez (la web decide si vuelve a ella). */
        @JavascriptInterface
        public String lastPlaybackSection() {
            if (!bridgeTrusted) return "radio";
            return getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(PREF_PLAYBACK_SECTION, "radio");
        }

        @JavascriptInterface
        public void startRadioMedia(String station, String track, String artwork, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().putString(PREF_PLAYBACK_SECTION, "radio").apply();
                if (podcastMediaController != null) podcastMediaController.startRadio(station, track, artwork, playing);
            });
        }

        @JavascriptInterface
        public void updateRadioMedia(String station, String track, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (podcastMediaController != null) podcastMediaController.updateRadio(station, track, playing); });
        }

        /** Lo que suena en la radio, por partes (APK 1.8+). */
        @JavascriptInterface
        public void updateRadioNowPlaying(String station, String artist, String title, String program, String artwork, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                if (podcastMediaController != null)
                    podcastMediaController.updateRadioNowPlaying(station, artist, title, program, artwork, playing);
            });
        }

        @JavascriptInterface
        public void stopRadioMedia() {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (podcastMediaController != null) podcastMediaController.stopRadio(); });
        }

        @JavascriptInterface
        public void startPodcastMedia(String title, String subtitle, String artwork, double durationSec, double positionSec, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
                }
                if (podcastMediaController != null) podcastMediaController.start(title, subtitle, artwork, (long)Math.max(0,durationSec*1000), (long)Math.max(0,positionSec*1000), playing);
            });
        }

        // ---- «Mi música» (APK 1.10+) ----
        @JavascriptInterface
        public int musicApiVersion() {
            return bridgeTrusted ? LocalMusic.API_VERSION : 0;
        }

        /** 1 si la app sabe escanear carpetas y avisar de cambios en la música (APK 1.18+). */
        @JavascriptInterface
        public int musicScanApiVersion() {
            return bridgeTrusted ? MusicScanner.API_VERSION : 0;
        }

        /** Pide a Android que registre lo nuevo en esas carpetas (JSON de rutas; [] = todo). */
        @JavascriptInterface
        public void scanMusicFolders(String reqId, String foldersJson) {
            if (!bridgeTrusted || musicScanner == null || !LocalMusic.hasPermission(MainActivity.this)) return;
            musicScanner.scan(reqId, foldersJson);
        }

        /** Selector de carpetas del sistema; responde en window.onAndroidMusicFolder. */
        @JavascriptInterface
        public void pickMusicScanFolder() {
            if (!bridgeTrusted || musicScanner == null) return;
            runOnUiThread(() -> musicScanner.pickFolder());
        }

        /** Raíces del almacenamiento (interno y SD): JSON [{path, name}]. */
        @JavascriptInterface
        public String musicStorageRoots() {
            return bridgeTrusted && musicScanner != null ? musicScanner.rootsJson() : "[]";
        }

        /** "granted", "ask" o "blocked" (denegado con «no volver a preguntar»). */
        @JavascriptInterface
        public String musicPermissionStatus() {
            if (!bridgeTrusted) return "ask";
            if (LocalMusic.hasPermission(MainActivity.this)) return "granted";
            boolean asked = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getBoolean(PREF_MUSIC_PERMISSION_ASKED, false);
            if (asked && !shouldShowRequestPermissionRationale(LocalMusic.permissionName())) return "blocked";
            return "ask";
        }

        @JavascriptInterface
        public void requestMusicPermission() {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                if (LocalMusic.hasPermission(MainActivity.this)) {
                    notifyWebMusicPermission(true);
                    return;
                }
                if ("blocked".equals(musicPermissionStatus())) {
                    Toast.makeText(MainActivity.this, "Activa el permiso «Música y audio» en los ajustes de la app", Toast.LENGTH_LONG).show();
                    openAppSettingsNative();
                    return;
                }
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().putBoolean(PREF_MUSIC_PERMISSION_ASKED, true).apply();
                requestPermissions(new String[]{LocalMusic.permissionName()}, MUSIC_PERMISSION_REQUEST);
            });
        }

        /** Cambia el nombre del archivo y/o las etiquetas ID3: json {file, tags:{title, artist…}}. */
        @JavascriptInterface
        public void editMusicFile(String reqId, String id, String json) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> musicEditor.start(reqId, id, json));
        }

        /** Audio abierto desde otra app que aún no se ha entregado a la web (o ""). */
        @JavascriptInterface
        public String takeOpenedAudio() {
            if (!bridgeTrusted) return "";
            String j = pendingOpenAudio;
            pendingOpenAudio = null;
            return j == null ? "" : j;
        }

        /** Por dónde suena ahora: JSON {type, name} (speaker | wired | usb | bluetooth | other). */
        @JavascriptInterface
        public String audioOutput() {
            return bridgeTrusted && audioOutput != null ? audioOutput.current() : "";
        }

        /** "system" si Android pide confirmación al borrar (11+), "app" si la tiene que pedir la web. */
        @JavascriptInterface
        public String musicDeleteMode() {
            return bridgeTrusted ? MusicDeleter.mode() : "none";
        }

        /** Borra del móvil las canciones (ids de MediaStore separados por comas). */
        @JavascriptInterface
        public void deleteMusicFiles(String reqId, String idsCsv) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> musicDeleter.start(reqId, idsCsv));
        }

        @JavascriptInterface
        public void openAppSettings() {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> openAppSettingsNative());
        }

        // ---- Motor nativo de «Mi música» (APK 1.17+, ver NativeMusic y motor-nativo.js) ----
        @JavascriptInterface
        public int nativeMusicVersion() {
            return bridgeTrusted ? NativeMusic.API_VERSION : 0;
        }

        @JavascriptInterface
        public void nmLoad(int deck, String url, int gen) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.load(deck, url, gen); });
        }

        @JavascriptInterface
        public void nmPlay(int deck) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.play(deck); });
        }

        @JavascriptInterface
        public void nmPause(int deck) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.pause(deck); });
        }

        @JavascriptInterface
        public void nmSeek(int deck, double sec) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.seek(deck, sec); });
        }

        @JavascriptInterface
        public void nmStop(int deck) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.stop(deck); });
        }

        @JavascriptInterface
        public void nmVolume(int deck, double volume, double rampSecs) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.volume(deck, volume, rampSecs); });
        }

        @JavascriptInterface
        public void nmArm(int from, int to) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.arm(from, to); });
        }

        @JavascriptInterface
        public void nmFx(String json) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (nativeMusic != null) nativeMusic.setFx(json); });
        }

        @JavascriptInterface
        public void startMusicMedia(String title, String subtitle, String artwork, double durationSec, double positionSec, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
                }
                if (podcastMediaController != null) podcastMediaController.start(title, subtitle, artwork, (long)Math.max(0,durationSec*1000), (long)Math.max(0,positionSec*1000), playing, "music");
            });
        }

        @JavascriptInterface
        public void updatePodcastMedia(double durationSec, double positionSec, boolean playing) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> { if (podcastMediaController != null) podcastMediaController.update((long)Math.max(0,durationSec*1000), (long)Math.max(0,positionSec*1000), playing); });
        }

        @JavascriptInterface
        public void stopPodcastMedia() {
            if (!bridgeTrusted) return; runOnUiThread(() -> { if (podcastMediaController != null) podcastMediaController.stop(); }); }

        @JavascriptInterface
        public void reloadApp(String url) {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> {
                try {
                    webView.clearCache(true);
                    webView.clearHistory();
                    String target = (url == null || url.isEmpty() || !isAppUrl(url)) ? START_URL : url;
                    // Force a network reload when applying a web update; otherwise
                    // Android WebView can keep the previous index/scripts cached.
                    webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
                    webView.loadUrl(target);
                    webView.postDelayed(() -> webView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT), 3000);
                    Toast.makeText(MainActivity.this, "Aplicación actualizada", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "No se pudo actualizar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void sharePodcast(String title, String url) {
            if (!bridgeTrusted) return;
            try {
                String safeTitle = (title == null || title.trim().isEmpty()) ? "Podcast" : title.trim();
                String safeUrl = (url == null) ? "" : url.trim();
                if (safeUrl.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Este podcast no tiene un enlace para compartir", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, safeTitle);
                send.putExtra(Intent.EXTRA_TEXT, safeTitle + " — Cuídate a tu ritmo\n" + safeUrl);
                startActivity(Intent.createChooser(send, "Compartir podcast"));
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "No se pudo compartir el podcast", Toast.LENGTH_SHORT).show();
            }
        }

        @JavascriptInterface
        public void syncPodcastSubscriptions(String subscriptionsJson) {
            if (!bridgeTrusted) return;
            try {
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                        .edit().putString(PREF_PODCAST_SUBS, subscriptionsJson == null ? "[]" : subscriptionsJson).apply();
                PodcastNotificationScheduler.schedule(MainActivity.this);
            } catch (Exception ignored) {}
        }

        /**
         * ¿Se puede reanudar el audio tras una interrupción? No durante una llamada ni
         * mientras otra app esté sonando (navegador GPS, asistente de voz, música…).
         */
        @JavascriptInterface
        public boolean canResumeAudio() {
            if (!bridgeTrusted) return false;
            try {
                android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                if (am == null) return true;
                int mode = am.getMode();
                if (mode == android.media.AudioManager.MODE_IN_CALL || mode == android.media.AudioManager.MODE_IN_COMMUNICATION
                        || mode == android.media.AudioManager.MODE_RINGTONE) return false;
                return !am.isMusicActive();
            } catch (Exception e) {
                return true;
            }
        }

        /** "call" (llamada o sonando el teléfono), "busy" (otra app suena) o "free". */
        @JavascriptInterface
        public String audioState() {
            if (!bridgeTrusted) return "free";
            try {
                android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                if (am == null) return "free";
                int mode = am.getMode();
                if (mode == android.media.AudioManager.MODE_IN_CALL || mode == android.media.AudioManager.MODE_IN_COMMUNICATION
                        || mode == android.media.AudioManager.MODE_RINGTONE) return "call";
                return am.isMusicActive() ? "busy" : "free";
            } catch (Exception e) {
                return "free";
            }
        }

        @JavascriptInterface
        public boolean areNotificationsEnabled() {
            if (!bridgeTrusted) return false;
            return areNotificationsEnabledNative();
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> requestNotificationPermissionNative());
        }

        @JavascriptInterface
        public void openNotificationSettings() {
            if (!bridgeTrusted) return;
            runOnUiThread(() -> openNotificationSettingsNative());
        }

        @JavascriptInterface
        public void saveTextFile(String filename, String content, String mimeType) {
            if (!bridgeTrusted) return;
            pendingSaveContent = content == null ? "" : content;
            pendingSaveMime = (mimeType == null || mimeType.isEmpty()) ? "application/octet-stream" : mimeType;
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(pendingSaveMime);
            intent.putExtra(Intent.EXTRA_TITLE, filename == null || filename.isEmpty() ? "archivo.txt" : filename);
            try {
                startActivityForResult(intent, FILE_SAVE_REQUEST);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "No se pudo abrir el selector de guardado", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (musicDeleter != null && musicDeleter.onRequestPermissionsResult(requestCode, grantResults)) return;
        if (musicEditor != null && musicEditor.onRequestPermissionsResult(requestCode, grantResults)) return;
        if (requestCode == MUSIC_PERMISSION_REQUEST) {
            notifyWebMusicPermission(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
            return;
        }
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST) {
            boolean granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
            notifyWebNotificationPermission(granted);
            if (granted && podcastMediaController != null) podcastMediaController.refreshNotification();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (musicDeleter != null && musicDeleter.onActivityResult(requestCode, resultCode)) return;
        if (musicEditor != null && musicEditor.onActivityResult(requestCode, resultCode)) return;
        if (musicScanner != null && musicScanner.onActivityResult(requestCode, resultCode, data)) return;
        if (requestCode == FILE_SAVE_REQUEST) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    if (out == null) throw new IllegalStateException("No se pudo abrir el archivo");
                    out.write((pendingSaveContent == null ? "" : pendingSaveContent).getBytes(StandardCharsets.UTF_8));
                    out.flush();
                    Toast.makeText(MainActivity.this, "Archivo guardado correctamente", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
            pendingSaveContent = null;
            pendingSaveMime = null;
            return;
        }
        if (requestCode != FILE_CHOOSER_REQUEST) return;
        if (filePathCallback == null) return;
        Uri[] results = null;
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) results = new Uri[]{uri};
        }
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;
    }

    @Override
    public void onBackPressed() {
        // La navegación la gestiona la web. En la pantalla principal la web responde
        // false y la app pasa a segundo plano (sin cerrarse: la radio sigue sonando).
        if (webView == null) {
            moveTaskToBack(true);
            return;
        }
        webView.evaluateJavascript(
                "(function(){try{return window.handleAndroidBack ? window.handleAndroidBack() : false;}catch(e){return false;}})()",
                value -> {
                    if (!"true".equals(value)) moveTaskToBack(true);
                });
    }
}
