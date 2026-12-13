# CU20–CU23 — Gestionar preguntas

## Alcance

- **CU20 Gestionar preguntas**: búsqueda por competencia, factor y/o nombre de pregunta (al menos un criterio, el nombre se busca con "contiene") y grilla con Competencia, Factor y Pregunta. Desde la grilla se invocan los demás CU con los botones Nuevo, Modificar y Eliminar.
- **CU21 Dar de alta pregunta**: competencia, factor, nombre, pregunta, descripción (opcional) y la grilla de opciones de respuesta (orden, opción y ponderación).
- **CU22 Modificar pregunta**: los mismos datos, con competencia y factor de sólo lectura.
- **CU23 Dar de baja pregunta**: confirmación con ELIMINAR / CANCELAR, baja lógica (`fecha_baja`) y registro de auditoría.

Pantallas: <http://localhost:3000/preguntas>, `/preguntas/nueva` y `/preguntas/{id}/editar`.

## Modelo

Según el diagrama de clases, `Pregunta 1 *-- 2..* Opcion`: cada pregunta tiene sus propias opciones. Por eso el alta y la modificación de la pregunta cargan también sus opciones. El CU24/CU29 sigue sirviendo para agregar opciones a una pregunta existente.

## Endpoints

Todos requieren sesión de consultor (CU01).

### Buscar — CU20

```http
GET /api/preguntas?idCompetencia=1&idFactor=2&nombre=deci
```

Los tres parámetros son opcionales y se combinan. Devuelve una lista de `PreguntaResumenDTO`:

```json
[
  {
    "id": 3,
    "nombre": "DECISION BAJO PRESION",
    "texto": "¿QUE HACES CUANDO TENES QUE DECIDIR CON INFORMACION INCOMPLETA Y POCO TIEMPO?",
    "nombreCompetencia": "LIDERAZGO",
    "nombreFactor": "TOMA DE DECISIONES",
    "fechaModificacion": "2026-12-13T10:30:00"
  }
]
```

Sin parámetros devuelve todas las preguntas activas (lo usa el combo de la pantalla de opciones del CU24/CU29).

### Obtener una pregunta

```http
GET /api/preguntas/{id}
```

Devuelve `PreguntaDetalleDTO`: competencia, factor, nombre, texto, descripción, tipo y `opciones` (`ordenVisualizacion`, `ponderacion`, `texto`). Responde `404 PREGUNTA_INEXISTENTE` si no existe o está dada de baja.

### Alta — CU21

```http
POST /api/preguntas
Content-Type: application/json
```

```json
{
  "idFactor": 1,
  "nombre": "Trabajo con plazos",
  "texto": "¿Cómo organizás tu trabajo ante un plazo ajustado?",
  "descripcion": "Opcional",
  "opciones": [
    { "ordenVisualizacion": 1, "ponderacion": 7, "texto": "Priorizo y aviso los riesgos" },
    { "ordenVisualizacion": 2, "ponderacion": 3, "texto": "Trabajo horas extra" },
    { "ordenVisualizacion": 3, "ponderacion": 0, "texto": "Espero instrucciones" }
  ]
}
```

Responde `201 Created` con el `PreguntaDetalleDTO`. `tipo` es opcional (`OPCION_SIMPLE` por defecto, porque el enunciado pide elección de una única respuesta).

### Modificación — CU22

```http
PUT /api/preguntas/{id}
Content-Type: application/json
```

Recibe `nombre`, `texto`, `descripcion` y `opciones` (no se puede cambiar el factor). Responde `200` con el `PreguntaDetalleDTO`. Incrementa `version` y actualiza `fecha_modificacion`.

Las opciones se emparejan por `ordenVisualizacion`: las que siguen se actualizan, las nuevas se agregan y las que ya no vienen se borran. Una opción que ya figura en un cuestionario (`item_opcion`) no se puede quitar: responde `409 OPCION_EN_USO`.

### Baja — CU23

```http
DELETE /api/preguntas/{id}
```

Responde `204 No Content`. Completa `fecha_baja` (la fila no se borra) y guarda en `registro_auditoria` el consultor de la sesión, la fecha y hora y la pregunta eliminada.

## Validaciones

| Regla | Dónde | Respuesta |
| --- | --- | --- |
| Factor, nombre, pregunta y al menos 2 opciones obligatorios; largos máximos 100 / 1000 / 500 | DTO (Bean Validation) | `400 DATOS_INVALIDOS` con un detalle por campo |
| Ponderaciones 0 o positivas que suman 10; sin orden ni texto de opción repetidos | `ServicioPregunta` | `400 OPCIONES_INVALIDAS` |
| No se repite el nombre ni el texto entre las preguntas activas del mismo factor | `ServicioPregunta` y los índices parciales de `db/schema.sql` | `409 PREGUNTA_DUPLICADA` (informa los dos casos juntos) |
| Factor y competencia activos | `ServicioPregunta` | `404 FACTOR_INEXISTENTE` |
| Al menos un criterio de búsqueda en el CU20 | `ServicioPregunta` y la pantalla | `400 SIN_CRITERIOS` |

Los textos se guardan siempre en mayúsculas. La pantalla valida lo mismo antes de enviar y muestra todos los problemas juntos, sin tapar campos ni botones.

## Datos de prueba

`db/seed_preguntas.sql` carga 2 preguntas por cada factor del seed del integrante 2 (`LID01`, `LID02`, `COM01`, `COM02` y `PRG01`), con opciones que suman 10. Docker Compose lo ejecuta al crear la base. En una base ya creada:

```powershell
Get-Content db/seed_preguntas.sql | docker compose exec -T db psql -U capital -d capital_humano
```

Es idempotente: se puede ejecutar más de una vez.

## Pruebas

`ServicioPreguntaTest` y `ServicioAuditoriaTest` (JUnit 5 + Mockito) cubren alta, búsqueda, modificación y baja, incluidos los flujos alternativos. Se corren con `.\mvnw.cmd test` desde `api`.
