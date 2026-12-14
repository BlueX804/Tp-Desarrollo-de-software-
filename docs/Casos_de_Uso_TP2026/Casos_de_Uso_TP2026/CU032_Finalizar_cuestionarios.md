# CU032 – Finalizar cuestionarios

| Campo | Valor |
|---|---|
| **Nro** | 032 |
| **Versión** | 1.1 |
| **Actor** | Sistema |

## Objetivo

Actualizar la información y dar por finalizados aquellos cuestionarios cuyos plazos definidos para ser completados se han superado.

## Precondiciones

- Ninguna

## Postcondiciones

**Éxito:**

- Todos los cuestionarios que han superado los plazos para ser completados al momento de la ejecución, pasan al estado correspondiente.

**Fracaso:**

- Imposibilidad de actualizar los cuestionarios.

## Flujo principal

1. El actor en forma periódica desea actualizar los cuestionarios cuyos plazos para ser completados han vencido.

2. El sistema recupera aquellos cuestionarios en los cuales se superó el tiempo máximo para completar el cuestionario.

   El sistema actualiza los cuestionarios al estado “incompleto” y actualiza la hora y fecha del cambio de estado.

3. El sistema recupera todos los cuestionarios que han superado el tiempo máximo permitido para el estado activo.

   El sistema coloca los cuestionarios en estado “Sin Contestar” y actualiza la hora y fecha del cambio de estado.

4. El CU termina.

## Flujos alternativos

_No posee._

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- Se debe generar un registro de ejecución del proceso informando fecha y hora y acción (inicio o finalización de la ejecución).

## Observaciones

_No posee._
