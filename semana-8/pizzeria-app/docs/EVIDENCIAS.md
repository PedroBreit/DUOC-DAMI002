# Guía de evidencias numeradas

Captura el resultado en la versión compilada y guarda los originales como PNG y los reportes como HTML o XML. Emplea los clientes ficticios incluidos o crea datos de prueba.

| Archivo sugerido | Captura requerida | Criterios |
| --- | --- | --- |
| `E01_inicio_telefono.png` | Arranque, logotipo, navegación inferior e indicadores después de crear un pedido. | 2, 5 |
| `E02_catalogo_cliente.png` | Catálogo y validación de cliente. Si hacen falta dos pantallas, usa `E02a` y `E02b`. | 2, 3, 5 |
| `E03_confirmacion_inventario.png` | Total con IVA y notas, junto con el stock bajo y el cambio tras una reposición. | 2, 4, 5 |
| `E04_ciclo_repartidores.png` | Pedido en camino con su repartidor, entrega y liberación. Incluye un pedido con el filtro aplicado. | 1, 2, 4, 5 |
| `E05_aviso_y_enlace.png` | Avisos de salida y llegada, incluyendo la apertura del pedido desde uno de ellos o desde el URI. | 1, 3, 4, 5 |
| `E06_csv_y_selector.png` | Selector de Android, CSV abierto por otra app y resultado de consulta externa sin permiso. | 1, 3, 4, 5 |
| `E07_receiver_wifi.png` | Estado de conectividad y línea de Logcat que confirma el cambio hacia Wi-Fi. | 1, 4, 5 |
| `E08_receiver_actualizacion.png` | Logcat tras reinstalar el APK y un pedido anterior aún visible. | 1, 4, 5 |
| `E09_tableta_tema_claro.png` | Layout amplio con barra lateral. Anota dimensiones, API y escala de fuente usada. | 2, 4, 5 |
| `E10_reportes_pruebas.zip` | Reporte del build, lint, pruebas unitarias e instrumentadas de este mismo código. | 4, 5 |

La carpeta de capturas del ZIP recibido estaba vacía. Esta guía identifica las capturas por obtener y las vincula con la pauta. Para la entrega académica, adjúntalas junto con los reportes generados después de ejecutar el [plan de pruebas](PRUEBAS.md).
