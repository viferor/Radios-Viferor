# Cuídate a tu ritmo para iPhone (sin App Store)

Envoltorio Capacitor 8, igual que el de Cuídate: la app carga https://radiosviferor.vercel.app
(así que todo cambio de la web llega solo, sin reinstalar). Paquete `com.viferor.radioespana`.

- Se compila en GitHub Actions (`.github/workflows/ios-ipa.yml`) al tocar esta carpeta o a mano
  desde la pestaña Actions → «iOS IPA» → Run workflow.
- Resultado: `CuidateATuRitmo-iOS.ipa` **sin firmar** (artefacto de la ejecución, 30 días).
  Se instala con **Sideloadly** en Windows usando tu Apple ID: la firma gratuita dura 7 días
  (se vuelve a firmar con Sideloadly y no se pierden los datos).
- Lo nativo que añade sobre la web: sesión de audio «playback» (sigue sonando con la pantalla
  bloqueada y con el modo silencio) y `UIBackgroundModes = audio`.
- La carpeta `ios/` no se guarda en el repo: se genera en cada compilación con `npx cap add ios`.
- No tiene (es cosa de la APK): descargas de episodios, avisos, widget, motor nativo de música.
