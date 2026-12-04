# FactuFlash Móvil

Aplicación Android nativa desarrollada en Java. Este proyecto vive en una carpeta y un repositorio distintos del sistema web. Abrí `factuflashmovil` en Android Studio; no abras `htdocs` como proyecto Android.

## Qué permite hacer

La app implementa el acceso y las pantallas del panel, productos, clientes y facturas mediante la API REST de FactuFlash. El registro deriva al formulario web. Desde Android no se emiten, editan ni eliminan facturas. La conexión de extremo a extremo todavía tiene una falla de autenticación local pendiente, detallada en `docs/VALIDACION.md`.

La app no permite tomar, elegir, subir ni guardar fotos de productos. El logo incluido en `app/src/main/res/drawable/logo.png` es un recurso gráfico empaquetado dentro del APK; no es una foto que suba el usuario.

## APK de esta compilación

[Descargar APK de evaluación en español](https://raw.githubusercontent.com/roycttic-ux/FactuFlashMovil/main/releases/FactuFlash-Movil-debug-es-2026-12-04.apk). SHA-256: `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`.

Es una compilación de depuración para Android 7.0 o superior. Requiere Internet y un usuario habilitado en el servidor. No es una versión de tienda ni está firmada para distribución. La instalación y la revisión en un teléfono físico siguen pendientes.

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

La compilación local completó `assembleDebug`, `testDebugUnitTest` y `lintDebug` el 4 de diciembre de 2026. El APK publicado coincide con la copia local en tamaño y SHA-256. Ese día también se ejecutaron tres pruebas instrumentadas contra el backend local: una terminó correctamente y dos fallaron. La solicitud de inicio de sesión no obtuvo una respuesta HTTP exitosa; en el código, el cliente móvil no envía `captcha_token`, que la API exige. La prueba de pantallas no llegó al panel. No se verificó una cuenta real ni el servicio de producción. El detalle y los pendientes están en `docs/VALIDACION.md`.

## Repositorio

El código móvil se mantiene en un repositorio independiente del sistema web: https://github.com/roycttic-ux/FactuFlashMovil. La rama de entrega es `main`. El APK de evaluación en español se conserva en `releases/` para que la descarga corresponda al código compilado. Es una compilación de depuración, no una versión de tienda ni de producción.