# EnsambleControl — Cinco microservicios Spring Boot

Proyecto de gestión simulada de una planta de ensamblaje y brazos robóticos para el examen de subsanación. Incluye cinco aplicaciones Spring Boot y un servicio PostgreSQL en Docker.

![Servicios en Docker Desktop](evidencias/capturas/35_docker_desktop_seis_servicios.png)

## Ejecutar desde el código

Requisito: Docker Desktop con contenedores Linux.

```powershell
git clone https://github.com/luisgustavosalcedo53-sys/subsanacion-ensamblecontrol-microservicios.git
cd subsanacion-ensamblecontrol-microservicios
docker compose up -d --build
docker compose ps
```

Abrir [EnsambleControl](http://localhost:8080/). También se puede ejecutar `Iniciar.ps1` desde PowerShell. Los Dockerfiles predeterminados compilan los cinco proyectos con Maven dentro de imágenes de construcción; no se necesitan JAR precompilados en el repositorio.

Para compilar y probar localmente con JDK 17 o posterior y Maven 3.6.3 o posterior:

```powershell
mvn -B package
```

Los archivos de `target/` se generan al compilar y no se versionan. Los Dockerfiles `.local` son alternativas que utilizan JAR previamente compilados.

## Microservicios

| Servicio | Puerto | Responsabilidad | Persistencia |
|---|---|---|---|
| portal-service | 8080 | Interfaz MVC y formularios del operador | Sin BD |
| ordenes-service | 8081 | Planificar, iniciar y completar órdenes | ordenesdb |
| robots-service | 8082 | Catálogo y disponibilidad de brazos robóticos | robotsdb |
| inventario-service | 8083 | Catálogo de materiales y ajustes de existencias | inventariodb |
| calidad-service | 8084 | Historial de inspecciones | calidaddb |
| bd-service | Interno | PostgreSQL, sexto contenedor | Cuatro bases y usuarios separados |

El portal consulta las otras cuatro API mediante HTTP/JSON. Órdenes consulta robots e inventario al crear o iniciar, y calidad al finalizar. Calidad consulta órdenes antes de registrar una inspección. Cada servicio propietario usa su propia base mediante JDBC.

## Flujo de una orden

1. Crear una orden con el modelo, la cantidad de kits o piezas, el robot y el material.
2. Verificar que el robot esté disponible y que el stock actual sea suficiente.
3. Guardar la orden como PENDIENTE e iniciarla para pasar a EN_PROCESO.
4. Registrar una inspección APROBADO o RECHAZADO.
5. Completar la orden únicamente cuando su última inspección esté aprobada.

Los robots pueden cambiar entre DISPONIBLE y MANTENIMIENTO. El stock se ajusta manualmente: no se reserva ni descuenta automáticamente. La aplicación es una simulación académica de gestión, sin control físico ni asignación exclusiva de robots.

## Datos y operación

```powershell
# Detener sin borrar los datos
docker compose stop

# Volver a iniciar
docker compose start

# Publicar PostgreSQL únicamente en localhost:15433 para consultas locales
docker compose -f compose.yaml -f compose.datos.yaml up -d
```

PostgreSQL conserva los datos en el volumen `planta-datos`. `infra/init.sql` crea las bases y sus usuarios al inicializarlo por primera vez. Las contraseñas del compose son valores de demostración local. Las aplicaciones no incluyen autenticación y los puertos publicados se limitan a localhost.

## Evidencias y comprobación

Se incluyen 30 capturas reales del portal, del código en Visual Studio Code, de PostgreSQL y de Docker Desktop. La entrega se verificó con diez pruebas Java, cuarenta comprobaciones HTTP y una caída controlada de inventario con respuesta 503 y recuperación con 200.

- [Guía del proyecto](documentacion/GUIA_PLANTA.html)
- [Descripción y conexiones de los cinco microservicios](documentacion/MICROSERVICIOS_CONCEPTUAL.md)
- [Tabla de catorce funcionalidades](documentacion/FUNCIONALIDADES_PLANTA.md)
- [Diagrama de arquitectura](documentacion/arquitectura.svg)
- [Capturas](evidencias/capturas)
- [Registros y respuestas HTTP](evidencias/registros)
- [Respaldos SQL de demostración](evidencias/base_de_datos)

`python scripts/verificar.py` repite las comprobaciones contra los servicios locales, crea una orden de prueba y conserva sus registros. La colección Postman incluida es material opcional preparado; no se presenta como una ejecución de Postman.
