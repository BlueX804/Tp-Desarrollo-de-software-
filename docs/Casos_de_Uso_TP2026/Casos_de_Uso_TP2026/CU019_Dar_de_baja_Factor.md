# CU019 – Dar de baja Factor

| Campo | Valor |
|---|---|
| **Nro** | 019 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Eliminar un factor.

## Precondiciones

- Actor autenticado en el sistema.
- El factor ya existe en el sistema.

## Postcondiciones

**Éxito:**

- Los datos del factor son eliminados del sistema.

**Fracaso:**

- Los datos del factor quedan como estaban en el sistema.

## Flujo principal

1. El actor desea eliminar un factor del sistema y presiona el botón Eliminar.

2. El sistema presenta el mensaje “Los datos del factor Nombre Factor y sus preguntas serán eliminados del sistema” y dos botones: “ELIMINAR” y “CANCELAR”.

3. El actor presiona la tecla “ELIMINAR”. El sistema elimina lógicamente el factor y presenta el cartel: “Los datos del factor Nombre Factor han sido eliminados del sistema.”

4. El actor presiona cualquier tecla.

5. El CU termina.

## Flujos alternativos

### 3.A. El actor presiona la tecla “CANCELAR”.

- **3.A.1** El CU termina.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- Se debe generar un registro de auditoría indicando el usuario que eliminó el factor y fecha y hora de dicha eliminación.
- Cuando se elimina un factor, se eliminan lógicamente todas las preguntas asociadas al mismo, y se genera un registro de auditoría por cada pregunta eliminada, indicando el usuario que eliminó la pregunta y fecha y hora de dicha eliminación.

## Observaciones

_No posee._
