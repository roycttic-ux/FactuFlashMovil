# FactuFlash Móvil

Aplicación Android nativa hecha en Java. El código móvil está en una carpeta y un repositorio separados del sistema web. En Android Studio abrí la carpeta `factuflashmovil`.

## Funciones

La app incluye pantallas de acceso y consulta del panel, productos, clientes y facturas mediante la API REST. El registro abre el formulario web. Desde Android no se crean, editan ni eliminan facturas. El CI probó el envío del token y el contrato de la API por separado; aún falta probar el WebView y el acceso desde la pantalla en un dispositivo.

El inicio de sesión incorpora la verificación Turnstile que exige la API web. La app la muestra en un WebView y envía el token junto al correo y la contraseña.

La app no toma, elige, sube ni guarda fotos de productos. El logo de `app/src/main/res/drawable/logo.png` está incluido dentro del APK.

## APK de evaluación publicado

[Descargar APK publicado en main](https://raw.githubusercontent.com/roycttic-ux/FactuFlashMovil/main/releases/FactuFlash-Movil-debug-es-2026-12-04.apk). SHA-256: `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`.

Este APK se compiló antes del cambio de Turnstile que ya está integrado en `main`; todavía no incluye ese cambio. Es una compilación de depuración para Android 7.0 o superior, requiere Internet y un usuario habilitado en el servidor. No está firmada para distribución ni publicada en una tienda. Falta instalar la versión actualizada en un teléfono y revisar el acceso desde la interfaz.

## Compilar en Windows

Desde PowerShell, en la carpeta del proyecto:

```powershell
./build-local.ps1
```

El script ejecuta `assembleDebug`, `testDebugUnitTest` y `lintDebug`. Usa el JDK 21 local de `.tools` cuando está presente. En otra computadora se necesita JDK 21, Android SDK 36.1 y un `local.properties` propio; ese archivo no se sube a Git.

La versión `release` no está firmada para distribución.

## API y pruebas

La app apunta por defecto a `https://factuflash.com.ar/api/v1/`. Para las pruebas locales se puede iniciar una API separada con `tools/start-test-backend.ps1`; desde un emulador se usa `http://10.0.2.2:8765/api/v1/`. La base SQLite se crea dentro de `.tools` y no es la base de producción.

El CI compila la app, ejecuta las pruebas unitarias y `lint`, y prueba el inicio de sesión y las rutas de la API con una cuenta ficticia y la clave oficial de prueba de Turnstile. [Abrir la ejecución 21](https://github.com/roycttic-ux/FactuFlashMovil/actions/runs/47349464056). En la parte inferior de esa página, descargá el artefacto `apk-y-pruebas-factuflash-movil` y descomprimilo: allí están el APK y los informes. El archivo vence el 3 de enero de 2027.

Ese resultado no prueba el WebView de Turnstile en un teléfono, una cuenta real ni el servidor de producción. El registro del alcance y los pendientes está en [docs/VALIDACION.md](docs/VALIDACION.md).

## Repositorios

- Web y API: https://github.com/roycttic-ux/Factuflash
- Android: https://github.com/roycttic-ux/FactuFlashMovil

La corrección de compatibilidad con Turnstile se integró en `main` en el commit `941ab22`. El APK de `releases/` sigue siendo anterior; el APK actualizado se descarga desde el artefacto de Actions. La prueba visual del WebView en un dispositivo sigue pendiente.
