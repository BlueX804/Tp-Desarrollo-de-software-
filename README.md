# Capit@l Humano — Evaluación de Perfiles

> **¿Recién llegás?** Leé [docs/GUIA-GIT.md](docs/GUIA-GIT.md) y [docs/GUIA-PROYECTO.md](docs/GUIA-PROYECTO.md).

Monorepo del TP de Desarrollo de Software.

```text
api/       Spring Boot 4.2, Java 25 y Maven Wrapper 3.10.2
frontend/  Next.js 16, React 19 y TypeScript
db/        esquema, seed y configuración local de PostgreSQL
docs/      contrato de API y documentación de CU06/configuración
```

## Requisitos

- JDK 25 para ejecutar el backend directamente en Windows; Docker usa JDK 25 dentro del contenedor.
- Node.js 26.14 LTS (incluye `npm`; versión fijada en `frontend/.nvmrc`).
- PostgreSQL 16 con Docker Compose (recomendado), o PostgreSQL local.

Java, Maven y Node son herramientas separadas. `npm install` instala únicamente las dependencias del frontend; Maven descarga las dependencias del backend al compilar.

## Iniciar el proyecto con Docker

En Windows también podés iniciar Docker, PostgreSQL y el frontend ejecutando desde la raíz:

```powershell
.\iniciar-sistema.ps1
```

El script construye e inicia PostgreSQL y la API con Docker Compose (JDK 25 y puerto `8080:8080`), y abre una terminal para el frontend. También instala sus dependencias si todavía no están presentes. Requiere Node.js 26.14 y Docker Desktop; no hace falta instalar Java en Windows para este modo.

Los valores locales por defecto son base `capital_humano`, usuario `capital` y contraseña `capital`. Son solo para desarrollo local.

Desde la raíz del repositorio, para iniciar PostgreSQL y la API en Docker:

```powershell
docker compose up -d --build
```

La primera inicialización crea el esquema y ejecuta `db/seed.sql`. PostgreSQL publica el puerto 5433 para convivir con uno local en 5432; la API publica `localhost:8080` y se conecta a PostgreSQL por la red interna de Docker. El backend también se puede ejecutar fuera de Docker como alternativa, pero no al mismo tiempo que el contenedor `api` porque ambos usan el puerto 8080.

Para ejecutar el backend fuera de Docker (alternativa):

```powershell
cd api
.\mvnw.cmd spring-boot:run
```

Terminal 2, frontend:

```powershell
cd frontend
Copy-Item .env.example .env.local   # solo la primera vez
npm install                         # instala node_modules
npm run dev
```

Abrí <http://localhost:3000>. La documentación Swagger está en <http://localhost:8080/swagger-ui.html>.

## Usar PostgreSQL instalado en Windows

`api/src/main/resources/application.yml` toma la URL y las credenciales de `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`. Por defecto usa la base Docker en `jdbc:postgresql://localhost:5433/capital_humano`, usuario `capital` y contraseña `capital`. El puerto 5433 evita conectarse por accidente al PostgreSQL instalado en Windows, que suele ocupar el 5432.

Para alinear un PostgreSQL local con esos valores:

1. Abrí pgAdmin o `psql` y conectate a la base `postgres` con un usuario administrador.
2. Ejecutá `db/configurar_rol_capital.sql`. Este script crea el rol `capital` o restablece su contraseña a `capital`.
3. Si todavía no existe, creá la base `capital_humano` con propietario `capital`:

   ```sql
   CREATE DATABASE capital_humano OWNER capital;
   ```

4. En una base nueva, conectate como `capital` y ejecutá `db/schema.sql` y luego `db/seed.sql`. Si la base ya tiene el esquema creado por otro rol, conectate a `capital_humano` como administrador y ejecutá `db/configurar_permisos_capital.sql`. No vuelvas a ejecutar el esquema sobre tablas existentes.
5. Iniciá Spring Boot desde `api` con `.\mvnw.cmd spring-boot:run`.

El script SQL requiere permisos de administrador y cambia la contraseña del rol global `capital`; comprobá que ese rol no sea utilizado por otra aplicación. Para usar credenciales distintas, definí las variables de entorno en la terminal del backend:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/capital_humano"
$env:SPRING_DATASOURCE_USERNAME = "tu_usuario"
$env:SPRING_DATASOURCE_PASSWORD = "tu_contrasena"
```

No guardes contraseñas personales en Git. Más detalles: [Configuración local y base de datos](docs/configuracion-local.md).

## CU06 — Importar candidatos

La pantalla está en <http://localhost:3000/candidatos/importar> y la API en `POST /api/candidatos/importar`. Acepta CSV UTF-8 con encabezados snake_case o camelCase y fechas `yyyy-MM-dd` o `dd/MM/yyyy`. Guarda las filas válidas y devuelve el número y el motivo de las filas rechazadas. El ejemplo está en `db/candidatos_ejemplo.csv` y se puede descargar desde la pantalla.

La ruta requiere autenticación de consultor (CU01). Para probarla con curl en PowerShell, primero obtené la cookie de sesión y luego adjuntala a la carga:

```powershell
$login = @{ usuario = "ADMIN"; contrasenia = "Admin2026!" } | ConvertTo-Json -Compress
curl.exe -c cookies.txt -H "Content-Type: application/json" -d $login http://localhost:8080/api/auth/login
curl.exe -b cookies.txt -F "archivo=@db/candidatos_ejemplo.csv" http://localhost:8080/api/candidatos/importar
```

No expongas el backend en una red pública. CORS permite el origen local `http://localhost:3000`.

Consulta [la guía detallada de CU06](docs/cu06-importar-candidatos.md) para columnas, validaciones, respuestas y pruebas.

## CU20–CU23 — Preguntas

La pantalla está en <http://localhost:3000/preguntas> (menú Parámetros del sistema → Gestionar preguntas). Se busca por competencia, factor y/o nombre (al menos un criterio) y desde la grilla se da de alta (Nuevo), se modifica o se elimina una pregunta. Cada pregunta se carga con sus opciones de respuesta: al menos 2, con ponderaciones 0 o positivas que sumen 10. El nombre y el texto no se pueden repetir entre las preguntas activas del mismo factor. La baja es lógica y queda registrada en `registro_auditoria` con el consultor y la fecha y hora.

Endpoints de ejemplo (con la cookie de sesión obtenida como en el CU06):

```powershell
curl.exe -b cookies.txt "http://localhost:8080/api/preguntas?idCompetencia=1&nombre=deci"
curl.exe -b cookies.txt http://localhost:8080/api/preguntas/1
curl.exe -b cookies.txt -H "Content-Type: application/json" -d '{\"idFactor\":1,\"nombre\":\"Plazos\",\"texto\":\"Como organizas un plazo ajustado?\",\"opciones\":[{\"ordenVisualizacion\":1,\"ponderacion\":10,\"texto\":\"Priorizo\"},{\"ordenVisualizacion\":2,\"ponderacion\":0,\"texto\":\"Espero\"}]}' http://localhost:8080/api/preguntas
curl.exe -b cookies.txt -X DELETE http://localhost:8080/api/preguntas/1
```

`db/seed_preguntas.sql` carga 2 preguntas por factor del seed. Docker Compose lo ejecuta al crear la base; en una base existente, desde la raíz:

```powershell
Get-Content db/seed_preguntas.sql | docker compose exec -T db psql -U capital -d capital_humano
```

Validaciones, códigos de error y JSON de ejemplo: [CU20–CU23 — Preguntas](docs/cu20-cu23-preguntas.md).

## CU24/CU29 — Opciones de respuesta

La pantalla está en <http://localhost:3000/preguntas/opciones>. Ingresá el ID de una pregunta activa para consultar o agregar opciones. El API valida que la pregunta exista y no esté dada de baja, que el texto no esté vacío ni supere 500 caracteres, y que el orden no se repita dentro de la pregunta. La base mantiene además la restricción `UNIQUE (id_pregunta, orden_visualizacion)`.

La entidad `Pregunta` todavía pertenece al CU20–23. Hasta que ese módulo incorpore su mapeo JPA, `Opcion` conserva el `idPregunta` escalar y el DAO comprueba la pregunta activa con una consulta sobre `pregunta`. No se agregaron reglas de cantidad de opciones por tipo, porque el esquema actual no las define.

El seed agrega una competencia, un factor y una pregunta de demostración con opciones, además de candidatos de ejemplo. Para ver endpoints y reglas: [CU24/CU29 — Opciones de respuesta](docs/cu24-cu29-opciones.md).

## CUs implementados en frontend

Las rutas principales mínimas de la entrega están disponibles en:

- CU01: `http://localhost:3000/login`
- CU06: `http://localhost:3000/candidatos/importar`
- CU09: `http://localhost:3000/puestos/nuevo`
- CU20–CU23: `http://localhost:3000/preguntas`
- CU24/CU29: `http://localhost:3000/preguntas/opciones`
- CU25: `http://localhost:3000/evaluaciones`
- CU26: `http://localhost:3000/cuestionario` (también desde la pestaña «Realizar cuestionario» del login)
- CU28: `http://localhost:3000/orden-meritos`

## Endpoints principales

```http
POST /api/auth/login
POST /api/candidatos/importar
GET  /api/candidatos
POST /api/puestos
GET  /api/preguntas
POST /api/preguntas
PUT  /api/preguntas/{id}
DELETE /api/preguntas/{id}
GET  /api/preguntas/{idPregunta}/opciones
POST /api/preguntas/{idPregunta}/opciones
GET  /api/opciones
GET  /api/evaluaciones/candidatos
POST /api/evaluaciones/validar-candidatos
GET  /api/evaluaciones/puestos
GET  /api/evaluaciones/puestos/{idPuesto}/validar
POST /api/evaluaciones
GET  /api/evaluaciones/{id}/exportar
POST /api/cuestionarios/ingresar
POST /api/cuestionarios/{id}/comenzar
POST /api/cuestionarios/{id}/bloques/{nroBloque}/responder
GET  /api/cuestionarios/{id}/resultado
GET  /api/reportes/orden-merito/filtros
GET  /api/reportes/orden-merito/puestos
GET  /api/reportes/orden-merito/puestos/{idPuesto}/reporte
```

Ejemplo de login:

```powershell
$login = @{ usuario = "ADMIN"; contrasenia = "Admin2026!" } | ConvertTo-Json -Compress
curl.exe -c cookies.txt -H "Content-Type: application/json" -d $login http://localhost:8080/api/auth/login
```

### Usuarios locales

El seed crea cinco cuentas nuevas. Cambialas al desplegar fuera de un entorno local.

| Usuario | Contraseña | Rol |
|---|---|---|
| `ADMIN` | `Admin2026!` | ADMIN |
| `CONSULTOR1` | `Consul2026!` | CONSULTOR |
| `CONSULTOR2` | `Consulta2026!` | CONSULTOR |
| `CANDIDATO1` | `Candidato2026!` | CANDIDATO |
| `CANDIDATO2` | `Candidato2026!` | CANDIDATO |

Ejemplo CU29:

```powershell
curl.exe -b cookies.txt -X POST http://localhost:8080/api/preguntas/1/opciones `
  -H "Content-Type: application/json" `
  -d '{\"ordenVisualizacion\":4,\"ponderacion\":4,\"texto\":\"Siempre\"}'
```

Ejemplo CU25:

```powershell
curl.exe -b cookies.txt -X POST http://localhost:8080/api/evaluaciones `
  -H "Content-Type: application/json" `
  -d '{\"idPuesto\":100,\"idsCandidatos\":[100,101],\"duracionEnMinutos\":30,\"cantPreguntasPorBloque\":5}'
```

La respuesta incluye la clave de ingreso de cada candidato. `GET /api/evaluaciones/{id}/exportar` descarga esas claves en un archivo Excel.

Ejemplo CU26:

```powershell
curl.exe -X POST http://localhost:8080/api/cuestionarios/ingresar `
  -H "Content-Type: application/json" `
  -d '{\"tipoDocumento\":\"DNI\",\"nroDocumento\":\"38111222\",\"claveIngreso\":\"<clave generada en CU25>\"}'
curl.exe -X POST http://localhost:8080/api/cuestionarios/{idCuestionario}/comenzar
```

Para probarlo en pantalla, primero creá una evaluación en `/evaluaciones`. Por ejemplo, buscá a Lucía Gómez (DNI `38111222`) y elegí el puesto «Desarrollador Backend Java» (`PUE-DEV`), que tiene preguntas cargadas. Después ingresá en `/cuestionario` con su documento y la clave generada. El candidato responde cada bloque con `POST /api/cuestionarios/{id}/bloques/{nroBloque}/responder` y consulta el puntaje con `GET /api/cuestionarios/{id}/resultado`.

## Patrones de diseño implementados

- **DAO:** contratos y adaptadores JPA separan la persistencia de los servicios, por ejemplo `CandidatoDao/CandidatoDaoJpa`, `OpcionDao/OpcionDaoJpa`, `OrdenMeritoDao/OrdenMeritoDaoJpa` y repositorios Spring Data.
- **DTO:** las entradas y respuestas HTTP están aisladas de las entidades JPA mediante records como `AltaPreguntaDTO`, `AltaEvaluacionDTO`, `OpcionResponse` y `ResumenImportacion`.
- **Builder:** [Opcion.java](/api/src/main/java/com/capitalhumano/catalogo/Opcion.java) construye opciones de respuesta mediante un Builder configurable.
- **Strategy:** [LectorCandidatos.java](/api/src/main/java/com/capitalhumano/candidato/csv/LectorCandidatos.java) define la estrategia de lectura CSV y `LectorCandidatosCsv` su implementación UTF-8.

La lógica de negocio no usa objetos de presentación y las pantallas Next.js consumen las rutas HTTP de Spring Boot.

## Compilar y probar

Desde `api` (comprobá que `JAVA_HOME` apunte al JDK 25 y verificá la salida del wrapper):

```powershell
.\mvnw.cmd test
```

El reporte JaCoCo se genera en `api/target/site/jacoco/index.html`. Desde `frontend`:

```powershell
npm run build
```

La configuración del procesador Lombok en el compilador Maven es necesaria para que Java 25 genere los getters/setters de las entidades.

## Base de datos y datos de desarrollo

`db/schema.sql` define las tablas y `db/seed.sql` los datos iniciales. Docker conserva los datos en el volumen `pgdata`; cambiar `POSTGRES_PASSWORD` después de inicializar el volumen no cambia la contraseña del rol ya creado.

**Atención:** `docker compose down -v` elimina el volumen y todos los datos locales. Usalo solo si querés borrar la base y reconstruirla desde cero.

## Reglas de trabajo
- Ramas: `main` (entrega) ← `develop` ← `feature/cuXX-descripcion`.
- Commits: Conventional Commits `tipo(módulo): descripción`, con tipo `feat`, `fix`, `test`, `docs`,
  `refactor` o `chore` (ej: `feat(pregunta): alta de pregunta con ponderaciones`).
- No se hacen commits directos a `main` ni a `develop`; todo entra por PR.
- PR obligatorio a `develop`, revisado por otra persona.
- Cambios al esquema: se editan en `db/schema.sql` por PR y se avisa al grupo.
- Cada integrante agrega sus datos de prueba en `db/seed.sql` (sección propia, comentada con su módulo).

## Responsables
| Área | Integrante |
|---|---|
| 1. Arquitectura, BD y Auth | _completar_ |
| 2. Catálogo (opciones, competencias, factores) | _completar_ |
| 3. Banco de preguntas + IA | _completar_ |
| 4. Puestos, candidatos y evaluación | _completar_ |
| 5. Cuestionario y orden de mérito | _completar_ |
