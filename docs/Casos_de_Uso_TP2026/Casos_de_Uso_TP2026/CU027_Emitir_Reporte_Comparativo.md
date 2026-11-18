# CU027 – Emitir Reporte Comparativo

| Campo | Valor |
|---|---|
| **Nro** | 027 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Emitir un reporte comparativo entre lo solicitado para una función y lo obtenido por un candidato.

## Precondiciones

- Actor autenticado en el sistema.
- Candidatos con cuestionario completos.

## Postcondiciones

**Éxito:**

- Reporte comparativo generado.

**Fracaso:**

- Imposibilidad de generar el reporte comparativo.

## Flujo principal

1. El actor desea obtener un reporte comparativo de un candidato para una función o puesto.

2. El sistema presenta la pantalla de Búsqueda de Funciones con los siguientes filtros: Nombre de Función, Empresa.

3. El actor completa el/los filtros y el sistema completa la grilla con las funciones que cumplan con los criterios de búsqueda.

4. El actor selecciona una función.

5. El sistema presenta la lista de candidatos que han sido evaluados en la función seleccionada. Se muestra apellido, nombre, tipo de documento, documento, nro candidato, fecha de finalización del cuestionario.

6. El actor selecciona un candidato de la lista y presiona el botón “Comparar”.

7. El sistema presenta una grilla y un gráfico comparando los valores requeridos para cada competencia de la función o puesto vs los valores obtenidos por el candidato en cada competencia.

8. El actor presiona el botón Imprimir y el sistema imprime un reporte con el gráfico y la tabla de valores.

9. El CU termina.

## Flujos alternativos

### 6.A. El actor no ha seleccionado un candidato de la lista.

- **6.A.1** El sistema presenta un mensaje indicando que al menos se debe seleccionar un candidato.
- **6.A.2** El sistema retorna al paso 5 del flujo principal.

### 6.B. El actor presiona el botón Cancelar.

- **6.B.1** El caso de uso finaliza.

### 8.A. El actor presiona el botón Cancelar.

- **8.A.1** El sistema retorna al paso 5 del flujo principal.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

_No posee._

## Observaciones

- Se considera que un candidato ha sido evaluado en una función cuando el estado del cuestionario es “Completo”.
