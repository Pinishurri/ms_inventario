# ms-inventario

## Descripción

Microservicio encargado de administrar el inventario de productos de Perfulandia SPA. Permite registrar stock, consultar stock por producto, filtrar por sucursal, actualizar cantidades y eliminar registros de inventario.

## Responsabilidad del microservicio

Este microservicio maneja la disponibilidad de productos. `ms-ventas` lo consulta para verificar si hay stock suficiente antes de agregar productos al carrito.

## Tecnologías usadas

- Java 25
- Spring Boot 4.0.7
- Maven / Packaging WAR
- Spring WebMVC
- Spring Data JPA + Hibernate
- MySQL para ejecución local
- H2 para pruebas
- Lombok
- Swagger con springdoc
- JUnit 5, Mockito y MockMvc


## Puerto, base de datos y Swagger

| Elemento | Valor |
|---|---|
| Puerto | `8083` |
| Base de datos | `inventario_db` |
| Swagger UI | `http://localhost:8083/doc/swagger-ui.html` |
| Ruta base | `/api/v1/inventario` |

## Diagrama de clases

```text
┌──────────────────────────────┐
│        ItemInventario         │
├──────────────────────────────┤
│ id: Long                     │
│ idProducto: Long             │
│ idSucursal: Long             │
│ cantidadDisponible: int      │
│ estadoStock: EstadoStock     │
└──────────────────────────────┘

EstadoStock: DISPONIBLE | BAJO_STOCK | AGOTADO
```

## Estructura por capas

```text
controller  → Expone endpoints REST de inventario.
service     → Contiene reglas de stock y validaciones.
repository  → Accede a inventario usando JpaRepository.
model       → Contiene ItemInventario y EstadoStock.
exception   → Manejo global de RuntimeException.
```

## Endpoints principales

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/v1/inventario` | Listar todo el inventario |
| GET | `/api/v1/inventario/{idProducto}` | Consultar inventario por producto |
| GET | `/api/v1/inventario/sucursal/{idSucursal}` | Listar inventario por sucursal |
| POST | `/api/v1/inventario` | Crear registro de inventario |
| PUT | `/api/v1/inventario/{idProducto}` | Actualizar inventario de un producto |
| DELETE | `/api/v1/inventario/{idProducto}` | Eliminar inventario de un producto |
| PATCH | `/api/v1/inventario/{idProducto}/cantidad?cantidad=...` | Ajustar cantidad disponible |

## Reglas de negocio principales

- La cantidad disponible no puede ser negativa.
- No puede existir más de un registro de inventario para el mismo `idProducto`.
- El estado de stock se calcula automáticamente:
  - `0` → `AGOTADO`
  - `1` a `5` → `BAJO_STOCK`
  - `6` o más → `DISPONIBLE`
- Para consultar, actualizar, eliminar o ajustar cantidad, debe existir inventario para el producto.

## Comunicación con otros microservicios

Este microservicio no consume otros microservicios. Es consultado por `ms-ventas`.

```text
ms-ventas → GET http://localhost:8083/api/v1/inventario/{idProducto} → ms-inventario
```

`ms-ventas` usa esa consulta para validar stock antes de agregar productos al carrito.

## Manejo de errores

El `GlobalExceptionHandler` captura `RuntimeException` y devuelve HTTP 400 con el mensaje en texto plano.

Ejemplo:

```text
No existe inventario para el producto
```

## Pruebas

| Clase | Qué prueba |
|---|---|
| `InventarioServiceTest` | Lógica de listado, búsqueda, estados de stock, duplicados, actualización y errores |
| `InventarioControllerTest` | Endpoints del controller usando MockMvc y service simulado |
| `InventarioControllerITTest` | Flujo de integración usando controller, service, repository y H2 |
| `MsInventarioApplicationTests` | Carga de contexto y ejecución del main |

## Ejecución local

Crear base de datos:

```sql
CREATE DATABASE inventario_db;
```

Ejecutar microservicio:

```bash
./mvnw spring-boot:run
```

Ejecutar pruebas:

```bash
./mvnw clean test
```

Swagger:

```text
http://localhost:8083/doc/swagger-ui.html
```
