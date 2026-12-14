# Configuración local

## Versiones

- JDK 25 para compilación local; el contenedor de la API usa JDK 25 y el Maven Wrapper descarga Maven 3.10.2.
- Node.js 26.14 LTS, que incluye `npm` (`frontend/.nvmrc`).
- PostgreSQL 16 con Docker Compose, o un servidor PostgreSQL local compatible.

Comprobaciones en PowerShell:

```powershell
java -version
cd api
.\mvnw.cmd -version
node --version
npm --version
```

Para el arranque habitual, `.\iniciar-sistema.ps1` construye la API con JDK 25 dentro de Docker; no requiere Java ni Maven instalados en Windows. Node.js 26.14 y Docker Desktop sí deben estar instalados. Para compilar o ejecutar la API directamente en Windows, hace falta JDK 25; Maven 3.10.2 se descarga automáticamente mediante `api/mvnw.cmd`.

## Configuración de compilación Java

`api/pom.xml` usa Spring Boot 4.2.0, JDK 25, Maven Wrapper 3.10.2, Lombok 1.18.48 y springdoc-openapi 3.2.1. Lombok 1.18.48 incorpora soporte para JDK 25 y está configurado como procesador de anotaciones. El Maven Enforcer comprueba que Maven corra con JDK 25 y rechaza versiones globales de Maven anteriores a 3.10.2. `java -version` por sí solo no alcanza para comprobar la JVM de Maven: usá `.\mvnw.cmd -version` desde `api`.

Al iniciar el sistema con `.\iniciar-sistema.ps1`, Docker compila y ejecuta la API con JDK 25 dentro del contenedor. Para compilar manualmente en Windows, seleccioná el JDK 25 instalado:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location api
.\mvnw.cmd -version
```

La salida debe indicar Maven 3.10.2 y Java 25. El wrapper instala Maven si hace falta; el JDK debe estar instalado y seleccionado mediante `JAVA_HOME`.

## PostgreSQL

### Docker Compose

Desde la raíz:

```powershell
docker compose up -d --build
```

`docker-compose.yml` crea la base `capital_humano` y el rol `capital` con contraseña local `capital`, publica PostgreSQL en `localhost:5433` (puerto interno 5432), y monta `db/schema.sql` y `db/seed.sql` para la inicialización del volumen nuevo `pgdata`. El servicio `migrar-chat` aplica de forma idempotente `db/migracion_chat.sql` cuando PostgreSQL está listo y antes de iniciar la API, también cuando el volumen ya existía. La API se construye con JDK 25 y expone `localhost:8080` (puerto interno 8080); se conecta al servicio `db` en el puerto interno 5432. La separación de puertos evita que PostgreSQL de Windows reciba por error conexiones de la aplicación.

Los scripts de esquema y seed solo se ejecutan al inicializar un volumen vacío; la migración del chat se ejecuta también sobre volúmenes existentes. Editar `POSTGRES_PASSWORD` luego de crear el volumen no cambia la contraseña existente. `docker compose down -v` borra el volumen y sus datos; no lo uses para corregir autenticación si querés conservar la base.

### PostgreSQL instalado en Windows

Si usás una instancia local, asegurate de que no haya otro proceso escuchando en el puerto configurado y de que la URL, el usuario y la contraseña de Spring coincidan con esa instancia. Para preparar el usuario local con las credenciales de desarrollo del proyecto:

1. Abrí pgAdmin como administrador o conectate con `psql` a la base `postgres` usando una cuenta administradora.
2. Ejecutá el contenido de [`db/configurar_rol_capital.sql`](../db/configurar_rol_capital.sql). En PowerShell, desde la raíz y si `psql` está en el `PATH`:

   ```powershell
   psql -h localhost -U postgres -d postgres -f db/configurar_rol_capital.sql
   ```

   Si `psql` no está en el `PATH` y tenés PostgreSQL 13 instalado en la ruta estándar de Windows, definí su ruta y usala en los comandos siguientes:

   ```powershell
   $psql = "C:\Program Files\PostgreSQL\13\bin\psql.exe"
   & $psql -h localhost -U postgres -d postgres -f db/configurar_rol_capital.sql
   ```

   `psql` te pedirá la contraseña de administrador de PostgreSQL. El script crea `capital` si falta; si ya existe, le asigna contraseña `capital`.
3. Si la base `capital_humano` no existe, creala una sola vez con:

   ```sql
   CREATE DATABASE capital_humano OWNER capital;
   ```

4. Si la base ya tiene el esquema creado por otro usuario, conectate a `capital_humano` como administrador y ejecutá `db/configurar_permisos_capital.sql`. Este paso otorga al usuario de la aplicación acceso a las tablas y secuencias existentes. Si la base es nueva, ejecutá `db/schema.sql` y `db/seed.sql` conectándote a `capital_humano` como `capital`. Por ejemplo, desde la raíz:

   ```powershell
   psql -h localhost -U capital -d capital_humano -f db/schema.sql
   psql -h localhost -U capital -d capital_humano -f db/seed.sql
   ```

   Para asignar permisos a un esquema existente desde PowerShell:

   ```powershell
   psql -h localhost -U postgres -d capital_humano -f db/configurar_permisos_capital.sql
   ```

   Si definiste `$psql`, anteponé `& $psql` a cada comando `psql`.

   Ingresá la contraseña `capital` cuando `psql` la solicite. No apliques `schema.sql` sobre tablas que ya existan.

Si la base ya tiene tablas creadas por otro rol, no vuelvas a crear el esquema ni uses el usuario administrador para arrancar la API. Ejecutá el script de permisos con un administrador y mantené Spring conectado como `capital`.

El script de rol requiere privilegios de administrador y cambia la contraseña global del rol `capital`. Si ese rol es compartido con otra aplicación, configurá Spring con otro usuario y contraseña en vez de ejecutar el script.

### Variables de conexión de Spring

`api/src/main/resources/application.yml` tiene defaults locales. Se pueden sustituir por variables de entorno en la terminal donde se inicia el backend:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/capital_humano"
$env:SPRING_DATASOURCE_USERNAME = "capital"
$env:SPRING_DATASOURCE_PASSWORD = "capital"
cd api
.\mvnw.cmd spring-boot:run
```

No guardes contraseñas personales en archivos versionados. `ddl-auto: validate` verifica el esquema, no crea las tablas; la definición vive en `db/schema.sql`.
Si usás Docker Compose, la migración del chat se aplica automáticamente. Para PostgreSQL local, aplicá [`db/migracion_chat.sql`](../db/migracion_chat.sql) conectado a `capital_humano` antes de iniciar la API. El chat permite conversar con los demás usuarios registrados en la tabla `consultor`.

### Diagnóstico de autenticación

`SQLState 28P01` o `password authentication failed for user "capital"` significa que PostgreSQL está respondiendo, pero no acepta esa contraseña. Ejecutá `configurar_rol_capital.sql` conectado a la base `postgres` como administrador y comprobá que la terminal no tenga variables `SPRING_DATASOURCE_*` antiguas sobrescribiendo `application.yml` (`Get-ChildItem Env:SPRING_DATASOURCE_*`). El texto de Hibernate `Unable to determine Dialect without JDBC metadata` es una consecuencia: no pudo abrir la conexión para consultar metadatos. No se arregla cambiando el dialecto.

Si la conexión autentica pero aparece `permission denied for schema public`, `permission denied for table` o `permission denied for sequence`, ejecutá `configurar_permisos_capital.sql` conectado a `capital_humano` como administrador. `ddl-auto: validate` requiere que las tablas existan: no las crea ni las modifica.

## Frontend y CORS

`frontend/.env.example` define `NEXT_PUBLIC_API_URL=http://localhost:8080`. Copialo a `.env.local` en `frontend` y ejecutá:

```powershell
cd frontend
npm install
npm run dev
```

`ConfiguracionCors` permite el origen local `http://localhost:3000`, los métodos REST del proyecto y cookies. Cambiá esa lista al desplegar en otro dominio. No uses `*` junto con credenciales.

## Errores uniformes

`common.ManejadorGlobalExcepciones` serializa `NegocioException` como `common.ErrorDTO` (`codigo`, `mensaje`, `detalles`) usando el status de la excepción. Los errores de formato CSV se responden como HTTP 400.

## Comandos de verificación

Desde `api`:

```powershell
.\mvnw.cmd test
```

Desde `frontend`:

```powershell
npm run build
```
