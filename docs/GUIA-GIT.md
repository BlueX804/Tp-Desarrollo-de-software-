# Guía de Git y GitHub para el grupo

Esta guía explica, paso a paso y desde cero, cómo conectarte al repositorio, hacer cambios,
subirlos y pedir que se integren. Si nunca usaste git, leela entera una vez; después usá
la **sección 9 (resumen)** como machete.

Repositorio: `git@github.com:BlueX804/Tp-Desarrollo-de-software-.git`

---

## 1. Conceptos básicos (en criollo)

- **Repositorio (repo):** la carpeta del proyecto + todo su historial de cambios.
  Hay uno **remoto** (en GitHub, compartido) y cada uno tiene una copia **local** en su compu.
- **Commit:** una "foto" de los cambios que hiciste, con un mensaje que explica qué hiciste.
  Los commits se guardan en tu compu hasta que los subís.
- **Rama (branch):** una línea de trabajo paralela. Podés hacer commits en tu rama sin
  afectar a los demás. Después se "juntan" (merge).
- **Push:** subir tus commits locales a GitHub.
- **Pull:** bajar los commits nuevos que subieron otros.
- **Pull Request (PR):** un pedido en GitHub que dice "quiero meter los cambios de mi rama
  en `develop`". Otro integrante lo revisa y lo aprueba.
- **`origin`:** el nombre que git le da al repo remoto (GitHub).

### Las ramas del proyecto

```
main       ●───────────────────────────●────────▶   sólo entregas
            \                         /
develop      ●──────●───────●────────●──────────▶   integración (lo que funciona)
                     \     /  \     /
feature/cu09-...      ●──●     \   /                tu trabajo
feature/cu20-...                ●─●                 trabajo de otro
```

- **`main`**: lo que se entrega a la cátedra. Nadie trabaja directo acá.
- **`develop`**: donde se junta el trabajo de todos. Siempre debería compilar.
- **`feature/cuXX-descripcion`**: una rama por cada cosa que hacés. Sale de `develop` y
  vuelve a `develop` por PR.

---

## 2. Configuración inicial (una sola vez por compu)

### 2.1 Decile a git quién sos

Esto aparece como autor en tus commits. Usá el mismo mail que en GitHub.

```bash
git config --global user.name "Tu Nombre"
git config --global user.email "tu-mail@ejemplo.com"
```

### 2.2 Conectar tu compu con GitHub (clave SSH)

GitHub necesita saber que sos vos cuando subís cambios. La forma más cómoda es una
**clave SSH**: un par de archivos (uno privado que queda en tu compu, uno público que le
das a GitHub).

```bash
# 1) ¿Ya tenés una? Si este comando muestra un archivo .pub, saltá al paso 3
ls ~/.ssh/*.pub

# 2) Crear una (Enter a todo)
ssh-keygen -t ed25519 -C "tu-mail@ejemplo.com"

# 3) Mostrar la clave pública para copiarla
cat ~/.ssh/id_ed25519.pub
```

4. En GitHub: tu foto → **Settings** → **SSH and GPG keys** → **New SSH key** → pegás lo
   que copiaste.
5. Probá: `ssh -T git@github.com` → debería decir *"Hi tu-usuario! You've successfully authenticated"*.

> En Windows, estos comandos se corren en **Git Bash** (viene con Git for Windows).

### 2.3 Pedir acceso al repo

El dueño del repo te tiene que agregar como colaborador
(GitHub → repo → Settings → Collaborators). Aceptá la invitación que te llega por mail.

---

## 3. Bajar el repositorio (clonar)

```bash
cd donde/quieras/guardar/el/proyecto
git clone git@github.com:BlueX804/Tp-Desarrollo-de-software-.git
cd Tp-Desarrollo-de-software-
git checkout develop
```

- `clone` baja todo el repo y crea la carpeta.
- `checkout develop` te pone en la rama `develop` (por defecto quedás en `main`).

Para ver en qué rama estás en cualquier momento:

```bash
git status
```

### Si ya tenías la carpeta sin git

```bash
git init
git remote add origin git@github.com:BlueX804/Tp-Desarrollo-de-software-.git
git fetch origin
git checkout develop
```

---

## 4. El ciclo de trabajo diario

Este es el ciclo que vas a repetir para cada CU o tarea.

### Paso 1 — Actualizar `develop`

Antes de empezar algo nuevo, traé lo último que subieron los demás:

```bash
git checkout develop
git pull
```

### Paso 2 — Crear tu rama

```bash
git checkout -b feature/cu09-alta-puesto
```

`-b` crea la rama y te cambia a ella. Nombre: `feature/cuXX-descripcion-corta`, en
minúsculas y con guiones.

### Paso 3 — Programar y ver qué cambió

Trabajá normalmente en tu IDE. Cuando quieras ver qué tocaste:

```bash
git status        # qué archivos cambiaron / son nuevos
git diff          # qué líneas cambiaron exactamente
```

### Paso 4 — Hacer un commit

Un commit tiene dos pasos: **elegir** qué archivos van (`add`) y **guardar** la foto (`commit`).

```bash
git add api/src/main/java/com/capitalhumano/puesto/   # una carpeta o archivo
# o, si querés agregar todo lo que cambiaste:
git add .

git commit -m "feat(puesto): alta de puesto con validación de unicidad"
```

Hacé commits **chicos y seguidos** (cada vez que algo funciona), no uno gigante al final.
Revisá con `git status` que no estés agregando cosas que no van (ver sección 7).

### Paso 5 — Subir tu rama (push)

La primera vez:

```bash
git push -u origin feature/cu09-alta-puesto
```

`-u` deja "vinculada" tu rama local con la de GitHub; desde ahí en adelante alcanza con:

```bash
git push
```

Subí seguido aunque no hayas terminado: es tu backup y los demás pueden ver cómo vas.

### Paso 6 — Abrir el Pull Request

1. Entrá al repo en GitHub. Va a aparecer un cartel amarillo *"feature/... had recent
   pushes — Compare & pull request"*. Clic ahí.
   (Si no aparece: pestaña **Pull requests** → **New pull request**.)
2. **base: `develop`** ← **compare: tu rama**. ¡Fijate que la base sea `develop` y no `main`!
3. Título: igual que un commit (`feat(puesto): alta de puesto`).
4. Descripción: copiá la plantilla del archivo `.github` del repo y completala
   (qué hace, qué CU, cómo probarlo, checklist).
5. A la derecha, en **Reviewers**, elegí a un compañero.
6. **Create pull request**.

### Paso 7 — Revisión y merge

- El revisor mira el código en la pestaña **Files changed**, deja comentarios y aprueba
  (**Review changes → Approve**).
- Si te piden cambios: los hacés en **la misma rama**, commit y `git push`. El PR se
  actualiza solo.
- Con la aprobación, se hace **Merge pull request**. Después podés borrar la rama
  (GitHub ofrece el botón).
- Volvé al paso 1 para la próxima tarea.

---

## 5. Conventional Commits (cómo escribir los mensajes)

Formato: `tipo(módulo): descripción en minúscula, en presente`

| Tipo | Cuándo | Ejemplo |
|---|---|---|
| `feat` | Funcionalidad nueva | `feat(pregunta): baja lógica con auditoría` |
| `fix` | Arreglo de un error | `fix(puesto): validar ponderaciones vacías` |
| `test` | Sólo tests | `test(cuestionario): cálculo de puntaje por factor` |
| `docs` | Documentación | `docs(api): endpoints de puestos` |
| `refactor` | Reordenar código sin cambiar qué hace | `refactor(catalogo): extraer conversión a DTO` |
| `chore` | Configuración, dependencias, varios | `chore: agregar lombok al pom` |

¿Por qué? Porque al mirar el historial (`git log --oneline`) se entiende de un vistazo
qué hizo cada uno, y es fácil encontrar cuándo se rompió algo.

---

## 6. Traer cambios de `develop` a tu rama

Mientras trabajás, otros mergean cosas en `develop`. Para tenerlas en tu rama (por ejemplo,
porque necesitás algo que hizo otro, o porque GitHub te dice que el PR tiene conflictos):

```bash
git checkout develop
git pull
git checkout feature/cu09-alta-puesto
git merge develop
```

### ¿Y si hay conflictos?

Un **conflicto** pasa cuando vos y otro cambiaron las mismas líneas. Git no sabe cuál dejar
y te pregunta. El archivo queda así:

```
<<<<<<< HEAD
    private String nombre;          ← tu versión
=======
    private String nombreCompleto;  ← la versión de develop
>>>>>>> develop
```

1. `git status` te dice qué archivos tienen conflicto.
2. Abrilos, dejá el código correcto y **borrá las marcas** `<<<<<<<`, `=======`, `>>>>>>>`.
   (IntelliJ y VS Code tienen botones "Accept current / incoming / both" que ayudan.)
3. Marcalo como resuelto y terminá el merge:
   ```bash
   git add archivo-que-arreglaste
   git commit
   ```
4. Compilá y probá antes de hacer `push`.

Ante la duda, preguntale al que hizo el otro cambio. Nunca resuelvas un conflicto borrando
el trabajo de otro "porque sí".

---

## 7. Qué NO subir

El archivo `.gitignore` ya ignora lo generado (`target/`, `node_modules/`, `.next/`,
`.idea/`, `.env.local`...). Igual, antes de cada commit mirá `git status` y nunca subas:

- Contraseñas, tokens o claves de API (por ejemplo la clave de la IA): van en `.env.local`.
- Archivos `.zip`, exportaciones o binarios.
- Configuración personal del IDE.

---

## 8. Problemas comunes

| Situación | Qué hacer |
|---|---|
| Hice cambios en `develop` sin querer (todavía sin commit) | `git checkout -b feature/mi-rama` — los cambios se vienen con vos a la rama nueva. |
| Hice commit en `develop` sin querer (sin push) | `git branch feature/mi-rama` (crea la rama con ese commit), `git reset --hard origin/develop` (deja develop como en GitHub), `git checkout feature/mi-rama`. |
| Me equivoqué en el mensaje del último commit (sin push) | `git commit --amend -m "mensaje correcto"` |
| Me olvidé un archivo en el último commit (sin push) | `git add archivo` y `git commit --amend --no-edit` |
| Quiero descartar los cambios de un archivo | `git restore archivo` (¡se pierden!) |
| Quiero guardar cambios a medias para cambiar de rama | `git stash` (guarda) … `git stash pop` (los recupera) |
| `push` rechazado: *"Updates were rejected"* | Alguien subió antes a tu rama: `git pull` y después `git push`. |
| `Permission denied (publickey)` | Tu clave SSH no está en GitHub (sección 2.2). |
| Quiero ver el historial | `git log --oneline --graph --all` |

**Nunca uses `git push --force`** sobre `develop` o `main`: borra el trabajo de otros.

---

## 9. Resumen (machete)

```bash
# Empezar una tarea
git checkout develop
git pull
git checkout -b feature/cuXX-descripcion

# Mientras trabajás (repetir)
git status
git add .
git commit -m "feat(modulo): qué hiciste"
git push            # la primera vez: git push -u origin feature/cuXX-descripcion

# Traer lo nuevo de develop
git checkout develop && git pull && git checkout - && git merge develop

# Terminar: abrir PR en GitHub  →  base: develop  ←  tu rama  →  pedir revisor
```

Reglas del grupo (también en el README):

1. Nadie hace commits directo a `main` ni a `develop`; todo entra por PR.
2. Todo PR va a `develop` y lo aprueba otra persona.
3. Commits con Conventional Commits.
4. Cambios a `db/schema.sql` en un PR aparte y avisando al grupo.
5. Cada uno carga sus datos de prueba en su sección de `db/seed.sql`.
