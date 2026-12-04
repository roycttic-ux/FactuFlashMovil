# FactuFlash Móvil

Aplicación Android nativa desarrollada en Java. Este proyecto vive en una carpeta y un repositorio distintos del sistema web. Abrí `factuflashmovil` en Android Studio; no abras `htdocs` como proyecto Android.

## Qué permite hacer

La versión revisada permite iniciar sesión y consultar el panel, los productos, los clientes y las facturas de una cuenta existente mediante la API REST de FactuFlash. El registro deriva al formulario web. Desde Android no se emiten, editan ni eliminan facturas.

La app no permite tomar, elegir, subir ni guardar fotos de productos. El logo incluido en `app/src/main/res/drawable/logo.png` es un recurso gráfico empaquetado dentro del APK; no es una foto que suba el usuario.

## APK de esta compilación

[Descargar APK de evaluación en español](https://raw.githubusercontent.com/roycttic-ux/FactuFlashMovil/main/releases/FactuFlash-Movil-debug-es-2026-12-04.apk). SHA-256: `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`.

Es una compilación de depuración, apta para instalar y revisar en un dispositivo con Android 7.0 o superior. Requiere Internet y un usuario habilitado en el servidor. No es una versión de tienda ni está firmada para distribución. No había teléfono ni emulador conectado al preparar esta entrega; la instalación y la prueba visual en un dispositivo siguen pendientes.

Para compilar de nuevo desde PowerShell:

```powershell
./build-local.ps1
```

El script ejecuta `assembleDebug`, `testDebugUnitTest` y `lintDebug`. Usa el JDK 21 local de `.tools` cuando está presente; en otra computadora se necesita JDK 21, Android SDK 36.1 y configurar `local.properties`. Ese archivo local no se incluye en Git.

La versión `release` no está firmada para distribución. No se creó ni publicó una aplicación en ninguna tienda.

## API y pruebas locales

La app apunta por defecto a `https://factuflash.com.ar/api/v1/`. Para pruebas instrumentadas se puede levantar un servidor de API aislado con `tools/start-test-backend.ps1` y usar `http://10.0.2.2:8765/api/v1/` desde un emulador. La base SQLite de esas pruebas se crea en `.tools`; no es la base habitual ni la producción.

Las credenciales de prueba de integración son solo para la base SQLite local aislada; no sirven para producción. Consultá el script de pruebas y no publiques contraseñas, tokens, certificados ni datos personales.

## Verificación registrada

La compilación local terminó correctamente el 4 de diciembre de 2026. Gradle completó `assembleDebug`, `testDebugUnitTest` y `lintDebug` después de traducir las etiquetas visibles. El APK publicado coincide con la copia local en tamaño y SHA-256. No había teléfono ni emulador conectado; por eso la instalación y la prueba visual siguen pendientes. El detalle está en `docs/VALIDACION.md`.

## Repositorio

El código móvil se mantiene en un repositorio independiente del sistema web: https://github.com/roycttic-ux/FactuFlashMovil. La rama de entrega es `main`. El APK de evaluación en español se conserva en `releases/` para que la descarga corresponda al código compilado. Es una compilación de depuración, no una versión de tienda ni de producción.
