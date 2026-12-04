# Validación local de FactuFlash Móvil

**Fecha:** 4 de diciembre de 2026  
**Proyecto:** `C:\xampp\htdocs\factuflashmovil`  
**Versión:** la fuente local existente al momento de la compilación. No se identificó un commit porque esta carpeta todavía no tiene repositorio Git.

## Resultado de compilación

Se ejecutó `./build-local.ps1` con el JDK 21 incluido en `.tools`. Gradle terminó con `BUILD SUCCESSFUL` y ejecutó la tarea de empaquetado `assembleDebug`, además de `testDebugUnitTest` y `lintDebug`.

- APK generado: `dist/FactuFlash-Movil-debug.apk`
- Tamaño: 7.270.819 bytes
- Pruebas unitarias: Gradle indicó `UP-TO-DATE`; esta corrida no las volvió a ejecutar porque no detectó cambios en sus entradas.
- Lint: tarea completada sin bloquear la compilación.
- Advertencia observada: las herramientas Android avisaron que encontraron un XML SDK versión 4, aunque esta versión solo reconoce hasta la 3. No impidió compilar.

## Lo que no se comprobó

No había teléfono ni emulador Android conectado (`adb devices` no mostró dispositivos). Por eso no se verificaron instalación, pantallas en ejecución, permisos ni conexión con el servidor desde un dispositivo.

El archivo previo `docs/android-integration-result.txt` registra una ejecución antigua de tres pruebas instrumentadas, pero no se usa como evidencia de esta compilación ni como prueba de producción. La base para esa integración es local, aislada y de prueba.

## Alcance funcional confirmado en el código

La app contiene pantallas de acceso, panel, productos, clientes y facturas, y consume endpoints HTTP de la API Laravel. No tiene una función móvil para emitir, editar o eliminar facturas. Tampoco solicita cámara/galería ni sube imágenes de productos.

## Próximo control para cerrar

Instalar el APK en un Android o emulador, iniciar sesión con una cuenta de evaluación habilitada en el servidor y documentar capturas/resultado y versión del dispositivo. No completar ese resultado hasta ejecutar la prueba.
