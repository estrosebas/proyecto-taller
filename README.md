<div align="center">

# AutoGuest

Backend REST para gestion de talleres mecanicos, construido con Java 21, Spring Boot 4 y MySQL.

![Java 21](https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-wrapper-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-ready-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Security](https://img.shields.io/badge/Security-HTTP%20Basic%20%2B%20BCrypt-2E3440?style=for-the-badge)

</div>

---

## Vision general

AutoGuest, tambien documentado como AutoGest, es una API REST para administrar la operacion completa de un taller mecanico. El sistema cubre clientes, vehiculos, citas, ordenes de trabajo, servicios, productos, inventario, facturacion, pagos, dashboard, historial y reportes en PDF.

El proyecto esta pensado como base backend solida para un MVP real: usa capas claras, DTOs de entrada/salida, validaciones, seguridad por roles, paginacion, reglas de negocio en servicios y pruebas unitarias/integracion.

## Funcionalidades

| Area | Incluye |
| --- | --- |
| Clientes y recepcion | Clientes, busqueda, vehiculos asociados y citas. |
| Taller | Ordenes de trabajo, servicios aplicados, productos usados y estados de atencion. |
| Catalogos | Servicios, categorias, marcas, modelos, productos y proveedores. |
| Inventario | Almacenes, stock por producto/almacen y control de reservas. |
| Facturacion | Facturas, items, pagos y actualizacion automatica de estado. |
| Operacion | Dashboard, historial de servicios y reportes JSON/PDF. |
| Seguridad | HTTP Basic stateless, roles, BCrypt y usuarios semilla configurables. |

## Stack tecnico

| Tecnologia | Uso |
| --- | --- |
| Java 21 | Lenguaje base del proyecto. |
| Spring Boot 4.0.6 | Framework principal. |
| Spring Web MVC | API REST. |
| Spring Data JPA | Persistencia y consultas. |
| Spring Security | Autenticacion y autorizacion. |
| Jakarta Validation | Validacion de requests. |
| MySQL | Base de datos relacional. |
| Apache PDFBox | Generacion de reportes PDF. |
| Gradle Wrapper | Build, tests y ejecucion local. |
| JUnit Platform | Pruebas automatizadas. |

## Arquitectura

```mermaid
flowchart LR
    Client["Cliente HTTP"] --> Controller["Controllers REST"]
    Controller --> Service["Services"]
    Service --> Repository["Repositories"]
    Repository --> Database["MySQL"]
    Service --> Mapper["Mappers"]
    Mapper --> DTO["DTO responses"]
    DTO --> Controller
```

```text
controller -> service -> repository -> database
service -> mapper -> DTO response -> controller
```

## Estructura del proyecto

```text
src/main/java/com/programa/AutoGuest
+-- config       # Seguridad y datos iniciales
+-- controller   # Endpoints REST
+-- dto          # DTOs de respuesta
+-- dto/request  # DTOs de entrada
+-- entity       # Entidades JPA y enums
+-- exception    # Manejo global de errores
+-- mapper       # Conversores entidad -> DTO
+-- repository   # Spring Data JPA
`-- service      # Reglas de negocio
```

## Requisitos

- JDK 21.
- MySQL 8 o compatible.
- Git.
- Gradle Wrapper incluido en el repositorio.

## Arranque rapido

Clonar el proyecto:

```powershell
git clone <url-del-repositorio>
cd AutoGuest
```

Configurar variables locales en PowerShell:

```powershell
$env:AUTOGEST_DB_URL="jdbc:mysql://localhost:3306/autogest?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima"
$env:AUTOGEST_DB_USERNAME="root"
$env:AUTOGEST_DB_PASSWORD="1234"
$env:AUTOGEST_BOOTSTRAP_ADMIN_EMAIL="admin@autogest.local"
$env:AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD="<password-admin-local>"
```

Levantar la aplicacion:

```powershell
.\gradlew.bat bootRun
```

La API queda disponible en:

```text
http://localhost:8080
```

Smoke test sin credenciales:

```powershell
curl.exe -i "http://localhost:8080/api/roles?page=1&size=1"
```

Resultado esperado:

```text
401 Unauthorized
```

Smoke test con credenciales:

```powershell
curl.exe -i -u "$env:AUTOGEST_BOOTSTRAP_ADMIN_EMAIL`:$env:AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD" "http://localhost:8080/api/roles?page=1&size=1"
```

Resultado esperado:

```text
200 OK
```

## Variables de entorno

| Variable | Descripcion |
| --- | --- |
| `AUTOGEST_DB_URL` | URL JDBC de MySQL. |
| `AUTOGEST_DB_USERNAME` | Usuario de base de datos. |
| `AUTOGEST_DB_PASSWORD` | Password de base de datos. |
| `AUTOGEST_DDL_AUTO` | Modo DDL de Hibernate. Por defecto: `update`. |
| `AUTOGEST_BOOTSTRAP_ENABLED` | Activa/desactiva usuarios semilla. Por defecto: `true`. |
| `AUTOGEST_BOOTSTRAP_ADMIN_EMAIL` | Email semilla para rol `ADMIN`. |
| `AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD` | Password semilla para rol `ADMIN`. |
| `AUTOGEST_BOOTSTRAP_MANAGER_EMAIL` | Email semilla para rol `MANAGER`. |
| `AUTOGEST_BOOTSTRAP_MANAGER_PASSWORD` | Password semilla para rol `MANAGER`. |
| `AUTOGEST_BOOTSTRAP_RECEPTIONIST_EMAIL` | Email semilla para rol `RECEPTIONIST`. |
| `AUTOGEST_BOOTSTRAP_RECEPTIONIST_PASSWORD` | Password semilla para rol `RECEPTIONIST`. |
| `AUTOGEST_BOOTSTRAP_MECHANIC_EMAIL` | Email semilla para rol `MECHANIC`. |
| `AUTOGEST_BOOTSTRAP_MECHANIC_PASSWORD` | Password semilla para rol `MECHANIC`. |

Nota: los roles base se crean automaticamente. Los usuarios semilla solo se crean si su email y password estan configurados.

## Seguridad y roles

La API usa HTTP Basic stateless. Las passwords se almacenan con BCrypt y las rutas se autorizan por rol.

| Rol | Alcance principal |
| --- | --- |
| `ADMIN` | Acceso administrativo completo. |
| `MANAGER` | Gestion operativa, reportes, inventario y facturacion. |
| `RECEPTIONIST` | Clientes, vehiculos, citas, dashboard y ordenes. |
| `MECHANIC` | Ordenes de trabajo, servicios e historial. |

## Endpoints principales

| Modulo | Endpoints |
| --- | --- |
| Administracion | `/api/users`, `/api/roles`, `/api/company-configs`, `/api/branches` |
| Clientes | `/api/customers`, `/api/customers/search`, `/api/customers/{id}/vehicles` |
| Vehiculos | `/api/vehicles`, `/api/vehicles/search`, `/api/vehicle-brands`, `/api/vehicle-models` |
| Citas | `/api/appointments` |
| Ordenes de trabajo | `/api/work-orders`, `/api/work-orders/{id}/start`, `/api/work-orders/{id}/complete`, `/api/work-orders/{id}/cancel` |
| Lineas de orden | `/api/work-order-service-items`, `/api/work-order-products` |
| Servicios | `/api/services`, `/api/service-categories` |
| Inventario | `/api/products`, `/api/product-categories`, `/api/inventory-items`, `/api/warehouses`, `/api/suppliers` |
| Facturacion | `/api/invoices`, `/api/invoice-items`, `/api/payments` |
| Operacion | `/api/dashboard/summary`, `/api/history` |
| Reportes | `/api/reports/summary`, `/api/reports/weekly`, `/api/reports/monthly`, `/api/reports/pdf` |

## Paginacion

La paginacion esta habilitada en los listados principales con parametros one-indexed:

```text
GET /api/customers?page=1&size=20
```

Configuracion actual:

| Propiedad | Valor |
| --- | --- |
| Pagina inicial | `page=1` |
| Tamano por defecto | `20` |
| Tamano maximo | `100` |

## Comandos utiles

Ejecutar tests:

```powershell
.\gradlew.bat test
```

Ejecutar tests desde cero:

```powershell
.\gradlew.bat test --rerun-tasks
```

Construir la aplicacion:

```powershell
.\gradlew.bat build
```

Generar JAR ejecutable:

```powershell
.\gradlew.bat bootJar
```

Buscar endpoints:

```powershell
rg -n "@RequestMapping|@GetMapping|@PostMapping|@PutMapping|@PatchMapping|@DeleteMapping" src/main/java/com/programa/AutoGuest/controller
```

## Documentacion completa

Para el detalle tecnico extendido, reglas de negocio, entidades, DTOs, flujos y pruebas, revisa:

[DOCUMENTACION_AUTOGEST.md](DOCUMENTACION_AUTOGEST.md)

## Estado del proyecto

- API REST funcional por capas.
- Seguridad HTTP Basic con roles.
- CRUDs principales migrados a DTOs.
- Reglas de negocio para ordenes, inventario, facturas y pagos.
- Reportes JSON y PDF.
- Tests unitarios y de integracion incluidos.

## Proximos pasos recomendados

- Agregar OpenAPI/Swagger para documentacion navegable.
- Incorporar migraciones con Flyway o Liquibase.
- Preparar pipeline CI para ejecutar tests en GitHub.
- Conectar un frontend web o movil.
- Evaluar JWT/OAuth2 si se expone a clientes externos.

## Licencia

Pendiente de definir.
