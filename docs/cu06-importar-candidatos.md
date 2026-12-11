# CU06 — Importar candidatos desde CSV

## Alcance

Permite importar candidatos desde la pantalla del frontend o mediante la API. El importador procesa el archivo completo y guarda las filas válidas; las filas inválidas se devuelven en el resumen con número de fila y motivo. Un archivo vacío o con encabezados/formato incorrectos se rechaza completo.

## Archivos principales

- `api/src/main/java/com/capitalhumano/evaluacion/Candidato.java`: entidad mapeada a `candidato` en `db/schema.sql`, con ID generado por la base.
- `common.TipoDocumento` y `common.Genero`: enums compartidos (`DNI`, `LE`, `LC`, `PP`; `H`, `M`).
- `candidato.csv.LectorCandidatos` / `LectorCandidatosCsv`: estrategia de lectura CSV UTF-8.
- `candidato.dao.CandidatoDao` / `CandidatoDaoJpa`: contrato DAO y acceso JPA.
- `candidato.service.ImportacionCandidatosService`: validación fila por fila y persistencia parcial.
- `candidato.dto.ResumenImportacion` y `ErrorFilaImportacion`: respuesta del proceso.
- `candidato.controller.CandidatoController`: rutas de importación y consulta.
- `frontend/app/candidatos/importar/page.tsx`: selección/carga de archivo y presentación del resumen.

## CSV

El archivo debe ser UTF-8 y tener estas diez columnas. El orden puede variar; todas son requeridas como encabezados, aunque el valor de algunos campos sea opcional.

```csv
nro_candidato,tipo_documento,nro_documento,nombre,apellido,fecha_nacimiento,genero,email,escolaridad,nacionalidad
10001,DNI,30111222,Ana,Paz,1990-05-20,M,ana.paz@example.com,Universitario,Argentina
```

Se aceptan encabezados `snake_case` o `camelCase`, sin distinguir mayúsculas/minúsculas (por ejemplo, `nro_candidato` y `nroCandidato`). Los campos de texto CSV con comas deben ir entre comillas según el formato CSV.

### Reglas por fila

- Obligatorios: `nro_candidato`, `tipo_documento`, `nro_documento`, `nombre` y `apellido`.
- `tipo_documento`: `DNI`, `LE`, `LC` o `PP`.
- `genero`, si se informa: `H` o `M`.
- `fecha_nacimiento`, si se informa: `yyyy-MM-dd` o `dd/MM/yyyy`.
- `nro_candidato` debe ser un entero. Se controlan duplicados de número de candidato y de par tipo/número de documento contra la base y dentro del mismo archivo.
- Los campos con longitud limitada se validan contra el tamaño de las columnas de `db/schema.sql`.

`db/candidatos_ejemplo.csv` tiene una fila válida y dos casos rechazados (documento repetido y género inválido) para mostrar el resultado parcial. La pantalla también ofrece su descarga.

## API

### Importar

```http
POST /api/candidatos/importar
Content-Type: multipart/form-data
```

El archivo se envía en el campo `archivo`. Respuesta exitosa HTTP 200:

```json
{
  "cantidadImportados": 1,
  "filasRechazadas": [
    { "fila": 3, "motivo": "documento duplicado en el archivo" }
  ]
}
```

Las filas se cuentan desde 1 para el encabezado; el primer registro CSV corresponde a la fila 2. Un archivo sin filas produce `ARCHIVO_VACIO`; encabezados faltantes o un formato ilegible producen `FORMATO_CSV_INVALIDO`, ambos como HTTP 400 con `ErrorDTO`.

### Consultar

`GET /api/candidatos` admite filtros opcionales `nombre`, `apellido` y `nroCandidato`, más paginación Spring (`page`, `size`, `sort`).

## Seguridad y CORS en esta rama

CU01/autenticación aún no está implementado en el código de esta rama; por eso estas rutas quedan abiertas para desarrollo, según el alcance original de CU06. No expongas el backend a redes públicas. CORS está limitado a `http://localhost:3000`; el frontend usa `credentials: "include"` para poder incorporar sesión cuando se implemente CU01.

## Pruebas

Desde `api`:

```powershell
.\mvnw.cmd test
```

Las pruebas cubren lectura de CSV, encabezados `snake_case`, fechas, validación de fila, duplicados, archivo vacío e importación parcial. El reporte JaCoCo queda en `api/target/site/jacoco/index.html`.

También se puede probar con:

```powershell
curl.exe -F "archivo=@db/candidatos_ejemplo.csv" http://localhost:8080/api/candidatos/importar
```

La persistencia requiere PostgreSQL activo y correctamente configurado. Ver [Configuración local](configuracion-local.md).
