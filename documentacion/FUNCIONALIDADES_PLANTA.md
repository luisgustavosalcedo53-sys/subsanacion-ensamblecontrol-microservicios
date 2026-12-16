# Tabla de funcionalidades

| Paso | Descripción |
|---|---|
| 1 | Al ingresar al portal, el operador encuentra un panel con las órdenes registradas, las completadas, los robots disponibles y las inspecciones realizadas. |
| 2 | La sección de órdenes presenta el modelo del vehículo, la cantidad de piezas o kits, el robot elegido y el estado de cada trabajo. |
| 3 | El formulario de planificación permite registrar una orden indicando el modelo, la cantidad requerida, un brazo robótico y una pieza del catálogo. |
| 4 | Antes de guardar una orden, el servicio de órdenes consulta por HTTP que el robot exista y esté disponible y que la pieza tenga stock suficiente. |
| 5 | Cuando los recursos y datos son válidos, la orden se almacena con el estado PENDIENTE y su fecha de registro. |
| 6 | La opción Iniciar vuelve a revisar los recursos y cambia una orden pendiente al estado EN_PROCESO. |
| 7 | El catálogo de robots muestra el nombre, la tarea y la disponibilidad de los brazos registrados para la planta. |
| 8 | El operador puede cambiar un robot entre DISPONIBLE y MANTENIMIENTO; los robots en mantenimiento no se aceptan al crear o iniciar una orden. |
| 9 | La sección de inventario permite consultar las existencias y actualizar manualmente el stock de cada pieza, rechazando cantidades negativas. |
| 10 | Para registrar una inspección, calidad consulta el servicio de órdenes y comprueba que el trabajo exista y se encuentre en proceso. |
| 11 | Una inspección guarda el resultado APROBADO o RECHAZADO, una observación y la fecha, conservando el historial de la orden. |
| 12 | Al finalizar una orden, el servicio de órdenes consulta la última inspección y solo cambia el estado a COMPLETADA si el resultado está aprobado. |
| 13 | Los datos inválidos, los recursos inexistentes y las operaciones que incumplen las reglas reciben respuestas controladas; si una dependencia se detiene, el portal informa que el servicio no está disponible. |
| 14 | Docker ejecuta los cinco microservicios y PostgreSQL en contenedores, mientras un volumen conserva los datos de las cuatro bases independientes. |
