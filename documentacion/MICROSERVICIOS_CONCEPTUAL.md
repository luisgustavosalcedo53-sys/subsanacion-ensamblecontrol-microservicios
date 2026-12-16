# EnsambleControl: explicación conceptual de los cinco microservicios

**Nombre del software:** EnsambleControl.

**Objetivo:** representar la gestión de órdenes de una planta de ensamblaje con brazos robóticos: planificar el trabajo, consultar recursos, registrar inspecciones y dar por terminada una orden aprobada.

## 1. Portal de producción — portal-service

El portal es la aplicación web que utiliza el operador. Presenta las órdenes, los robots, los materiales y las inspecciones mediante páginas HTML. Separa la recepción de solicitudes en controladores, la preparación de datos en un servicio y su presentación en plantillas Thymeleaf.

Se conecta por HTTP con los otros cuatro microservicios. Cuando el operador envía un formulario, el portal transforma esos datos en una petición JSON hacia la API responsable. No tiene base de datos: muestra la información que recibe de cada propietario. Se ejecuta en el puerto 8080.

## 2. Planificación de órdenes — ordenes-service

Administra las órdenes de ensamblaje. Guarda el modelo de vehículo, la cantidad de kits o piezas requeridas, los identificadores del robot y de la pieza, el estado y la fecha. Su ciclo es PENDIENTE → EN_PROCESO → COMPLETADA.

Antes de crear o iniciar una orden consulta robots-service para comprobar que el brazo exista y esté disponible, e inventario-service para comprobar que la pieza exista y que el stock actual alcance. Antes de finalizar consulta calidad-service y exige que la última inspección esté aprobada. El portal consulta y modifica las órdenes por su API. Usa el puerto 8081 y es propietario de ordenesdb. No reserva existencias ni controla movimientos reales.

## 3. Disponibilidad de brazos — robots-service

Mantiene el catálogo de brazos robóticos, la tarea de cada uno y su disponibilidad. En el ejemplo hay tareas de soldadura, montaje e inspección. Permite consultar robots y cambiar su estado entre DISPONIBLE y MANTENIMIENTO.

Recibe consultas del portal y de órdenes. Un robot en mantenimiento provoca el rechazo de una nueva orden o de su inicio. Usa el puerto 8082 y es propietario de robotsdb. En este simulador su disponibilidad no equivale a una asignación exclusiva y no envía comandos a equipos físicos.

## 4. Materiales de ensamblaje — inventario-service

Mantiene el catálogo de piezas y kits con sus existencias y unidades. Permite consultar los materiales y guardar un nuevo valor de stock, rechazando valores negativos. El ajuste es explícito y manual.

El portal muestra sus datos y permite actualizar existencias. Órdenes consulta este servicio antes de planificar o iniciar para detectar faltantes. Usa el puerto 8083 y es propietario de inventariodb. No realiza reservas, descuentos automáticos ni reposición automática.

## 5. Inspección de calidad — calidad-service

Registra el resultado de inspecciones, con orden, observación y fecha. Una inspección puede ser APROBADO o RECHAZADO. Conserva el historial y devuelve primero la inspección más reciente.

Antes de guardar consulta ordenes-service y exige que la orden exista y esté EN_PROCESO. El portal registra y consulta inspecciones. Órdenes consulta el último resultado antes de completar el trabajo. Usa el puerto 8084 y es propietario de calidaddb. Esta integración evita dar por completada una orden sin una aprobación registrada.

## Servicio de base de datos — bd-service

PostgreSQL se ejecuta en un sexto contenedor. Es infraestructura, no uno de los cinco microservicios Spring Boot. Aloja cuatro bases separadas: ordenesdb, robotsdb, inventariodb y calidaddb. Cada una tiene su propio usuario. El portal no se conecta a ninguna BD. Un volumen conserva los datos al detener o recrear los contenedores.

## Ejemplo de comunicación

1. El operador crea una orden en el portal.
2. El portal envía POST /api/ordenes a órdenes.
3. Órdenes consulta GET /api/robots/{id} y GET /api/piezas/{id} y guarda PENDIENTE si los recursos son válidos.
4. El operador inicia la orden; órdenes vuelve a validar recursos y la cambia a EN_PROCESO.
5. El operador registra una inspección. Calidad consulta la orden y guarda el resultado en su propia BD.
6. Al finalizar, órdenes consulta GET /api/inspecciones?ordenId={id}. Si el último resultado es APROBADO, guarda COMPLETADA; si no, responde 409.

Los servicios usan nombres de Docker para localizarse dentro de la red privada. Los errores se expresan con códigos HTTP: 400 para datos inválidos, 404 para un recurso inexistente, 409 para una regla de estado o recursos incumplida y 503 para una dependencia no disponible.
