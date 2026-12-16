# EnsambleControl — segundo desarrollo listo

Esta entrega corresponde a la planta de ensamblaje y brazos robóticos del examen. Contiene cinco microservicios Spring Boot y un servicio PostgreSQL en Docker.

Abre documentacion/GUIA_PLANTA.html para ver el nombre, la descripción y las conexiones de cada servicio, el diagrama y la tabla de catorce funcionalidades. Tú completas el informe.

Las treinta capturas se encuentran en evidencias/capturas. Se incluyen pantallas de la aplicación, cuatro consultas reales de PostgreSQL, código abierto en Visual Studio Code y los seis servicios en Docker Desktop. Las capturas se guardaron con el puntero fuera del contenido. Los respaldos SQL y registros originales también están incluidos.

Validación: diez pruebas Java aprobadas, cuarenta verificaciones HTTP correctas y comprobación de caída con 503 y recuperación con 200. La colección de Postman es material opcional preparado; las pruebas y capturas entregadas se obtuvieron del proyecto real mediante las otras herramientas indicadas.

Para iniciar, abre Docker Desktop y ejecuta Iniciar.ps1 desde PowerShell o sigue README.md. La aplicación web está en http://localhost:8080/. En esta edición de GitHub el compose predeterminado compila las imágenes desde el código fuente.

No hay control de equipos físicos, reservas automáticas de materiales ni asignación exclusiva de robots. Esas funciones no se presentan como implementadas.
