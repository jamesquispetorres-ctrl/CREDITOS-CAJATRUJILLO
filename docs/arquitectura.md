# Arquitectura del sistema

**Sistema de Gestión y Seguimiento de Solicitudes de Crédito – Caja Trujillo**
Curso: Análisis y Diseño de Sistemas de Información

Este documento explica cómo se aplicaron los patrones **MVC**, **DAO** y **Arquitectura en Capas**, presenta el árbol de paquetes y recorre el caso de uso **CU04 Registrar solicitud de crédito** desde la Vista hasta la base de datos, con los nombres reales de las clases.

---

## 1. Visión general

```
┌──────────────────────────────────────────────────────────────────────────┐
│  VISTA (React + Vite)                         frontend/src/pages/*.jsx   │
│  Pantallas, validaciones de formulario, menú por rol                     │
└───────────────▲───────────────────────────────┬──────────────────────────┘
                │ JSON / HTTP (Axios + JWT)     │
┌───────────────┴───────────────────────────────▼──────────────────────────┐
│  CAPA DE PRESENTACIÓN – CONTROLADOR (MVC)     ...creditos.controller     │
│  @RestController: recibe la petición, valida DTO (@Valid), aplica        │
│  @PreAuthorize por rol y delega en el servicio                           │
├──────────────────────────────────────────────────────────────────────────┤
│  CAPA DE NEGOCIO                               ...creditos.service(.impl)│
│  Reglas: estados permitidos, documento duplicado, evaluación previa,     │
│  motivo de rechazo, historial; transacciones (@Transactional)            │
├──────────────────────────────────────────────────────────────────────────┤
│  CAPA DE ACCESO A DATOS – DAO                  ...creditos.dao(.impl)    │
│  Interfaz por entidad + implementación con JdbcTemplate (SQL explícito)  │
└───────────────────────────────────────────────┬──────────────────────────┘
                                                │ JDBC
                                     ┌──────────▼──────────┐
                                     │  MySQL bd_creditos  │
                                     └─────────────────────┘
   Transversales:  model (MODELO del MVC) · dto · config (seguridad/JWT/CORS) · exception
```

Regla de dependencia: cada capa solo conoce a la capa inmediatamente inferior **a través de interfaces**.
`Controller → Service (interfaz) → DAO (interfaz) → MySQL`. Ningún controller usa un DAO ni escribe SQL; ningún DAO contiene reglas de negocio.

---

## 2. Patrón MVC

| Elemento MVC | Dónde está | Ejemplos |
|---|---|---|
| **Modelo** | `pe.cajatrujillo.creditos.model` | `Cliente`, `SolicitudCredito`, `Evaluacion`, `HistorialEstado`, `EstadoSolicitud` (reglas del ciclo de vida) |
| **Vista** | `frontend/src/pages` y `frontend/src/components` (React) | `NuevaSolicitud.jsx`, `DetalleSolicitud.jsx`, `Layout.jsx`, `LineaTiempo` |
| **Controlador** | `pe.cajatrujillo.creditos.controller` | `SolicitudController`, `ClienteController`, `EvaluacionController` |

- La **Vista** no accede a la base de datos: solo envía/recibe JSON por HTTP (`frontend/src/api/services.js`).
- El **Controlador** traduce la petición HTTP a una llamada de negocio y devuelve el Modelo (o un DTO) serializado en JSON.
- El **Modelo** son POJOs que representan las tablas; `EstadoSolicitud` encapsula los estados y las transiciones válidas.

## 3. Patrón DAO

Cada entidad tiene **una interfaz DAO** (contrato) y **una implementación** con `JdbcTemplate`:

| Tabla | Interfaz (`dao`) | Implementación (`dao.impl`) |
|---|---|---|
| rol | `RolDAO` | `RolDAOImpl` |
| usuario | `UsuarioDAO` | `UsuarioDAOImpl` |
| cliente | `ClienteDAO` | `ClienteDAOImpl` |
| solicitud_credito | `SolicitudCreditoDAO` | `SolicitudCreditoDAOImpl` |
| documento | `DocumentoDAO` | `DocumentoDAOImpl` |
| evaluacion | `EvaluacionDAO` | `EvaluacionDAOImpl` |
| historial_estado | `HistorialEstadoDAO` | `HistorialEstadoDAOImpl` |

Características:
- **SQL explícito** con parámetros `?` (evita inyección SQL) y `RowMapper` para convertir filas en objetos del Modelo.
- `GeneratedKeyHolder` para obtener el `AUTO_INCREMENT` generado al insertar.
- Los servicios dependen de la **interfaz**, no de la implementación (inyección por constructor). Por eso en las pruebas unitarias los DAO se reemplazan por *mocks* de Mockito sin tocar la base de datos.
- No se usa Spring Data JPA: todo el acceso a datos pasa por los DAO.

## 4. Arquitectura en capas

| Capa | Paquete | Responsabilidad | Ejemplo de regla |
|---|---|---|---|
| Presentación | `controller` (+ `dto` de entrada) | HTTP, validación de formato (`@Valid`), autorización por rol (`@PreAuthorize`) | Solo `ASESOR` puede `POST /api/solicitudes` |
| Negocio | `service` / `service.impl` | Casos de uso, reglas, transacciones | Una solicitud Aprobada/Rechazada no cambia de estado |
| Acceso a datos | `dao` / `dao.impl` | CRUD con SQL sobre MySQL | `INSERT INTO solicitud_credito ...` |
| Transversal | `config`, `exception`, `model`, `dto` | Seguridad JWT, CORS, errores en español, entidades | `GlobalExceptionHandler` devuelve `{estado, mensaje, errores}` |

### Seguridad (paquete `config`)
- `SecurityConfig`: API sin sesión (stateless), CORS para `http://localhost:5173`, `BCryptPasswordEncoder`, `@EnableMethodSecurity`.
- `JwtService`: genera y valida tokens (HS256) con `id`, `rol` y `sub` (usuario).
- `JwtAuthFilter`: lee `Authorization: Bearer …` y registra `ROLE_<ROL>` para que funcione `@PreAuthorize("hasRole('ASESOR')")`.
- `AuthServiceImpl` (CU01): verifica la contraseña con BCrypt y rechaza usuarios `INACTIVO`.

### Manejo de errores (paquete `exception`)
`GlobalExceptionHandler` (`@RestControllerAdvice`) convierte excepciones en respuestas JSON en español:

| Excepción | HTTP | Ejemplo |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | “El monto mínimo es S/ 300.00” (por campo) |
| `NegocioException` | 400 / 409 | “La solicitud está Aprobada (estado cerrado) y ya no admite cambios.” |
| `RecursoNoEncontradoException` | 404 | “No existe la solicitud N° 99.” |
| `CredencialesInvalidasException` | 401 | “Usuario o contraseña incorrectos.” |
| Acceso denegado | 403 | “No tiene permisos para realizar esta operación.” |

---

## 5. Árbol de paquetes

```
backend/src/main/java/pe/cajatrujillo/creditos/
├── CreditosApplication.java              # Punto de entrada Spring Boot
├── config/                               # Seguridad: JWT, BCrypt, CORS
│   ├── JwtAuthFilter.java
│   ├── JwtService.java
│   └── SecurityConfig.java
├── controller/                           # CONTROLADOR (MVC) – capa de presentación
│   ├── AuthController.java               # CU01
│   ├── ClienteController.java            # CU02, CU03
│   ├── SolicitudController.java          # CU04, CU05, CU06, CU09
│   ├── EvaluacionController.java         # CU07, CU08
│   ├── ReporteController.java            # CU10
│   └── UsuarioController.java            # CU11
├── service/                              # CAPA DE NEGOCIO – interfaces
│   ├── AuthService.java
│   ├── ClienteService.java
│   ├── SolicitudService.java
│   ├── EvaluacionService.java
│   ├── ReporteService.java
│   ├── UsuarioService.java
│   ├── AlmacenamientoService.java        # archivos en uploads/
│   └── impl/                             # CAPA DE NEGOCIO – implementaciones
│       ├── AuthServiceImpl.java
│       ├── ClienteServiceImpl.java
│       ├── SolicitudServiceImpl.java
│       ├── EvaluacionServiceImpl.java
│       ├── ReporteServiceImpl.java
│       ├── UsuarioServiceImpl.java
│       └── AlmacenamientoServiceImpl.java
├── dao/                                  # CAPA DE DATOS – interfaces DAO
│   ├── RolDAO.java
│   ├── UsuarioDAO.java
│   ├── ClienteDAO.java
│   ├── SolicitudCreditoDAO.java
│   ├── DocumentoDAO.java
│   ├── EvaluacionDAO.java
│   ├── HistorialEstadoDAO.java
│   └── impl/                             # CAPA DE DATOS – implementaciones JdbcTemplate
│       ├── RolDAOImpl.java
│       ├── UsuarioDAOImpl.java
│       ├── ClienteDAOImpl.java
│       ├── SolicitudCreditoDAOImpl.java
│       ├── DocumentoDAOImpl.java
│       ├── EvaluacionDAOImpl.java
│       └── HistorialEstadoDAOImpl.java
├── model/                                # MODELO (MVC)
│   ├── Rol.java, Usuario.java, Cliente.java
│   ├── SolicitudCredito.java, Documento.java
│   ├── Evaluacion.java, HistorialEstado.java
│   └── EstadoSolicitud.java              # estados y transiciones permitidas
├── dto/                                  # Objetos de petición / respuesta
│   ├── LoginRequest.java, LoginResponse.java, UsuarioAutenticado.java
│   ├── ClienteRequest.java, SolicitudRequest.java, CambioEstadoRequest.java
│   ├── EvaluacionRequest.java, ResultadoRequest.java, UsuarioRequest.java
│   └── FiltroSolicitud.java, ResumenEstadoDTO.java, SolicitudDetalleDTO.java
└── exception/                            # Manejo global de errores
    ├── GlobalExceptionHandler.java, ErrorResponse.java
    └── NegocioException.java, RecursoNoEncontradoException.java, CredencialesInvalidasException.java

frontend/src/
├── main.jsx, App.jsx                     # Rutas y protección por rol
├── api/http.js, api/services.js          # Axios: comunicación con los Controllers
├── context/AuthContext.jsx               # Sesión (token JWT, rol)
├── components/                           # Layout (menú por rol), RutaProtegida, Comunes (badge, alertas, línea de tiempo)
├── pages/                                # VISTAS: Login, Dashboard, Clientes, NuevaSolicitud, Solicitudes,
│                                         #         DetalleSolicitud, Evaluacion, Resultado, Reportes, Usuarios
└── utils/constantes.js                   # Menú por rol, estados, formatos
```

---

## 6. Recorrido completo del CU04 – Registrar solicitud de crédito

**Actor:** Asesor. **Precondición:** sesión iniciada con rol ASESOR y cliente registrado.
**Postcondición:** solicitud en estado *Registrada*, con su primer registro en `historial_estado` y sus documentos en `uploads/` + tabla `documento`.

```
 Asesor
   │ 1. completa el formulario
   ▼
 NuevaSolicitud.jsx ──2. GET /api/clientes/documento/{dni}──► ClienteController ─► ClienteServiceImpl ─► ClienteDAOImpl ─► SELECT cliente
   │
   │ 3. solicitudApi.registrar(...)  POST /api/solicitudes  (multipart: solicitud JSON + archivos + tiposDocumento, Bearer JWT)
   ▼
 JwtAuthFilter ─4. valida token, ROLE_ASESOR─► SolicitudController.registrar(@Valid SolicitudRequest, archivos, tipos, @AuthenticationPrincipal)
   │ 5. @PreAuthorize("hasRole('ASESOR')") + Bean Validation
   ▼
 SolicitudService.registrar(...)  ──►  SolicitudServiceImpl  (@Transactional)
   │ 6. clienteDAO.buscarPorId()            → SELECT ... FROM cliente WHERE idCliente = ?
   │ 7. valida tipo de crédito
   │ 8. solicitudDAO.insertar(s)            → INSERT INTO solicitud_credito (... estado='Registrada')
   │ 9. historialDAO.insertar(h)            → INSERT INTO historial_estado (... 'Registrada', NOW, comentario)
   │10. por cada archivo: adjuntarDocumento()
   │       almacenamiento.guardar()         → copia el archivo a backend/uploads/
   │       documentoDAO.insertar(d)         → INSERT INTO documento (idSolicitud, tipo, nombreArchivo, fechaCarga)
   │11. solicitudDAO.buscarPorId(id)        → SELECT con JOIN cliente/usuario
   ▼
 SolicitudController ─12. HTTP 201 + JSON SolicitudCredito─► NuevaSolicitud.jsx ─13. navega a /solicitudes/{id} con mensaje de éxito
```

### Paso a paso con las clases reales

| # | Capa | Clase / método | Qué hace |
|---|---|---|---|
| 1 | Vista | `frontend/src/pages/NuevaSolicitud.jsx` | El asesor busca al cliente por documento, elige tipo de crédito, monto, plazo y adjunta archivos (PDF/JPG/PNG ≤ 5 MB). Valida en el navegador y pide confirmación. |
| 2 | Vista → API | `clienteApi.porDocumento()` en `api/services.js` | `GET /api/clientes/documento/{numero}` → `ClienteController.obtenerPorDocumento` → `ClienteServiceImpl.obtenerPorDocumento` → `ClienteDAOImpl.buscarPorDocumento`. Si no existe responde 404 “No se encontró un cliente…”. |
| 3 | Vista → API | `solicitudApi.registrar()` en `api/services.js` | Arma un `FormData`: parte `solicitud` (JSON), partes `archivos` y parámetros `tiposDocumento`. `api/http.js` agrega el header `Authorization: Bearer <token>`. |
| 4 | Config | `JwtAuthFilter.doFilterInternal` + `JwtService.validar` | Verifica firma y vigencia del JWT; registra `UsuarioAutenticado(idUsuario, nombreUsuario, rol)` con autoridad `ROLE_ASESOR`. |
| 5 | Controlador | `SolicitudController.registrar` | `@PreAuthorize("hasRole('ASESOR')")`; `@Valid SolicitudRequest` valida monto (300 – 500 000), plazo (1 – 240) y campos obligatorios. Delega en la **interfaz** `SolicitudService`. |
| 6 | Negocio | `SolicitudServiceImpl.registrar` | Verifica que el cliente exista vía `ClienteDAO.buscarPorId`. |
| 7 | Negocio | `SolicitudServiceImpl.registrar` | Verifica que el tipo de crédito esté en `TIPOS_CREDITO`. |
| 8 | Datos | `SolicitudCreditoDAOImpl.insertar` | `INSERT INTO solicitud_credito (idCliente, idUsuario, fechaRegistro, tipoCredito, monto, plazoMeses, estado)` con `estado = EstadoSolicitud.REGISTRADA`; devuelve el id generado. |
| 9 | Datos | `HistorialEstadoDAOImpl.insertar` | `INSERT INTO historial_estado` con estado *Registrada*, fecha/hora actual y comentario. |
| 10 | Negocio + Datos | `SolicitudServiceImpl.adjuntarDocumento` → `AlmacenamientoServiceImpl.guardar` → `DocumentoDAOImpl.insertar` | Valida extensión, guarda el archivo como `sol{id}_{timestamp}_{nombre}` en `uploads/` y registra los metadatos en `documento`. |
| 11 | Datos | `SolicitudCreditoDAOImpl.buscarPorId` | `SELECT` con `JOIN` a `cliente` y `usuario` para devolver nombre del cliente y del asesor. |
| 12 | Controlador | `SolicitudController.registrar` | Responde **201 Created** con el JSON de `SolicitudCredito`. Si algo falla, `@Transactional` revierte los INSERT y `GlobalExceptionHandler` devuelve el mensaje en español. |
| 13 | Vista | `NuevaSolicitud.jsx` → `DetalleSolicitud.jsx` | Redirige al detalle, muestra “Solicitud N° X registrada correctamente…” y la línea de tiempo (CU09) con el primer estado. |

### SQL ejecutado (simplificado)

```sql
SELECT ... FROM cliente WHERE idCliente = ?;
INSERT INTO solicitud_credito (idCliente, idUsuario, fechaRegistro, tipoCredito, monto, plazoMeses, estado)
VALUES (?, ?, ?, ?, ?, ?, 'Registrada');
INSERT INTO historial_estado (idSolicitud, estado, fechaCambio, comentario)
VALUES (?, 'Registrada', ?, 'Solicitud registrada por el asesor.');
INSERT INTO documento (idSolicitud, tipo, nombreArchivo, fechaCarga) VALUES (?, ?, ?, ?);   -- por archivo
SELECT s.*, CONCAT(c.nombres,' ',c.apellidos) AS clienteNombre, ... FROM solicitud_credito s
  INNER JOIN cliente c ON ... INNER JOIN usuario u ON ... WHERE s.idSolicitud = ?;
```

### Flujos alternativos del CU04

| Situación | Dónde se detecta | Respuesta |
|---|---|---|
| Campos vacíos / monto o plazo fuera de rango | `NuevaSolicitud.jsx` y `@Valid SolicitudRequest` | 400 con el mensaje por campo |
| Cliente no existe | `SolicitudServiceImpl` | 404 “El cliente seleccionado no existe.” |
| Tipo de crédito no válido | `SolicitudServiceImpl` | 400 “Tipo de crédito no válido…” |
| Archivo con formato no permitido | `AlmacenamientoServiceImpl` | 400 “Formato de archivo no permitido…” |
| Archivo > 5 MB | Spring Multipart + `GlobalExceptionHandler` | 413 “El archivo supera el tamaño máximo…” |
| Usuario sin rol ASESOR | `@PreAuthorize` | 403 “No tiene permisos…” |
| Token ausente o vencido | `SecurityConfig` (entry point) | 401 y la Vista redirige al login |

---

## 7. Ciclo de vida de la solicitud

```mermaid
stateDiagram-v2
    [*] --> Registrada : CU04
    Registrada --> En_evaluacion : CU06 / CU07
    Registrada --> Observada : CU06 / CU07
    En_evaluacion --> Observada : CU06 / CU07
    Observada --> En_evaluacion : CU06 / CU07
    Observada --> Registrada : CU06
    En_evaluacion --> Aprobada : CU08
    En_evaluacion --> Rechazada : CU08 (motivo obligatorio)
    Aprobada --> [*]
    Rechazada --> [*]
```

Las transiciones manuales están definidas en `EstadoSolicitud.TRANSICIONES_MANUALES`; Aprobada/Rechazada solo las asigna `EvaluacionServiceImpl.registrarResultado`, que exige una evaluación previa. Todo cambio inserta una fila en `historial_estado`.

## 8. Pruebas

- `SolicitudServiceTest` (9 pruebas) y `EvaluacionServiceTest` (11 pruebas) en `backend/src/test/java/.../service/`: JUnit 5 + Mockito con los DAO simulados. Verifican estado inicial, estados cerrados, transiciones no permitidas, evaluación obligatoria antes del resultado y motivo obligatorio del rechazo.
- `docs/postman_collection.json`: endpoints principales de los CU01–CU11.
