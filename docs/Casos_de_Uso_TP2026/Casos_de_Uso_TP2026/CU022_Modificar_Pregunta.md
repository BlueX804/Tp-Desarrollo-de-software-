# CU022 – Modificar Pregunta

| Campo | Valor |
|---|---|
| **Nro** | 022 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Modificar datos de una pregunta.

## Precondiciones

- Actor autenticado en el sistema.
- La pregunta ya existe en el sistema.

## Postcondiciones

**Éxito:**

- Los datos de una pregunta quedan modificados en el sistema.

**Fracaso:**

- Los datos de una pregunta quedan como estaban en el sistema.

## Flujo principal

1. El actor desea modificar los datos de una pregunta. El sistema presenta la pantalla con los datos de la pregunta que se desea modificar:
   - Competencia (Sólo Lectura)
   - Factor (Sólo Lectura)
   - Nombre de Pregunta
   - Pregunta
   - Descripción (Opcional)
   - Opción de Respuesta (Selección)

   Además presenta un botón “Aceptar” y otro “Cancelar”.

2. El actor modifica los datos que desea cambiar y presiona el botón “Aceptar”.

3. El sistema actualiza la pregunta y presenta un mensaje “La operación ha culminado con éxito”.

4. El CU termina.

## Flujos alternativos

### 2.A. El actor blanquea uno o más datos y presiona el botón “Aceptar”

- **2.A.1** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.
- **2.A.2** El sistema emite una suave alerta auditiva.
- **2.A.3** El CU vuelve al punto 2 del flujo principal.

### 2.B. Alguno de los campos excede su longitud máxima.

- **2.B.1** El sistema muestra un mensaje de error detallando TODOS los campos en los que se ha incurrido, sin tapar campos ni botones.
- **2.B.2** El sistema emite una suave alerta auditiva.
- **2.B.3** El CU vuelve al punto 2 del flujo principal.

### 2.C. La pregunta ya existe definida para esa competencia y factor (1).

- **2.C.1** El sistema avisa de tal situación. Clarificando cuál es la validación no superada.
- **2.C.2** El sistema emite una suave alerta auditiva.
- **2.C.3** El CU va al punto 2 del flujo principal con foco en el campo Nombre.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- La combinación de teclas `<Shift><Tab>` retrocederá un campo.
- El click y la tecla `<Enter>` tendrá el mismo efecto sobre un botón.
- No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.

## Observaciones

- (1) La validación de existencia se realiza tanto en lo que respecta al nombre de la pregunta como de la pregunta en cuestión.
- Las ponderaciones de las opciones de respuesta deben sumar 10 puntos y son siempre 0 o positivas.
- Cuando se selecciona una Competencia, el sistema carga todos los Factores correspondientes a la Competencia.
- Al momento de seleccionar la Opción de Respuesta, se deberá mostrar la grilla de Opciones con 3 columnas: Orden (solo lectura), Descripción (sólo lectura) y Ponderación (editable), ordenada por orden.
