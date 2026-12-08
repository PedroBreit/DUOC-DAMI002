# Semana 8 — PizzaApp

Desarrollo APP Móviles I (PMY2201) · Duoc UC

PizzaApp integra interfaces Jetpack Compose, Activities, Intents, notificaciones locales mediante un Service, un Content Provider y Broadcast Receivers. El proyecto conserva la arquitectura MVVM y la gestión de clientes, pedidos, inventario y repartidores.

## Proyecto

- [Código fuente e instrucciones de ejecución](pizzeria-app/README.md)
- [Evidencias](evidencias/)

## Evidencias

| N.º | Archivo | Contenido |
| --- | --- | --- |
| 01 | [01_Pantalla_Principal.png](evidencias/01_Pantalla_Principal.png) | Pantalla de inicio. |
| 02 | [02_Catalogo_Productos.png](evidencias/02_Catalogo_Productos.png) | Catálogo de pizzas. |
| 03 | [03_Validacion_Cliente.png](evidencias/03_Validacion_Cliente.png) | Validación del formulario de cliente. |
| 04 | [04_Confirmacion_Pedido.png](evidencias/04_Confirmacion_Pedido.png) | Confirmación y total del pedido. |
| 05 | [05_Control_Stock.png](evidencias/05_Control_Stock.png) | Alerta de inventario. |
| 06 | [06_Pedido_En_Camino.png](evidencias/06_Pedido_En_Camino.png) | Estado del despacho. |
| 07 | [07_Repartidor_Asignado.png](evidencias/07_Repartidor_Asignado.png) | Asignación del repartidor. |
| 08 | [08_Pedido_Entregado.png](evidencias/08_Pedido_Entregado.png) | Filtro de pedidos entregados. |
| 09 | [09_Repartidor_Disponible.png](evidencias/09_Repartidor_Disponible.png) | Disponibilidad del repartidor. |
| 10 | [10_Notificacion_Despacho.png](evidencias/10_Notificacion_Despacho.png) | Aviso de salida del pedido. |
| 11 | [11_Apertura_Notificacion.png](evidencias/11_Apertura_Notificacion.png) | Acceso al pedido desde el aviso. |
| 12 | [12_Notificacion_Entrega.png](evidencias/12_Notificacion_Entrega.png) | Aviso de entrega. |
| 13 | [13_Intent_Deep_Link.png](evidencias/13_Intent_Deep_Link.png) | Acceso mediante URI de pedido. |
| 14 | [14_Exportacion_CSV.png](evidencias/14_Exportacion_CSV.png) | Selector de aplicaciones para compartir CSV; no acredita apertura externa. |
| 15 | [15_Content_Provider.txt](evidencias/15_Content_Provider.txt) | Registro de rechazo de una consulta externa sin permiso. |
| 16 | [16_Broadcast_Receiver.txt](evidencias/16_Broadcast_Receiver.txt) | Registro de conexión Wi-Fi. |
| 17 | [17_Persistencia_Pedido.png](evidencias/17_Persistencia_Pedido.png) | Captura del pedido conservado. |
| 18 | [18_Interfaz_Tableta.png](evidencias/18_Interfaz_Tableta.png) | Vista amplia con tema claro. |
| 19 | [Pruebas](evidencias/19_Pruebas/) | Reportes originales de ejecución. |

## Resultados de pruebas

| Reporte | Resultado |
| --- | --- |
| [Pruebas unitarias](evidencias/19_Pruebas/Unitarias/index.html) | 11 pruebas, 0 fallos, 0 omitidas |
| [Pruebas instrumentadas](evidencias/19_Pruebas/Instrumentadas/index.html) | 8 pruebas, 0 fallos, 0 omitidas |
| [Android Lint](evidencias/19_Pruebas/Lint.txt) | 0 errores, 37 advertencias |

Los resultados corresponden a los reportes generados el 8 de diciembre de 2026. Para navegar los reportes HTML con sus estilos y enlaces internos, descarga el repositorio y ábrelos en el navegador.

## Entorno de prueba

- Emulador Pixel 7 Pro, API 37.
- Vista de tableta simulada: resolución 1600 × 2560 y densidad 240 dpi (resolución física registrada: 1440 × 3120; densidad física: 560 dpi).

La evidencia de exportación muestra el selector de Android, no la apertura del CSV en una aplicación externa. La actualización del paquete se verifica mediante una prueba instrumentada del receptor; no se adjunta un registro independiente de una reinstalación real.
