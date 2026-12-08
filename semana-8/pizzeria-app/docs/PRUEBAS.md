# Plan de pruebas

Usa un AVD limpio o un dispositivo destinado a evaluación. Ejecuta primero la variante `debug`, conserva el reporte de compilación y anota la API, el tamaño de pantalla y la escala de fuente. Repite las pruebas visuales en un teléfono y en una tableta.

| ID | Escenario | Resultado esperado |
| --- | --- | --- |
| P01 | Arranque en frío y recreación. Abrir Inicio, cambiar de tema y rotar o recrear la Activity. | Cabecera, resumen y navegación visibles. El tema elegido se conserva. |
| P02 | Registro. Ingresar teléfono/correo inválidos, corregirlos y guardar. Intentar duplicar el cliente. Añadir observaciones y completar el carrito. | Validación inmediata, rechazo de duplicados, importes y notas visibles al confirmar. |
| P03 | Ciclo, concurrencia lógica y persistencia. Despachar dos pedidos con repartidores diferentes. Entregar el primero, reiniciar y revisar el segundo. Probar cancelación en preparación y tras marcar listo. | Cada entrega libera a su propio repartidor. Estado y stock sobreviven al reinicio. Solo la cancelación previa a la preparación finalizada repone stock. |
| P04 | Intents. Abrir las Actividades desde Inicio, disparar enlaces de un pedido existente y de uno inexistente. Compartir texto y abrir el marcador. | Nav real, detalle correcto, estado vacío para un ID inexistente y apps externas reciben los datos esperados. |
| P05 | Avisos. Habilitar el permiso, despachar, volver al launcher y abrir el aviso. Entregar y revisar la notificación nuevamente. Repetir con avisos deshabilitados. | Se publican ambos eventos y el aviso abre el número de pedido. El estado del pedido se actualiza aunque el permiso esté deshabilitado. |
| P06 | Proveedor. Consultar con el proceso de la app, probar acceso directo externo sin firma y exportar a una app CSV. Inspeccionar columnas e intentar escritura. | Consulta autorizada obtiene datos, consulta externa sin permiso falla, la app seleccionada lee su CSV y toda escritura se rechaza. |
| P07 | Receivers. Con la app activa, pasar de red móvil a Wi-Fi y observar Logcat con `adb logcat -s PizzeriaReceiver`. Instalar el APK sobre la misma app con `adb install -r`. | Registro de Wi-Fi conectada y actualización del paquete. Los pedidos se conservan. |
| P08 | Diseño adaptativo. Revisar ambos temas, rotación, teléfono de 360 dp y tableta de 800 dp o más. Repetir con tamaño de fuente ampliado y TalkBack. | Contenido legible, desplazamiento funcional, validaciones visibles, navegación lateral en pantalla amplia y etiquetas comprensibles. |
| P09 | Fallos de operación. Seleccionar Pepperoni con stock insuficiente, intentar asignar sin repartidor disponible y volver a consultar la lista. | Operación rechazada con mensaje, sin perder un pedido ni descontar stock adicional. |

Para simular un arranque en frío conservando los datos:

```bash
adb shell am force-stop com.example.pizzeriaapp
adb shell am start -n com.example.pizzeriaapp/.MainActivity
```

Para verificar la barrera de lectura directa desde un proceso sin permiso:

```bash
adb shell content query --uri content://com.example.pizzeriaapp.pedidos/pedidos
```

## Resultados disponibles

| Verificación | Resultado observado |
| --- | --- |
| Alcance y revisión de diferencias | Cambios en `semana-8/pizzeria-app`. `git diff --check` sin hallazgos. |
| Verificación estática | Análisis sintáctico de 48 fuentes Kotlin con Tree-sitter. Lectura de 12 archivos XML, catálogo TOML, JAR del Wrapper y tres imágenes WebP. |
| Compilación e instalación | El registro de PowerShell confirma `BUILD SUCCESSFUL` y la instalación del APK corregido en un emulador Pixel 7 Pro con Android 17. |
| Primera ejecución en el Pixel 7 Pro | Arranque en frío confirmado por ADB. Pasaron 6 de 8 pruebas instrumentadas. Las dos pruebas de interfaz fallaron al inicializarse Espresso en Android 17. Lint detectó un error de constante y 39 advertencias. Gradle no reportó fallos en la tarea de pruebas unitarias. |
| Corrección de la primera ejecución | Se ajustó la constante de visibilidad de la notificación y se actualizó Espresso a 3.7.0 junto con AndroidX Test JUnit 1.3.0. |
| Segunda ejecución en el Pixel 7 Pro | PowerShell registró `BUILD SUCCESSFUL` en 45 segundos al ejecutar `:app:lintDebug`, `:app:testDebugUnitTest` y `:app:connectedDebugAndroidTest` en conjunto. Finalizaron 8 pruebas instrumentadas sin fallos reportados. Se generaron reportes Lint HTML y SARIF. La salida de consola recibida no detalla los totales de advertencias ni los casos unitarios. |
| Evidencias por adjuntar | Reportes originales, capturas del ciclo de pedido, prueba del cambio real a Wi-Fi, acceso al CSV desde otra app y comprobación visual en tableta. |
| Informes del ZIP original | Corresponden al avance anterior. Se conservaron en el archivo original y no se adjuntaron como resultados de esta revisión. |
