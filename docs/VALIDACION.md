# Validación de FactuFlash Móvil

**Fecha:** 4 de diciembre de 2026  
**Repositorio móvil:** `roycttic-ux/FactuFlashMovil`  
**Rama revisada:** `main` (cambio integrado desde `fix/android-turnstile-login`, commit `941ab22`)  
**API utilizada:** repositorio independiente `roycttic-ux/Factuflash`

## Resultado comprobado

La [ejecución 22 de GitHub Actions](https://github.com/roycttic-ux/FactuFlashMovil/actions/runs/47352403559) terminó con éxito el 4 de diciembre de 2026. En esa misma página se puede descargar el APK compilado desde main y los informes. El archivo queda disponible hasta el 3 de enero de 2027. Corrió estas comprobaciones:

- `assembleDebug`: compiló la app.
- `testDebugUnitTest`: pasó la prueba que comprueba que el pedido de inicio de sesión incluya `captcha_token`.
- `lintDebug`: terminó sin errores.
- La prueba de integración inició sesión contra Laravel con una base SQLite temporal, consultó la sesión, el panel, productos, clientes y facturas, cerró la sesión y comprobó que el token revocado dejara de servir.
- También se envió una contraseña incorrecta y la API respondió con el rechazo esperado.

La prueba usa una cuenta ficticia (`mobile-test@example.test`) y las claves oficiales de prueba de Turnstile. La base se crea en `.tools/mobile-test.sqlite`; no contiene datos de producción. Las credenciales no sirven en el sitio real.

## Cambio del inicio de sesión

La API web valida el campo `captcha_token` en `POST /api/v1/auth/login`. Antes de este cambio, Android enviaba solo correo y contraseña. En `main`, Android muestra Turnstile en un WebView y agrega el token al pedido.

El CI comprobó que el cliente serialice ese campo y que la API acepte la solicitud con el token de prueba. No comprobó la interacción del WebView en Android ni que Cloudflare entregue un token real desde un teléfono.

## Qué falta probar

- Instalar el APK actualizado del artefacto de GitHub Actions en un emulador funcional o teléfono Android.
- Completar Turnstile desde la pantalla móvil y entrar con una cuenta autorizada para la evaluación.
- Revisar el acceso contra el servidor de producción con su configuración real.

El repositorio conserva en `docs/android-integration-result.txt` una salida guardada que informa `OK (3 tests)`. Esa salida no indica el dispositivo, el APK ni la fecha de ejecución y las pruebas no recorren el WebView de Turnstile que ahora usa el acceso. En intentos posteriores de GitHub Actions, el emulador no llegó a iniciar. La ejecución 22, en cambio, sí completó compilación, pruebas unitarias, lint y el recorrido automatizado de la API, pero no ejecutó esas pruebas instrumentadas. El APK del run 22 se compiló con la URL y la clave pública predeterminadas; falta instalarlo y probarlo en un dispositivo.

## Alcance móvil

La app tiene pantallas para el acceso, el panel, productos, clientes y facturas. Consulta esos datos mediante la API Laravel. No emite, edita ni elimina facturas. No pide permisos de cámara o galería ni sube imágenes. El logo es un recurso gráfico incluido en el APK.

## APK que sigue en main

El archivo `releases/FactuFlash-Movil-debug-es-2026-12-04.apk` de `main` tiene SHA-256 `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`. Ese APK es anterior al cambio de Turnstile que ya está integrado en `main`. No debe usarse como prueba del inicio de sesión actualizado. El APK con el código actual se genera como artefacto de GitHub Actions; falta instalarlo y probarlo en un dispositivo.
