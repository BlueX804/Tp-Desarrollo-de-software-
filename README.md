# Capit@l Humano — Evaluación de Perfiles (TP Desarrollo de Software 2026)

> **¿Recién llegás?** Leé [docs/GUIA-GIT.md](docs/GUIA-GIT.md) (cómo usar el repo) y
> [docs/GUIA-PROYECTO.md](docs/GUIA-PROYECTO.md) (qué está hecho y cómo implementar tu parte).

Monorepo:

```
/api        Spring Boot 3 (Java 21, Maven) — lógica de negocio + DAO + API REST
/frontend   Next.js (TypeScript) — interfaz web
/db         schema.sql (tablas) + seed.sql (datos de prueba)
/docs       contrato de API (docs/api.md), diagramas de Diseño de Sistemas
```

## Requisitos
Java 21 · Maven 3.9+ · Node 20+ · Docker (para PostgreSQL)

## Puesta en marcha

```bash
# 1) Base de datos (crea tablas y carga el seed la primera vez)
docker compose up -d

# 2) Backend  → http://localhost:8080  (Swagger: /swagger-ui.html)
cd api && mvn spring-boot:run

# 3) Frontend → http://localhost:3000  (ver frontend/SETUP.md la primera vez)
cd frontend && npm install && npm run dev
```

Reiniciar la BD desde cero (re-ejecuta schema y seed):
```bash
docker compose down -v && docker compose up -d
```

Usuario de prueba: `ADMIN` / `admin123`

## Tests y cobertura
```bash
cd api && mvn test        # reporte JaCoCo en api/target/site/jacoco/index.html
```

## Importar candidatos (CU 06)

La importaci?n es parcial: guarda las filas v?lidas y devuelve el conteo y el motivo de rechazo por fila. Los endpoints requieren sesi?n de consultor.

```bash
curl -c cookies.txt -H "Content-Type: application/json" -d '{"usuario":"ADMIN","contrasenia":"admin123"}' http://localhost:8080/api/auth/login
curl -b cookies.txt -F "archivo=@db/candidatos_ejemplo.csv" http://localhost:8080/api/candidatos/importar
```

La pantalla est? en http://localhost:3000/candidatos/importar.

## Arquitectura (capas)
`Controller (REST)` → `Service (lógica de negocio)` → `Dao (interfaz)` → `DaoJpa`.
El servicio nunca conoce JPA; el controller nunca contiene lógica. Un paquete por módulo
(`auth`, `catalogo`, `pregunta`, `puesto`, `evaluacion`, `cuestionario`).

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
