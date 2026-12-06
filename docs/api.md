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
  - Pendiente: login del candidato con clave de acceso (rol CANDIDATO).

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

## Endpoints por integrante

| Integrante | CUs | Endpoints |
|---|---|---|
| 1 | 01 Autenticar, 28 Orden de mérito | _completar_ |
| 2 | 09 Puesto, 13 Competencia, 17 Factor | _completar_ |
| 3 | 20–23 Preguntas | _completar_ |
| 4 | 24, 29 Opciones, 06 Importar candidatos | _completar_ |
| 5 | 25 Evaluar candidatos, 26 Completar cuestionario | _completar_ |

## Candidatos (CU 06)

`POST /api/candidatos/importar` recibe `multipart/form-data` con el campo `archivo` (CSV UTF-8).
Las columnas son `nroCandidato,tipoDocumento,nroDocumento,nombre,apellido,fechaNacimiento,genero,email,escolaridad,nacionalidad`; las fechas usan `yyyy-MM-dd`.
La respuesta HTTP 200 contiene `cantidadImportados` y `filasRechazadas`, cada una con `fila` y `motivo`. La importaci?n es parcial: guarda las filas v?lidas y devuelve los rechazos.

`GET /api/candidatos` acepta los filtros opcionales `nombre`, `apellido` y `nroCandidato`, adem?s de los par?metros de paginaci?n de Spring (`page`, `size`, `sort`).

Ambos endpoints requieren una sesi?n de consultor, conforme a la regla global `/api/**`. El frontend env?a la cookie de sesi?n.
