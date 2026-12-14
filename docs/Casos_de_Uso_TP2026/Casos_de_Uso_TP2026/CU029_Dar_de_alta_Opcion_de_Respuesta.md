# CU029 – Dar de alta Opción de Respuesta

| Campo | Valor |
|---|---|
| **Nro** | 029 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Crear una nueva opción de respuesta.

## Precondiciones

- Actor autenticado en el sistema

## Postcondiciones

**Éxito:**

- Los datos de la nueva opción de respuesta quedan en el sistema.

**Fracaso:**

- La operación no se puede concretar.

## Flujo principal

1. El sistema presenta la pantalla de alta de Opción de Respuesta con los siguientes datos:
   - Nombre
   - Descripción
   - Lista de Opciones (orden de visualización, descripción)

   Además presenta un botón “Aceptar” y otro “Cancelar”.

2. El actor ingresa TODOS los datos y presiona el botón “Aceptar”.

3. El sistema registra la opción de respuesta y presenta un mensaje “La opción Nombre se ha creado correctamente ¿Desea cargar otra?”

4. El sistema muestra dos botones: “SI” y “NO”.

5. El actor elige “NO”.

6. El CU termina.

## Flujos alternativos

### 2.A. El actor NO ingresa TODOS los datos y presiona el botón “Aceptar”

- **2.A.1** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.
- **2.A.2** El sistema emite una suave alerta auditiva.
- **2.A.3** El CU vuelve al paso 2 del flujo principal.

### 2.B. El nombre ya existe.

- **2.B.1** El sistema avisa de tal situación.
- **2.B.2** El sistema emite una suave alerta auditiva.
- **2.B.3** El CU vuelve al paso 2 del flujo principal.

### 2.C. El Orden de visualización no es consecutivo.

- **2.C.1** El sistema avisa de tal situación.
- **2.C.2** El sistema emite una suave alerta auditiva.
- **2.C.3** El CU vuelve al paso 2 del flujo principal.

### 2.D. La descripción de opción está más de una vez en la Opción de Respuesta.

- **2.D.1** El sistema avisa de tal situación.
- **2.D.2** El sistema emite una suave alerta auditiva.
- **2.D.3** El CU vuelve al punto 2 del flujo principal.

### 5.A. El actor elige “SI”.

- **5.A.1** El CU vuelve al punto 1 del flujo principal.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- La combinación de teclas `<Shift><Tab>` retrocederá un campo.
- El click y la tecla `<Enter>` tendrá el mismo efecto sobre un botón.
- No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.

## Observaciones

_No posee._
