# CU024 — Gestionar opciones de respuesta

| Campo | Valor |
|---|---|
| **N.º** | 024 |
| **Versión** | 1.2 |
| **Actor** | Consultor |

## Objetivo

Listar las opciones asociadas a una pregunta y permitir su alta, modificación o baja.

## Precondiciones

- El consultor inició sesión.
- La pregunta existe y está activa.

## Postcondiciones

- **Éxito:** las opciones quedan actualizadas según la operación confirmada.
- **Fracaso:** no se aplican cambios y se informa el motivo.

## Flujo principal

1. El consultor abre **Opciones de respuesta** desde el menú o desde la gestión de preguntas.
2. El sistema solicita seleccionar una pregunta activa.
3. El consultor selecciona la pregunta.
4. El sistema presenta sus opciones en orden de visualización, con texto y ponderación, y permite ordenar la lista ascendente o descendentemente.
5. El consultor selecciona una opción o elige **Agregar opción**.
6. El caso de uso finaliza.

## Flujos alternativos

### 5.A. El consultor elige «Agregar opción»

1. El sistema ejecuta **CU029 — Dar de alta opción de respuesta**.
2. El consultor informa orden, texto y ponderación.
3. El sistema valida que el orden sea único dentro de la pregunta y que la suma de ponderaciones no supere 10.
4. El sistema guarda la opción mediante el gestor de alta y el DAO, y actualiza la lista.

### 5.B. El consultor elige «Modificar opción»

1. El sistema ejecuta **CU030 — Modificar opción de respuesta**.
2. El consultor modifica orden, texto o ponderación.
3. El sistema valida los datos y actualiza la opción seleccionada.
4. El sistema actualiza la lista.

### 5.C. El consultor elige «Dar de baja»

1. El sistema ejecuta **CU031 — Dar de baja una opción de respuesta**.
2. El sistema solicita confirmar la operación.
3. Tras la confirmación, elimina la opción seleccionada y actualiza la lista.

### 3.A. La pregunta no está disponible

El sistema informa que la pregunta no existe o está dada de baja y vuelve al selector.

## Relaciones

- **Extiende:** CU029, CU030 y CU031 según la acción seleccionada.
- **Incluye:** no posee.

## Requerimientos especiales

- Las opciones pertenecen a una pregunta (Pregunta 1 — 2..* Opción en el modelo de dominio).
- El alta construye la opción con Builder antes de persistirla a través del DAO.
- El acceso a datos se abstrae tras un DAO; los objetos de entrada y salida se transportan mediante DTO.
- El orden de visualización debe ser un entero positivo y no puede repetirse dentro de la pregunta.
- El texto es obligatorio y admite hasta 500 caracteres.
- Cada ponderación debe estar entre 0 y 10; la suma de las opciones de una pregunta no puede superar 10.

## Observaciones

- **Salir** vuelve a la gestión de preguntas sin guardar cambios pendientes.
- CU029, CU030 y CU031 mantienen sus propios flujos detallados.
