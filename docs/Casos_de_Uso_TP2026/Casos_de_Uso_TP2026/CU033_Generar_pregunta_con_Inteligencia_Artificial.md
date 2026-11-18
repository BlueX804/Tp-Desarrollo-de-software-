# CU033 – Generar pregunta con Inteligencia Artificial

| Campo | Valor |
|---|---|
| **Nro** | 033 |
| **Versión** | 1.0 |
| **Actor** | Consultor |

## Objetivo

Crear una nueva pregunta utilizando IA.

## Precondiciones

- Actor autenticado en el sistema.
- El Consultor presionó el botón “Generar con IA”.

## Postcondiciones

**Éxito:**

- Se crea una nueva pregunta usando IA.

**Fracaso:**

- La operación no se puede concretar.

## Flujo principal

1. El sistema presenta una ventana emergente con los siguientes datos:
   - Competencia (Selección)
   - Factor (Selección)

   Además presenta un botón “Generar pregunta” y otro “Cancelar”.

2. El actor ingresa TODOS los datos y presiona el botón “Generar pregunta”.

3. Se invoca un servicio externo de IA pasando los parámetros cargados: competencia, factor, descripción y opciones de respuesta.

4. Se cargan automáticamente (según lo respondido por el servicio) los datos faltantes:
   - Nombre de Pregunta
   - Pregunta
   - Descripción (Opcional)
   - Opción de Respuesta (Selección)

5. Se vuelve al paso 2 del Flujo Principal del CU021.

## Flujos alternativos

### 2.A. El actor NO ingresa TODOS los datos y presiona el botón “Generar pregunta”

- **2.A.1** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.
- **2.A.2** El sistema emite una suave alerta auditiva.
- **2.A.3** El CU vuelve al paso 2 del flujo principal.

### 4.A. No se puede conectar con el servicio.

- **4.A.1** Se muestra un mensaje emergente “Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde”.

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
