# Arquitectura y diagnóstico

## Diagnóstico de la entrega local

| Hallazgo | Cambio aplicado |
| --- | --- |
| La Activity de pedidos modificaba el estado directamente y evitaba las reglas de asignación. El dominio solo conservaba un repartidor asignado globalmente. | Las transiciones pasan por el ViewModel y el dominio. Se mantiene una asignación independiente por número de pedido. |
| El estado de aplicación se reconstruía al reiniciar. El proveedor leía únicamente una proyección en preferencias. | Las operaciones guardan un snapshot privado y atómico con pedidos, clientes, catálogo histórico de cada pedido, existencias y repartidores. |
| El filtro del enlace estaba declarado, pero la Activity ignoraba `intent.data`. | Se valida el URI y se abre el pedido real. Un ID inexistente muestra un estado de error. |
| El servicio permanecía activo durante todo el reparto. | El servicio de primer plano publica un aviso por pedido y finaliza. La notificación sigue disponible después de salir de la app. |
| La pantalla de repartidores usaba dos textos constantes y el intent entrante no llevaba a un pedido. | Se muestran disponibilidad, contacto y pedido activo desde el estado compartido. Los avisos abren el pedido correspondiente. |
| El permiso del proveedor se concedía como permiso normal y la lista podía anunciar una cancelación que el dominio rechazaría. | La consulta del listado requiere firma. El CSV comparte un permiso temporal de lectura limitado a su URI. La interfaz ofrece cancelar únicamente antes del despacho. |
| La navegación y los formularios tenían poco margen para cambiar de tamaño o tema. | Se incorporaron un tema claro y uno oscuro, navegación adaptativa, rejillas según el ancho y errores de formulario en línea. |

## División de responsabilidades

| Módulo | Responsabilidad |
| --- | --- |
| `app` | Activities, Compose, ViewModels, persistencia con `AtomicFile`, integración Android y pruebas. |
| `data` | Entidades, cálculo de IVA y descuentos, repositorio en memoria y reglas de inventario y despacho. |
| `utils` | Validación y normalización de entradas reutilizables. |

`PizzeriaApplication` comparte una sesión y una fábrica de ViewModels. `MainViewModel` calcula los indicadores, `RegistroViewModel` mantiene el borrador y `PedidosViewModel` adapta el estado de pedidos y reparto para las Activities. Las Activities observan el estado y lanzan Intents. Cada operación se aplica y guarda secuencialmente en el hilo principal. La escritura acotada de JSON se protege con `AtomicFile`. Si el guardado falla, la sesión intenta recuperar el último snapshot y muestra el error.

## Ciclo del pedido

- **En preparación → Listo → En camino → Entregado.** Al confirmar se descuentan los ingredientes. Al despachar se asigna el repartidor disponible con menor distancia. La entrega libera únicamente al repartidor de ese pedido.
- Se puede cancelar **En preparación** o **Listo**. Antes de marcar listo se devuelve el stock reservado. Después de preparar se conserva el consumo. La cancelación cierra el pedido.
- Los importes conservan el IVA del 19 %, el descuento por cantidad y la promoción fechada de la versión local. Las pizzas de cada pedido conservan precio, ingredientes y elegibilidad al guardar.
- Los borradores viven en el ViewModel durante la recreación de la Activity. Solo se guardan los datos confirmados.

## Integración con Android

- `MainActivity` abre `PedidosActivity` y `RepartidoresActivity` con Intents explícitos. El filtro `VIEW / DEFAULT / BROWSABLE` recibe el URI `pizzeria://pedido`.
- `PedidoNotificationService` se inicia al confirmar una transición de despacho desde la interfaz visible. Puede completar el aviso si la interfaz pasa a segundo plano. El permiso y el canal de notificaciones se administran en el dispositivo. El alcance es local y no hay un servidor de avisos a otros teléfonos.
- `PedidosProvider` usa `content://com.example.pizzeriaapp.pedidos/pedidos` y expone `_id`, `numero`, `estado` y `total`. Una app externa que consulte esa URI requiere `com.example.pizzeriaapp.permission.READ_ORDERS` y la misma firma. El selector de Android concede lectura temporal de `/pedidos.csv` a la app elegida, sin nombre, teléfono, correo ni notas. Compartir el resumen de un pedido desde su tarjeta sí incluye el nombre y las observaciones que se muestran en el resumen.
- `ActualizacionReceiver` atiende `MY_PACKAGE_REPLACED` y vuelve a cargar el almacenamiento. El `ConexionReceiver` se registra mientras el proceso está activo, detecta cambios hacia una red Wi-Fi activa y avisa a los observadores del proveedor. El evento actualiza la disponibilidad local de los datos. El proyecto opera sin servidor de sincronización.
- La versión local anterior solo guardaba número, estado y total. Esas filas siguen en la exportación y se reservan sus identificadores. Los datos que aquella versión mantenía exclusivamente en memoria no se pueden recuperar al reemplazar el proceso.

Referencias técnicas: [ContentProvider](https://developer.android.com/reference/android/content/ContentProvider), [tipos de servicio de primer plano](https://developer.android.com/develop/background-work/services/fgs/service-types), [AGP y Gradle](https://developer.android.com/build/releases/about-agp).
