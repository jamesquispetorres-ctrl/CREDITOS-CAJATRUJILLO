# Sistema de Gestión y Seguimiento de Solicitudes de Crédito – Caja Trujillo

Proyecto académico del curso **Análisis y Diseño de Sistemas de Información**.
Aplicación web que permite registrar clientes y solicitudes de crédito, evaluarlas, aprobarlas o rechazarlas y hacer su seguimiento, aplicando explícitamente los patrones **MVC**, **DAO** y **Arquitectura en Capas** sobre una base de datos **MySQL**.

> Proyecto con fines educativos. No usa la marca ni el logo reales de la institución; los clientes y DNI son ficticios.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Vista (frontend) | React 18 + Vite 5 + React Router 6 + Axios |
| Controlador / Negocio / Datos (backend) | Java 17, Spring Boot 3.4, Spring Web, Spring JDBC (**JdbcTemplate**), Bean Validation |
| Seguridad | Spring Security + JWT (jjwt) + BCrypt |
| Base de datos | MySQL 8 (esquema `bd_creditos`) |
| Pruebas | JUnit 5 + Mockito, colección Postman |

## Requisitos

- **JDK 17 o superior** (`java -version`)
- **MySQL 8+** en `localhost:3306`
- **Node.js 18+** y npm (`node -v`)
- Maven **no** es necesario: el backend incluye Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Estructura del repositorio

```
caja-trujillo-creditos/
├── database/
│   ├── schema.sql              # Modelo físico (crea bd_creditos y sus 7 tablas)
│   └── data.sql                # Datos de prueba
├── backend/                    # API REST Spring Boot (paquete pe.cajatrujillo.creditos)
├── frontend/                   # Aplicación React (Vite)
└── docs/
    ├── arquitectura.md         # Explicación de MVC, DAO y Capas + recorrido del CU04
    └── postman_collection.json # Colección de endpoints
```

## 1. Crear la base de datos

Desde una terminal (ajuste la ruta de `mysql` si no está en el PATH):

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "source database/schema.sql"
mysql -u root -p --default-character-set=utf8mb4 -e "source database/data.sql"
```

O bien abra ambos archivos en **MySQL Workbench** y ejecútelos en orden (`schema.sql` y luego `data.sql`).

> `schema.sql` elimina y vuelve a crear `bd_creditos`; úselo también para reiniciar los datos de prueba.

## 2. Configurar la conexión

El backend lee el usuario y la clave de MySQL de (en este orden de prioridad):

1. `backend/src/main/resources/application-local.properties` (no se sube a Git):
   ```properties
   spring.datasource.username=root
   spring.datasource.password=SU_CLAVE
   ```
2. Variables de entorno `DB_USER` y `DB_PASSWORD`.
3. Valores por defecto `root` / `root`.

## 3. Ejecutar el backend (puerto 8080)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Ejecutar las pruebas unitarias:

```powershell
cd backend
.\mvnw.cmd test
```

## 4. Ejecutar el frontend (puerto 5173)

```powershell
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173**. Si el backend corre en otra URL, cree `frontend/.env` con `VITE_API_URL=http://host:puerto/api`.

## Usuarios de prueba

Todos con contraseña **`123456`** (guardada con BCrypt en la BD).

| Usuario | Rol | Opciones del menú |
|---|---|---|
| `asesor` | ASESOR | Dashboard, Clientes (registro y consulta), Nueva solicitud, Solicitudes (detalle, cambio de estado) |
| `analista` | ANALISTA | Dashboard, Clientes (consulta), Solicitudes, Evaluación |
| `aprobador` | APROBADOR | Dashboard, Solicitudes, Resultado, Reportes |
| `admin` | ADMIN | Dashboard, Reportes, Usuarios |

## Casos de uso implementados

| CU | Descripción | Rol | Pantalla | Endpoint principal |
|---|---|---|---|---|
| CU01 | Autenticar usuario | Todos | Login | `POST /api/auth/login` |
| CU02 | Registrar cliente | Asesor | Clientes | `POST /api/clientes` |
| CU03 | Consultar cliente | Asesor, Analista | Clientes | `GET /api/clientes?documento=&nombre=` |
| CU04 | Registrar solicitud (con adjuntos) | Asesor | Nueva solicitud | `POST /api/solicitudes` (multipart) |
| CU05 | Consultar solicitudes | Asesor, Analista, Aprobador | Solicitudes / Detalle | `GET /api/solicitudes?estado=&desde=&hasta=&cliente=` |
| CU06 | Actualizar estado | Asesor, Analista | Detalle | `PUT /api/solicitudes/{id}/estado` |
| CU07 | Registrar evaluación | Analista | Evaluación | `POST /api/evaluaciones` |
| CU08 | Registrar resultado | Aprobador | Resultado | `POST /api/evaluaciones/solicitud/{id}/resultado` |
| CU09 | Realizar seguimiento | Asesor, Analista, Aprobador | Detalle (línea de tiempo) | `GET /api/solicitudes/{id}/historial` |
| CU10 | Generar reportes (gráfico, CSV, PDF) | Aprobador, Admin | Reportes | `GET /api/reportes/por-estado`, `/csv` |
| CU11 | Gestionar usuarios y roles | Admin | Usuarios | `GET/POST/PUT /api/usuarios`, `PATCH /api/usuarios/{id}/estado` |

## Reglas de estado

Flujo general: **Registrada → En evaluación → Observada → Aprobada / Rechazada**.

- Cambio manual (CU06): Registrada → En evaluación / Observada; En evaluación → Observada; Observada → En evaluación / Registrada.
- Aprobada y Rechazada solo se asignan con CU08, exigen una evaluación previa y que la solicitud esté *En evaluación*. Una vez cerradas no admiten cambios.
- Cada cambio de estado inserta un registro en `historial_estado` con fecha y comentario.

## Archivos adjuntos

Se guardan en `backend/uploads/` (PDF, JPG o PNG, máx. 5 MB c/u). La tabla `documento` almacena solo los metadatos (tipo, nombre de archivo y fecha de carga).

## Postman

Importe `docs/postman_collection.json`. Ejecute primero un *Login* (guarda el token en la variable `{{token}}`) y luego cualquier otra petición.

## Documentación de arquitectura

Ver [`docs/arquitectura.md`](docs/arquitectura.md): patrones MVC, DAO y Capas, árbol de paquetes y recorrido completo del CU04.
