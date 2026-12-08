# order-service


## Herramientas de IA para desarrollo

El proyecto utiliza [OpenCode](https://opencode.ai/) como herramienta de asistencia para tareas de desarrollo y revisión de código.

### Instrucciones del proyecto

Las instrucciones para los agentes de IA están organizadas de la siguiente manera:

| Archivo | Responsabilidad |
|---|---|
| `AGENTS.md` | Contexto, arquitectura, reglas de negocio y convenciones generales del proyecto. |
| `opencode.json` | Configuración de permisos y restricciones de OpenCode. |
| `.opencode/agents/qa.md` | Definición del agente especializado en pruebas automatizadas. |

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

**Importante:** El agente QA solo debe modificar archivos dentro de `src/test`. No debe modificar código de producción, agregar dependencias ni realizar operaciones Git.