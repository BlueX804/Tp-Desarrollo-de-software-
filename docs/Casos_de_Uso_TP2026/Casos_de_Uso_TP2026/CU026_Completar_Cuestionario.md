# CU026 – Completar Cuestionario

| Campo | Valor |
|---|---|
| **Nro** | 026 |
| **Versión** | 1.1 |
| **Actor** | Candidato |

## Objetivo

Realizar o completar el cuestionario creado para un candidato en un puesto dado.

## Precondiciones

- Actor autenticado en el sistema.
- Cuestionario existente para el candidato en estado activo o en proceso.
- No se haya superado la cantidad máxima de accesos permitidos al usuario. Si es así el sistema deberá presentar un mensaje indicando la situación y colocar al cuestionario en estado “incompleto”.

## Postcondiciones

**Éxito:**

- El cuestionario ha sido respondido.

**Fracaso:**

- Imposibilidad de concluir la realización del cuestionario.

## Flujo principal

1. El cuestionario se encuentra en el estado activo. El sistema presenta la pantalla “Cuestionario – Instrucciones”.

   Además presenta un botón “Aceptar” y otro “Cancelar”.

2. El actor lee las instrucciones y presiona el botón Aceptar.

3. El sistema recupera el cuestionario y recupera las competencias que serán evaluadas. Por cada competencia recupera los factores asociados a las mismas y por cada factor (que disponga de al menos 2 preguntas), recupera las preguntas, con sus respectivas opciones de respuestas.

   El sistema asocia al cuestionario las preguntas (elegidas al azar) que serán utilizadas en el mismo (1).

   El sistema guarda el cuestionario que completará el usuario en la base de datos a fin de que si vuelve a ingresar el mismo pueda ser presentado de forma idéntica. Se registra en el cuestionario el día y hora de comienzo del mismo.

   El sistema actualiza el estado del cuestionario a “En Proceso”.

4. El sistema presenta la pantalla de Cuestionario (wizard), posicionándose en el bloque (paso del wizard) que aún no ha sido respondido.

5. El actor contesta todas las preguntas que se le presentan en pantalla y presiona el botón Siguiente (o Finalizar si es el último paso).

6. El sistema valida que el actor haya respondido a todas las preguntas del bloque.

7. El sistema guarda el bloque del cuestionario contestado en la base de datos.

8. Es el último paso del wizard. El sistema guarda los resultados del cuestionario (3).

   El sistema presenta un mensaje indicando que el Cuestionario ha sido completado con éxito.

   El sistema cambia el estado del cuestionario, pasándolo a “Completo”.

9. El CU termina.

## Flujos alternativos

### 1.A. El usuario superó el tiempo máximo para completar el cuestionario (2).

- **1.A.1** El sistema coloca al cuestionario en estado “incompleto” y actualiza la hora y fecha en que fue puesto como incompleto.
- **1.A.2** El sistema avisa de tal situación.
- **1.A.3** El sistema emite una suave alerta auditiva.
- **1.A.4** El CU finaliza.

### 1.B. El cuestionario superó el tiempo máximo permitido para el estado activo.

- **1.B.1** El sistema coloca al cuestionario en estado “Sin Contestar” y actualiza la hora y fecha en que fue puesto en ese estado.
- **1.B.2** El sistema avisa de tal situación.
- **1.B.3** El sistema emite una suave alerta auditiva.
- **1.B.4** El CU finaliza.

### 1.C. El actor ya había ingresado a completar el cuestionario previamente.

- **1.C.1** El sistema recupera de la base de datos el cuestionario que está en proceso de llenado por parte del usuario y se posiciona en el bloque que aún no ha sido respondido.
- **1.C.2** El CU continúa por el paso 5.

### 2.A. El actor presiona el botón Cancelar.

- **2.A.1** El CU termina.

### 6.A. El actor no respondió a todas las preguntas.

- **6.A.1** El sistema muestra un mensaje de error indicando qué preguntas no han sido respondidas.
- **6.A.2** El sistema emite una suave alerta auditiva.
- **6.A.3** El CU vuelve al punto 5 manteniendo el bloque y las preguntas que ya se habían respondido.

### 8.A. Existen más bloques de preguntas.

- **8.A.1** El sistema presenta la siguiente pantalla del wizard con un nuevo bloque de preguntas a contestar.
- **8.A.2** El CU continúa en el paso 5.

## Asociaciones de inclusión

- No posee

## Asociaciones de extensión

_No posee._

## Requerimientos especiales

- La combinación de teclas `<Shift><Tab>` retrocederá un campo.
- El click y la tecla `<Enter>` tendrá el mismo efecto sobre un botón.
- No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.

## Observaciones

- (1) Cabe remarcar que cada cuestionario no tendrá las mismas preguntas, sino que aleatoriamente se tomarán 2 preguntas por factor de cada competencia a evaluar. Si la competencia a evaluar no posee definidos factores con al menos 2 preguntas, dicha competencia no podrá ser evaluada. Las preguntas en cada cuestionario se mostrarán en forma aleatoria, mezclando preguntas de los diferentes factores de las diferentes competencias. Con estas consideraciones el sistema ordena las preguntas y las agrupa en bloques (tomando el parámetro de cantidad de preguntas por cada paso).
- (2) El tiempo máximo se mide de la siguiente manera: se toma la fecha y hora actual y se le resta la fecha y hora de la primera vez que ingresó a realizar el cuestionario; si este resultado es menor o igual que el tiempo máximo que tiene definido el cuestionario puede ingresar a realizarlo.
- (3) Algoritmo para el cálculo del puntaje de los factores y competencias:
  
  ```
  Por cada competencia {
      Por cada factor de la competencia {
          Sumar todas las ponderaciones de las opciones de respuestas
          seleccionadas para las preguntas de dicho factor existentes en
          el cuestionario del candidato.
          Almacenar dicha suma dividido 2 como total del factor, en el factor.
      }
      Sumar todos los totales de los factores y dividirlo por la cantidad de
      factores evaluados para la competencia y guardarlos como total de la
      competencia.
  }
  ```
- Las instrucciones del Cuestionario y los parámetros se toman de un repositorio de configuraciones del sistema.
