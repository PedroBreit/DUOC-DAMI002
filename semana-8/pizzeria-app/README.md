# PizzaApp

Aplicación Android para la gestión de una pizzería, desarrollada con Kotlin y Jetpack Compose. Permite administrar clientes, productos, pedidos, inventario y repartidores desde una interfaz adaptable.

## Funcionalidades

- Catálogo de pizzas y registro de clientes.
- Creación de pedidos con cálculo de descuentos, IVA y total.
- Control y reposición de inventario.
- Seguimiento de pedidos desde su preparación hasta la entrega.
- Asignación de repartidores según disponibilidad y distancia.
- Notificaciones locales sobre el estado de los pedidos.
- Exportación del historial de pedidos en CSV y almacenamiento local.
- Temas claro y oscuro, con navegación adaptable al tamaño de pantalla.

## Tecnologías y arquitectura

- Kotlin, Android SDK y Jetpack Compose con Material 3.
- Arquitectura MVVM, repositorios y corrutinas.
- Gradle como sistema de compilación.
- Activities e Intents para la navegación, Services para avisos locales, Content Provider para consultar y compartir pedidos, y Broadcast Receivers para eventos de conectividad y actualización.

El proyecto se organiza en tres módulos:

| Módulo | Responsabilidad |
| --- | --- |
| `app` | Interfaz, ViewModels, almacenamiento local e integración con Android. |
| `data` | Entidades, repositorios y reglas de negocio. |
| `utils` | Validaciones y funciones reutilizables. |

## Instalación

1. Abrir `semana-8/pizzeria-app` en Android Studio.
2. Configurar Android SDK Platform 37 y una versión de Android Studio compatible con AGP 9.3.3. El proyecto utiliza Gradle Wrapper 9.5.0 y JDK 25 para el daemon de Gradle.
3. Sincronizar Gradle y seleccionar un emulador o dispositivo Android (API 23 o superior).
4. Ejecutar la configuración `app`.

Para compilar y ejecutar las pruebas desde PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Las pruebas instrumentadas requieren un dispositivo o emulador conectado.

## Uso

Crear un pedido desde el catálogo, seleccionar un cliente y confirmar la compra. Desde la sección Pedidos se puede gestionar la preparación, asignar un repartidor y confirmar la entrega. El inventario y el resumen se actualizan con las operaciones realizadas.

La aplicación funciona con almacenamiento local; no requiere un servidor externo.

## Recursos

Las imágenes del catálogo fueron generadas con IA.
