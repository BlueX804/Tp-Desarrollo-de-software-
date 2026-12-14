# Contrato de la API

Swagger se genera solo desde el código (springdoc): `http://localhost:8080/swagger-ui.html`.
Este archivo fija sólo las convenciones comunes; cada integrante agrega abajo los
endpoints de sus CUs (método + URL + DTO) apenas los defina.

## Convenciones

- Prefijo `/api`, recursos en plural y minúscula: `/api/puestos`, `/api/puestos/{id}`.
- `GET` consulta · `POST` alta · `PUT` modificación · `DELETE` baja (lógica).
- Filtros por query string: `GET /api/preguntas?idCompetencia=1&nombre=lider`.
- JSON en camelCase. Fechas en ISO-8601: `2026-11-18`, `2026-11-18T10:30:00`.
- Los DTOs son los del diagrama de clases (`AltaPuestoDTO`, `PreguntaResumenDTO`, ...).
- Autenticación: Spring Security con sesión (cookie `JSESSIONID`).
  - `POST /api/auth/login` con `{ "usuario": "ADMIN", "contrasenia": "admin123" }` → 200 `{ "usuario": "ADMIN" }` o 401.
  - `GET /api/auth/yo` → usuario logueado · `POST /api/auth/logout` → 204.
  - Todo `/api/**` requiere rol CONSULTOR; sin sesión responde 401.
  - El frontend hace los `fetch` con `credentials: "include"` (CORS habilitado para `localhost:3000`).
  - El login del candidato con clave de acceso (rol CANDIDATO) queda pendiente.

## Errores

Todas las respuestas de error usan el mismo cuerpo (`common.ErrorDTO`):

```json
{ "codigo": "PUESTO_DUPLICADO", "mensaje": "Ya existe un puesto con ese código", "detalles": [] }
```

| HTTP | Cuándo |
|---|---|
| 400 | Datos inválidos (`codigo: "VALIDACION"`, `detalles` con cada campo) o regla de negocio violada |
| 401 | No autenticado |
| 403 | Sin permiso |
| 404 | No existe el recurso |
| 409 | Duplicado (código, nombre, etc.) |
| 500 | Error inesperado (`codigo: "ERROR_INTERNO"`) |

En los servicios: `throw new NegocioException(HttpStatus.CONFLICT, "PUESTO_DUPLICADO", "...")`.
El `ManejadorGlobalExcepciones` lo convierte al formato de arriba.

> Las rutas /api/** requieren sesi?n de consultor seg?n SeguridadConfig; autentic? la sesi?n antes de probar los endpoints de candidatos u opciones.

## Endpoints por integrante

| Integrante | CUs | Endpoints |
| --- | --- | --- |
| 1 | 01 Autenticar, 28 Orden de mérito | _completar_ |
| 2 | 09 Puesto, 13 Competencia, 17 Factor | _completar_ |
| 3 | 20–23 Preguntas | `GET /api/preguntas`, `GET/PUT/DELETE /api/preguntas/{id}`, `POST /api/preguntas` |
| 4 | 24, 29 Opciones, 06 Importar candidatos | `GET/POST /api/preguntas/{idPregunta}/opciones`, `GET /api/candidatos`, `POST /api/candidatos/importar` |
| 5 | 25 Evaluar candidatos, 26 Completar cuestionario | _completar_ |

## Candidatos — CU06

`POST /api/candidatos/importar` recibe `multipart/form-data` en el campo `archivo` con un CSV UTF-8. Se aceptan encabezados `snake_case` y `camelCase`, y fechas `yyyy-MM-dd` o `dd/MM/yyyy`. La importación es parcial: guarda las filas válidas y devuelve `cantidadImportados` y `filasRechazadas` (cada una con número `fila` y `motivo`).

`GET /api/candidatos` acepta `nombre`, `apellido` y `nroCandidato` como filtros opcionales, además de `page`, `size` y `sort`.

Formato de columnas, reglas, ejemplo de respuesta y pruebas: [CU06 — Importar candidatos](cu06-importar-candidatos.md).

## Preguntas — CU20 a CU23

- `GET /api/preguntas?idCompetencia=&idFactor=&nombre=`: busca preguntas activas (el nombre con "contiene"); sin parámetros devuelve todas las activas.
- `GET /api/preguntas/{id}`: una pregunta con sus opciones (`PreguntaDetalleDTO`).
- `POST /api/preguntas`: alta (`AltaPreguntaDTO`: `idFactor`, `nombre`, `texto`, `descripcion`, `opciones`).
- `PUT /api/preguntas/{id}`: modificación (`nombre`, `texto`, `descripcion`, `opciones`).
- `DELETE /api/preguntas/{id}`: baja lógica con registro de auditoría → 204.

Reglas, ejemplos de JSON y pantallas: [CU20–CU23 — Preguntas](cu20-cu23-preguntas.md).

## Opciones de respuesta — CU24/CU29

- `GET /api/preguntas/{idPregunta}/opciones`: lista las opciones de una pregunta por `ordenVisualizacion`.
- `POST /api/preguntas/{idPregunta}/opciones`: agrega una opción; recibe `ordenVisualizacion`, `ponderacion` y `texto`.

Reglas, ejemplos de JSON y pantalla: [CU24/CU29 — Opciones de respuesta](cu24-cu29-opciones.md).

## Preguntas — CU20–CU23

- `GET /api/preguntas?nombre=texto`
- `POST /api/preguntas`
- `PUT /api/preguntas/{id}`
- `DELETE /api/preguntas/{id}`

El alta recibe `idFactor`, `nombre`, `texto`, `descripcion`, `tipo` y `version`. La baja es lógica mediante `fecha_baja`.

## Evaluación y cuestionario — CU25/CU26

- `POST /api/evaluaciones` crea la evaluación y devuelve la clave de cuestionario.
- `GET /api/cuestionarios/acceso/{clave}` consulta el estado.
- `POST /api/cuestionarios/{clave}/iniciar` inicia el cuestionario.
- `POST /api/cuestionarios/{clave}/completar` recibe `{ "puntajeTotal": 8.5 }`.

## Chat entre consultores

Los siguientes endpoints requieren una sesión autenticada de consultor:

- `GET /api/chat/contactos`: lista los demás consultores registrados y la cantidad de mensajes sin leer de cada uno.
- `GET /api/chat/conversaciones/{idContacto}/mensajes`: devuelve el historial y marca como leídos los mensajes recibidos.
- `POST /api/chat/conversaciones/{idContacto}/mensajes`: envía `{ "contenido": "..." }`; el texto debe tener entre 1 y 2000 caracteres.

Los mensajes quedan guardados en `mensaje_chat`. La interfaz actualiza notificaciones cada 10 segundos y la conversación abierta cada 5 segundos. Docker Compose aplica `db/migracion_chat.sql` automáticamente, incluso con un volumen ya existente; para PostgreSQL local, ejecutá ese script una sola vez. Los contactos disponibles son las cuentas consultor registradas en la base. En una base nueva, `db/seed.sql` agrega `CONSULTOR1` y `CONSULTOR2` para probar el chat; ambas cuentas de demostración usan la contraseña local `admin123`.
