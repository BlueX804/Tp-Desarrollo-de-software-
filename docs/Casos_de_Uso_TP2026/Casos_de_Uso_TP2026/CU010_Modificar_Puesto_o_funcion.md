# CU010 – Modificar Puesto o función

| Campo | Valor |
|---|---|
| **Nro** | 010 |
| **Versión** | 1.1 |
| **Actor** | Consultor |

## Objetivo

Modificar datos de un puesto.

## Precondiciones

- Actor autenticado en el sistema.
- El puesto ya existe en el sistema.

## Postcondiciones

**Éxito:**

- Los datos de un puesto quedan modificados en el sistema.

**Fracaso:**

- Los datos de un puesto quedan como estaban en el sistema.

## Flujo principal

1. El actor desea modificar los datos de un puesto. El sistema presenta la pantalla con los datos del puesto que se desea modificar:
   - Código (no editable)
   - Nombre del Puesto
   - Descripción
   - Empresa
   - Características del Puesto

   Además presenta un botón “Aceptar” y otro “Cancelar”.

2. El actor modifica los datos que desea cambiar y presiona el botón “Aceptar”.

3. El sistema actualiza el puesto y presenta el mensaje “La operación ha culminado con éxito”.

4. El CU termina.

## Flujos alternativos

### 2.A. El actor blanquea uno o más datos y presiona el botón “Aceptar”

- **2.A.1** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.
- **2.A.2** El sistema emite una suave alerta auditiva.
- **2.A.3** El CU vuelve al paso 2 del flujo principal.

### 2.B. El Nombre ya existe.

- **2.B.1** El sistema avisa de tal situación.
- **2.B.2** El sistema emite una suave alerta auditiva.
- **2.B.3** El CU va al punto 2 del flujo principal con foco en el campo Nombre.

### 2.C. Se desean agregar/quitar funciones al puesto y ya existen cuestionarios generados para el mismo.

- **2.C.1** El sistema avisa de tal situación.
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

- Cada competencia puede existir una sola vez para cada puesto.
- Las ponderaciones son valores entre 0 y 10.
