# FactuFlash Móvil

Aplicación Android nativa desarrollada en Java con Gradle. Abrí la carpeta raíz del repositorio en Android Studio para revisar el proyecto y sus recursos. El código móvil se mantiene separado del sistema web y su API: [roycttic-ux/Factuflash](https://github.com/roycttic-ux/Factuflash).

## Funciones

- Iniciar sesión y crear una cuenta titular desde Android.
- Consultar el panel, los productos, los clientes y las facturas mediante la API REST.
- Validar el ingreso con Cloudflare Turnstile.
- Bloquear el ingreso móvil de cuentas con rol cajero y mostrar una indicación para usar FactuFlash Web.

Desde Android no se emiten, editan ni eliminan facturas. La app tampoco toma ni almacena fotos de productos; su ícono de rayo está incluido en los recursos Android.

## APK de evaluación

Descargá la [APK actual de FactuFlash Móvil](https://github.com/roycttic-ux/FactuFlashMovil/releases/tag/android-evaluacion) desde la sección **Assets** del Release. Es una compilación de depuración que requiere Android 7.0 o superior e Internet. No está firmada para distribución comercial ni publicada en Play Store.

## Abrir y compilar en Android Studio

Abrí la carpeta del repositorio y esperá la sincronización de Gradle. Para compilar desde PowerShell:

```powershell
./gradlew.bat assembleDebug
```

La APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. La compilación release no está firmada para distribución.

La app apunta a `https://factuflash.com.ar/api/v1/`. Para el entorno local aislado, consultá `tools/start-test-backend.ps1` y `docs/VALIDACION.md`.

## Repositorios

- Web y API: https://github.com/roycttic-ux/Factuflash
- Android: https://github.com/roycttic-ux/FactuFlashMovil
- Documentación del proyecto final: [entregables y diagramas](https://github.com/roycttic-ux/Factuflash/tree/main/documentacion_final)
