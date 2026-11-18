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
- Autenticación: _a definir por el integrante 1 (CU 01)_.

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
