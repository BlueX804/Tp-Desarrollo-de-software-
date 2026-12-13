# CU020 — Gestionar preguntas

| Campo | Valor |
|---|---|
| **N.º** | 020 |
| **Versión** | 1.2 |
| **Actor** | Consultor |

## Objetivo

Consultar preguntas y seleccionar una para modificarla o darla de baja, o iniciar el alta de una pregunta.

## Precondiciones

- El consultor inició sesión.
- Existe al menos una competencia y un factor activo para asociar a una pregunta nueva.

## Postcondiciones

- **Éxito:** se muestran las preguntas coincidentes o se completa el CU021, CU022 o CU023 invocado.
- **Fracaso:** no se modifica información y se informa el motivo.

## Flujo principal

1. El consultor abre **Preguntas** desde el menú.
2. El sistema presenta los filtros **Competencia**, **Factor** y **Nombre de pregunta**.
3. El consultor informa uno o más filtros y selecciona **Buscar**. Si no informa filtros, el sistema lista todas las preguntas activas.
4. El sistema muestra las preguntas coincidentes con competencia, factor y nombre.
5. El consultor selecciona una pregunta.
6. El sistema habilita las acciones **Modificar** y **Dar de baja**.
7. El caso de uso finaliza.

## Flujos alternativos

### 3.A. El consultor selecciona «Nueva pregunta»

1. El sistema ejecuta **CU021 — Dar de alta pregunta**.
2. Al completarse el alta, actualiza la lista.
3. El flujo continúa en el paso 3.

### 6.A. El consultor selecciona «Modificar»

1. El sistema ejecuta **CU022 — Modificar pregunta** para la pregunta seleccionada.
2. Al completarse la modificación, actualiza la lista.
3. El flujo continúa en el paso 4.

### 6.B. El consultor selecciona «Dar de baja»

1. El sistema ejecuta **CU023 — Dar de baja una pregunta** para la pregunta seleccionada.
2. Al confirmarse la baja, actualiza la lista y continúa en el paso 4.

### 3.B. No hay coincidencias

El sistema informa que no se encontraron preguntas y conserva los filtros para que puedan ajustarse.

## Relaciones

- **Extiende:** CU021, CU022 y CU023, cuando se selecciona la acción correspondiente.
- **Incluye:** no posee.

## Requerimientos especiales

- Los filtros de texto usan coincidencia parcial, sin distinguir mayúsculas y minúsculas.
- Sin filtros, se listan solo preguntas activas.

## Observaciones

- En cualquier pantalla del flujo, **Salir** descarta los cambios no guardados.
