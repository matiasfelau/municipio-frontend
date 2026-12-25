# Mi Municipio — app Android

> **In English:** Android app (Java) for a town council. Residents report problems in public spaces, file complaints and browse local businesses, services and announcements; municipal inspectors follow the reports of their department; guests can read the announcements. A report written without Wi-Fi can be kept on the device in SQLite and sent later. Built by a team of four at UADE in 2024. The original backend was lost; the current one, [municipio-backend](https://github.com/matiasfelau/municipio-backend), was rebuilt with AI from this app.

App para que los vecinos de Palma de Mallorca avisen de problemas en la vía pública, hagan denuncias y conozcan los comercios, profesionales y publicaciones de la zona.

> El backend original se perdió. El actual, [municipio-backend](https://github.com/matiasfelau/municipio-backend), fue reconstruido con IA a partir de esta app.

| Repositorio | Contenido |
| --- | --- |
| [municipio-frontend](https://github.com/matiasfelau/municipio-frontend) | Esta app |
| [municipio-backend](https://github.com/matiasfelau/municipio-backend) | El servidor |

<p>
  <img src="docs/ingreso.jpg" width="200" alt="Pantalla de ingreso del vecino">
  <img src="docs/reclamos.jpg" width="200" alt="Lista de reclamos con filtro y paginación">
  <img src="docs/reclamo.jpg" width="200" alt="Detalle de un reclamo con mapa, foto y movimientos">
  <img src="docs/publicaciones.jpg" width="200" alt="Publicaciones vistas como invitado">
</p>

Capturas tomadas en el emulador con los datos de demostración. Mapa © colaboradores de OpenStreetMap.

## Qué se puede hacer

La flecha de abajo a la derecha, en la pantalla de ingreso, cambia entre vecino, inspector e invitado.

**Vecino**

- Pedir su cuenta con el documento (DNI o pasaporte) y un correo, donde recibe la contraseña. En el primer ingreso puede cambiarla, y más adelante recuperarla.
- Ver los reclamos, buscarlos por número, sector o pertenencia y abrir su detalle con mapa, fotos y movimientos.
- Cargar un reclamo eligiendo un sitio de la lista o un punto del mapa, con hasta siete fotos.
- Denunciar a otro vecino o a un comercio, con adjuntos, y seguir sus denuncias.
- Ver comercios y profesionales, sumar su comercio u ofrecer sus servicios.
- Leer publicaciones y publicar en nombre de su comercio.

**Inspector** (el empleado municipal)

- Entra con su legajo.
- Ve los reclamos de su sector con su detalle y puede cargar nuevos.

**Invitado**

- Lee las publicaciones sin cuenta.

## Trabajo sin Wi-Fi

Al generar un reclamo sin Wi-Fi, la app pregunta si se usan los datos móviles. Si la respuesta es no, guarda el reclamo en SQLite y lo envía la próxima vez que se abre la pantalla de nuevo reclamo con Wi-Fi.

## Tecnologías

- Java y Android SDK (mínimo Android 6, compilada contra Android 14).
- Retrofit y Gson para la API, OkHttp para subir archivos.
- SQLite para la sesión y los reclamos pendientes.
- osmdroid para los mapas y Glide para las imágenes.
- Firebase Cloud Messaging.

## Cómo correrla

Hacen falta Android Studio (o el SDK de Android) con JDK 17, un emulador y el backend levantado en la misma máquina.

1. Levantar el backend como indica su [README](https://github.com/matiasfelau/municipio-backend#cómo-levantarlo). Queda en el puerto 8080 y la casilla de correo de prueba en <http://localhost:8025>.
2. Abrir este repositorio en Android Studio y ejecutar la app en un emulador. También se puede compilar con `./gradlew assembleDebug` e instalar `app/build/outputs/apk/debug/app-debug.apk`.
3. Entrar con un usuario de demostración. La contraseña es `demo1234`.

| Quién | Cómo ingresa |
| --- | --- |
| Vecina con cuenta | DNI `30111222` |
| Inspector de Alumbrado público | Legajo `1001` |
| Inspector de Calles y veredas | Legajo `1002` |

Para probar el registro: DNI `32333444`, DNI `33444555` o pasaporte `AAA123456`.

## Limitaciones

- La dirección del servidor, `10.0.2.2:8080`, está escrita en el código y solo sirve en el emulador.
- La comunicación es por HTTP, sin cifrar.
- La contraseña queda en texto plano en el dispositivo, para volver a entrar sin escribirla.
- La app registra el dispositivo para notificaciones push, pero no se envía ninguna.
- De un reclamo guardado sin Wi-Fi no se conservan las fotos, y se borra del teléfono al intentar enviarlo, aunque el envío falle.
- Un reclamo buscado por número solo se puede abrir si está en la página que se estaba viendo.
- Los adjuntos de una denuncia no pueden pasar los 10 MB en total. Los elegidos no se pueden quitar: para cambiarlos hay que volver atrás y empezar de nuevo.
- Si el alta de un comercio o de un profesional no llega a hacerse (le falta el nombre, el correo no es válido, el servidor la rechaza o no hay red), no se muestra ningún aviso. Una denuncia enviada sin red tampoco avisa.
- Al denunciar a un vecino, la pantalla sigue abierta hasta descartar el aviso con el ID, y mientras tanto se puede enviar otra vez la misma denuncia.
- Si al dar un alta se concede solo la ubicación aproximada, el mapa de esa pantalla no se centra en el dispositivo.
- En el detalle de un comercio o de un profesional, tocar el mapa mueve el marcador, sin guardar nada.
- Los PDF adjuntos se abren con el visor de Google, así que necesitan un servidor accesible desde internet.
- Se probó en un emulador con Android 17; no en versiones anteriores ni en un teléfono.

## Autoría

Trabajo en equipo de cuatro personas, UADE, 2024.
