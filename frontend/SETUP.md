# Configuración del frontend

## Requisitos

Node.js 26.14 LTS (incluye npm; versión fijada en `.nvmrc`). Comprobá `node --version` y `npm --version`. Si PowerShell no encuentra `npm` aunque Node esté instalado, abrí una terminal nueva o agregá la carpeta `C:\Program Files\nodejs` al `PATH`. En PowerShell también podés invocar `npm.cmd`.

## Instalar y ejecutar en Windows

Desde la raíz del repositorio:

```powershell
cd frontend
Copy-Item .env.example .env.local   # solo la primera vez
npm install
npm run dev
```

La interfaz se publica en <http://localhost:3000>. `npm install` descarga las dependencias declaradas en `package.json` dentro de `frontend/node_modules`.

## Configuración de la API

`.env.example` define `NEXT_PUBLIC_API_URL=http://localhost:8080`. La API permite CORS desde `http://localhost:3000`; iniciá primero PostgreSQL y Spring Boot. En Docker, PostgreSQL queda en el puerto local 5433; el puerto 5432 corresponde a una instalación local opcional. La página de CU06 es `/candidatos/importar`; para CU24/CU29, abrí `/preguntas/opciones` e ingresá el ID de la pregunta. Los casos documentados que aún no tienen frontend se muestran en `/funcionalidades-en-proceso`; CU028 también está disponible directamente en `/orden-meritos`. Estas pantallas son vistas previas no operativas.

El menú principal organiza los accesos en **Evaluaciones**, **Reportes** y **Parámetros del sistema**. Dentro de cada área se agrupan las pantallas implementadas y las vistas previas de los casos que continúan en desarrollo; el enlace **Cerrar sesión** permanece al pie del menú.

Ver [documentación de CU06](../docs/cu06-importar-candidatos.md), [documentación de CU24/CU29](../docs/cu24-cu29-opciones.md) y [configuración local](../docs/configuracion-local.md).
