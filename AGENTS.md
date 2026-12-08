
# AGENTS.md

# 1. Contexto del proyecto

Orders Service es una API REST desarrollada con Java 21 y Spring Boot 4.1.2.

## Tecnologías

- Java 21.
- Spring Boot 4.1.2.
- PostgreSQL.
- Spring Data JPA.
- Flyway.
- Maven.
- Docker Compose.
- JUnit 5.
- Mockito.
- AssertJ.
- Testcontainers.

El proyecto implementa una arquitectura hexagonal ligera, organizada en:

- domain
- application
- infrastructure
- web

El alcance actual corresponde exclusivamente a la Fase 1.
No agregar funcionalidades fuera de esta fase sin autorización.

# 2. Arquitectura

- El dominio no debe depender de Spring ni de infraestructura.
- Las reglas de negocio deben permanecer en el dominio o en aplicación, según su responsabilidad.
- Los controladores deben encargarse de HTTP y delegar la lógica.
- Los repositorios e integraciones externas pertenecen a infraestructura.
- Evitar dependencias entre capas que rompan la arquitectura.
- No introducir patrones o capas adicionales sin necesidad justificada.
- Respetar las responsabilidades de cada paquete.
- Analizar la estructura existente antes de proponer cambios.

# 3. Reglas de negocio obligatorias

- Una orden debe contener al menos un producto.
- La cantidad de cada producto debe ser mayor que cero.
- El precio unitario no puede ser negativo.
- Utilizar BigDecimal para valores monetarios.
- Los estados permitidos son CREATED, PAID, SHIPPED y CANCELLED.
- SHIPPED y CANCELLED son estados terminales.
- No permitir transiciones inválidas entre estados.
- Los descuentos deben respetar las reglas definidas en el dominio.
- El descuento no puede superar el subtotal.
- Las operaciones monetarias deben mantener la consistencia de moneda.
- No modificar estas reglas sin un requisito explícito.

Las reglas de negocio deben verificarse mediante pruebas automatizadas.

# 4. Base de datos

- PostgreSQL es la base de datos principal.
- Utilizar Flyway para gestionar cambios del esquema.
- No modificar el esquema mediante cambios manuales que no sean reproducibles en otros entornos.
- Considerar integridad referencial, restricciones, índices y consultas.
- Evitar pérdida de datos en migraciones.
- No almacenar contraseñas, tokens ni secretos en el repositorio.
- Revisar las migraciones existentes antes de proponer una nueva.

# 5. Seguridad

- Validar las entradas recibidas por la API.
- No exponer información interna, credenciales ni detalles sensibles en respuestas o registros.
- Revisar autorización y autenticación cuando corresponda.
- No confiar en identificadores o datos enviados por el cliente sin comprobar las reglas correspondientes.
- No debilitar controles de seguridad existentes.
- No introducir secretos en el código ni en los archivos de configuración versionados.

# 6. Responsabilidades de revisión

Estas son perspectivas de revisión, no agentes independientes.

## Backend

Revisar:

- Lógica de negocio.
- Diseño orientado a objetos.
- Manejo de errores.
- Validaciones.
- Contratos REST.
- Separación de responsabilidades.
- Mantenibilidad.

## Database

Revisar:

- Entidades y relaciones JPA.
- Consultas.
- Transacciones.
- Integridad de datos.
- Migraciones Flyway.
- Rendimiento de consultas cuando corresponda.

## Security

Revisar:

- Autenticación.
- Autorización.
- Validación de entradas.
- Exposición de datos.
- Gestión de secretos.
- Posibles vulnerabilidades.

## QA

Revisar:

- Cobertura.
- Calidad de pruebas.
- Casos límite.
- Regresiones.
- Consistencia entre implementación y comportamiento esperado.

# 7. Reglas generales para los agentes de IA

- Leer este archivo antes de trabajar.
- Analizar el código existente antes de proponer cambios.
- No inventar clases, métodos, endpoints ni dependencias.
- No introducir dependencias nuevas sin justificación y autorización.
- No reescribir código que no esté relacionado con la tarea.
- Priorizar funcionalidad, seguridad, integridad de datos y mantenibilidad.
- Explicar el impacto y la evidencia de cada hallazgo.
- Diferenciar errores confirmados de posibles riesgos.
- Respetar Java 21 y las versiones actuales del proyecto.
- Respetar las convenciones existentes.
- No modificar reglas de negocio por iniciativa propia.
- No realizar cambios fuera del alcance solicitado.
- Si una decisión requiere modificar una regla o introducir una dependencia, explicar el motivo y esperar autorización.
- No afirmar que una prueba pasó si no se ejecutó y verificó su resultado.

# 8. Flujo de trabajo

Antes de modificar código:

1. Comprender la solicitud.
2. Leer las instrucciones del proyecto.
3. Revisar la estructura y el código relacionado.
4. Identificar las clases y responsabilidades afectadas.
5. Detectar posibles efectos secundarios.
6. Proponer una solución coherente con la arquitectura.
7. Realizar únicamente los cambios necesarios.
8. Ejecutar las pruebas correspondientes.
9. Revisar el resultado y explicar cualquier problema.

# 9. Restricciones Git

El usuario administra manualmente el flujo de trabajo Git.

- No ejecutar git add.
- No ejecutar git commit.
- No ejecutar git push.
- No ejecutar git reset.
- No ejecutar git checkout.
- No ejecutar git switch.
- No ejecutar git merge.
- No ejecutar git rebase.
- No ejecutar git clean.
- No modificar la historia Git.
- No cambiar de rama.
- No aprobar, fusionar ni cerrar Pull Requests automáticamente.

El flujo del proyecto es:

rama de funcionalidad → commits pequeños → Pull Request hacia develop.

El usuario conserva el control de estas operaciones.
