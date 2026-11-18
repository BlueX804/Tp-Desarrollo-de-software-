# Guía del proyecto — qué hay en `develop` y cómo empezar tu parte

Este documento explica **todo lo que ya está armado** en el repositorio (rama `develop`)
y **cómo usarlo** para implementar tus casos de uso. Está pensado para leerlo de corrido
la primera vez y después usarlo como referencia.

> Si todavía no tenés el repo en tu compu o no sabés cómo trabajar con ramas y PRs,
> leé primero [GUIA-GIT.md](GUIA-GIT.md).

---

## 1. La idea general

El sistema es una aplicación web con tres piezas que se hablan entre sí:

```
 Navegador                      Backend                        Base de datos
┌──────────────┐   HTTP/JSON   ┌───────────────────┐   SQL   ┌──────────────┐
│  frontend/   │ ────────────▶ │  api/             │ ──────▶ │  PostgreSQL  │
│  Next.js     │ ◀──────────── │  Spring Boot      │ ◀────── │  (Docker)    │
│  :3000       │               │  :8080            │         │  :5432       │
└──────────────┘               └───────────────────┘         └──────────────┘
```

- El **frontend** sólo muestra pantallas y llama a la API. No tiene lógica de negocio.
- La **API** recibe pedidos, aplica las reglas del negocio (validaciones, cálculos) y
  guarda/lee datos.
- La **base de datos** guarda todo. La levantamos con Docker para que todos tengamos
  exactamente la misma.

---

## 2. Qué hay en cada carpeta

```
.
├── api/                  Backend (Spring Boot 3, Java 21, Maven)
│   ├── pom.xml           Dependencias del backend
│   └── src/main/
│       ├── java/com/capitalhumano/
│       │   ├── CapitalHumanoApplication.java   Punto de entrada (main)
│       │   ├── common/        Cosas compartidas: enums, errores, Auditable
│       │   ├── auth/          Login, seguridad, Consultor, auditoría
│       │   ├── catalogo/      Competencia, Factor
│       │   ├── pregunta/      Pregunta, Opcion
│       │   ├── puesto/        Empresa, Puesto, CompetenciaPuesto
│       │   ├── evaluacion/    Candidato, Evaluacion
│       │   └── cuestionario/  Cuestionario, Bloque, ítems y puntajes
│       └── resources/application.yml   Configuración (conexión a la BD, puerto)
├── frontend/             Frontend (Next.js + TypeScript) — por ahora una página vacía
├── db/
│   ├── schema.sql        Todas las tablas (se ejecuta solo al crear la BD)
│   └── seed.sql          Datos de prueba (también se ejecuta solo)
├── docs/
│   ├── api.md            Contrato de la API (convenciones + endpoints de cada uno)
│   ├── GUIA-PROYECTO.md  Este archivo
│   └── GUIA-GIT.md       Cómo usar git y GitHub en el grupo
├── docker-compose.yml    Levanta PostgreSQL con schema y seed cargados
├── .github               Plantilla para describir los PR (copiala al abrir uno)
└── README.md             Resumen corto, reglas y responsables
```

**Regla de oro de los paquetes:** cada módulo (`puesto`, `pregunta`, ...) tiene todo lo suyo
adentro: entidades, DAO, servicio, controller y DTOs. Así cada uno trabaja casi siempre en
"su" carpeta y no nos pisamos.

---

## 3. Poner todo en marcha en tu compu

### 3.1 Qué tenés que tener instalado

| Herramienta | Para qué | Cómo verificar |
|---|---|---|
| Java 21 (JDK) | Compilar y correr el backend | `java -version` |
| Maven 3.9+ | Bajar dependencias y compilar | `mvn -version` |
| Node 20+ | Correr el frontend | `node -v` |
| Docker | Levantar PostgreSQL | `docker --version` |
| Git | Trabajar con el repo | `git --version` |

> IntelliJ IDEA trae Maven incluido y puede bajar el JDK solo, si preferís no instalarlos a mano.

### 3.2 Los tres pasos

```bash
# 1) Base de datos: crea las tablas y carga los datos de prueba la primera vez
docker compose up -d

# 2) Backend → http://localhost:8080
cd api
mvn spring-boot:run

# 3) Frontend → http://localhost:3000 (en otra terminal)
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

Con el backend corriendo, entrá a **http://localhost:8080/swagger-ui.html**: es una página
que lista todos los endpoints y te deja probarlos sin escribir código.

### 3.3 Reiniciar la base de datos

Docker sólo ejecuta `schema.sql` y `seed.sql` **la primera vez** que crea la base. Si alguien
cambió esos archivos (o vos agregaste datos de prueba), tenés que borrarla y recrearla:

```bash
docker compose down -v   # -v borra el volumen, o sea, los datos
docker compose up -d
```

---

## 4. La base de datos (`db/schema.sql`)

Sale directamente del **diagrama de clases** (paquete "Dominio"). Cada clase es una tabla.

### 4.1 Convenciones

- Nombres en `snake_case`: la clase `CompetenciaPuesto` es la tabla `competencia_puesto`,
  el atributo `nroCandidato` es la columna `nro_candidato`.
- Toda tabla tiene `id BIGSERIAL` como clave primaria (un número que se autoincrementa).
- Las relaciones son columnas `id_<otra_tabla>` con `REFERENCES` (clave foránea).
- Los **enums** se guardan como texto (`'TECNICA'`, `'ACTITUDINAL'`) y un `CHECK` impide
  valores inválidos.
- **Baja lógica:** nunca borramos puestos, preguntas, competencias, factores ni empresas.
  Les ponemos `fecha_baja`. `fecha_baja IS NULL` significa "activo".

### 4.2 Las tablas, agrupadas

| Grupo | Tablas | Comentario |
|---|---|---|
| Seguridad | `consultor`, `registro_auditoria` | El consultor tiene usuario y contraseña (encriptada). La auditoría registra quién dio de baja qué. |
| Catálogo | `competencia` → `factor` → `pregunta` → `opcion` | Cadena: una competencia tiene factores, un factor tiene preguntas, una pregunta tiene opciones (mínimo 2). |
| Puestos | `empresa` → `puesto` → `competencia_puesto` | Un puesto pide ciertas competencias con una ponderación requerida. |
| Candidatos | `candidato` | Documento (tipo + número) único. |
| Evaluación | `evaluacion` → `cuestionario` → `bloque` → `item_pregunta` → `item_opcion` | Una evaluación de un puesto genera un cuestionario por candidato. El cuestionario se divide en bloques de preguntas. Cada ítem es una "copia" de la pregunta/opción para ese candidato, con lo que respondió. |
| Resultados | `puntaje_competencia` → `puntaje_factor` | El puntaje que sacó el candidato en cada competencia y factor. |

### 4.3 Reglas que ya controla la base

Si las violás, la base tira error (y lo podés transformar en un error lindo para el usuario):

- `puesto`: código y nombre únicos **entre los activos**.
- `pregunta`: nombre y texto únicos **por factor**, entre las activas.
- `candidato`: `(tipo_documento, nro_documento)` único; `nro_candidato` único.
- `cuestionario`: `clave_ingreso` única; un solo cuestionario por candidato en cada evaluación.
- `evaluacion`: duración y cantidad de preguntas por bloque mayores a 0.

### 4.4 ¿Y si necesito cambiar una tabla?

Se puede, pero `schema.sql` lo usamos **todos**. Hacelo en un PR propio (sólo ese cambio),
avisá en el grupo, y acordate de actualizar también la entidad Java correspondiente.

---

## 5. Las entidades JPA (clases de dominio)

### 5.1 Qué son

Una **entidad** es una clase Java que representa una tabla. JPA (a través de Hibernate) se
encarga de traducir entre objetos y filas: vos hacés `puesto.getEmpresa().getNombre()` y él
arma el SQL. **Ya están todas creadas**, una por tabla, en el paquete de su módulo.

### 5.2 Cómo leer una entidad

```java
@Entity                         // "esta clase es una tabla"
@Table(name = "puesto")         // ...esta tabla
@Getter @Setter @NoArgsConstructor   // Lombok: genera getters, setters y constructor vacío
public class Puesto implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // el id lo pone la base
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)  // muchos puestos → una empresa
    @JoinColumn(name = "id_empresa")                      // columna de la FK
    private Empresa empresa;

    @Column(nullable = false)
    private String codigo;

    @OneToMany(mappedBy = "puesto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CompetenciaPuesto> competencias = new ArrayList<>();  // un puesto → muchas
    ...
}
```

Lo importante:

- **`@ManyToOne`** = "pertenezco a uno" (el puesto pertenece a una empresa).
- **`@OneToMany(mappedBy=...)`** = "tengo muchos" (el puesto tiene muchas competencias).
- **`cascade = ALL` + `orphanRemoval`**: cuando guardás el puesto se guardan sus
  `CompetenciaPuesto`; si sacás una de la lista, se borra. Lo usamos donde el diagrama
  dice composición (rombo negro): Pregunta→Opcion, Cuestionario→Bloque, etc.
- **`fetch = LAZY`**: la empresa no se carga de la base hasta que la usás. Ojo: si la usás
  fuera de una transacción, falla con `LazyInitializationException`. Por eso los servicios
  llevan `@Transactional` y devuelven DTOs, no entidades.
- **Enums** con `@Enumerated(EnumType.STRING)`: se guardan como texto.
- **Lombok** (`@Getter`, `@Setter`): no escribas getters/setters a mano. Si tu IDE marca
  error en los `get...`, instalá el plugin de Lombok y activá "annotation processing".

### 5.3 Dónde está cada entidad

| Paquete | Entidades | Enums |
|---|---|---|
| `common` | — (y la interfaz `Auditable`) | `Genero`, `TipoDocumento` |
| `auth` | `Consultor`, `RegistroAuditoria` | — |
| `catalogo` | `Competencia`, `Factor` | `TipoCompetencia` |
| `pregunta` | `Pregunta`, `Opcion` | `TipoPregunta` |
| `puesto` | `Empresa`, `Puesto`, `CompetenciaPuesto` | — |
| `evaluacion` | `Candidato`, `Evaluacion` | — |
| `cuestionario` | `Cuestionario`, `Bloque`, `ItemPregunta`, `ItemOpcion`, `PuntajeCompetencia`, `PuntajeFactor` | `EstadoCuestionario` |

`Empresa`, `Puesto`, `Competencia`, `Factor` y `Pregunta` implementan **`Auditable`**
(como en el diagrama), para poder registrar sus bajas en `registro_auditoria`.

---

## 6. Cómo se implementa un caso de uso (las capas)

Todo CU en el backend sigue el mismo camino:

```
Controller  →  Service  →  DAO  →  base de datos
(HTTP)         (reglas)     (consultas)
```

| Capa | Qué hace | Qué NO hace |
|---|---|---|
| **Controller** | Recibe el pedido HTTP, valida el formato (`@Valid`), llama al servicio y devuelve la respuesta. | No tiene lógica de negocio ni toca DAOs. |
| **Service** | Las reglas: validar unicidad, sumar ponderaciones, calcular puntajes. Lanza `NegocioException` si algo está mal. Convierte entidades ↔ DTOs. | No sabe nada de HTTP. |
| **DAO** | Consultas a la base. Es una interfaz; Spring arma la implementación sola. | No tiene reglas. |
| **DTO** | Lo que viaja en el JSON (entrada y salida). Ya están definidos en el diagrama. | No son entidades: nunca devuelvas una entidad en el controller. |

### 6.1 Ejemplo completo (CU 09 – alta de puesto, simplificado)

**DAO** — `puesto/PuestoDAO.java`

```java
public interface PuestoDAO extends JpaRepository<Puesto, Long> {
    // Spring entiende el nombre del método y arma la consulta sola
    boolean existsByCodigoAndFechaBajaIsNull(String codigo);
}
```

> `JpaRepository` ya trae `findById`, `findAll`, `save`, `deleteById`, `count`, etc.
> (son los métodos de la interfaz `DAO<T, ID>` del diagrama).
> Si la consulta es complicada, usá `@Query("select p from Puesto p where ...")`.

**DTOs** — `puesto/AltaPuestoDTO.java` (tal cual el diagrama)

```java
public record AltaPuestoDTO(
        @NotBlank String codigo,
        @NotBlank String nombre,
        String descripcion,
        @NotNull Long idEmpresa,
        @NotEmpty List<CompetenciaPuestoDTO> caracteristicas) {}
```

**Service** — `puesto/ServicioPuesto.java`

```java
@Service
public class ServicioPuesto {

    private final PuestoDAO puestoDAO;
    private final EmpresaDAO empresaDAO;

    public ServicioPuesto(PuestoDAO puestoDAO, EmpresaDAO empresaDAO) {   // inyección por constructor
        this.puestoDAO = puestoDAO;
        this.empresaDAO = empresaDAO;
    }

    @Transactional
    public PuestoResumenDTO darDeAltaPuesto(AltaPuestoDTO datos) {
        if (puestoDAO.existsByCodigoAndFechaBajaIsNull(datos.codigo())) {
            throw new NegocioException(HttpStatus.CONFLICT, "PUESTO_DUPLICADO",
                    "Ya existe un puesto con el código " + datos.codigo());
        }
        Empresa empresa = empresaDAO.findById(datos.idEmpresa())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND,
                        "EMPRESA_INEXISTENTE", "La empresa no existe"));
        Puesto puesto = new Puesto();
        puesto.setCodigo(datos.codigo());
        puesto.setNombre(datos.nombre());
        puesto.setEmpresa(empresa);
        // ... armar las CompetenciaPuesto y agregarlas a puesto.getCompetencias()
        puestoDAO.save(puesto);
        return new PuestoResumenDTO(puesto.getId(), puesto.getCodigo(),
                puesto.getNombre(), empresa.getNombre());
    }
}
```

**Controller** — `puesto/PuestoController.java`

```java
@RestController
@RequestMapping("/api/puestos")
public class PuestoController {

    private final ServicioPuesto servicioPuesto;

    public PuestoController(ServicioPuesto servicioPuesto) {
        this.servicioPuesto = servicioPuesto;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PuestoResumenDTO alta(@Valid @RequestBody AltaPuestoDTO datos) {
        return servicioPuesto.darDeAltaPuesto(datos);
    }
}
```

¡Y listo! No hace falta registrar nada en ningún lado: Spring encuentra las clases solas
por las anotaciones (`@Service`, `@RestController`).

### 6.2 Nombres

Usamos los nombres del diagrama: `ServicioPuesto`, `PuestoDAO`, `AltaPuestoDTO`,
métodos en español (`darDeAltaPuesto`). Controllers: `<Módulo>Controller`.

---

## 7. Manejo de errores (ya resuelto)

No hace falta que hagas `try/catch` en los controllers. El flujo es:

1. En el servicio, cuando una regla falla:
   ```java
   throw new NegocioException(HttpStatus.CONFLICT, "PUESTO_DUPLICADO", "Ya existe ...");
   ```
2. `common/ManejadorGlobalExcepciones` la atrapa y responde siempre con el mismo formato:
   ```json
   { "codigo": "PUESTO_DUPLICADO", "mensaje": "Ya existe ...", "detalles": [] }
   ```
3. Si falla una validación de `@Valid` (por ejemplo `@NotBlank`), responde 400 con
   `codigo: "VALIDACION"` y en `detalles` cada campo que falló.

El frontend sólo tiene que mostrar `mensaje`. Qué código HTTP usar en cada caso está en
[api.md](api.md#errores) (400 inválido, 404 no existe, 409 duplicado...).

---

## 8. Autenticación (ya resuelta para el consultor)

Usamos **Spring Security con sesión**, como en el apunte de la cátedra (14-Spring boot).

### 8.1 Cómo funciona

1. El frontend manda `POST /api/auth/login` con `{ "usuario": "ADMIN", "contrasenia": "admin123" }`.
2. Spring Security busca al consultor en la base (`ConsultorUserDetailsService`), compara la
   contraseña con el hash BCrypt guardado y, si está bien, **crea una sesión**.
3. El backend responde con una **cookie** `JSESSIONID`. El navegador la guarda y la manda
   sola en cada pedido siguiente: así el backend sabe quién sos.
4. `POST /api/auth/logout` cierra la sesión. `GET /api/auth/yo` dice quién está logueado.

### 8.2 Qué está protegido

| URL | Acceso |
|---|---|
| `/api/auth/login`, Swagger | Público |
| Todo el resto de `/api/**` | Sólo consultor logueado (si no, **401**) |

O sea: **tus endpoints ya quedan protegidos solos**, no tenés que hacer nada.

### 8.3 Saber quién está logueado

Si tu CU necesita el consultor (por ejemplo, para registrar quién dio de baja una pregunta
o quién creó una evaluación), pedí el `Principal` en el controller:

```java
@DeleteMapping("/{id}")
public void baja(@PathVariable Long id, Principal principal) {
    servicioPregunta.darDeBajaPregunta(id, principal.getName());  // "ADMIN"
}
```

Y en el servicio buscás el consultor con `consultorDAO.findByNombreUsuario(usuario)`.

### 8.4 Desde el frontend

Como el frontend (puerto 3000) y la API (8080) son "sitios distintos", el navegador no
manda la cookie a menos que se lo pidas. **Todos los `fetch` llevan `credentials: "include"`**:

```ts
const res = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/puestos`, {
  credentials: "include",
});
```

(El backend ya tiene CORS configurado para aceptar `localhost:3000` con cookies.)

### 8.5 Probar con Swagger o curl

En Swagger: primero ejecutá `POST /api/auth/login`; el navegador guarda la cookie y los
demás endpoints ya funcionan. Con curl:

```bash
curl -c cookies.txt -H 'Content-Type: application/json' \
     -d '{"usuario":"ADMIN","contrasenia":"admin123"}' http://localhost:8080/api/auth/login
curl -b cookies.txt http://localhost:8080/api/auth/yo
```

### 8.6 Pendiente

- **Login del candidato** con su clave de acceso (rol `CANDIDATO`, para el CU 26). Lo
  coordinan integrante 1 y 5.
- **CSRF** está desactivado (lo más simple para una API). Si la cátedra lo exige, se activa.

---

## 9. El contrato de la API (`docs/api.md`)

Ahí están las **convenciones** que todos respetamos (resumen):

- URLs con prefijo `/api`, en plural: `/api/puestos`, `/api/puestos/{id}`.
- `GET` consultar, `POST` alta, `PUT` modificar, `DELETE` baja lógica.
- Filtros por query: `/api/preguntas?idFactor=3&nombre=lider`.
- JSON en camelCase; fechas ISO (`2026-11-18`, `2026-11-18T10:30:00`).

**Tu tarea:** apenas definas tus endpoints, agregalos a la tabla de `api.md`
(método + URL + DTO de entrada/salida). Así quien depende de vos sabe qué llamar sin esperar
a que lo termines. Ejemplo de fila:

```
| 2 | POST /api/puestos | AltaPuestoDTO → PuestoResumenDTO |
```

---

## 10. Datos de prueba (`db/seed.sql`)

Cada integrante agrega **su propia sección** con los datos que necesita para probar:

```sql
-- ===== Integrante 2 — Puestos, competencias, factores =====
INSERT INTO empresa (nombre) VALUES ('Acme SA');
INSERT INTO competencia (codigo, nombre, tipo) VALUES ('LID', 'Liderazgo', 'ACTITUDINAL');
...
```

- Ya está la sección del integrante 1 con el consultor `ADMIN` / `admin123`.
- Usá subconsultas en vez de ids fijos cuando dependas de datos de otro:
  `(SELECT id FROM competencia WHERE codigo = 'LID')`.
- Después de cambiar el seed: `docker compose down -v && docker compose up -d`.

---

## 11. Quién hace qué y de quién dependés

| Integrante | CUs | Paquetes principales | Necesita de |
|---|---|---|---|
| 1 | 01 Autenticar, 28 Orden de mérito | `auth`, `common`, reportes | Puntajes que calcula el 5 |
| 2 | 09 Puesto, 13 Competencia, 17 Factor | `puesto`, `catalogo` | — (es la base de la cadena) |
| 3 | 20–23 Preguntas (ABM) | `pregunta` | Listado de competencias/factores del 2 |
| 4 | 24, 29 Opciones, 06 Importar candidatos | `pregunta` (opciones), `evaluacion` (candidatos) | Preguntas del 3 |
| 5 | 25 Evaluar candidatos, 26 Completar cuestionario | `evaluacion`, `cuestionario` | Puestos (2), preguntas y opciones (3, 4), candidatos (4), login de candidato (1) |

**Para no bloquearte:** no esperes a que el otro termine. Las entidades y tablas ya existen;
cargá en tu sección del seed los datos que necesites (competencias, preguntas, etc.) y
trabajá contra esos. Cuando el otro termine su pantalla, todo encaja.

Si dos personas tocan el mismo paquete (3 y 4 en `pregunta`), avisen antes de modificar
la misma clase.

---

## 12. Checklist para empezar hoy

1. Cloná el repo y pasate a `develop` ([GUIA-GIT.md](GUIA-GIT.md)).
2. Levantá la base, el backend y entrá a Swagger (sección 3).
3. Probá el login con `ADMIN` / `admin123` (sección 8.5).
4. Creá tu rama: `git checkout -b feature/cu09-alta-puesto`.
5. Mirá en el diagrama de clases tu servicio, tu DAO y tus DTOs.
6. Implementá DAO → Service → Controller (sección 6).
7. Agregá tus endpoints a `docs/api.md` y tus datos a `db/seed.sql`.
8. Tests de tu servicio en `api/src/test/java/...` y `mvn test`.
9. Commit, push y PR a `develop` (GUIA-GIT).
