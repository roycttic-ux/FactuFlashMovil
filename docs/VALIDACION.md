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

El 4 de diciembre se inició el emulador Android y se ejecutaron tres pruebas instrumentadas contra una API local aislada, con una base SQLite separada de producción. Una prueba terminó correctamente y dos fallaron:

- La respuesta de inicio de sesión fue HTTP exitosa, pero el contenido recibido no cumplió el modelo `AuthResponse` que requiere token y nombre de usuario.
- Como consecuencia, la prueba de pantallas no encontró el panel y quedó en la pantalla de acceso; no verificó productos, clientes ni facturas desde la interfaz.

No se modificó la configuración de red de producción para permitir esta prueba. La causa del contrato entre la respuesta de autenticación local y el modelo móvil sigue pendiente de corregir y volver a probar. Estos resultados no demuestran funcionamiento de cuentas reales ni de producción.

## Alcance funcional revisado en el código

La app incluye acceso, panel, productos, clientes y facturas, y consulta la API Laravel. No emite, edita ni elimina facturas. Tampoco solicita cámara o galería ni sube imágenes de productos. El logo está incluido como recurso del APK.

## Pendientes de validación

Corregir la respuesta o el modelo de autenticación y repetir las pruebas instrumentadas. Después, instalar el APK publicado en un teléfono o emulador, probar con una cuenta autorizada para la evaluación y registrar el dispositivo, las pantallas y el resultado. La prueba de interfaz en producción y la revisión en un teléfono físico siguen pendientes.