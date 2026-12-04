# Validación de FactuFlash Móvil

**Fecha de revisión:** 4 de diciembre de 2026  
**Repositorio Android:** [roycttic-ux/FactuFlashMovil](https://github.com/roycttic-ux/FactuFlashMovil)  
**Rama:** `main`  
**Repositorio web y API independiente:** [roycttic-ux/Factuflash](https://github.com/roycttic-ux/Factuflash)

## Resultado comprobado

La [ejecución 24 de GitHub Actions](https://github.com/roycttic-ux/FactuFlashMovil/actions/runs/47356934406) finalizó correctamente. En esa ejecución se puede descargar el artefacto `apk-y-pruebas-factuflash-movil`, que contiene el APK preparado para evaluación y los informes de prueba. GitHub indica como vencimiento el 3 de enero de 2027.

La ejecución completó estos pasos:

- Compilación Android.
- Pruebas unitarias y revisión estática del proyecto.
- Inicio de una API Laravel aislada con una base SQLite temporal y datos ficticios.
- Prueba de autenticación y consultas del panel, productos, clientes y facturas contra esa API.
- Prueba instrumentada en un emulador Android, incluyendo las pantallas y el recorrido de acceso.

La integración de Turnstile se prueba con las claves oficiales de prueba. No se usaron datos ni cuentas de producción. La ejecución comprueba el flujo automatizado en un emulador, no una instalación física ni el acceso a producción.

## Integración de Turnstile

La API requiere el campo `captcha_token` en `POST /api/v1/auth/login`. El cliente Android muestra el desafío mediante WebView y envía el token junto con las credenciales. La integración quedó en `main` en el commit `941ab22`.

En la prueba automatizada, la API local acepta la clave de prueba, permite consultar recursos y revoca la sesión al cerrar sesión. Esto verifica la comunicación entre la app y el backend de prueba. No comprueba que Cloudflare entregue un token real en todos los teléfonos o redes.

## APK

El artefacto de la ejecución 24 contiene el APK actual y vence el 3 de enero de 2027. Está compilado para la URL de producción, pero la prueba de CI lo guardó antes de configurar la ejecución local instrumentada. El servidor productivo y sus cuentas no participaron en la prueba.

El archivo `releases/FactuFlash-Movil-debug-es-2026-12-04.apk` de la rama `main` es anterior a la integración de Turnstile, con SHA-256 `1bd8beb11c5eed1b1dd2120bf2b332028c8e6feaf420e3f837a152d215f71663`. Usá el APK del artefacto de Actions para revisar la versión actual. Es una compilación de depuración sin firma de distribución.

## Alcance de la aplicación

La app Android permite iniciar sesión y consultar el panel, productos, clientes y facturas mediante la API. El registro deriva al formulario web. El código revisado no crea, edita ni elimina facturas desde Android.

La app no toma, selecciona, guarda ni sube fotos de productos. El logo se distribuye como recurso gráfico dentro del APK. Las fotos de productos y logos que administra el sistema se manejan desde la aplicación web.

## Pendiente para la entrega

- Instalar el APK actual en un teléfono físico y dejar evidencia visual de esa revisión.
- Hacer la demostración con una cuenta temporal habilitada para evaluación.
- Verificar el acceso desde Android contra el servidor real, si se cuenta con una cuenta autorizada.
- No presentar la emisión fiscal ante ARCA como probada desde Android: esa integración continúa pendiente de credenciales, certificados y punto de venta autorizados.

Los informes antiguos de `docs/android-integration-result.txt` registran tres pruebas, pero no identifican APK, dispositivo ni fecha. No se usan como evidencia de la prueba actual.