# Radios Viferor
Radios y podcast

## 1.46.1 — El gesto de cambiar de pestaña ya no se come el scroll lateral

- Al deslizar en horizontal sobre un carrusel o una fila con scroll lateral (secciones de la
  portada de Podcasts, chips, etc.) ahora se desplaza esa fila en vez de cambiar de pestaña.
  El gesto detecta cualquier contenedor con scroll horizontal bajo el dedo (no una lista
  fija), y si algo se desplazó en horizontal durante el gesto tampoco cambia de pestaña.

## 1.46.0 — App para iPhone (IPA) sin App Store, como Cuídate

- Nueva carpeta `ios-app/` (Capacitor 8) y flujo `.github/workflows/ios-ipa.yml`: GitHub
  compila en un Mac **`CuidateATuRitmo-iOS.ipa` sin firmar** (Actions → «iOS IPA» →
  artefacto). Se instala con **Sideloadly** y tu Apple ID (la firma gratuita dura 7 días).
- La app carga la web, así que los cambios de la web llegan solos. Añade lo nativo para el
  audio: sesión «playback» (sigue sonando bloqueado y con el modo silencio) y
  `UIBackgroundModes = audio`. Icono y nombre «Cuídate a tu ritmo».
- Web: el botón «Instalar la app» no sale dentro de la IPA, y en iPhone se respeta el hueco
  de arriba (isla / notch) además de la barrita de abajo.

## 1.45.0 — Instalar en el iPhone sin App Store

- La web ya es una **app instalable** (PWA), como Cuídate: `manifest.webmanifest`, iconos
  (normales, «maskable» y `apple-touch-icon` a sangre para iOS) y etiquetas de Apple para que
  se abra a pantalla completa con el nombre «Cuídate a tu ritmo».
- **☰ → «📲 Instalar la app»**: en iPhone/iPad explica los pasos (Safari → Compartir →
  «Añadir a pantalla de inicio») y qué funciona allí; en Chrome/Edge (Android sin la APK o
  escritorio) instala directamente. No sale dentro de la APK ni si ya está instalada.
- Ajustes para iPhone: las radios HLS usan el reproductor nativo de Safari (mejor con la
  pantalla bloqueada); en Mi música se eligen canciones en la app Archivos (iOS no deja
  elegir carpetas); el reproductor no queda bajo la barrita de inicio.
- Sin service worker a propósito: no hace falta para instalarla y así no interfiere con la
  música local ni las descargas de la APK.

## 1.44.0 — «Invítame a un café» en las tres pestañas

- Además de en **Radios** («☕ Invítame», junto a Guardar y Cargar) y en ☰ Ajustes, ahora
  hay un botón **☕** amarillo en **Podcasts** (arriba, junto a la 🔍 y ⋮, en todas sus
  pantallas) y en **Música** (junto al buscador, antes de ⋯). Todos abren la misma ventana
  con PayPal, Bizum y Ko-fi.

## 1.43.0 · APK 1.20.0 — Nuevo nombre: «Cuídate a tu ritmo» y logo nuevo

- La app pasa a llamarse **Cuídate a tu ritmo** (antes «Radios Viferor»): nombre bajo el
  icono, pestaña del navegador, notificaciones, widget, controles multimedia y textos.
- **Logo nuevo** basado en el de Cuídate (mismo degradado azul-verde y latido): unos
  auriculares cuya barra es la línea de latido. Icono Android normal, redondo y adaptativo
  (fondo en degradado), imagen del widget y favicon de la web (`icon.svg`, `icon-192.png`,
  `apple-touch-icon.png`).
- No cambia nada por dentro: mismo paquete (`com.viferor.radioespana`), mismas claves de
  `localStorage` y los backups antiguos se siguen pudiendo cargar.
- Si el móvil sigue enseñando el icono antiguo tras instalar el APK, reinicia el lanzador
  (o el móvil): Android a veces guarda el icono en caché.

## 1.42.0 — Radios: búsqueda arriba y «Invítame a un café»

- **Buscar emisoras**: el cuadro de búsqueda ya no está abajo, sino **arriba, junto a la
  lupa 🔎** (al lado de «←» para volver). Se busca mientras escribes; la tecla «Buscar» del
  teclado busca y lo cierra. Los desplegables (cadena, provincia, tipo) siguen abajo.
- **☕ Invítame a un café** (botón «☕ Invítame» en «Mis radios», junto a Guardar y Cargar, y en ☰ Ajustes): las mismas opciones
  que en Cuídate — PayPal, Bizum (copia el número al tocarlo) y Ko-fi. En la app Android los
  enlaces se abren en el navegador. Atrás o ✕ lo cierran.

## 1.41.1 — Mi música: los resultados de la búsqueda ya se pueden tocar

- Al buscar (p. ej. «the smiths»), tocar un **álbum, artista o carpeta** de los resultados no
  hacía nada: se abría, pero como la búsqueda seguía activa se volvían a pintar los
  resultados. Ahora se abre y **Atrás** vuelve a los resultados (otra vez Atrás, los borra).
- Tocar una **canción** cierra el teclado y la reproduce con el resto de resultados en cola.
  Si Android repite el texto al cerrar el teclado ya no se vuelve a pintar la lista (podía
  perderse el toque). La tecla «Buscar» del teclado busca y cierra el teclado.
- Prueba: `tests/test_music.py` (5 comprobaciones nuevas).

## 1.41.0 · APK 1.19.0 — Descargar episodios y buscar dentro de tus podcasts

- **Descargar episodios** para escucharlos sin conexión: toca un episodio → «Descargar».
  Lo descarga Android (sigue aunque cierres la app y enseña el progreso en las
  notificaciones) a la carpeta propia de la app, sin pedir permisos. En la lista sale ✓ si
  está descargado o el % mientras baja. Al reproducirlo suena el archivo del móvil.
- **Más → Descargas** (y «Gestionar las descargas» en Inicio): lo descargado, cuánto ocupa,
  el espacio libre y ⋮ → solo con Wi-Fi (activado), borrar al terminar de escucharlo,
  borrar las escuchadas o todas. También en Ajustes de podcasts.
- **Sin conexión**: la app se abre con lo último guardado (APK 1.19) y en Inicio avisa de que
  puedes escuchar tus descargas. Al volver la red todo sigue como siempre.
- **Buscar episodios en tus suscripciones** (la 🔍 de arriba): por título y por tema (la
  descripción), sin importar mayúsculas ni tildes; varias palabras = tienen que estar todas.
  Primero sale lo ya cargado y luego busca en el feed entero de cada podcast. Se puede
  limitar a un podcast y marca la palabra encontrada. «🌐 Podcasts nuevos» busca en internet.
- APK: `PodcastDownloads.java` (DownloadManager + `/__pod/file/…` con Range); puente
  `podDownloadVersion`, `podDownload`, `podDownloads`, `podDeleteDownload`, `podStorage`;
  permiso `ACCESS_NETWORK_STATE`. Claves web nuevas: `radios_viferor_podcast_downloads_v1`,
  `radios_viferor_podcast_download_opts_v1`.
- Prueba: `tests/test_podcast_nav.py` (57).

## 1.40.0 — Podcasts al estilo AntennaPod

- **Barra inferior** en Podcasts: 🏠 Inicio · ☰ Cola · 📥 Novedades (con el número de
  episodios nuevos) · ▦ Suscripciones · ⋮ Más. Atrás desde una pestaña vuelve a Inicio.
- **Inicio**: «Continúa escuchando» (lo que dejaste a medias, con su barra), «Echa un ojo a
  las novedades», «Sorpréndete» (episodios al azar, 🔀 para otros), «Vuelve a tus clásicos»
  (lo que más escuchas) y la cola y tus listas.
- **Filas de episodio** nuevas en la cola, novedades, episodios y dentro de cada podcast:
  portada, «17 jun · 112 MB», título, `00:58:14 ━━── -00:42:48` y botón ▶. En la cola se
  ordena arrastrando ⠿; tocar el episodio abre su menú (ahora con notas, favorito y compartir).
- **Cola**: «18 episodios • quedan 18 horas 29 minutos»; el ⋮ tiene mezclar, guardar como
  lista, quitar escuchados, vaciar y las opciones de reproducción.
- **Novedades**: episodios nuevos de tus suscripciones que aún no has escuchado, empezado ni
  puesto en la cola. ⋮ → buscar nuevos, añadir todos a la cola, marcar todo como visto.
  Cada episodio se puede quitar de Novedades desde su menú.
- **Suscripciones**: cuadrícula de 3 con el número de nuevos y ＋ flotante; ⋮ → ordenar,
  importar/exportar OPML.
- **Más**: Episodios (con filtro: sin escuchar, empezados, escuchados, en la cola,
  favoritos), Historial, Favoritos (episodios ⭐ y podcasts), Mis listas, Estadísticas
  (tiempo escuchado por podcast, desde esta versión), Añadir podcast y Ajustes.
- **Reproductor** a pantalla completa: ⌄ · ☆ (episodio favorito) · zᶻᶻ (temporizador) ·
  compartir · ⋮ (cola, ir al podcast, añadir a lista, anterior, volumen); «podcast • fecha»,
  **ⓘ Notas del programa**, y abajo velocidad · −10 s · ▶ · +30 s · siguiente.
  Retroceder pasa de 15 a **10 s** (como en AntennaPod).
- Mini reproductor más limpio (portada, título, podcast y ▶) encima de la barra.
- `api/podcast-feed.js` devuelve el tamaño del audio (`size`) para mostrar los MB.
- Todo está en `podcast-inicio.js`; no cambia cómo se reproduce nada. Claves nuevas:
  `radios_viferor_podcast_ep_favs_v1`, `…_inbox_seen_v1`, `…_inbox_hidden_v1`,
  `…_inbox_cache_v1` (caché, se puede perder) y `…_listen_time_v1`.
- Prueba: `tests/test_podcast_nav.py` (45).

## 1.39.1 — Las canciones de la cola empezaban por la mitad

- Al abrir la app se deja preparada la última canción en su punto (p. ej. el segundo 117). Ese
  «ir al segundo 117 cuando cargue» se quedaba pegado a la platina toda la sesión: cualquier
  canción que se cargara después en ella (tocada en la cola con fundido, la siguiente
  precargada…) empezaba también en el 117. En el registro se veía como microcortes con el
  mismo `t=117.2` en canciones distintas y a horas distintas. Ahora el salto vale solo para
  la canción a la que iba dirigido (`musAlCargar`) y se borra al usarse.
- Prueba: `tests/test_cola_posicion.py` (8).

## 1.39.0 · APK 1.18.0 — Buscar canciones nuevas (escanear carpetas) y biblioteca al día sola

- **Las canciones copiadas al móvil no salían** al darle a buscar: la app lee la música que
  Android tiene registrada (MediaStore) y Android no siempre registra al momento lo que se
  copia. Ahora «🔄 Buscar canciones nuevas» pide al escáner de Android que revise la carpeta
  (registra lo nuevo, actualiza lo cambiado y quita lo borrado) y avisa de cuántas hay.
- ☰ Mi música → **📁 Carpeta de música**: todo el móvil (memoria interna y SD) o una carpeta
  concreta (con sus subcarpetas). **📂 Escanear una carpeta…**: solo esa vez, la que elijas.
- **Al momento**: Android avisa de cualquier cambio en la música (`MusicScanner.java`, con
  un `ContentObserver`) y la biblioteca se refresca sola, sin pantalla de carga y sin moverte
  de donde estabas. Al abrir la app y al volver a ella (por ejemplo, después de copiar
  música) se revisa la carpeta en segundo plano.
- Con la APK antigua, «Buscar canciones nuevas» solo vuelve a leer lo registrado.
- 1.38.1: el significado de las canciones ya no se queda colgado (límite de 60 s de Vercel)
  y Gemini no «piensa» de más.

## 1.38.0 · APK 1.17.0 — Música sin microcortes (reproductor nativo) y widget con 📻 🎙️ 🎵

- **Microcortes en segundo plano** (sobre todo con el ecualizador o con FLAC): el WebView de
  Android saca el sonido con búferes de milisegundos y, con la pantalla apagada, cualquier
  retraso del móvil se oía. En el registro: «microcorte (sin datos para seguir)» con 160-240 s
  ya cargados. Con todos los efectos quitados iba bien, así que el problema era el procesado
  de Web Audio dentro del WebView.
- **Reproductor nativo** (APK 1.17): «Mi música» suena con ExoPlayer (`NativeMusic.java`), que
  lee el archivo directamente, decodifica con el sistema y procesa el sonido por adelantado.
  La cola, los fundidos, la recuperación de fallos y la interfaz siguen en la web:
  `motor-nativo.js` presenta los reproductores nativos como si fueran `<audio>`, así que
  `musica.js` casi no cambia.
- **El ecualizador, la corrección de auriculares, el nivelador, el balance, el mono y el
  limitador** se aplican en Android (`FxDsp.java`) con las mismas fórmulas que Chromium:
  `tests/fx-nativo/comparar.py` compara los dos y la diferencia queda por debajo de −95 dB
  (inaudible). Ya no hace falta tocar la pantalla para que se active.
- **Sin huecos entre canciones**: con «Sin pausas» y sin fundido, la siguiente se engancha al
  reproductor que suena y ExoPlayer pasa de una a otra sin silencio (respeta el relleno de
  MP3/AAC, como Poweramp).
- **Fundidos** (al pausar, entre canciones) los hace Android, sin pasos desde la web.
- 🎚️ Sonido → **📱 Reproductor nativo (recomendado)**: se puede volver al del navegador si algo
  fallara (se aplica al volver a abrir la app). Con la APK antigua todo sigue como antes.
- **Widget**: botones **📻 🎙️ 🎵** para poner a sonar la radio, el podcast o la música, aunque lo
  último fuera otra cosa (antes solo se podía reanudar lo último). El de lo que suena va
  resaltado y hace de pausa. Con la app abierta (aunque esté en segundo plano) suena sin
  abrirla; con la app cerrada la abre en esa pestaña y empieza a sonar.
- Pruebas: `tests/test_motor_nativo.py` (41, con un reproductor nativo simulado) y
  `tests/fx-nativo/comparar.py` (18, Java frente a Chromium).

## 1.37.2 — Fundido también al cambiar de canción a mano

- Hasta ahora el fundido de 🎚️ Sonido solo se hacía cuando la canción acababa sola. Al
  cambiar a mano (siguiente, anterior, deslizar la carátula, tocar una de la cola, el
  widget o la notificación) cortaba en seco. Ahora también funde: con la duración elegida,
  pero como mucho 4 s, para que «siguiente» no parezca que no responde.
- Si se pide otra canción mientras se prepara el cambio, ese cambio se abandona.
- Pruebas: `tests/test_fx.py` (42).

## 1.37.1 — Música sin cortes con el ecualizador y fundido entre canciones arreglado

- **Microcortes en Mi música** (silencios de 15-50 ms varias veces por segundo, sobre todo
  con la app en segundo plano): desde 1.36.0 la música y la radio comparten la cadena de
  sonido, y la de la radio se quedaba conectada aunque no sonara. Además cada cadena tenía
  siempre conectados los 20 filtros de auriculares, las 10 bandas y el nivelador, aunque no
  se usaran. El móvil no llegaba a tiempo. Ahora solo se conecta lo que hace algo y la
  cadena de la radio se desconecta mientras no suena.
- **«Aplicar también a la radio»** (y activar/quitar el ecualizador) se nota al momento con
  la emisora sonando: ya no hace falta volver a ponerla ni cerrar la app.
- **Fundido entre canciones**: mientras se preparaba la copia de la siguiente canción, el
  cambio se lanzaba en cada `timeupdate` (4 veces por segundo): la siguiente se cargaba
  varias veces, se reiniciaba y el fundido no se oía. Ahora hay un solo cambio en marcha,
  espera a la precarga y esta empieza con margen (15 s + la duración del fundido).
- Pruebas: `tests/test_radio_fx.py` (17) y `tests/test_fx.py` (39).

## 1.37.0 — 💎 Alta calidad: house, techno y pop (31 emisoras)

- House/dance: **Fréquence 3 Dance**, **Radio Radar House**. Techno/electrónica: **MaXXima**.
  Pop: **Fréquence 3**, **Le Bon Mix** (pop, funk, disco) y **AIDA Radio**. FLAC por https;
  Radio Radar House, MaXXima y Le Bon Mix con respaldo con pérdida.
- Se encuentran escribiendo «house», «techno»/«tecno» o «pop» en el buscador con el tipo Alta calidad.

## 1.36.0 — 📻 Corrección de auriculares y ecualizador también en la radio

- La radio usa ahora el mismo sonido que Mi música: corrección de auriculares (AutoEq),
  ecualizador, mono/balance y el perfil de cada salida (altavoz, cable, cada Bluetooth).
- Solo se puede en las emisoras cuyo servidor deja procesar el audio (CORS). Al poner una
  emisora, la app lo comprueba (una vez por servidor): si lo deja, suena por el ecualizador
  y el reproductor pone «· 🎧 tus auriculares»; si no, suena como siempre y pone «· sin ecualizar».
- Por eso la radio tiene dos `<audio>`: el de siempre (nunca pasa por Web Audio, así una
  emisora sin CORS no se queda en silencio) y `audioPlayerFx` con `crossorigin`. El que
  suena siempre se llama `id="audioPlayer"`.
- En la radio no se aplica el nivelador (las emisiones ya vienen comprimidas).
- Ajustes → «🎚️ Sonido: auriculares y ecualizador» abre el panel; en él, interruptor
  «📻 Aplicar también a la radio» (activado).
- Al reanudar la radio al abrir la app (sin tocar nada aún) suena sin ecualizar: el
  navegador no deja arrancar el audio procesado sin un toque.
- Pruebas: `tests/test_radio_fx.py` (11).

## 1.35.0 — 💎 Alta calidad: Roxy Rádió y sus hermanas húngaras; fuera TME Country

- **Roxy Rádió** (éxitos actuales, pop, dance), **BDPST Rock** (rock), **Youventus Rádió**
  (pop chill) y **Danubius Rádió** (éxitos de ayer y de hoy). Grupo húngaro SoundPlus, FLAC
  por https y MP3 320 de respaldo. 25 emisoras.
- Fuera **TME Country**: no sonaba.

## 1.34.0 — 💎 Alta calidad: 4 emisoras nuevas (22)

- **ČRo Radio Wave** (alternativa, electrónica, hip hop), **Intense Radio** (dance),
  **Radio BluesFlac** (blues) y **TME Country** (country, folk, americana). Todas en FLAC por
  https; Wave e Intense con respaldo AAC.

## 1.33.2 — 💎 Alta calidad: fuera JB Radio2

- JB Radio2 no cargaba ni con el FLAC ni con los respaldos MP3/AAC (sus servidores fallan
  a menudo). Se quita: quedan 18 emisoras. Si estaba en favoritas, sigue ahí y se puede quitar con ★.

## 1.33.1 — 💎 Alta calidad: arreglos tras el comprobador (16/20 → más)

- Sin guiones sueltos en el título («Taktovka - » → «Taktovka»; pasaba en ČRo Vltava y D-dur).
- «Ahora suena» también desde Shoutcast antiguo (`/7.html`, `/currentsong`), para JB Radio2 y similares.
- Las emisoras de Alta calidad ya no esperan a radio-browser (solo tiene las españolas):
  Radio 2.0 se quedaba en «tarda demasiado».
- Fuera Classical 90.5 (KUAT): su stream no arrancaba (19 emisoras).

## 1.33.0 — 💎 Alta calidad: «ahora suena» en más emisoras + comprobador

- **Más emisoras con canción y artista.** Si el stream no lleva el título dentro (los FLAC
  en Ogg, los HLS…), `/api/metadata` lo pregunta al propio servidor de streaming, en
  paralelo: Icecast (`/status-json.xsl`, que también da el título de los Ogg FLAC), AzuraCast
  (`/api/nowplaying`, con carátula) y Shoutcast v2 (`/stats`). Lo hace con el stream con
  pérdida y con el FLAC (`alt`). Antes, las que no tenían API propia ni ICY se daban por perdidas.
- **Ajustes → «💎 Comprobar ahora suena de Alta calidad»**: pregunta por las 20 emisoras a la
  vez y muestra cuáles dan canción, de dónde sale (API, título del stream, Icecast…) y cuáles no.
- Pruebas: `tests/test_hifi.py` (18).

## 1.32.0 — 💎 Alta calidad: canción y artista, logos, JB Radio2 y 7 emisoras más

- **«Ahora suena» en las emisoras FLAC.** El FLAC no lleva el título dentro, así que ahora
  se pide a la API de cada emisora: Radio Paradise (con su carátula), SomaFM, Sveriges Radio
  P2 y Český rozhlas. Naim, JB Radio2 y Pure Lounge lo dan en su stream con pérdida
  (AAC/MP3), y se lee de ahí aunque estés escuchando el FLAC. Las que no informan de nada
  (Distorsión FM, Djam, Radio 2.0, KUAT, LapFox) lo dicen: «Esta emisora no informa de la canción».
- **Logos**: todas las emisoras de Alta calidad llevan el icono de su web.
- **JB Radio2** ya no se queda en «Ninguna fuente disponible»: su FLAC va y viene, y detrás
  tiene ahora MP3 320 y AAC 320 de respaldo.
- **7 emisoras nuevas** (20 en total): SomaFM Groove Salad sin procesar, Pure Lounge Radio,
  LapFox Radio, Distorsión FM, Djam Radio, Radio 2.0 y Classical 90.5 (KUAT).
- `/api/metadata` admite `meta=rp:N|soma:id|sr:id|cro:id` (solo esas APIs fijas).
- Pruebas: `tests/test_hifi.py` (17).

## 1.31.0 — Radios: nueva sección «💎 Alta calidad» (FLAC sin pérdida)

- **Botón «💎 Alta calidad»** en Mis radios (junto a «Buscar emisoras») y nuevo tipo
  «💎 Alta calidad (FLAC)» en el buscador. Abre 13 emisoras de música que emiten **sin
  pérdida** (calidad CD): Radio Paradise (Main, Mellow, Rock y Global), Naim Radio / Jazz /
  Classical, ČRo Vltava / D-dur / Jazz, Sveriges Radio P2, SomaFM Groove Salad y JB Radio2.
  También salen en el tipo «Musical» y se pueden guardar en favoritas como cualquier otra.
- La lista se ha sacado de audiophile.fm, pero se usan las **direcciones oficiales** de
  cada emisora y solo las **https** (la app Android bloquea las http; por eso no están, por
  ejemplo, Radio 90FM Valencia ni Radio Blues Flac).
- Cada emisora tiene **respaldo AAC (160-320 kbps)**: si el FLAC no arranca, suena la AAC.
  Cuando suena el FLAC, el reproductor pone «En directo ✅ · 💎 FLAC».
- **Ajustes → «💎 Radio FLAC solo con Wi-Fi»** (activado): con datos móviles se usa la AAC,
  porque el FLAC gasta unos 600 MB por hora. Tócalo para permitir FLAC también con datos.
  Clave nueva en localStorage: `radios_viferor_hifi_wifi_only` (`'0'` = también con datos).
- Pruebas: `tests/test_hifi.py` (12).

## 1.30.0 — La música ya no se pone a sonar sola al abrir la app

- **Por qué pasaba**: al abrir la app, la última canción se deja **preparada** en el segundo
  donde ibas, sin sonar. Si al leer ese archivo fallaba algo (`PIPELINE_ERROR_READ`, que es lo
  que sale en el registro), **la recuperación automática hacía `play()`** y la música empezaba
  a sonar sola. El registro lo enseñaba claro: error de lectura en `t=271.1` (el segundo
  guardado) **sin ningún «▶ desde Android»** detrás, y acto seguido «se vuelve a cargar».
- **Arreglo**: si la platina está **en pausa** (canción solo preparada, o pausada por ti), un
  fallo de lectura ya **no reproduce nada**: se apunta en el registro («fallo al preparar la
  canción, sigue en pausa») y se queda quieta. Solo se recupera si de verdad estaba sonando.
- Además, la canción «preparada» ya no se descarga entera al abrir la app: solo los datos. La
  copia completa se trae al darle a ▶, así que hay menos lecturas y menos ocasiones de toparse
  con un archivo problemático.
- Lo que **sí** sigue sonando solo, porque está activado en Ajustes: «Reanudar al abrir» y
  «Volver a sonar tras una llamada o aviso».

## 1.29.9 — La cola (y cualquier pantalla) ya no se parte: una sola pestaña a la vez

- **El fallo**: al abrir la cola, la pantalla salía partida — Radios arriba y la cola en un
  trozo abajo (parecía «a un cuarto de pantalla», y se veía parte de Radios y Podcasts). La
  causa: cada pestaña se activaba y desactivaba por su cuenta, y **podían quedar dos activas a
  la vez** (por ejemplo si Radios se reactivaba al arrancar o al volver de otra pantalla); las
  dos se repartían el alto de la pantalla.
- **Arreglo**: la visibilidad de las pestañas se decide en un solo sitio (`rvVistaExclusiva`):
  al activar una se desactivan **siempre** las demás. Además, la pestaña recordada se restaura
  la última, así que ninguna otra puede volver a ponerse encima.
- Los botones de acciones con texto largo («Guardar como lista») ya no se salen de la pantalla:
  se recortan con puntos suspensivos.
- Afecta a las tres pestañas (Radios, Podcasts y Música usan ahora el mismo cambio de vista).

## 1.29.8 · APK 1.16.2 — Seguir la cola desde una canción, y el widget arranca la música

- **Tocar una canción de la cola reproduce desde ahí**: lo que venía antes en la cola se
  descarta y, al terminar, sigue con lo que quedaba por detrás. Antes sonaba solo esa canción
  y después la cola continuaba por donde estaba (volvía al sitio anterior). También está en
  **⋯ → «Seguir la cola desde aquí»**, y la cabecera de la cola lo recuerda.
- En una **lista** ya funcionaba así (se reproduce la lista desde la canción que tocas); queda
  cubierto con una prueba para que no se estropee.
- **Widget**: si no está sonando nada, el botón **▶ abre la app y empieza a reproducir**. Antes
  no hacía nada si la app estaba cerrada, porque el reproductor vive dentro de la web (sin app
  no hay reproductor). Al cerrar la app se para el servicio, se quita la notificación y el
  widget vuelve a mostrar ▶.
- La orden del widget/notificación se manda **cuando la web ya está cargada** (antes se mandaba
  a ciegas a los 1,5 s y en un arranque en frío se perdía) y **una sola vez**, para que
  «siguiente» no salte dos canciones.
- La app Android sube a **1.16.2**: hace falta instalarla para lo del widget (la parte de la
  cola es solo web).

## 1.29.7 — La música suena desde una copia entera del archivo (fin de los cortes al leer)

El registro del 23-10 a las 17:22 lo dejó claro: **con el APK 1.16.1 ya instalado** seguían
saliendo `PIPELINE_ERROR_READ`… y **sin ninguna línea `MUSIC_IO`**. O sea: la app ya servía el
archivo entero y correcto. El que se rompía era **el lector del WebView**, que va pidiendo
trozos al archivo y da el error por bueno aunque tenga 100 s cargados por delante (por eso
Poweramp, que lee el archivo directamente, nunca fallaba).

- **Ahora la canción se trae entera de una vez y se reproduce desde una copia (blob)**: el
  reproductor lee de su propio almacén y **no vuelve a pedir trozos**, así que no hay lecturas
  a medias ni cortes. De propina, **buscar dentro de la canción es instantáneo**.
- Se guardan **las 3 últimas copias** (la que suena, la siguiente y la anterior) y **la
  siguiente se prepara sola** en cuanto empieza la actual, para que el cambio no se note.
- **Archivos de más de 60 MB** se siguen oyendo por trozos (no se copian enteros, para no
  llenar el móvil).
- Si traer la copia falla dos veces, se vuelve a los trozos: mejor eso que no sonar. Queda
  anotado en el registro como `MUSIC_IO`.
- La copia se reutiliza al recuperar una canción, así que la recuperación es instantánea.
- **No hace falta instalar ningún APK nuevo**: esto es solo web.

## 1.29.6 — Ordenar por varios niveles (fecha → artista → más escuchadas…)

- El botón **⇅ Ordenar** de la **cola** y de cada **lista** admite ahora **hasta 4 niveles**:
  cada opción que tocas **se añade al final** del orden y se aplica al momento; el menú se
  vuelve a abrir para poder seguir añadiendo. Arriba se ve la cadena: «Orden: Fecha → Artista».
- Niveles disponibles: **Título**, **Artista**, **Álbum**, **Número de pista**, **Fecha en que
  se añadió**, **Duración**, **Más escuchadas** y **Carpeta**.
- **Cada nivel compara solo con lo suyo**, así que los empates los decide el siguiente. Antes
  «Artista» ya desempataba por álbum y pista, y entonces un segundo nivel no servía de nada.
- Para deshacer: **«Quitar el último nivel»**, **«Sin ordenar»** (vuelve al orden que tenía
  antes) y el aviso con **Deshacer**, que devuelve la lista entera como estaba al abrir el menú.
- El orden elegido **se recuerda**: la cola en los ajustes de música y **cada lista en la
  suya**, así al volver a abrir el menú sigues con la misma cadena.
- **Invertir el resultado** y **Al azar** siguen en el mismo menú, y el orden a mano con ⠿ no
  cambia (el menú lo recuerda al final).

## 1.29.5 · APK 1.16.1 — La app dejaba de leer el archivo antes de tiempo (y una prueba para comprobarlo)

Pista clave del usuario: **Poweramp reproduce esos mismos archivos sin cortarse nunca**. Si un
reproductor nativo va bien y el nuestro no, el archivo está bien y el fallo está en **cómo lo
leemos nosotros**.

- **Causa encontrada (nativa)**: `LocalMusic` leía el audio con
  `AssetFileDescriptor.createInputStream()`, que **corta la lectura en la longitud que declara
  MediaStore** (que puede estar desfasada) y además **salta el principio del archivo por su
  cuenta**. Si esa longitud se queda corta, el cuerpo de la respuesta termina antes de lo que
  dice la cabecera `Content-Length` y Chromium lo denuncia como
  **`PIPELINE_ERROR_READ: data source error`** a mitad de canción — incluso con datos de sobra
  en el búfer (así salía en el registro) y con `play()` colgado hasta 34 s. Ahora se lee el
  **descriptor del archivo directamente** y se busca con el canal (`FileInputStream` +
  `getChannel().position()`): se llega siempre al **final real** del archivo.
- **Nuevo: 🩺 Comprobar la lectura de los archivos** (Mi música → ⋯). Con las 3 canciones más
  pequeñas: (1) **pide el archivo entero y compara los bytes recibidos con el tamaño que tiene
  la biblioteca** — así se pilla si se sirve a medias, que es justo el fallo de arriba —, (2)
  pide **el mismo trozo dos veces con rangos solapados** y compara byte a byte (desalineación),
  y (3) mira que la cabecera sea de audio (ID3, ftyp, RIFF, fLaC, OggS…). Si algo no cuadra,
  queda anotado en el registro como **`MUSIC_IO`** con el archivo y los números. Sirve para
  saber si el problema está al servir el archivo (nuestro lado) o en el reproductor del
  WebView (el decodificador de Chromium).
- Esta prueba **no necesita instalar nada** para funcionar, pero el arreglo del principio sí:
  va en el **APK 1.16.1** (si en el pie pone «App Android 1.16.0» o menos, con ⚠️, instálalo).
- **✅ Confirmado en el móvil (23-10-2026, APK 1.16.1): las canciones que antes se cortaban ya
  suenan bien.**

## 1.29.4 — Una sola recuperación a la vez, y ver qué versión de APK tienes

El registro del 23-10 (16:15) enseñó dos cosas que sí dependían de la web:

- **Dos recuperaciones a la vez.** El aviso de error y la vigilancia de «esto no arranca»
  llamaban a la vez, se peleaban por las dos platinas y se gastaban los dos intentos sin
  arreglar nada (`se vuelve a cargar… intento=1/2`, luego `intento=2/2` y después
  `play() rechazado al recargar: AbortError`). Ahora **solo hay una recuperación a la vez**.
- **Errores de decodificar** (`error 3`, el `.m4a` de «Catalina» a los 2,49 s): se
  reintentaban en el mismo segundo, cosa que no arregla nada. Ahora, si el problema es
  **decodificar**, se **salta el trozo** (10 s) directamente y, si tampoco, se pasa a la
  siguiente canción. Si el fallo es de **leer** pero ocurre **en los primeros 5 s**, se pasa
  a la siguiente en vez de empezar la canción por el minuto 0:20 (antes no se podía leer el
  archivo entero).
- **Ya no se recarga la misma platina con `play()` sin esperar** (eso era lo que dejaba la
  música muda): si no se puede recuperar, se sigue con otra canción.
- El registro de «la recarga no arrancó» incluye ahora el segundo, `rs`, `ns` y el código de
  error del reproductor, para saber qué pasó exactamente.
- **Nuevo: la versión del APK instalado aparece en el pie** («Versión 1.29.4 · Compilación
  12940 · **App Android 1.16.0**») y **se anota al abrir la app** en el registro. Si el APK
  es anterior al **1.16.0** sale un **⚠️**: esas mejoras de lectura de archivos son nativas y
  sin ellas los cortes se arreglan solo a medias.

> Sin APK 1.16.0 no aparecen líneas **`MUSIC_IO`** en el registro, y son justo las que dicen
> por qué falla la lectura del archivo (tamaño que no cuadra, reapertura, byte).

## 1.29.3 — Botón «⇅ Ordenar» en la cola y en las listas

- **Cola**: nuevo botón **⇅ Ordenar** en la fila de acciones (Aleatorio · Repetir · **Ordenar** ·
  Guardar como lista · Vaciar). Abre un menú con: **Título (A-Z)**, **Artista**, **Álbum**,
  **Número de pista**, **Fecha en que se añadió**, **Duración**, **Más escuchadas**, **Carpeta**,
  **Invertir el orden** y **Al azar**. Se puede **deshacer** desde el aviso.
- **Listas**: el mismo botón **⇅ Ordenar**, ahora **visible** en la fila de acciones de cada
  lista (antes estaba escondido en ⋯ → «Ordenar…»). Mismas opciones y también con deshacer.
  En las listas **inteligentes** sale desactivado: su orden lo ponen las reglas (⚙️ Reglas).
- Ordenar una lista **no cambia las canciones**, solo el orden. Si esa lista está sonando, la
  cola sigue el nuevo orden (igual que al arrastrar).
- El **orden a mano** sigue igual: arrastra las canciones con ⠿ (el menú de ordenar lo recuerda).
- Ordenar la cola cambia **lo que va a sonar después**, así que el aviso de deshacer es la forma
  rápida de volver al orden anterior.

## 1.29.2 — Si una canción no se puede leer, la música sigue (no se queda muda)

El registro del móvil del 23-10 enseñó lo que pasaba: la canción fallaba al leer el archivo
(`PIPELINE_ERROR_READ`) en el segundo 186, el reintento en la otra platina también fallaba en
el mismo punto y, como la cola estaba vacía, **la música se quedaba parada** hasta que se
pulsaba «anterior».

- **Ya no se queda muda**: si una canción no se puede reproducir, se sigue con **lo siguiente
  de la cola**; si la cola está vacía, con **la siguiente (o la anterior) de lo que estabas
  escuchando** (álbum, carpeta, lista); y si tampoco, con **la última que sonó**. Si pasan
  3 canciones seguidas sin poder sonar, se para y avisa («No se puede leer esta música…»)
  para no saltar sin fin por toda la biblioteca.
- **Se salta el trozo que no se puede leer**: si el archivo falla siempre en el mismo punto,
  se continúa **20 s más adelante** (2 veces como mucho por canción) en vez de tirar la
  canción entera. Se avisa con un aviso corto.
- **Microcortes con datos cargados** (el registro tenía varios con 50-180 s por delante y el
  reproductor «esperando»): a los 2,5 s se le vuelve a pedir que suene, y solo si a los 9 s
  sigue parado se recupera en la otra platina.
- **Nunca se queda a volumen 0**: si un fundido se queda a medias (la platina marcaba
  `gan=0.00` en el registro) ahora se devuelve el volumen al darle a ▶, al pausar y en el
  cambio de platina. Y la platina nueva de la recuperación se sube **solo cuando play()
  responde**, así que no se oyen dos canciones a la vez.
- El registro anota ahora también el **tamaño del archivo** (`tam=`) cuando no se puede
  reproducir, para poder compararlo con el tamaño real (lo apunta la APK nueva como
  `MUSIC_IO`).

> **La causa del corte está en la parte nativa**: para que la lectura del archivo no falle
> hace falta el **APK 1.16.0**. Si en el registro no aparece ninguna línea `MUSIC_IO`, el
> móvil sigue con una APK anterior.

## 1.29.1 — Pulsar la carátula enseña la lista o la cola de lo que está sonando

- En el reproductor de música, **tocar la carátula** abre **lo que está sonando**: la **cola**
  («Sonando ahora» + «A continuación» + «Escuchado hace poco») o, si empezaste por una de tus
  **listas normales** y no hay aleatorio, esa lista. La canción que suena se lleva a la vista,
  para no tener que buscarla en listas largas.
- Con **aleatorio** activo, o si la lista es **inteligente** (de reglas), se abre siempre la
  cola: el orden de la lista no sería el que estás oyendo.
- La **letra** ya no se abre tocando la carátula: sigue en su botón **«🎤 Letra»**, en el
  mismo sitio de siempre. Deslizar la carátula (izquierda = siguiente, derecha = anterior) no
  cambia.

## 1.29.0 · APK 1.16.0 — La pestaña ya no se vuelve a cambiar sola y la música no se reinicia al recuperarse

- **La app te devolvía a Música al abrir, y a veces dos veces.** `MainActivity` pedía a la
  web «vuelve a la última sección» en **cada** arranque y la pedía **dos veces** (a los
  1,8 s y a los 3,5 s), sin distinguir un arranque normal de un toque en el widget: si
  estabas en Música y tocabas Radios, a los pocos segundos volvía a Música; y al volver a
  la app desde otra pestaña, también. Ahora:
  - La app Android **solo cambia de pestaña cuando el widget lo pide expresamente**
    (`openSection`). Un arranque normal no fuerza nada.
  - La **última pestaña la recuerda la web** (`radios_viferor_last_tab_v1`) y la vuelve a
    poner **una sola vez** al abrir (`restaurarPestanaAlAbrir()`).
  - Las llamadas de las APK antiguas (`switchToMusic()` sin argumentos) **se ignoran**:
    ya no pueden devolverte a una pestaña que no has pedido.
  - Si todavía no hay pestaña guardada se usa la sección que estaba sonando
    (`Android.lastPlaybackSection()`), así que al actualizar no se pierde la costumbre.
- **La recuperación de la música ya no reinicia la canción.** El registro del móvil
  enseñaba que, al fallar una lectura, la app pausaba la platina, recargaba y llamaba a
  `play()` sin esperar: salía «la recarga no arrancó (AbortError)» y la canción volvía al
  segundo 0 (o se saltaba a la siguiente). Ahora se carga **en la otra platina**, en el
  punto donde iba, y cuando ya tiene datos se cambia a ella sin pausar nada.
- **Paradas que no volvían**: si la lectura se queda parada (`waiting`/`stalled`) más de
  8 s, se recupera sola igual. Antes solo se apuntaba en el registro y la música se
  quedaba muda.
- **Reintentos con más criterio**: el límite de 2 intentos se perdona cuando la canción ha
  vuelto a sonar más de 20 s, así que un mal momento no hace que se salte la canción.
- **Archivos de música (parte nativa)**: se sirve el **tamaño real** del archivo (el que
  declara MediaStore puede quedarse corto y el reproductor se queda sin datos al final: de
  ahí los `PIPELINE_ERROR_READ`), la longitud solo se declara si se sabe y, si una lectura
  falla, se **vuelve a abrir el archivo en el punto donde iba** y se sigue leyendo.
- **El registro apunta el porqué**: los fallos de lectura nativos se anotan como
  `MUSIC_IO` (tamaño que no cuadra, reapertura, byte donde falló), para saber la próxima
  vez si es del archivo, de MediaStore o del reproductor.
- **Pruebas**: `tests/smoke/run.ps1` comprueba en un Chromium real, sin red ni Python, que
  la pestaña no se cambia sola y que la recuperación no reinicia la canción.

## 1.28.1 — Las canciones ya no se cortan solas y microcortes al reanudar

- **Ya no se tira la canción al primer fallo.** El registro del móvil enseñaba fallos de
  lectura a mitad de canción (error 2 de red · `PIPELINE_ERROR_READ` en `/__music/track/…`):
  la misma canción fallaba en el segundo 53 y volvía a sonar bien después. Antes, al primer
  fallo se avisaba y se saltaba a la siguiente. Ahora se vuelve a cargar **la misma canción en
  el punto donde iba** (dos intentos por minuto, para no entrar en bucle si el archivo está
  roto de verdad) y solo se salta si tampoco arranca.
- **Microcortes al reanudar**: la vigilancia que se pone en marcha al darle a ▶ recargaba la
  canción si a los 5 s no había avanzado, aunque estuviera simplemente cargando los primeros
  datos (`readyState=1`, `networkState=2`, tal y como salía en el registro). Esa recarga era el
  corte de sonido. Ahora, mientras el archivo se está cargando, se le da tiempo (hasta 20 s
  más) y no se toca nada. También se fuerza una lectura de verdad al recargar: si la dirección
  es la misma, el navegador no volvía a leer el archivo.
- **El registro anota los microcortes** («microcorte (sin datos para seguir)» y «la lectura se
  ha quedado parada») con el segundo, lo que había cargado por delante y el volumen, para poder
  distinguir si son del archivo, del búfer o del sonido.
- El aviso de fallo de lectura ahora guarda lo que quedaba cargado por delante (`buf=`) y el
  estado del reproductor, para saber por qué falló la próxima vez.

## 1.28.0 · APK 1.15.0 — Que no se ponga a sonar sola

- **Tras una pausa que no hiciste tú** (llamada, aviso, otra app que suena…), antes la app
  esperaba hasta 15 min a que la otra app callara y entonces arrancaba sola. Ahora:
  llamada → vuelve al colgar (la APK 1.15 distingue llamadas con `audioState()`); aviso corto
  (≤ 45 s) → vuelve; otra app que sigue sonando más de 45 s → queda en pausa. Se puede
  desactivar en Ajustes: «Volver a sonar tras una llamada o aviso».
- **«Reanudar al abrir»**: la marca de «estaba sonando» no se quitaba al pausar la radio o
  un podcast, así que al abrir la app (o si Android la recreaba) arrancaba aunque la hubieras
  dejado en pausa. Ahora se pone al día al pausar.
- La comprobación de «reanudar» de la 1.27.4 ya no vuelve a arrancar nada si lo pausó otra
  cosa (otra app, la radio, un podcast…).
- El registro de errores anota cuándo y por qué algo arranca solo (interrupción, «Reanudar
  al abrir», Android recreó la app, ▶ desde notificación/auriculares/coche).

## 1.27.5 — Deslizar entre Radios, Podcasts y Música

En la pantalla principal de cada pestaña, deslizar en horizontal cambia de pestaña como un
carrusel (igual que la carátula de una canción): a la **izquierda** pasa a la de la derecha
(Radios → Podcasts → Música) y a la **derecha**, a la de la izquierda. Ahora incluye Música
(en su pantalla principal, sin búsqueda ni detalle abierto) y no reacciona al deslizar sobre
las pestañas de Mi música, los reproductores ni los menús.

## 1.27.4 — Reanudar sin fallos y fin del bucle de un feed caído

- **Bucle de peticiones**: una suscripción cuyo feed fallaba (p. ej. Comandante Lara, 502)
  se volvía a pedir unas dos veces por segundo sin fin (pintar → consultar → fallar →
  pintar…). Ahora un feed que falla espera 6 h antes de reintentarse (se guarda en la
  suscripción, también tras reiniciar). El servidor reintenta con otra identificación si el
  feed rechaza al lector de RSS.
- **Reanudar**: en música y podcasts, si a los 5–6 s de darle a ▶ el audio no avanza (o
  suena a volumen 0 tras el fundido, o con el procesado de sonido suspendido), se reactiva
  y, si hace falta, se vuelve a cargar donde iba (hasta dos veces). Al reanudar desde la
  notificación también se reactiva el ecualizador.
- **Registro de errores**: los errores repetidos se agrupan (×N) en vez de borrar los
  demás, y se anotan los errores de los reproductores y los «play()» rechazados.

## 1.27.0 · APK 1.14.0 — Abrir archivos de audio con la app

La app aparece en «Abrir con…» y «Compartir» de cualquier archivo de audio (MP3, M4A, FLAC,
OGG/Opus, WAV…) y de las listas M3U/M3U8, desde el gestor de archivos, WhatsApp, Telegram,
Drive… Android pregunta con qué app abrirlo; eligiendo Radios Viferor y «Siempre» queda como
reproductor predeterminado de esos tipos.

- `OpenAudioActivity` (invisible) recibe el archivo y se lo pasa a la ventana de la app sin
  abrir otra copia; `ExternalAudio` lee nombre, tamaño, etiquetas, duración y carátula.
- Si el archivo es una canción de la biblioteca (por id de MediaStore, o por nombre y tamaño
  cuando no hay duda) suena como tal; si no, suena desde `/__music/ext/{ficha}` (con Range),
  con su carátula en `/__music/extart/{ficha}` y título/artista desde las etiquetas o el nombre.
- Una lista M3U se convierte en una lista de Mi música con las canciones que haya en el móvil.

## 1.26.0 · APK 1.13.0 — Editar nombre del archivo y etiquetas ID3

Menú ⋯ de una canción → **✏️ Editar nombre y etiquetas…**: cambia el nombre del archivo
(la extensión se conserva) y, en MP3, las etiquetas ID3 (título, artista, álbum, artista del
álbum, pista, disco, año y género). Ayudas: «Etiquetas desde el nombre» (`07 - Artista -
Título`) y «Nombre desde las etiquetas». Solo se envía lo que cambia.

En la APK (`MusicEditor` + `Id3Editor`): Android 11+ pide permiso para modificar el archivo
(`createWriteRequest`); Android 10 con `RecoverableSecurityException`; 9 o anterior con
`WRITE_EXTERNAL_STORAGE`. Las etiquetas se reescriben conservando todo lo demás (carátula,
letra, comentarios…) y la versión ID3 del archivo (2.3 en UTF-16 o 2.4 en UTF-8); si la nueva
cabe en el hueco de la antigua se escribe encima y, si no, se reescribe el archivo copiando el
audio tal cual. La ID3v1 del final, si existe, se pone al día. Después MediaStore vuelve a
leer el archivo. Si la canción suena, se suelta mientras se guarda y sigue donde iba.

## 1.25.0 · APK 1.12.0 — Sonido según por dónde suena

En 🎚️ Sonido, **🔀 Según por dónde suena** (activado por defecto en la app Android 1.12+):
el ecualizador, la corrección de auriculares, el balance y el mono se recuerdan por salida
—altavoz del móvil, auriculares con cable, USB y cada dispositivo Bluetooth por su nombre—
y se cambian solos al conectar o desconectar (aviso en pantalla). Un Bluetooth nuevo cuyo
nombre coincide con unos auriculares conocidos (p. ej. realme Buds Air 7 Pro) estrena con su
corrección; el resto empieza plano. Las salidas guardadas se ven en la tarjeta y se pueden
olvidar. La APK avisa de los cambios con `AudioDeviceCallback` (en Android 13+ con la ruta
real de la música; antes, Bluetooth > cable > altavoz).

## 1.24.0 — Canciones duplicadas

- **👯 Buscar canciones duplicadas** (menú ⋯ de Mi música, y botón junto a «Cortas o rotas»):
  tres modos — *misma canción* (título y artista iguales, duración ±3 s; ignora «feat.»,
  «Remastered», números de pista…), *copias exactas* (mismo tamaño y duración) y *mismo
  título y artista* (incluye versiones de otra duración). En cada grupo se recomienda cuál
  conservar (más calidad, etiquetas y carátula, fuera de «Descargas»/WhatsApp, favorita o más
  escuchada) y se pueden eliminar las sobrantes (del móvil o de la biblioteca), una a una o
  todas, marcar «No son duplicadas» o exportar un informe.
- **Listas**: al crear una lista o añadir canciones (también al guardar la cola, importar M3U o
  fijar una inteligente) avisa si alguna ya está, si es otra copia de una que ya está o si
  se repite entre las que añades: «solo las nuevas», «todas» o «ver cuáles son». Las listas
  con repetidas lo indican con un botón «Quitar repetidas» (también en su menú ⋯).
- Las listas inteligentes ya no repiten la misma canción: usan la mejor copia.

## 1.23.0 · APK 1.11.0 — Eliminar canciones (del móvil o de la biblioteca)

- **🗑 Eliminar…** en el menú ⋯ de cualquier canción, con ✕ en la lista de canciones
  cortas y «Eliminar todas…» en su «⋯ Más»:
  - **Quitar de la biblioteca**: el archivo se queda en el móvil; se puede deshacer y
    recuperar desde ⋯ de Mi música → «Canciones quitadas de la biblioteca».
  - **Borrar del móvil** (APK 1.11.0): en Android 11+ el sistema pide confirmación (una vez
    para todas); en Android 10 o anterior confirma la app. En el navegador se puede borrar si
    la carpeta se eligió con permiso de escritura.
- En canciones cortas, ⋯ → **«Está bien»** para que una canción revisada no vuelva a salir.

## 1.22.0 — Buscar canciones cortas o rotas

Menú ⋯ de Mi música → **⏱ Buscar canciones cortas o rotas…**: lista las canciones que duran
menos de lo que elijas (5 s, 15 s, 30 s, 1 min, 2 min u otra duración, en segundos o m:ss),
de la más corta a la más larga, incluidas las que no tienen duración. Debajo de cada una
sale la ruta del archivo; se pueden reproducir, guardar como lista, exportar sus rutas a
.txt u ocultar su carpeta.

## 1.21.1 — Deslizar para cambiar de canción

En el reproductor de música ampliado, deslizar el dedo a la **izquierda** pone la canción
**anterior** y a la **derecha**, la **siguiente**. La carátula sigue al dedo; un gesto corto
o vertical no hace nada, y tocar la carátula sigue abriendo la letra.

## 1.21.0 — Radio de una canción, ajustar la letra arrastrando y carátula → letra

- **📻 Radio de esta canción** (menú ⋯ de cualquier canción, también en el reproductor):
  crea una cola con música parecida de tu biblioteca: mismo artista, artistas parecidos
  (según ListenBrainz/MusicBrainz, vía `/api/similar`), mismo género y época, con más peso para tus
  favoritas y las más escuchadas, y sin repetir artista seguido. Es una radio sin fin:
  cuando quedan pocas canciones añade más. Reproducir otra colección la desactiva.
- **↕️ Ajustar arrastrando** (letra sincronizada): mientras suena, arrastra la letra hasta
  que la línea junto a la guía ▶ sea la que se oye; el desfase cambia en vivo y se guarda
  solo. Botones ±0,1 s, «Deshacer» y «Listo»; Atrás también termina el ajuste.
- Pulsar la **carátula** del reproductor ampliado abre la letra.

## 1.20.2 — Significado aunque no haya letra

La pestaña 💡 Significado ya no depende de encontrar la letra: si no la hay (o LRCLIB
falla), la IA explica la canción a partir del título, el artista y el álbum, y avisa si
no la conoce en vez de inventar. Desde «No se ha encontrado la letra» hay un botón
«💡 Ver el significado».

## 1.20.1 — Letras: LRCLIB más fiable

Cuando LRCLIB tardaba o devolvía un error puntual, la búsqueda de letra fallaba con
«LRCLIB no responde». Ahora el servidor reintenta, lanza a la vez la búsqueda exacta y la
de artista+título y solo da error si fallan todas; y si nuestro servidor no consigue
respuesta, la app pregunta a LRCLIB directamente desde el móvil.

## APK 1.10.1 — Sin corte al pasar a segundo plano

Al salir de la app, Android avisaba al WebView de que su ventana dejaba de verse;
Chromium marcaba la página como oculta y reajustaba el audio, lo que producía un corte
muy breve. Ahora, mientras hay algo sonando (servicio de reproducción activo), el WebView
ignora ese aviso y el sonido sigue sin interrupción. Solo cambia la app Android.

## 1.20.0 — Sonido: ecualizador, corrección de auriculares y motor de dos platinas

Botón **🎚️ Sonido** en el reproductor de música (y en el ⋯ de Mi música).

**Motor.** Dos `<audio>` (platinas): la siguiente canción se precarga 15 s antes y entra sin
pausa al acabar la actual, o con **fundido entre canciones** (2–12 s). Fundido corto al pausar
y reanudar (sin chasquidos). Los eventos solo cuentan para la platina que suena.

**Cadena de Web Audio** (`ecualizador.js`, solo se crea al activar algo, tras un toque):
mono → preamp → corrección de auriculares (hasta 20 filtros) → ecualizador de 10 bandas →
nivelador (compresión suave) → balance → limitador (−1 dB) → volumen. Preamp automático para no
saturar y curva de respuesta.

**Ecualizador**: 16 presets (graves, voz, rock, electrónica, flamenco y acústica, volumen bajo…)
y presets propios. **Auriculares**: correcciones de [AutoEq](https://github.com/jaakkopasanen/AutoEq)
(MIT, curva Harman). Incluidos los Realme Buds Air 7 Pro con y sin cancelación de ruido
(medición de Regan Cipher); el resto, unos 9.000 modelos, con `/api/autoeq` (índice y
ParametricEQ.txt de GitHub). Ajustes en `radios_viferor_music_audio_v1`.

**API.** El plan gratuito de Vercel admite 12 funciones: letras, traducción, significado, publicar
y AutoEq van en una sola, `api/music.js`, que reparte según `vercel.json` (las rutas
`/api/lyrics`, `/api/translate`… no cambian). Los manejadores están en `api/_*.js`.

## 1.19.0 — Favoritos y carpetas incluidas/excluidas en Mi música

**Favoritos** (`radios_viferor_music_favs_v1`): canciones (menú ⋯ o «☆ Favorita» en el
reproductor), álbumes, artistas, carpetas y géneros (botón ☆ en su cabecera o en su menú ⋯).
Pestaña **⭐ Favoritos** con todo lo marcado y botones para escucharlo junto; las listas
inteligentes tienen el origen «Mis favoritos».

**Carpetas** (`radios_viferor_music_folders_v1`): en Carpetas, «⚙️ Incluir / excluir carpetas»
abre el árbol de todas las carpetas (también las ocultas). 🚫 Excluir oculta una carpeta y lo de
dentro en toda la música (canciones, álbumes, artistas, búsqueda, listas inteligentes); ✅ Incluir
hace que solo se vea lo de las incluidas; se combinan. También desde el ⋯ de cada carpeta. Se
aplica al momento, sin volver a leer el móvil; las listas normales y la cola siguen pudiendo
tener canciones de carpetas ocultas.

## 1.18.1 — Significado como pestaña, buscar en internet y compartir en LRCLIB

- La letra tiene tres pestañas: **🎤 Letra**, **🌐 Original + español** y **💡 Significado**.
- **Gemini saturado (503):** reintenta una vez y, si sigue, prueba otros modelos «flash» de tu
  clave (los consulta a Google; también `GEMINI_FALLBACK_MODELS`). Si en Vercel hay además
  `ANTHROPIC_API_KEY`, la usa como último recurso. `vercel.json` da 60 s a esa función.
- **🌐 Buscar la letra en internet** (o un .lrc) cuando no está: abre Google para copiarla y
  pegarla en la app.
- **📤 Compartir en LRCLIB** las letras que escribes o sincronizas (`/api/lyrics-publish`). El
  dispositivo resuelve el reto de LRCLIB (SHA-256 en Web Workers) y se publica con el desfase
  aplicado.

## 1.18.0 — Letras: sincronizadas, traducidas y su significado

En «Mi música», botón **🎤 Letra** (reproductor ampliado o ⋯ de cualquier canción).

**De dónde sale.** Por orden: tu versión (pegada, elegida o sincronizada; se guarda en
`radios_viferor_lyrics_user_v1`, entra en el backup), la incrustada en el archivo (USLT/©lyr;
en el móvil se lee solo la etiqueta ID3 del principio con Range), un `.lrc` con el mismo nombre
al lado de la canción (navegador) y LRCLIB vía `/api/lyrics` (caché en IndexedDB).

**Sincronizada:** la línea que suena se ilumina y se centra; tocar una línea salta a ella.
«Ajustar desfase» la adelanta o retrasa. **Sin sincronizar:** «⏱ Sincronizar» pone la canción
desde el principio y se toca **MARCAR** al empezar cada línea (descuenta 0,2 s de reacción,
«Deshacer», barra espaciadora en el PC) y se guarda como LRC; o «Buscar versión sincronizada»
elige entre las de LRCLIB. También: editar o pegar la letra (texto o .lrc), exportar .lrc.

**Original + español:** traducción automática línea a línea (`/api/translate`, Google, sin
clave), debajo de cada línea. Ahí está **💡 Significado de la canción** (`/api/song-meaning`):
qué quiso transmitir el autor, temas e imágenes y contexto, explicado por IA. Necesita una
clave: `GEMINI_API_KEY` (gratis en aistudio.google.com/apikey) o `ANTHROPIC_API_KEY` en las
variables de Vercel, o pegarla en la app (se guarda solo en el dispositivo). Modelos:
`GEMINI_MODEL` (por defecto gemini-3.6-flash) y `ANTHROPIC_MODEL` (claude-haiku-5-5).

## 1.17.0 — Mi música (web) · APK 1.10.0

Tercera pestaña, **🎵 Música**: reproductor de la música guardada en el dispositivo.

**De dónde sale la música.** En la app Android (APK 1.10.0 o posterior) se pide el permiso
«Música y audio» y se leen las canciones registradas en el móvil (MediaStore). El WebView
intercepta tres rutas de la app: `/__music/library.json`, `/__music/track/{id}` (con Range,
para poder saltar) y `/__music/art/{álbum}` (`LocalMusic.java`). Nada sale del móvil. En el
navegador del PC se elige una carpeta: en Chrome/Edge se recuerda; las etiquetas y carátulas
se leen con jsmediatags (`vendor/`) y se guardan en IndexedDB. Con un APK antiguo, la pestaña
pide actualizar la app.

**Ver por** canciones, álbumes, artistas, carpetas (con migas de pan) y géneros, con búsqueda
por palabras. En cada álbum, artista, carpeta o género: reproducir, aleatorio, a continuación,
a la cola, guardar en lista o crear una lista inteligente. Menú ⋯ en cada canción (ir al álbum,
artista o carpeta, información, veces escuchada).

**Reproductor.** Mini y ampliado, aleatorio, repetir (todo / una), cola reordenable,
historial, temporizador, volumen. Notificación y pantalla de bloqueo con anterior/siguiente
(sección «music» en la parte nativa); en el PC, teclas multimedia. Solo suena una cosa a la
vez: radio, podcast o música.

**Listas.** Normales (reordenar, quitar, ordenar) e inteligentes (artistas, álbumes,
carpetas o géneros; nunca escuchadas, más escuchadas, olvidadas; añadidas hace poco;
duración; años; orden y máximo) con plantillas. Exportar e importar en M3U (VLC, Poweramp…)
o JSON. Se cuentan las escuchas (a los 30 s o a la mitad).

Claves: `radios_viferor_music_*` (cola, historial, opciones, listas, estadísticas, posición).

## 1.16.1 — «Mis listas»

Debajo de «Mis podcasts» hay un botón «Mis listas» que despliega el orden de las
suscripciones, los modos (Últimos de todas, Mezclar, Continuar, Populares) y los accesos a la
Cola y a las Listas. «Mis podcasts» abre directamente tus suscripciones en el orden elegido.

## 1.16.0 — Cola y listas de reproducción de podcasts

**Cola.** Lo que suena después del episodio actual. Se guarda al cerrar la app y se ve en
☰ Cola (portada, «Mis podcasts» o el reproductor ampliado). Se reordena arrastrando ⠿, se
mezcla, se vacía, se guarda como lista y se quitan los escuchados (todo con «Deshacer»).
Opciones: repetir (episodio o cola entera), pasar al siguiente solo, saltar escuchados y, al
acabar la cola, seguir con novedades de tus suscripciones. ⏮ vuelve al principio si llevas
más de 10 s; si no, al episodio anterior del historial.

**Episodios.** Cada episodio tiene «＋ Cola» y un menú ⋯: reproducir ahora, a continuación,
al final de la cola, añadir a una lista, marcar como escuchado o no, ir al podcast. En cada
podcast, «☰ Cola y listas…» añade de golpe los sin escuchar (del más antiguo al más nuevo) o
crea una lista inteligente solo con ese podcast. «Últimos de todas», «Mezclar» y «Continuar»
ya no borran tu cola: si tienes una, preguntan si sustituirla, ponerlos a continuación o al
final.

**Listas.** Normales (eliges los episodios y el orden) e inteligentes (reglas: qué podcasts
—suscripciones, favoritos, una categoría o los que elijas—, sin escuchar / sin terminar /
empezados, fecha, duración mínima y máxima, cuántos por podcast, máximo y orden, incluido
«alternando podcasts»). Plantillas: novedades de la semana, cortos, a medias, lo nuevo de
favoritos, mezcla sorpresa. Se reproducen, se ponen a continuación o al final, se duplican,
se ordenan, se exportan e importan (JSON) y una inteligente se puede fijar como lista normal.
Las copias de seguridad completas ya las incluyen.

**Reproductor.** Velocidad (0,75× a 2,5×, se recuerda) y temporizador para dormir (minutos o
al terminar el episodio). Muestra cuál es el siguiente de la cola.

Código: `podcast-listas.js` (pantallas, listas, menús) y el núcleo de la cola en `podcasts.js`.
Claves nuevas: `radios_viferor_podcast_queue_v2`, `…_history_v1`, `…_queue_opts_v1`,
`…_playlists_v1`, `radios_viferor_podcast_speed`.

## 1.7.0 — Correcciones generales

**Versión.** Para publicar una versión nueva de la web: `node scripts/version.mjs 1.7.3 1730`
(actualiza `version.js` y las marcas `?v=` de `index.html`, para que el móvil no mezcle scripts
antiguos de su caché con los nuevos). La de Android está en `app/build.gradle`
(`versionName` / `versionCode`). «Buscar actualizaciones» compara la versión en uso con el
`version.js` publicado.

**Radio.** Reconexión con espera creciente (2, 4, 8… hasta 60 s, máximo 8 intentos) y sin
carreras al cambiar rápido de emisora. Pausar ya no provoca reconexiones, y la canción y la
programación solo se consultan mientras suena. Reordenar favoritas arrastrando ya no se corta.
Cargar favoritas añade sin duplicados.

**Podcasts.** La posición se guarda cada 5 s mientras suena. «Continuar» reproduce lo que dejaste
a medias. «Mis podcasts» hace como mucho 4 peticiones ligeras a la vez. Los episodios sin
`<guid>` tienen un identificador estable. «Reanudar al abrir» es opcional (en Ajustes).

**API.** `/api/metadata`, `/api/podcast-feed` y `/api/podcast-audio` ya no aceptan direcciones
internas ni privadas, validan cada redirección y limitan las peticiones por IP
(`api/_lib/net.js`). `/api/podcast-feed` admite `?meta=1` y `?limit=N`.

**Android.** Servicio en primer plano mientras suena, para que Android no corte el audio en
segundo plano. Los avisos de nuevos episodios usan JobScheduler y abren el podcast correcto.
El WebView solo navega por la app. Atrás en la pantalla principal manda la app a segundo plano.

**APK.** GitHub Actions compila el APK en cada cambio de `app/`
(pestaña *Actions* → *APK Android* → artefacto `radios-viferor-apk`).
