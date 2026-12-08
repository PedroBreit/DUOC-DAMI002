# PizzaApp · Semana 8

Aplicación Android para gestionar el catálogo, los clientes, el inventario y el despacho de una pizzería. Proyecto individual de Desarrollo APP Móviles I (PMY2201), Duoc UC.

## Funciones

- Inicio con indicadores calculados desde los pedidos, los clientes y las existencias.
- Catálogo visual, selección de pizzas, validación del stock y confirmación con subtotal, descuentos, IVA y notas.
- Registro y selección de clientes. Alta y seguimiento de repartidores con acceso al marcador telefónico.
- Pedidos en una Activity dedicada con filtros, cancelación justificada por la etapa del pedido, detalle y opciones para compartir el pedido o exportar el historial en CSV.
- Despacho al repartidor disponible más cercano y notificaciones locales automáticas al iniciar el reparto y confirmar la entrega.
- Tema claro u oscuro, con navegación inferior en teléfonos y lateral en ventanas amplias.

## Instalación y compilación

1. Descomprime el proyecto y abre la carpeta `semana-8/pizzeria-app` en Android Studio.
2. Instala Android SDK Platform 37 en SDK Manager. Usa una versión de Android Studio compatible con AGP 9.3.3. El proyecto conserva Gradle Wrapper 9.5.0 y la configuración de JVM del daemon en Java 25. Configura JDK 25 para Gradle si la descarga automática de la toolchain no está disponible.
3. Sincroniza Gradle con acceso a Google Maven, Maven Central, Gradle Plugin Portal y el servidor de distribuciones de Gradle. Android Studio configura la ubicación del SDK. Para terminal, configura `ANDROID_HOME` o `sdk.dir` en un `local.properties` propio.
4. Conecta un dispositivo desde API 23 o inicia un AVD reciente. Ejecuta la variante `debug`.

En Windows, desde PowerShell en la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

En macOS o Linux:

```bash
./gradlew :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`. Usa **Más opciones → Notificaciones** para habilitar los avisos en el dispositivo. Se recomienda un AVD dedicado para la prueba instrumentada del servicio, que concede permiso de notificaciones a la aplicación durante su ejecución.

## Flujo de demostración

1. Desde Inicio, pulsa **Nuevo pedido**, agrega una Margarita y selecciona un cliente de demostración o registra uno.
2. Revisa los importes, añade una nota y confirma. Abre **Ver pedido y despacho**.
3. Marca el pedido como listo, asigna un repartidor y comprueba el aviso de salida. Abre Repartidores para comprobar la asignación.
4. Marca el pedido entregado, comprueba el nuevo aviso y vuelve a Repartidores para verificar que quedó disponible.
5. Cierra el proceso y abre la app otra vez. Comprueba el estado y el saldo de inventario. Usa **Compartir** o la acción **Exportar pedidos a CSV** en la barra de Pedidos.

Para abrir un pedido desde fuera de la app, reemplaza `42` por un número visible en el dispositivo:

```bash
adb shell am start -a android.intent.action.VIEW -d "pizzeria://pedido/42" com.example.pizzeriaapp
```

También se admite `pizzeria://pedido?numero=42` y `pizzeria://pedido` para abrir el listado.

## Documentación de entrega

- [Arquitectura y diagnóstico](docs/ARQUITECTURA.md)
- [Matriz de trazabilidad](docs/TRAZABILIDAD.md)
- [Plan de pruebas y resultados de la sesión](docs/PRUEBAS.md)
- [Guía numerada de evidencias](docs/EVIDENCIAS.md)

Las imágenes del catálogo fueron generadas con IA.
