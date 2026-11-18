# CU008 – Gestionar Puestos o funciones

| Campo | Valor |
|---|---|
| **Nro** | 008 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Este caso de uso permite realizar la Gestión de Puestos o funciones, buscando los mismos para modificarlos o eliminarlos o bien creando nuevos puestos.

## Precondiciones

- Actor autenticado en el sistema

## Postcondiciones

**Éxito:**

- Los datos de los puestos quedan en el estado deseado.

**Fracaso:**

- La operación no se puede concretar.

## Flujo principal

1. El actor desea gestionar los datos de los puestos y selecciona del menú la opción Puestos.

2. El sistema presenta la pantalla en blanco para cargar datos de puestos que sirvan como criterios de búsqueda:
   - Código
   - Nombre del Puesto
   - Empresa

3. El actor ingresa datos en al menos uno de los criterios de búsqueda y presiona el botón Buscar.

4. El sistema presenta una lista de los puestos que coinciden con los criterios de búsqueda ingresados. Esta lista contiene:
   - Código
   - Nombre del puesto
   - Empresa

5. El actor selecciona un puesto de la lista.

6. El caso de uso termina.

## Flujos alternativos

### 3.A. El actor presiona el botón Nuevo sin haber buscado ningún puesto.

- **3.A.1** El sistema invoca al caso de uso “CU009 - Dar de alta Puesto o función”.
- **3.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal.

### 5.A. El actor presiona el botón Modificar.

- **5.A.1** El sistema invoca al caso de uso “CU010 – Modificar Puesto o función”.
- **5.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal.

### 5.B. El actor presiona el botón Eliminar.

- **5.B.1** El sistema invoca al caso de uso “CU011 – Dar de Baja Puesto o función”.
- **5.B.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

| CU | Condición |
|---|---|
| CU009 – Dar de alta Puesto o función | El actor presiona el botón Nuevo. |
| CU010 – Modificar Puesto o función | El actor presiona el botón Modificar. |
| CU011 – Dar de baja Puesto o función | El actor presiona el botón Eliminar. |

## Requerimientos especiales

- El criterio de búsqueda es “contiene”.

## Observaciones

- En cualquier flujo del caso de uso el actor puede presionar el botón Salir sin guardar los cambios realizados.
