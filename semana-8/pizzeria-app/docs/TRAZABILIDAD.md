# Matriz de trazabilidad

Pauta sumativa «Aplicando Android UI», Semana 8, Forma B. El máximo de la pauta es 100 puntos. La tabla vincula la implementación con el estado de verificación y su evidencia.

| N.º y puntos | Criterio | Implementación | Prueba y evidencia | Estado de esta revisión |
| --- | --- | --- | --- | --- |
| 1 · 25 | Componentes fundamentales de Android | Tres Activities, servicio de avisos, Content Provider de lectura con exportación CSV, receivers de actualización y Wi-Fi con filtros. | P03, P05, P06, P07 · E04 a E08 | Pruebas instrumentadas del servicio, proveedor y receptor de actualización aprobadas. Falta observar el broadcast real de Wi-Fi y el de actualización al reinstalar. |
| 2 · 25 | Interfaz Compose y Material 3 | Temas claro y oscuro, dashboard con datos reales, tarjetas, formularios, catálogo visual, inventario y LazyColumn de pedidos filtrable. | P01, P02, P03, P08 · E01 a E05, E09 | Pruebas de inicio, cambio de tema, recreación y navegación aprobadas en el Pixel 7 Pro. Falta capturar el ciclo manual y revisar la interfaz en tableta. |
| 3 · 20 | Intents explícitos e implícitos | Navegación entre Activities, selector de texto y CSV, marcador telefónico y enlace de detalle. | P04, P06 · E02, E05, E06 | Pruebas de resolución de Activities, filtro de enlace y configuración del intent CSV aprobadas. Falta comprobar la recepción de datos en una app externa. |
| 4 · 20 | Pruebas de funcionamiento e integración | Pruebas heredadas y regresiones para arranque, recreación, inventario, persistencia, asignaciones, Intents, proveedor, Service y Receiver. | P01 a P09 · E10 | Ejecución conjunta de Lint y pruebas unitarias e instrumentadas con `BUILD SUCCESSFUL`. Ocho pruebas instrumentadas finalizadas sin fallos en Android 17. |
| 5 · 10 | Documentación y evidencias | README, arquitectura, diagnóstico, matriz, plan, guía de captura y proyecto ZIP. | E01 a E10 | Proyecto y documentación listos. Pendientes las capturas y los reportes originales del emulador. |

Consulta el [plan de pruebas](PRUEBAS.md) y la [guía de evidencias](EVIDENCIAS.md) antes de cerrar la entrega académica.
