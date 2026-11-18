# CU025 – Evaluar a Candidato

| Campo | Valor |
|---|---|
| **Nro** | 025 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Evaluar a candidatos.

## Precondiciones

- Actor autenticado en el sistema.

## Postcondiciones

**Éxito:**

- Candidatos evaluados.

**Fracaso:**

- No se pueden evaluar candidatos.

## Flujo principal

1. El actor desea evaluar a candidatos y selecciona del menú la opción Evaluar Candidatos.

2. El sistema presenta la pantalla de Búsqueda de Candidatos con los siguientes filtros: Apellido, Nombre, Número de Candidato.

3. El actor completa el/los filtros y el sistema completa la grilla con los Candidatos que cumplan con los criterios de búsqueda.

4. El actor selecciona uno o más candidatos y presiona el botón Agregar.

5. El sistema agrega el/los candidatos en la grilla “Candidatos a evaluar”.

6. El actor presiona el botón “Siguiente”.

7. El sistema presenta la pantalla de Evaluación de Candidatos.

8. El actor selecciona la función o puesto en la cual desea evaluar a los candidatos seleccionados, mostrando el nombre de la función o puesto y el nombre de la empresa.

9. El sistema presenta a modo informativo la lista de competencias que tiene asociadas la función seleccionada, junto a la ponderación requerida en cada una de ellas.

10. El actor presiona el botón “Siguiente”.

11. El sistema presenta la lista de Candidatos a evaluar (Apellido, Nombre, Tipo documento, Nro documento, Clave de ingreso).

12. El actor presiona el botón Finalizar.

13. El sistema guarda la información ingresada y presenta un mensaje al usuario solicitando si desea exportar la lista de candidatos con sus claves a un archivo excel.

14. El actor selecciona que desea exportar los datos de candidatos con sus claves a un archivo excel.

15. El sistema presenta una pantalla donde el usuario selecciona en qué carpeta del sistema operativo desea guardar el archivo excel.

16. El actor selecciona la carpeta y presiona el botón Guardar.

17. El sistema guarda el archivo.

18. El caso de uso finaliza y retorna a la pantalla principal del aplicativo.

## Flujos alternativos

### 4.A. No se han seleccionado candidatos.

- **4.A.1** El sistema presenta un mensaje indicando que se debe seleccionar uno o más candidatos.
- **4.A.2** El sistema retorna al paso 4 del flujo principal.

### 5.A. El actor selecciona uno o más candidatos de la grilla “Candidatos a evaluar” y presiona el botón Quitar.

- **5.A.1** El sistema quita los candidatos de la grilla “Candidatos a Evaluar”.
- **5.A.2** El sistema retorna al paso 4 del flujo principal.

### 6.A. Existen uno o más candidatos que tienen cuestionarios activos o en proceso.

- **6.A.1** El sistema presenta un mensaje indicando quién/quiénes poseen cuestionarios activos o en proceso y que no pueden ser evaluados nuevamente.
- **6.A.2** El sistema retorna al paso 4 del flujo principal.

### 9.A. Alguna de las competencias que posee la función o puesto NO posee al menos un factor que cumpla las condiciones para ser evaluado.

- **9.A.1** El sistema muestra el/los nombres de las competencias que no pueden ser evaluadas.
- **9.A.2** El actor presiona Aceptar.
- **9.A.3** El caso de uso finaliza y vuelve a la pantalla principal.

### 10.A. El actor no selecciona ninguna Función.

- **10.A.1** El sistema presenta un mensaje indicando que se debe seleccionar una función.
- **10.A.2** El sistema retorna al paso 8 del flujo principal.

### 12.A. El actor presiona el botón Cancelar.

- **12.A.1** El sistema retorna a la pantalla principal.
- **12.A.2** El caso de uso finaliza.

### 14.A. El actor selecciona que no desea exportar los datos de candidatos con sus claves a un archivo excel.

- **14.A.1** El caso de uso finaliza.

### 16.A. El actor presiona el botón Cancelar.

- **16.A.1** El caso de uso continúa en el paso 14 del flujo principal.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- Las claves de ingreso se generarán aleatoriamente y deberán contener letras y dígitos. Además serán de longitud de 8 caracteres.
- El nombre del archivo excel a guardar se conformará de la siguiente manera: `aaaa-mm-dd-hh-mm-NombreFunción.xls`.
- Al momento de generarse la evaluación, se debe garantizar que los cuestionarios generados para los candidatos se basen en el mismo modelo (competencias, factores, preguntas, opciones de respuestas).
- Cuando se genera la evaluación, se deberán crear los cuestionarios en estado “activo” para cada candidato.

## Observaciones

_No posee._
