# Documentacion unica AutoGest / AutoGuest

Fecha de documentacion: 2026-04-28  
Proyecto verificado: `AutoGuest`  
Ruta local: `C:\Users\Neff_PM\Downloads\AutoGest\AutoGuest`



## 1. Resumen ejecutivo

AutoGest / AutoGuest es un backend REST para administrar un taller mecanico. Esta construido con Spring Boot 4, Java 21 y MySQL. El sistema cubre clientes, vehiculos, citas, ordenes de trabajo, servicios, productos, inventario, almacenes, facturacion, pagos, dashboard, historial y reportes PDF.

El proyecto esta organizado por capas:

```text
controller -> service -> repository -> database
service -> mapper -> DTO response -> controller
```

El estado actual del backend es solido para una base MVP/backend real:

- API REST con controllers explicitos.
- Seguridad HTTP Basic stateless.
- Autorizacion por roles.
- Passwords con BCrypt.
- Variables de entorno para configuracion sensible.
- Paginacion real con `PageResponse`.
- DTOs de request en controllers y DTOs response entregados desde services.
- Validacion de entrada con `jakarta.validation`.
- Reglas de negocio en services.
- Soft delete para entidades auditables que heredan `SoftDeleteAuditableEntity`.
- Reportes JSON y PDF con datos reales.
- Tests unitarios y de integracion.

Verificacion actual:

```text
.\gradlew.bat test --rerun-tasks
BUILD SUCCESSFUL
35 tests, 0 failures, 0 errors, 0 skipped
```

## 2. Inventario real del proyecto

Conteo verificado en `src/main/java` y `src/test/java`:

| Tipo | Cantidad |
| --- | ---: |
| Controllers REST | 25 |
| Entidades concretas | 22 |
| Entidades base | 4 |
| Enums | 7 |
| Repositories | 22 |
| Services | 28 |
| Mappers / formato response | 11 |
| DTOs response / soporte | 30 |
| DTOs request | 25 |
| Tests Java | 16 |

Archivos raiz relevantes:

- `build.gradle`
- `settings.gradle`
- `gradlew`
- `gradlew.bat`
- `base.sql`
- `src/main/resources/application.properties`

## 3. Stack tecnico

Stack verificado en `build.gradle`:

- Java 21.
- Spring Boot `4.0.6`.
- Gradle.
- Spring Web MVC.
- Spring Data JPA.
- Spring Validation.
- Spring Security.
- MySQL Connector/J.
- Apache PDFBox `2.0.35`.
- JUnit Platform.
- Spring Security Test.
- Spring Web MVC Test.

Dependencias principales:

```gradle
implementation 'org.springframework.boot:spring-boot-starter-webmvc'
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
implementation 'org.springframework.boot:spring-boot-starter-validation'
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'org.springframework.security:spring-security-crypto'
implementation 'org.apache.pdfbox:pdfbox:2.0.35'
runtimeOnly 'com.mysql:mysql-connector-j'
testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
testImplementation 'org.springframework.security:spring-security-test'
```

Configuracion Java:

```gradle
sourceCompatibility = JavaVersion.VERSION_21
targetCompatibility = JavaVersion.VERSION_21
```

## 4. Configuracion de aplicacion

Archivo:

- `src/main/resources/application.properties`

Configuracion verificada:

```properties
spring.application.name=erp
spring.datasource.url=${AUTOGEST_DB_URL:jdbc:mysql://localhost:3306/autogest?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima}
spring.datasource.username=${AUTOGEST_DB_USERNAME:root}
spring.datasource.password=${AUTOGEST_DB_PASSWORD:1234}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=${AUTOGEST_DDL_AUTO:update}
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.open-in-view=false

spring.data.web.pageable.default-page-size=20
spring.data.web.pageable.max-page-size=100
spring.data.web.pageable.one-indexed-parameters=true
```

Bootstrap de seguridad:

```properties
autogest.bootstrap.enabled=${AUTOGEST_BOOTSTRAP_ENABLED:true}
autogest.bootstrap.admin.email=${AUTOGEST_BOOTSTRAP_ADMIN_EMAIL:admin@autogest.local}
autogest.bootstrap.admin.password=${AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD:}
autogest.bootstrap.manager.email=${AUTOGEST_BOOTSTRAP_MANAGER_EMAIL:manager@autogest.local}
autogest.bootstrap.manager.password=${AUTOGEST_BOOTSTRAP_MANAGER_PASSWORD:}
autogest.bootstrap.receptionist.email=${AUTOGEST_BOOTSTRAP_RECEPTIONIST_EMAIL:recepcion@autogest.local}
autogest.bootstrap.receptionist.password=${AUTOGEST_BOOTSTRAP_RECEPTIONIST_PASSWORD:}
autogest.bootstrap.mechanic.email=${AUTOGEST_BOOTSTRAP_MECHANIC_EMAIL:mecanico@autogest.local}
autogest.bootstrap.mechanic.password=${AUTOGEST_BOOTSTRAP_MECHANIC_PASSWORD:}
```

Decisiones importantes:

- `spring.jpa.open-in-view=false`: evita depender de lazy loading desde la capa web.
- `page=1`: los parametros de paginacion son one-indexed.
- `size` por defecto es 20.
- `size` maximo es 100.
- `ddl-auto=update` sirve para desarrollo; para produccion se recomienda Flyway o Liquibase.

## 5. Variables de entorno

Variables soportadas:

| Variable | Uso |
| --- | --- |
| `AUTOGEST_DB_URL` | URL JDBC de MySQL. |
| `AUTOGEST_DB_USERNAME` | Usuario de base de datos. |
| `AUTOGEST_DB_PASSWORD` | Password de base de datos. |
| `AUTOGEST_DDL_AUTO` | Modo Hibernate DDL, por defecto `update`. |
| `AUTOGEST_BOOTSTRAP_ENABLED` | Activa/desactiva usuarios semilla. |
| `AUTOGEST_BOOTSTRAP_ADMIN_EMAIL` | Email semilla ADMIN. |
| `AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD` | Password semilla ADMIN. |
| `AUTOGEST_BOOTSTRAP_MANAGER_EMAIL` | Email semilla MANAGER. |
| `AUTOGEST_BOOTSTRAP_MANAGER_PASSWORD` | Password semilla MANAGER. |
| `AUTOGEST_BOOTSTRAP_RECEPTIONIST_EMAIL` | Email semilla RECEPTIONIST. |
| `AUTOGEST_BOOTSTRAP_RECEPTIONIST_PASSWORD` | Password semilla RECEPTIONIST. |
| `AUTOGEST_BOOTSTRAP_MECHANIC_EMAIL` | Email semilla MECHANIC. |
| `AUTOGEST_BOOTSTRAP_MECHANIC_PASSWORD` | Password semilla MECHANIC. |

Comportamiento real de la semilla:

- Siempre crea o reutiliza roles base: `ADMIN`, `MANAGER`, `RECEPTIONIST`, `MECHANIC`.
- Si `AUTOGEST_BOOTSTRAP_ENABLED=false`, no crea usuarios semilla.
- Si email o password semilla estan vacios, ese usuario no se crea.
- Si el usuario semilla no existe, se crea con BCrypt y estado `ACTIVE`.
- Si el usuario semilla ya existe, se actualiza su rol, password BCrypt y estado `ACTIVE`.

## 6. Base de datos

Archivo de esquema:

- `base.sql`

Base documentada:

```sql
CREATE DATABASE IF NOT EXISTS autogest
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Tablas verificadas en `base.sql`:

- `appointments`
- `branches`
- `company_configs`
- `customers`
- `inventory_items`
- `invoice_items`
- `invoices`
- `payments`
- `product_categories`
- `products`
- `roles`
- `service_categories`
- `services`
- `suppliers`
- `users`
- `vehicle_brands`
- `vehicle_models`
- `vehicles`
- `warehouses`
- `work_order_products`
- `work_order_services`
- `work_orders`

Restricciones importantes verificadas:

- `inventory_items`: unica combinacion `product_id + warehouse_id`.
- `invoices`: `invoice_number` unico.
- `work_orders`: `order_number` unico.
- `vehicles`: `plate` unico y `vin` unico.
- `users`: `email` unico y `document_number` unico.
- `products`: `sku` unico.
- `roles`, `product_categories`, `service_categories`, `vehicle_brands`: `name` unico.

## 7. Entidades

Paquete:

- `src/main/java/com/programa/AutoGuest/entity`

Entidades concretas:

| Entidad | Tabla | Base |
| --- | --- | --- |
| `Appointment` | `appointments` | `SoftDeleteAuditableEntity` |
| `Branch` | `branches` | `SoftDeleteAuditableEntity` |
| `CompanyConfig` | `company_configs` | `AuditableEntity` |
| `Customer` | `customers` | `SoftDeleteAuditableEntity` |
| `InventoryItem` | `inventory_items` | `AuditableEntity` |
| `Invoice` | `invoices` | `SoftDeleteAuditableEntity` |
| `InvoiceItem` | `invoice_items` | `AuditableEntity` |
| `Payment` | `payments` | `AuditableEntity` |
| `Product` | `products` | `SoftDeleteAuditableEntity` |
| `ProductCategory` | `product_categories` | `SoftDeleteAuditableEntity` |
| `Role` | `roles` | `SoftDeleteAuditableEntity` |
| `Service` | `services` | `SoftDeleteAuditableEntity` |
| `ServiceCategory` | `service_categories` | `SoftDeleteAuditableEntity` |
| `Supplier` | `suppliers` | `SoftDeleteAuditableEntity` |
| `User` | `users` | `SoftDeleteAuditableEntity` |
| `Vehicle` | `vehicles` | `SoftDeleteAuditableEntity` |
| `VehicleBrand` | `vehicle_brands` | `SoftDeleteAuditableEntity` |
| `VehicleModel` | `vehicle_models` | `SoftDeleteAuditableEntity` |
| `Warehouse` | `warehouses` | `SoftDeleteAuditableEntity` |
| `WorkOrder` | `work_orders` | `SoftDeleteAuditableEntity` |
| `WorkOrderProduct` | `work_order_products` | `AuditableEntity` |
| `WorkOrderServiceItem` | `work_order_services` | `AuditableEntity` |

Entidades base:

- `BaseEntity`: `id`.
- `CreatedAtEntity`: `id`, `created_at`.
- `AuditableEntity`: `id`, `created_at`, `updated_at`.
- `SoftDeleteAuditableEntity`: `id`, `created_at`, `updated_at`, `deleted_at`.

Soft delete:

- `SoftDeleteAuditableEntity` usa `@SQLRestriction("deleted_at is null")`.
- `AbstractCrudService.deleteById` marca `deletedAt` si la entidad hereda `SoftDeleteAuditableEntity`.
- Si la entidad no tiene soft delete, el borrado es fisico.

Enums:

| Enum | Valores |
| --- | --- |
| `AppointmentStatus` | `SCHEDULED`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| `FuelType` | `GASOLINE`, `DIESEL`, `GLP`, `GNV`, `HYBRID`, `ELECTRIC`, `OTHER` |
| `InvoiceStatus` | `DRAFT`, `ISSUED`, `PAID`, `CANCELLED` |
| `PaymentMethod` | `CASH`, `CARD`, `TRANSFER`, `YAPE`, `PLIN`, `OTHER` |
| `PaymentStatus` | `PENDING`, `COMPLETED`, `CANCELLED` |
| `UserStatus` | `ACTIVE`, `INACTIVE`, `SUSPENDED` |
| `WorkOrderStatus` | `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |

## 8. Relaciones principales

Relaciones JPA verificadas:

- `Appointment` puede relacionar sucursal, cliente, vehiculo, servicio y usuario asignado.
- `User` pertenece a `Role` y puede pertenecer a `Branch`.
- `Vehicle` pertenece a `Customer` y `VehicleModel`.
- `VehicleModel` pertenece a `VehicleBrand`.
- `Product` pertenece a `ProductCategory` y puede tener `Supplier`.
- `Service` pertenece a `ServiceCategory`.
- `InventoryItem` relaciona `Product` y `Warehouse`.
- `Warehouse` puede pertenecer a `Branch`.
- `WorkOrder` relaciona `Customer`, `Vehicle`, `Branch` y `User`.
- `WorkOrderProduct` relaciona `WorkOrder`, `Product` y `Warehouse`.
- `WorkOrderServiceItem` relaciona `WorkOrder`, `Service` y `User`.
- `Invoice` pertenece a `Customer` y puede venir de `WorkOrder`.
- `InvoiceItem` pertenece a `Invoice` y puede apuntar a `Product` o `Service`.
- `Payment` pertenece a `Invoice`.

## 9. Repositories

Paquete:

- `src/main/java/com/programa/AutoGuest/repository`

Hay un repository por entidad concreta. Todos usan Spring Data JPA.

Repositories:

- `AppointmentRepository`
- `BranchRepository`
- `CompanyConfigRepository`
- `CustomerRepository`
- `InventoryItemRepository`
- `InvoiceItemRepository`
- `InvoiceRepository`
- `PaymentRepository`
- `ProductCategoryRepository`
- `ProductRepository`
- `RoleRepository`
- `ServiceCategoryRepository`
- `ServiceRepository`
- `SupplierRepository`
- `UserRepository`
- `VehicleBrandRepository`
- `VehicleModelRepository`
- `VehicleRepository`
- `WarehouseRepository`
- `WorkOrderProductRepository`
- `WorkOrderRepository`
- `WorkOrderServiceItemRepository`

Uso de `@EntityGraph`:

- Carga relaciones necesarias para mapear DTOs con `open-in-view=false`.
- Aparece en repositorios de citas, usuarios, vehiculos, ordenes, productos, servicios, facturas, pagos, inventario, almacenes y lineas de orden/factura.

Consultas especiales:

- Busqueda de clientes por nombre, telefono o email.
- Busqueda de vehiculos por placa, marca, modelo o cliente.
- Historial por cliente, placa, fechas, servicio y estado completado.
- Conteos de dashboard.
- Conteos y sumas de reportes.
- Top de clientes y vehiculos.
- Servicios mas frecuentes.
- Suma de pagos completados por factura.

## 10. Services y mappers

Paquete:

- `src/main/java/com/programa/AutoGuest/service`
- `src/main/java/com/programa/AutoGuest/mapper`

Services base:

- `CrudService<T, ID>`
- `AbstractCrudService<T, ID>`

Services concretos y funcionales:

- `AppointmentService`
- `BranchService`
- `CompanyConfigService`
- `CustomerService`
- `DashboardService`
- `HistoryService`
- `InventoryItemService`
- `InvoiceItemService`
- `InvoiceService`
- `PaymentService`
- `PdfReportService`
- `ProductCategoryService`
- `ProductService`
- `ReportService`
- `RoleService`
- `ServiceCategoryService`
- `ServiceService`
- `SupplierService`
- `UserService`
- `VehicleBrandService`
- `VehicleModelService`
- `VehicleService`
- `WarehouseService`
- `WorkOrderProductService`
- `WorkOrderService`
- `WorkOrderServiceItemService`

Mappers:

- `AppointmentResponseMapper`
- `BillingResponseMapper`
- `CatalogResponseMapper`
- `CustomerResponseMapper`
- `InventoryResponseMapper`
- `OrganizationResponseMapper`
- `ResponseFormatters`
- `UserResponseMapper`
- `VehicleResponseMapper`
- `WorkOrderItemResponseMapper`
- `WorkOrderResponseMapper`

Responsabilidades reales:

- Los controllers reciben HTTP, validan DTOs y delegan.
- Los services resuelven relaciones por ID.
- Los services aplican reglas de negocio.
- Los services devuelven DTOs response para los flujos HTTP.
- Los repositories se limitan a persistencia/consultas.
- Los mappers convierten entidades a DTOs planos dentro de la capa service.

## 11. DTOs

Paquetes:

- `src/main/java/com/programa/AutoGuest/dto`
- `src/main/java/com/programa/AutoGuest/dto/request`

DTOs response / soporte:

- `AppointmentResponse`
- `BranchResponse`
- `CompanyConfigResponse`
- `CustomerResponse`
- `CustomerServiceCountResponse`
- `DashboardSummaryResponse`
- `HistoryItemResponse`
- `InventoryItemResponse`
- `InvoiceItemResponse`
- `InvoiceResponse`
- `PageResponse`
- `PaymentResponse`
- `ProductCategoryResponse`
- `ProductResponse`
- `RecentServiceResponse`
- `ReportSummaryResponse`
- `RoleResponse`
- `ServiceCategoryResponse`
- `ServiceFrequencyResponse`
- `ServiceResponse`
- `SupplierResponse`
- `UserResponse`
- `VehicleBrandResponse`
- `VehicleMaintenanceCountResponse`
- `VehicleModelResponse`
- `VehicleResponse`
- `WarehouseResponse`
- `WorkOrderDetailResponse`
- `WorkOrderProductResponse`
- `WorkOrderServiceItemResponse`

DTOs request:

- `AppointmentRequest`
- `BranchRequest`
- `CompanyConfigRequest`
- `CustomerRequest`
- `InventoryItemRequest`
- `InvoiceItemRequest`
- `InvoiceRequest`
- `PaymentRequest`
- `ProductCategoryRequest`
- `ProductRequest`
- `RoleRequest`
- `ServiceCategoryRequest`
- `ServiceRequest`
- `SupplierRequest`
- `UserCreateRequest`
- `UserUpdateRequest`
- `VehicleBrandRequest`
- `VehicleModelRequest`
- `VehicleRequest`
- `WarehouseRequest`
- `WorkOrderCreateRequest`
- `WorkOrderProductRequest`
- `WorkOrderServiceItemRequest`
- `WorkOrderServiceItemUpsertRequest`
- `WorkOrderUpdateRequest`

Validaciones usadas:

- `@NotBlank`
- `@NotNull`
- `@Email`
- `@Size`
- `@Positive`
- `@PositiveOrZero`
- `@Min`
- `@Max`
- `@Valid`

Estado verificado:

- Los controllers no exponen entidades JPA como contrato principal.
- Los controllers reciben DTOs response desde services y no mapean entidades directamente.
- Los cuerpos `POST`/`PUT` usan DTOs request con `@Valid`.
- `HistoryController` importa el enum `WorkOrderStatus` solamente para permitir filtro `status`.

## 12. Contrato de paginacion

Configuracion:

- `page` inicia en 1.
- `size` por defecto: 20.
- `size` maximo: 100.

DTO:

- `PageResponse<T>`

Contrato:

```json
{
  "content": [],
  "page": 1,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true,
  "sort": ""
}
```

Endpoints paginados:

- Listados CRUD principales.
- Busqueda de clientes.
- Busqueda de vehiculos.
- Vehiculos por cliente.
- Ordenes por vehiculo.
- Historial.

## 13. Controllers y endpoints

Paquete:

- `src/main/java/com/programa/AutoGuest/controller`

Controllers verificados:

- `AppointmentController`
- `BranchController`
- `CompanyConfigController`
- `CustomerController`
- `DashboardController`
- `HistoryController`
- `InventoryItemController`
- `InvoiceController`
- `InvoiceItemController`
- `PaymentController`
- `ProductCategoryController`
- `ProductController`
- `ReportController`
- `RoleController`
- `ServiceCategoryController`
- `ServiceController`
- `SupplierController`
- `UserController`
- `VehicleBrandController`
- `VehicleController`
- `VehicleModelController`
- `WarehouseController`
- `WorkOrderController`
- `WorkOrderProductController`
- `WorkOrderServiceItemController`

CRUD estandar:

La mayoria de recursos tienen:

- `GET /api/recurso`
- `GET /api/recurso/{id}`
- `POST /api/recurso`
- `PUT /api/recurso/{id}`
- `DELETE /api/recurso/{id}`

Recursos CRUD:

| Ruta | Controller | Request | Response |
| --- | --- | --- | --- |
| `/api/appointments` | `AppointmentController` | `AppointmentRequest` | `AppointmentResponse` |
| `/api/branches` | `BranchController` | `BranchRequest` | `BranchResponse` |
| `/api/company-configs` | `CompanyConfigController` | `CompanyConfigRequest` | `CompanyConfigResponse` |
| `/api/customers` | `CustomerController` | `CustomerRequest` | `CustomerResponse` |
| `/api/inventory-items` | `InventoryItemController` | `InventoryItemRequest` | `InventoryItemResponse` |
| `/api/invoices` | `InvoiceController` | `InvoiceRequest` | `InvoiceResponse` |
| `/api/invoice-items` | `InvoiceItemController` | `InvoiceItemRequest` | `InvoiceItemResponse` |
| `/api/payments` | `PaymentController` | `PaymentRequest` | `PaymentResponse` |
| `/api/product-categories` | `ProductCategoryController` | `ProductCategoryRequest` | `ProductCategoryResponse` |
| `/api/products` | `ProductController` | `ProductRequest` | `ProductResponse` |
| `/api/roles` | `RoleController` | `RoleRequest` | `RoleResponse` |
| `/api/service-categories` | `ServiceCategoryController` | `ServiceCategoryRequest` | `ServiceCategoryResponse` |
| `/api/services` | `ServiceController` | `ServiceRequest` | `ServiceResponse` |
| `/api/suppliers` | `SupplierController` | `SupplierRequest` | `SupplierResponse` |
| `/api/users` | `UserController` | `UserCreateRequest`, `UserUpdateRequest` | `UserResponse` |
| `/api/vehicle-brands` | `VehicleBrandController` | `VehicleBrandRequest` | `VehicleBrandResponse` |
| `/api/vehicle-models` | `VehicleModelController` | `VehicleModelRequest` | `VehicleModelResponse` |
| `/api/vehicles` | `VehicleController` | `VehicleRequest` | `VehicleResponse` |
| `/api/warehouses` | `WarehouseController` | `WarehouseRequest` | `WarehouseResponse` |
| `/api/work-orders` | `WorkOrderController` | `WorkOrderCreateRequest`, `WorkOrderUpdateRequest` | `WorkOrderDetailResponse` |
| `/api/work-order-products` | `WorkOrderProductController` | `WorkOrderProductRequest` | `WorkOrderProductResponse` |
| `/api/work-order-service-items` | `WorkOrderServiceItemController` | `WorkOrderServiceItemUpsertRequest` | `WorkOrderServiceItemResponse` |

Endpoints funcionales:

| Metodo | Ruta | Descripcion |
| --- | --- | --- |
| `GET` | `/api/dashboard/summary` | Resumen operativo del taller. |
| `GET` | `/api/customers/search?term=` | Busca clientes por nombre, telefono o email. |
| `GET` | `/api/customers/{id}/vehicles` | Lista vehiculos del cliente. |
| `GET` | `/api/vehicles/search?term=` | Busca vehiculos por placa, marca, modelo o cliente. |
| `GET` | `/api/vehicles/{id}/work-orders` | Lista ordenes de un vehiculo. |
| `PATCH` | `/api/work-orders/{id}/start` | Cambia orden a `IN_PROGRESS`. |
| `PATCH` | `/api/work-orders/{id}/complete` | Completa orden; acepta `finalCost` y `observations`. |
| `PATCH` | `/api/work-orders/{id}/cancel` | Cancela orden; acepta `reason`. |
| `GET` | `/api/history` | Historial de servicios completados con filtros. |
| `GET` | `/api/reports/summary` | Reporte por rango `from`/`to`. |
| `GET` | `/api/reports/weekly` | Reporte semanal. |
| `GET` | `/api/reports/monthly` | Reporte mensual. |
| `GET` | `/api/reports/pdf` | PDF por rango `from`/`to`. |
| `GET` | `/api/reports/weekly/pdf` | PDF semanal. |
| `GET` | `/api/reports/monthly/pdf` | PDF mensual. |

Filtros de historial:

- `customerId`
- `plate`
- `from`
- `to`
- `serviceId`
- `status`
- `page`
- `size`
- `sort`

Filtros de reportes:

- `from`
- `to`

## 14. Seguridad

Archivo:

- `src/main/java/com/programa/AutoGuest/config/SecurityConfig.java`

Estado real:

- HTTP Basic.
- Stateless session.
- CSRF deshabilitado.
- `@EnableMethodSecurity` habilitado.
- Password encoder: `BCryptPasswordEncoder(12)`.
- Usuarios inactivos lanzan `DisabledException`.
- Login por email usando `UserRepository.findByEmailIgnoreCase`.
- Autoridades se generan como `ROLE_` + nombre de rol en mayusculas.

Matriz de autorizacion:

| Ruta | Roles |
| --- | --- |
| `/api/users/**` | `ADMIN` |
| `/api/roles/**` | `ADMIN` |
| `/api/company-configs/**` | `ADMIN` |
| `/api/branches/**` | `ADMIN` |
| `/api/reports/**` | `ADMIN`, `MANAGER` |
| `GET /api/dashboard/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST` |
| `/api/customers/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST` |
| `/api/vehicles/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST` |
| `/api/appointments/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST` |
| `/api/work-orders/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST`, `MECHANIC` |
| `/api/work-order-service-items/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST`, `MECHANIC` |
| `/api/work-order-products/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST`, `MECHANIC` |
| `/api/history/**` | `ADMIN`, `MANAGER`, `RECEPTIONIST`, `MECHANIC` |
| `/api/products/**` | `ADMIN`, `MANAGER` |
| `/api/product-categories/**` | `ADMIN`, `MANAGER` |
| `/api/inventory-items/**` | `ADMIN`, `MANAGER` |
| `/api/warehouses/**` | `ADMIN`, `MANAGER` |
| `/api/suppliers/**` | `ADMIN`, `MANAGER` |
| `/api/services/**` | `ADMIN`, `MANAGER`, `MECHANIC` |
| `/api/service-categories/**` | `ADMIN`, `MANAGER`, `MECHANIC` |
| `/api/invoices/**` | `ADMIN`, `MANAGER` |
| `/api/invoice-items/**` | `ADMIN`, `MANAGER` |
| `/api/payments/**` | `ADMIN`, `MANAGER` |
| Cualquier otra ruta | autenticado |

## 15. Manejo de errores

Archivos:

- `src/main/java/com/programa/AutoGuest/exception/ApiError.java`
- `src/main/java/com/programa/AutoGuest/exception/GlobalExceptionHandler.java`

Mapeo real:

| Excepcion | HTTP |
| --- | --- |
| `EntityNotFoundException` | `404 Not Found` |
| `IllegalArgumentException` | `400 Bad Request` |
| `MethodArgumentNotValidException` | `400 Bad Request` |
| `IllegalStateException` | `409 Conflict` |
| `DataIntegrityViolationException` | `409 Conflict` |

Formato de error:

- `timestamp`
- `status`
- `error`
- `message`
- `path`

## 16. Reglas de negocio por modulo

### Clientes

- Se pueden crear, listar, buscar, editar y eliminar.
- Busqueda por nombre, telefono o email.
- Email se normaliza con `trim()` y minusculas.
- `active` por defecto es `true`.
- No se puede eliminar cliente si tiene vehiculos u ordenes.

### Vehiculos

- Requiere cliente.
- Requiere modelo.
- Placa obligatoria, unica y normalizada a mayusculas.
- VIN unico a nivel de base de datos.
- No permite anio de fabricacion mayor al siguiente anio calendario.
- No se puede eliminar vehiculo con ordenes de mantenimiento.
- Busqueda por placa, marca, modelo o cliente.

### Citas

- Requiere cliente y vehiculo.
- La sucursal, servicio y usuario asignado son opcionales.
- Si no llega estado, usa `SCHEDULED`.
- Valida que el vehiculo pertenezca al cliente.
- Si hay hora final, debe ser posterior a hora inicial.

### Ordenes de trabajo

- Requiere vehiculo.
- El cliente se toma desde el vehiculo.
- Sucursal y usuario asignado son opcionales.
- Si no llega fecha de recepcion, usa la fecha actual.
- Genera numero `ORD-yyyyMMdd-XXXXXXXX`.
- Estado inicial por defecto: `PENDING`.
- Al crear o editar solo permite estados editables: `PENDING` o `IN_PROGRESS`.
- Requiere al menos un servicio al crear una orden con `WorkOrderCreateRequest`.
- Valida que la fecha prometida no sea anterior a la recepcion.
- `start` cambia a `IN_PROGRESS` si no esta completada o cancelada.
- `complete` exige que la orden no este cancelada, no este ya completada y tenga servicios registrados.
- Al completar, guarda `completedAt`, `finalCost` y observaciones si llegan.
- `cancel` no permite cancelar una orden completada.
- No se puede editar una orden completada o cancelada.
- No se puede eliminar una orden con servicios registrados.
- Recalcula totales de mano de obra, productos y total general.

### Servicios de orden

- Requieren orden de trabajo.
- Requieren tipo de servicio.
- Tecnico opcional.
- Si no llega cantidad, usa `1`.
- Si no llega precio unitario, usa `basePrice` del servicio.
- Si no llega descuento, usa `0`.
- Descuento no puede superar subtotal.
- Crear, editar o eliminar recalcula totales de la orden.
- No permite cambios en orden completada o cancelada.

### Productos de orden

- Requieren orden de trabajo.
- Requieren producto.
- Almacen opcional.
- Si no llega cantidad, usa `1`.
- Si no llega precio unitario, usa `unitPrice` del producto.
- Si no llega descuento, usa `0`.
- Descuento no puede superar subtotal.
- Crear, editar o eliminar recalcula totales de la orden.
- No permite cambios en orden completada o cancelada.

### Historial

- Solo consulta ordenes `COMPLETED`.
- Si se envia `status` diferente de `COMPLETED`, responde error `400`.
- Permite filtrar por cliente, placa, fechas y servicio.
- Responde paginado con `HistoryItemResponse`.

### Dashboard

- Cuenta vehiculos registrados.
- Cuenta clientes activos con actividad.
- Cuenta servicios pendientes (`PENDING`, `IN_PROGRESS`).
- Cuenta servicios completados.
- Devuelve ultimos 10 servicios/ordenes recientes.

### Reportes

- Reporte semanal desde lunes hasta hoy.
- Reporte mensual desde dia 1 del mes hasta hoy.
- Reporte por rango con `from` y `to`.
- Si no llega `from`, usa inicio del mes del `to` efectivo.
- Si no llega `to`, usa fecha actual.
- No permite fecha inicial posterior a fecha final.
- Calcula servicios completados, pendientes, ingresos, clientes, vehiculos, servicios frecuentes, top clientes y top vehiculos.
- Genera PDF con PDFBox.

### Usuarios

- Creacion usa `UserCreateRequest`; edicion usa `UserUpdateRequest`.
- Email obligatorio y normalizado a minusculas.
- No permite email duplicado.
- Password se codifica con `PasswordEncoder`.
- En update, la password solo cambia si llega valor no vacio.
- Rol obligatorio.
- Sucursal opcional.
- Estado por defecto `ACTIVE`.
- `User.password` es `WRITE_ONLY` en JSON.

### Productos

- Requiere categoria.
- Proveedor opcional.
- `active` por defecto es `true`.
- SKU unico a nivel de base.
- Normaliza strings con trim.

### Servicios

- Requiere categoria.
- `active` por defecto es `true`.
- Usa precio base y minutos estimados.

### Modelos y marcas de vehiculo

- `VehicleModel` requiere `VehicleBrand`.
- El anio final no puede ser menor al anio inicial.
- `VehicleBrand.name` es unico.

### Almacenes

- Sucursal opcional.
- `active` por defecto es `true`.
- Orden de listado por nombre.

### Inventario

- Requiere producto.
- Requiere almacen.
- No permite duplicar producto + almacen.
- No permite administrar stock de producto inactivo.
- No permite administrar stock de almacen inactivo.
- Cantidad reservada no puede superar cantidad total.

### Facturas

- Requiere cliente.
- Orden de trabajo opcional.
- Genera numero `INV-yyyyMMdd-XXXXXXXX` si no se envia.
- Si se envia numero, se normaliza a mayusculas.
- Numero de factura unico.
- Estado por defecto `DRAFT`.
- No permite marcar `PAID` manualmente desde request.
- Total se calcula como `subtotal - discountTotal + taxTotal`.
- Descuento total no puede superar subtotal.
- Fecha de vencimiento no puede ser anterior a emision.
- No se puede editar factura pagada o cancelada.
- No se puede eliminar factura pagada o con pagos registrados.
- Estado se refresca con pagos completados: pasa a `PAID` cuando cubren el total.

### Items de factura

- Requieren factura.
- Deben estar asociados a producto o servicio.
- No permiten modificar factura pagada o cancelada.
- Descuento no puede superar subtotal base.
- Al crear, editar o eliminar recalculan subtotal, descuentos, impuestos y total de factura.

### Pagos

- Requieren factura.
- Fecha de pago por defecto: ahora.
- Estado por defecto: `PENDING`.
- No permite pagos en factura cancelada.
- No permite completar pago de factura en borrador.
- No permite editar pago completado.
- No permite eliminar pago completado.
- Crear, editar o eliminar refresca estado de la factura asociada.

## 17. Flujo principal esperado

Flujo operativo completo:

1. Crear roles/usuarios o usar semilla configurada.
2. Crear sucursal y configuracion de empresa si aplica.
3. Crear categorias de servicio y servicios.
4. Crear marcas y modelos de vehiculo.
5. Registrar cliente.
6. Registrar vehiculo asociado al cliente.
7. Crear cita opcional.
8. Crear orden de trabajo para el vehiculo.
9. Agregar servicios y productos de orden.
10. Recalcular totales automaticamente.
11. Iniciar orden.
12. Completar orden.
13. Consultar historial.
14. Consultar dashboard.
15. Consultar reportes.
16. Crear factura vinculada a cliente y opcionalmente a orden.
17. Agregar items de factura.
18. Registrar pagos.
19. Pasar factura a `PAID` cuando pagos completados cubran total.
20. Descargar reporte PDF.

## 18. Tests

Tests existentes:

- `AutoGuestApplicationTests`
- `SecurityAndPaginationIntegrationTest`
- `MigratedCrudContractIntegrationTest`
- `CriticalBusinessFlowContractIntegrationTest`
- `PageResponseTest`
- `ReportSummaryResponseTest`
- `CustomerServiceTest`
- `DashboardServiceTest`
- `HistoryServiceTest`
- `InventoryItemServiceTest`
- `InvoiceServiceTest`
- `ReportServiceTest`
- `UserServiceTest`
- `VehicleServiceTest`
- `WorkOrderLineItemServiceTest`
- `WorkOrderServiceTest`

Cobertura verificada:

- Contexto Spring.
- Seguridad y autorizacion por rol.
- Paginacion one-indexed.
- Contratos CRUD migrados a DTO.
- Validacion `400 Bad Request`.
- Ausencia de campos internos como `deletedAt`/`hibernateLazyInitializer` en respuestas probadas.
- Flujo critico cliente -> vehiculo -> orden -> completar -> factura.
- Errores de placa duplicada.
- Error de orden sin servicios.
- Error de estado de facturacion invalido.
- Dashboard.
- Historial solo completados.
- Reportes.
- Recalculo de totales.
- Normalizacion de email y password codificada.
- Validaciones de inventario.

Resultado de ultima ejecucion:

```text
Comando: .\gradlew.bat test --rerun-tasks
Resultado: BUILD SUCCESSFUL
Suites: 16
Tests: 35
Failures: 0
Errors: 0
Skipped: 0
```

## 19. Comandos utiles

Ejecutar tests:

```powershell
.\gradlew.bat test
```

Ejecutar tests desde cero:

```powershell
.\gradlew.bat test --rerun-tasks
```

Construir aplicacion:

```powershell
.\gradlew.bat build
```

Construir JAR ejecutable:

```powershell
.\gradlew.bat bootJar
```

Levantar aplicacion:

```powershell
.\gradlew.bat bootRun
```

Ejemplo local con variables:

```powershell
$env:AUTOGEST_DB_USERNAME="root"
$env:AUTOGEST_DB_PASSWORD="1234"
$env:AUTOGEST_BOOTSTRAP_ADMIN_EMAIL="admin@autogest.local"
$env:AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD="<password-admin-local>"
.\gradlew.bat bootRun
```

Smoke test sin credenciales:

```powershell
curl.exe -i "http://localhost:8080/api/roles?page=1&size=1"
```

Resultado esperado:

```text
401 Unauthorized
```

Smoke test con credenciales admin:

```powershell
curl.exe -i -u "$env:AUTOGEST_BOOTSTRAP_ADMIN_EMAIL`:$env:AUTOGEST_BOOTSTRAP_ADMIN_PASSWORD" "http://localhost:8080/api/roles?page=1&size=1"
```

Resultado esperado:

```text
200 OK
```

Buscar endpoints:

```powershell
rg -n "@RequestMapping|@GetMapping|@PostMapping|@PutMapping|@PatchMapping|@DeleteMapping" src/main/java/com/programa/AutoGuest/controller
```

Buscar paginacion:

```powershell
rg -n "Pageable|PageResponse" src/main/java/com/programa/AutoGuest
```

Buscar reglas de negocio:

```powershell
rg -n "throw new|IllegalArgumentException|IllegalStateException" src/main/java/com/programa/AutoGuest/service
```

## 20. Estado de conformidad

Esta documentacion esta conforme al proyecto actual en los puntos verificados:

- Configuracion real de `application.properties`.
- Dependencias reales de `build.gradle`.
- Endpoints reales de controllers.
- Matriz real de seguridad de `SecurityConfig`.
- Comportamiento real de semilla de `SecurityDataInitializer`.
- Listado real de entidades, DTOs, repositories, services y tests.
- Reglas de negocio implementadas en services.
- Esquema real exportado en `base.sql`.
- Resultado real de pruebas automatizadas.

Importante: "conforme al proyecto" significa que este documento describe lo que existe en el codigo actual y que la suite automatizada pasa. No reemplaza una auditoria de produccion con base MySQL real, carga, seguridad avanzada, despliegue, monitoreo y pruebas manuales end-to-end contra una instancia levantada.

## 21. Riesgos y pendientes

Pendientes tecnicos recomendados:

- Reemplazar HTTP Basic por JWT u OAuth2 si habra frontend publico o sesiones reales.
- Crear perfiles `dev`, `test` y `prod`.
- Migrar de `ddl-auto=update` a Flyway o Liquibase.
- Agregar OpenAPI/Swagger.
- Agregar pipeline CI.
- Agregar Actuator y observabilidad.
- Revisar indices de busqueda frecuentes: placa, email, telefono, estado, fechas de orden.
- Ampliar pruebas de pagos parciales, anulaciones y facturas con multiples items.
- Ejecutar smoke tests con la app levantada y una base MySQL real.
- Definir estrategia de backups y migraciones para produccion.

## 22. Conclusion

El backend AutoGest / AutoGuest esta consolidado como una API REST de taller mecanico con buena separacion por capas, reglas de negocio en services, DTOs en la frontera HTTP, seguridad basica activa, paginacion uniforme, reportes y pruebas automatizadas.

El proyecto queda en una base ordenada para evolucionar. El siguiente salto serio no es agregar mas CRUD, sino preparar produccion: perfiles, migraciones, autenticacion moderna, CI, OpenAPI y observabilidad.
