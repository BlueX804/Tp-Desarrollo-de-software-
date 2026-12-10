# CU24/CU29 — Administrar opciones de respuesta

## Alcance

CU24 lista opciones de una pregunta y CU29 agrega una opción. La pantalla está en `/preguntas/opciones`: ingresá el ID de una pregunta activa para abrir su tabla y el formulario. El API base se configura con `NEXT_PUBLIC_API_URL` y por defecto usa `http://localhost:8080`.

## Endpoints

### Listar opciones — CU24

```http
GET /api/preguntas/{idPregunta}/opciones
```

Devuelve una lista ordenada por `ordenVisualizacion`:

```json
[
  {
    "id": 1,
    "idPregunta": 1,
    "ordenVisualizacion": 1,
    "ponderacion": 1,
    "texto": "Insatisfecho"
  }
]
```

Responde `404 PREGUNTA_NO_DISPONIBLE` si la pregunta no existe o tiene `fecha_baja`.

### Agregar opción — CU29

```http
POST /api/preguntas/{idPregunta}/opciones
Content-Type: application/json
```

```json
{
  "ordenVisualizacion": 4,
  "ponderacion": 7,
  "texto": "Frecuentemente"
}
```

Responde `201 Created` con la opción creada. Los errores se devuelven con el formato común `ErrorDTO`:

- `400 DATOS_INVALIDOS`: falta un valor, el texto está vacío o supera 500 caracteres.
- `404 PREGUNTA_NO_DISPONIBLE`: la pregunta no existe o está dada de baja.
- `409 ORDEN_OPCION_DUPLICADO`: ya existe ese orden para la misma pregunta.

## Reglas y persistencia

- `ordenVisualizacion` y `ponderacion` son enteros obligatorios.
- `texto` es obligatorio y admite hasta 500 caracteres.
- No se repite el orden dentro de una pregunta; el servicio lo valida y la restricción única protege además las altas simultáneas.
- `OPCION_SIMPLE` y `OPCION_MULTIPLE` no imponen cantidades mínimas o máximas de opciones en el esquema disponible, así que CU24/CU29 no agrega esa regla.
- La entidad `Pregunta` todavía no existe en este módulo. `Opcion` mapea temporalmente `id_pregunta` como FK escalar; el DAO consulta `pregunta` para validar existencia y baja lógica. Al integrar la entidad del CU20–23 se puede reemplazar el escalar por una relación JPA coordinada con ese módulo.

## Datos de demostración

`db/seed.sql` crea fixtures idempotentes de competencia, factor y pregunta, agrega tres opciones y dos candidatos. Para consultar preguntas disponibles:

```sql
SELECT id, nombre FROM pregunta WHERE fecha_baja IS NULL;
```

También se puede listar por terminal:

```bash
curl http://localhost:8080/api/preguntas/1/opciones
```
