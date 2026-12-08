# order-service

Servicio backend para la gestión de pedidos, desarrollado con Java y Spring Boot. El proyecto busca implementar un modelo de dominio sólido, con reglas de negocio encapsuladas y una arquitectura preparada para incorporar persistencia y exposición de funcionalidades mediante una API REST.

## 1. Objetivo del proyecto

Desarrollar un servicio de gestión de pedidos que permita administrar el ciclo de vida de una orden, aplicar estrategias de descuentos y mantener las reglas de negocio dentro del dominio.

El desarrollo se realiza de forma incremental, priorizando la separación de responsabilidades, la validación de datos y la calidad del código.

## 2. Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.1.2 | Framework backend |
| Maven | Gestión de dependencias y construcción |
| Spring Data JPA | Persistencia de datos |
| Hibernate | ORM |
| PostgreSQL 16 | Base de datos |
| Flyway | Control de versiones del esquema de base de datos |
| Docker Compose | Entorno de base de datos |
| Springdoc OpenAPI | Documentación de API |
| JUnit 5 | Pruebas |
| Mockito | Pruebas con dobles de prueba |
| Testcontainers | Infraestructura para pruebas de integración |
| H2 | Base de datos para pruebas |

## 3. Arquitectura del proyecto

El proyecto sigue una organización por responsabilidades, separando el dominio de las futuras capas de aplicación, infraestructura y exposición web.

Estructura actual:

```text
src/
├── main/
│   ├── java/com/order/service/
│   │   ├── OrderserviceApplication.java
│   │   └── domain/
│   │       ├── exception/
│   │       │   ├── DomainException.java
│   │       │   ├── InvalidOrderException.java
│   │       │   └── InvalidStateTransitionException.java
│   │       ├── model/
│   │       │   ├── DiscountStrategy.java
│   │       │   ├── Money.java
│   │       │   ├── Order.java
│   │       │   ├── OrderId.java
│   │       │   ├── OrderItem.java
│   │       │   └── OrderStatus.java
│   │       └── pricing/
│   │           ├── BulkDiscount.java
│   │           ├── NoDiscount.java
│   │           └── PercentageDiscount.java
│   └── resources/
│       ├── application.properties
│       └── db/
│           └── migration/
│               └── V1__create_orders.sql
└── test/
    └── java/com/order/service/
        ├── domain/
        │   ├── exception/
        │   ├── model/
        │   └── pricing/
        └── OrderserviceApplicationTests.java
```

### Responsabilidades principales

- **domain.model:** contiene el modelo de dominio, los objetos de valor y las abstracciones de las reglas de negocio.
- **domain.pricing:** contiene las implementaciones concretas de las estrategias de descuentos.
- **domain.exception:** contiene las excepciones propias del dominio.
- **resources/db/migration:** contiene las migraciones SQL administradas por Flyway.

La interfaz `DiscountStrategy` permanece en `domain.model`, mientras que sus implementaciones concretas están en `domain.pricing`. Esta separación permite mantener la abstracción en el modelo y las implementaciones en un paquete específico.

## 4. Modelo de dominio

### Order

Es la raíz del agregado y representa un pedido.

Sus principales atributos son:

- `id`: identificador único del pedido (`OrderId`).
- `customerId`: identificador del cliente.
- `items`: productos incluidos en el pedido.
- `discount`: descuento calculado.
- `status`: estado actual del pedido.
- `createdAt`: fecha de creación.
- `updatedAt`: fecha de última actualización.

El pedido se crea mediante `Order.create()`, que valida sus datos, calcula el subtotal y aplica la estrategia de descuento recibida.

### OrderItem

Representa un producto dentro de un pedido. Contiene su identificador, nombre, cantidad y precio unitario.

Permite calcular el total de cada línea mediante `lineTotal()`.

### Money

Objeto de valor que representa una cantidad monetaria junto con su moneda.

Encapsula operaciones como suma, resta y multiplicación, además de validar las cantidades y evitar operaciones entre monedas diferentes.

Los importes se manejan con `BigDecimal` y se normalizan a dos decimales utilizando redondeo `HALF_UP`.

### OrderId

Objeto de valor que encapsula el identificador UUID de un pedido y permite generar nuevos identificadores.

### OrderStatus

Enum que representa los estados permitidos de un pedido:

- `CREATED`
- `PAID`
- `SHIPPED`
- `CANCELLED`

## 5. Reglas de negocio

Actualmente, el dominio contempla las siguientes reglas:

- Un pedido debe tener un cliente válido.
- Un pedido debe contener al menos un producto.
- Los productos deben tener identificadores y nombres válidos.
- La cantidad de cada producto debe ser mayor que cero.
- Los precios no pueden ser negativos.
- Las operaciones monetarias deben utilizar la misma moneda.
- El descuento no puede ser negativo ni superar el subtotal.
- Las transiciones de estado deben respetar el ciclo de vida permitido.
- Una transición inválida genera una excepción de dominio.

## 6. Estrategias de descuentos

El cálculo de descuentos utiliza el patrón Strategy mediante la interfaz `DiscountStrategy`.

Actualmente existen tres implementaciones:

| Estrategia | Comportamiento |
|---|---|
| `NoDiscount` | No aplica descuentos. |
| `PercentageDiscount` | Aplica un porcentaje sobre el subtotal. |
| `BulkDiscount` | Aplica un porcentaje al subtotal completo cuando la cantidad total de unidades alcanza el mínimo establecido. |

Las estrategias permiten agregar o modificar reglas de descuentos sin introducir esa lógica directamente en la entidad `Order`.

## 7. Ciclo de vida del pedido

Las transiciones de estado permitidas son:

```text
CREATED ──────> PAID ──────> SHIPPED
   │             │
   │             │
   ▼             ▼
CANCELLED     CANCELLED
```

Reglas:

- `CREATED` puede pasar a `PAID` o `CANCELLED`.
- `PAID` puede pasar a `SHIPPED` o `CANCELLED`.
- `SHIPPED` y `CANCELLED` son estados finales.

## 8. Base de datos

El proyecto utiliza PostgreSQL 16 y Flyway para administrar las migraciones del esquema.

La migración inicial `V1__create_orders.sql` define las siguientes tablas:

### orders

Almacena la información principal de cada pedido.

| Columna | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador del pedido |
| customer_id | VARCHAR(100) | Identificador del cliente |
| status | VARCHAR(20) | Estado del pedido |
| discount | NUMERIC(12,2) | Descuento aplicado |
| currency | CHAR(3) | Código de moneda |
| created_at | TIMESTAMPTZ | Fecha de creación |
| updated_at | TIMESTAMPTZ | Fecha de actualización |
| version | BIGINT | Columna preparada para control de versión |

### order_items

Almacena los productos asociados a cada pedido.

| Columna | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador del detalle |
| order_id | UUID | Referencia al pedido |
| product_id | VARCHAR(100) | Identificador del producto |
| product_name | VARCHAR(200) | Nombre del producto |
| quantity | INT | Cantidad |
| unit_price | NUMERIC(12,2) | Precio unitario |

La tabla `order_items` tiene una clave foránea hacia `orders` con eliminación en cascada.

También se han definido índices para facilitar consultas por estado y fecha de creación, cliente y pedido.

## 9. Requisitos previos

Para ejecutar el proyecto localmente se necesita:

- Java JDK 21.
- Docker Desktop con Docker Compose.
- Git.
- Maven Wrapper incluido en el repositorio.

## 10. Configuración del entorno

1. Clonar el repositorio:

```bash
git clone https://github.com/Meybe-1in/order-service.git
cd order-service
```

2. Crear el archivo `.env` a partir del ejemplo:

```bash
# Windows PowerShell
Copy-Item .env.example .env
```

3. Configurar las variables de entorno en `.env`:

```properties
DB_NAME=nombre_de_bd
DB_USER=nombre_del_user
DB_PASSWORD=TU_CONTRASEÑA_LOCAL
```

Utiliza valores propios para tu entorno local. No compartas ni subas el archivo `.env` al repositorio.

## 11. Ejecución del proyecto

### Iniciar PostgreSQL

Desde la raíz del proyecto:

```bash
docker compose up -d
```

Para comprobar el estado del contenedor:

```bash
docker compose ps
```

La base de datos se expone en el puerto `5434` del equipo local.

### Ejecutar la aplicación

Con PostgreSQL disponible, ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

Spring Boot utiliza la configuración de `application.properties` para conectarse a PostgreSQL y Flyway administra las migraciones habilitadas.

## 12. Pruebas

El proyecto utiliza JUnit 5 para verificar el comportamiento del dominio.

Actualmente existen pruebas para:

- Validaciones y operaciones de `Money`.
- Generación de `OrderId`.
- Validaciones de `OrderItem`.
- Transiciones de `OrderStatus`.
- Creación y comportamiento de `Order`.
- Excepciones del dominio.
- Estrategias de descuentos.

Para ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

Para ejecutar la verificación completa del proyecto:

```powershell
.\mvnw.cmd clean verify
```

## 13. Herramientas de IA para desarrollo

El proyecto utiliza [OpenCode](https://opencode.ai/) como herramienta de asistencia para tareas de desarrollo, generación de pruebas automatizadas y revisión de código.

### Instrucciones del proyecto

Las instrucciones para los agentes de IA están organizadas de la siguiente manera:

| Archivo | Responsabilidad |
|---|---|
| `AGENTS.md` | Define el contexto, la arquitectura, las reglas de negocio y las convenciones generales del proyecto. |
| `opencode.json` | Configura los permisos y las restricciones de OpenCode. |
| `.opencode/agents/qa.md` | Define el comportamiento y las responsabilidades del agente especializado en pruebas automatizadas. |

### Agente QA

El proyecto incluye un agente especializado en calidad de software que puede:

- Analizar las clases y sus responsabilidades.
- Determinar si corresponden pruebas unitarias, de integración o ambas.
- Diseñar y crear pruebas automatizadas.
- Revisar escenarios positivos, negativos y casos límite.
- Identificar posibles defectos sin modificar el código de producción.

Para utilizarlo:

1. Abre una terminal en la raíz del proyecto.
2. Ejecuta `opencode`.
3. Escribe `@` y selecciona `qa`.
4. Indica la clase que deseas analizar y las pruebas que necesitas.

El agente debe respetar las instrucciones de `AGENTS.md` y las restricciones definidas en su configuración.

**Restricciones del agente QA:**

- Solo puede modificar archivos dentro de `src/test`.
- No debe modificar código de producción.
- No debe agregar dependencias.
- No debe realizar operaciones Git.

La revisión final de los cambios y la ejecución de las pruebas siguen siendo responsabilidad del desarrollador.

## 14. Estado actual del proyecto

El desarrollo se encuentra en una etapa inicial de construcción del dominio.

**Implementado:**

- Configuración inicial del proyecto Spring Boot.
- Configuración de PostgreSQL mediante Docker Compose.
- Configuración de Flyway y migración inicial.
- Modelo de dominio para pedidos y productos.
- Objetos de valor para dinero e identificadores.
- Validaciones y excepciones de dominio.
- Transiciones de estado.
- Estrategias de descuentos.
- Pruebas automatizadas del dominio.

**Pendiente de implementación:**

- Capa de aplicación y servicios de casos de uso.
- Entidades y mapeos de persistencia.
- Repositorios y adaptadores de infraestructura.
- Controladores REST y DTOs.
- Manejo global de errores HTTP.
- Operaciones de consulta y gestión de pedidos mediante API.
- Pruebas de integración de persistencia y endpoints.

Las dependencias para algunas de estas funcionalidades ya están configuradas, pero su presencia en el proyecto no significa que esas funcionalidades estén implementadas.

## 15. Alcance de la primera fase

La primera fase está enfocada en construir el servicio de gestión de pedidos, establecer las reglas de negocio y preparar la infraestructura necesaria para incorporar persistencia y una API REST.

No forman parte del alcance actual funcionalidades como Kafka, Outbox, autenticación, despliegue en la nube o funcionalidades de inteligencia artificial dentro del servicio.

**Importante:** El agente QA solo debe modificar archivos dentro de `src/test`. No debe modificar código de producción, agregar dependencias ni realizar operaciones Git.