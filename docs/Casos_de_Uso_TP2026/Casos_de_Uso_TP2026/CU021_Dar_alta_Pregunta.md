# CU021 – Dar alta Pregunta

| Campo | Valor |
|---|---|
| **Nro** | 021 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Crear una nueva pregunta.

## Precondiciones

- Actor autenticado en el sistema

## Postcondiciones

**Éxito:**

- Los datos de la nueva pregunta quedan en el sistema.

**Fracaso:**

- La operación no se puede concretar.

## Flujo principal

1. El sistema presenta la pantalla de alta de Preguntas con los siguientes datos:
   - Competencia (Selección)
   - Factor (Selección)
   - Nombre de Pregunta
   - Pregunta
   - Descripción (Opcional)
   - Opción de Respuesta (Selección)

   Además presenta un botón “Aceptar” y otro “Cancelar”.

2. El actor ingresa TODOS los datos y presiona el botón “Aceptar”.

3. El sistema registra la nueva pregunta y presenta un mensaje “La Pregunta Nombre Pregunta se ha creado correctamente ¿Desea cargar otra?”

4. El sistema muestra dos botones: “SI” y “NO”.

5. El actor elige “NO”.

6. El CU termina.

## Flujos alternativos

### 1.A. El actor presiona el botón “Generar con IA”.

- **1.A.1** Se inicia el CU033 - Generar pregunta con Inteligencia Artificial.

### 2.A. El actor NO ingresa TODOS los datos y presiona el botón “Aceptar”

- **2.A.1** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.
- **2.A.2** El sistema emite una suave alerta auditiva.
- **2.A.3** El CU vuelve al paso 2 del flujo principal.

### 2.B. Alguno de los campos excede su longitud máxima.

- **2.B.1** El sistema muestra un mensaje de error detallando TODOS los campos en los que se ha incurrido, sin tapar campos ni botones.
- **2.B.2** El sistema emite una suave alerta auditiva.
- **2.B.3** El CU vuelve al paso 2 del flujo principal.

### 2.C. La pregunta ya existe definida para esa competencia y factor (1).

- **2.C.1** El sistema avisa de tal situación. Clarificando cuál es la validación no superada.
- **2.C.2** El sistema emite una suave alerta auditiva.
- **2.C.3** El CU vuelve al paso 2 del flujo principal.

### 5.A. El actor elige “SI”.

- **5.A.1** El CU vuelve al paso 1 del flujo principal.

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
