# FactuFlash Móvil

Aplicación Android nativa hecha en Java. El código móvil está en un repositorio separado del sistema web y su API: [roycttic-ux/Factuflash](https://github.com/roycttic-ux/Factuflash). Para abrir la app en Android Studio, seleccioná la carpeta raíz de este repositorio.

## Qué permite hacer

La app permite iniciar sesión y consultar el panel, productos, clientes y facturas a través de la API REST. El registro abre el formulario web. Desde Android no se crean, editan ni eliminan facturas.

El acceso incorpora la verificación Turnstile que exige la API. La app presenta el desafío en un WebView y envía el token junto al correo y la contraseña.

La app no toma, selecciona, sube ni guarda fotos de productos. El logo de `app/src/main/res/drawable/logo.png` está incluido dentro del APK.

## APK de evaluación

La [ejecución 24 de GitHub Actions](https://github.com/roycttic-ux/FactuFlashMovil/actions/runs/47356934406) compiló el APK de evaluación y ejecutó pruebas automatizadas, incluida una prueba de interfaz en emulador Android. En esa página, descargá el artefacto `apk-y-pruebas-factuflash-movil` y descomprimilo para obtener el APK y los informes. El artefacto vence el 3 de enero de 2027.

La prueba de interfaz usa una API local con una base SQLite temporal y las claves oficiales de prueba de Turnstile. El APK guardado en el artefacto está configurado para la URL de producción; no se debe interpretar la prueba local como una prueba del servidor de producción. Es una compilación de depuración, requiere Android 7.0 o superior e Internet, y no está firmada para distribución ni publicada en una tienda.

El archivo de `releases/` es anterior a la integración de Turnstile y no sirve para demostrar el acceso actualizado.

## Compilar en Windows

Desde PowerShell, en la carpeta del proyecto:

```powershell
./build-local.ps1
```

El script ejecuta `assembleDebug`, `testDebugUnitTest` y `lintDebug`. Usa el JDK 21 local de `.tools` cuando está presente. En otra computadora se necesita JDK 21, Android SDK 36.1 y un `local.properties` propio; ese archivo no se sube a Git.

La versión `release` no está firmada para distribución.

## API y pruebas

La app apunta por defecto a `https://factuflash.com.ar/api/v1/`. Para las pruebas locales se puede iniciar una API aislada con `tools/start-test-backend.ps1`; desde el emulador se usa `http://10.0.2.2:8765/api/v1/`. La base SQLite se crea dentro de `.tools` y no contiene datos de producción.

La [ejecución 24 de GitHub Actions](https://github.com/roycttic-ux/FactuFlashMovil/actions/runs/47356934406) terminó correctamente. Compiló la app, ejecutó pruebas unitarias y revisión estática, comprobó el login y las rutas de la API, e inició Android en un emulador para recorrer las pantallas y el acceso automatizado. Esta prueba usa una cuenta ficticia y un token de prueba, no credenciales reales.

La prueba no sustituye la instalación y revisión en un teléfono físico ni una prueba con una cuenta real y el servidor de producción.

## Repositorios y documentación

- Web y API: https://github.com/roycttic-ux/Factuflash
- Android: https://github.com/roycttic-ux/FactuFlashMovil
- Documentación del proyecto final: [índice de entregables y diagramas](https://github.com/roycttic-ux/Factuflash/tree/main/documentacion_final).

El código Android se mantiene en este repositorio independiente. La documentación común se centraliza junto al repositorio web/API.

La compatibilidad con Turnstile se integró en `main` en el commit `941ab22`.