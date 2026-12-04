# Validación local de FactuFlash Móvil

**Fecha:** 4 de diciembre de 2026  
**Proyecto:** `C:\\xampp\\htdocs\\factuflashmovil`  
**Código y APK publicado:** commit `c691558` de la rama `main`.

## Compilación y comprobaciones

La compilación local de evaluación completó `assembleDebug`, `testDebugUnitTest` y `lintDebug` después de traducir las etiquetas visibles.

- **APK publicado:** `releases/FactuFlash-Movil-debug-es-2026-12-04.apk`
- **Descarga:** https://raw.githubusercontent.com/roycttic-ux/FactuFlashMovil/main/releases/FactuFlash-Movil-debug-es-2026-12-04.apk
- **Tamaño:** 7.287.440 bytes.
- **SHA-256:** `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`.
- La descarga remota se comparó con la copia local: mismo tamaño y SHA-256.

El APK es una compilación de depuración para evaluación. No es una versión de tienda ni está firmada para distribución.

## Prueba instrumentada en emulador

El 4 de diciembre se inició el emulador Android y se ejecutaron tres pruebas instrumentadas contra una API local aislada, con una base SQLite separada de producción. Una prueba terminó correctamente y dos fallaron. La autenticación no completó el recorrido esperado y la prueba de pantallas no encontró el panel; no verificó productos, clientes ni facturas desde la interfaz.

La revisión del código de ambos repositorios encontró una diferencia concreta en el contrato: la API web exige `captcha_token` en `POST /api/v1/auth/login`, pero la app Android envía únicamente correo y contraseña. La app también espera que la respuesta contenga `token` y un usuario con nombre. Hay que acordar e implementar un flujo compatible antes de afirmar que el acceso móvil funciona con producción. No se desactivó Turnstile ni se cambió la seguridad del servidor para aprobar la prueba.

La prueba usó una base SQLite aislada, no datos ni cuentas de producción. El resultado no valida el servicio de producción ni cuentas reales.

## Alcance funcional revisado en el código

La app incluye pantallas para el acceso, el panel, productos, clientes y facturas, y consulta la API Laravel. No emite, edita ni elimina facturas. Tampoco solicita cámara o galería ni sube imágenes de productos. El logo está incluido como recurso del APK.

## Pendientes de validación

Definir el flujo de Turnstile para Android o el mecanismo de autenticación acordado, alinear el contrato de solicitud y respuesta, y repetir las pruebas instrumentadas. Después, instalar el APK actualizado en un teléfono o emulador y probar con una cuenta autorizada para la evaluación. La prueba de interfaz en producción y la revisión en un teléfono físico siguen pendientes.