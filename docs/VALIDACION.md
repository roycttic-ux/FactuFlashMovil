# Validación local de FactuFlash Móvil

**Fecha:** 4 de diciembre de 2026  
**Proyecto:** `C:\xampp\htdocs\factuflashmovil`  
**Código y APK:** commit `c691558` de la rama `main`.

## Compilación y comprobaciones

Después de traducir las etiquetas visibles de la aplicación, Gradle completó correctamente `assembleDebug`, `testDebugUnitTest` y `lintDebug`.

- **APK:** `releases/FactuFlash-Movil-debug-es-2026-12-04.apk`
- **Descarga:** https://raw.githubusercontent.com/roycttic-ux/FactuFlashMovil/main/releases/FactuFlash-Movil-debug-es-2026-12-04.apk
- **Tamaño:** 7.287.440 bytes.
- **SHA-256:** `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`.
- La descarga remota se comparó con la copia local: mismo tamaño y SHA-256.

El APK es una compilación de depuración para evaluación. No es una versión de tienda ni está firmada para distribución.

## Lo que no se comprobó

No había un teléfono ni un emulador Android conectado. Quedan pendientes la instalación, la revisión de pantallas en funcionamiento y la conexión desde el dispositivo a una cuenta de evaluación habilitada.

El archivo `docs/android-integration-result.txt` contiene un registro anterior de pruebas instrumentadas. No se usa como evidencia de esta compilación ni como prueba de producción. La base de esas pruebas es local y aislada.

## Alcance funcional revisado en el código

La app incluye acceso, panel, productos, clientes y facturas, y consulta la API Laravel. No emite, edita ni elimina facturas. Tampoco solicita cámara o galería ni sube imágenes de productos. El logo está incluido como recurso del APK.

## Próximo control

Instalar el APK en un teléfono o emulador, iniciar sesión con una cuenta autorizada para la evaluación y documentar el dispositivo, las pantallas y el resultado. Completar ese registro después de ejecutar la prueba.
