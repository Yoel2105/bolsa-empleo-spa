# Bolsa de Empleo — API REST + SPA

Segunda versión del sistema de **bolsa de empleo** del curso **Programación 4
(EIF209)** — Universidad Nacional de Costa Rica. El dominio es el mismo del
Proyecto I (empresas publican puestos, oferentes registran habilidades y CV, y el
sistema calcula el **grado de coincidencia** candidato–puesto), pero la
arquitectura se rehízo por completo:

- **Backend:** API REST con **Spring Security + JWT** (stateless).
- **Frontend:** **SPA en React** (Vite, React Router) que consume la API.
- Un solo despliegue: el bundle de React se compila dentro de la carpeta
  `static/` de Spring Boot, que sirve la SPA y la API desde el mismo origen.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Auth-JWT%20stateless-000000?logo=jsonwebtokens&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## Contenido

- [Qué cambió respecto al Proyecto I](#qué-cambió-respecto-al-proyecto-i)
- [Arquitectura](#arquitectura)
- [Autenticación y seguridad](#autenticación-y-seguridad)
- [Funcionalidades por rol](#funcionalidades-por-rol)
- [API REST](#api-rest)
- [Modelo de datos](#modelo-de-datos)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Puesta en marcha](#puesta-en-marcha)
- [Créditos](#créditos)
- [Licencia](#licencia)

---

## Qué cambió respecto al Proyecto I

| Aspecto | Proyecto I | Proyecto II (este repo) |
|---|---|---|
| Frontend | Thymeleaf SSR, **sin JavaScript**, CSS plano | **SPA React 18** (Vite, React Router, Context API, Axios) |
| Backend | Spring MVC clásico (`@Controller` → vistas HTML) | **API REST** (`@RestController` bajo `/api/**`) con **DTOs** y `@Valid` |
| Autenticación | `HttpSession` + `HandlerInterceptor` propio | **JWT stateless** (JJWT 0.12) + **Spring Security** filter chain |
| Contraseñas | texto plano en BD | **BCrypt** (`PasswordEncoder`) |
| Autorización | `if` sobre atributos de sesión en el interceptor | `authorizeHttpRequests` por rol (`hasRole("ADMIN"/"EMPRESA"/"OFERENTE")`) + `ProtectedRoute` en React |
| Comunicación cliente-servidor | formularios `POST` + redirecciones | JSON sobre `fetch`/Axios; token en `Authorization: Bearer` |
| CORS | no aplicaba | configurado para el dev server de Vite (`:5173`) |
| Subida de CV | carpeta fija `./cvs` | `files.upload-dir` configurable (`./uploads/cv`), límite multipart 5 MB |
| Validación | manual dentro del controller | `spring-boot-starter-validation` + anotaciones en los DTOs |
| Despliegue | un proceso (SSR) | dev: 2 procesos (Vite + Spring); prod: Vite `build` → `static/`, un solo proceso |

Lo que **se mantiene**: modelo de dominio (empresas, oferentes, puestos,
características jerárquicas, habilidades), flujo de aprobación por parte del admin,
fórmula de coincidencia y reportes PDF con OpenPDF.

## Arquitectura

```mermaid
flowchart LR
    subgraph FE["frontend/ — React SPA (Vite)"]
        UI["Páginas + componentes<br/>React Router · AuthContext"]
        AX["Axios client<br/>(añade Bearer token)"]
        UI --> AX
    end

    subgraph BE["backend/ — Spring Boot"]
        SEC["SecurityConfig + JwtAuthenticationFilter<br/>(valida el JWT, arma el SecurityContext)"]
        RC["@RestController /api/**<br/>auth · publico · empresa · oferente · admin"]
        SVC["logic/ — Services (reglas, coincidencia, PDF)"]
        REPO["data/ — Entidades JPA + repositorios"]
        SEC --> RC --> SVC --> REPO
        WC["WebConfig — SPA fallback: forward a /index.html"]
    end

    DB[("MySQL — bolsaempleo")]
    FS[("./uploads/cv — PDFs")]

    AX <-->|"JSON / HTTPS<br/>Authorization: Bearer &lt;jwt&gt;"| RC
    REPO --> DB
    SVC --> FS
    BE -->|"sirve el bundle compilado"| FE
```

- **Dev:** el dev server de Vite (`:5173`) hace *proxy* de `/api` hacia Spring
  (`:8080`). Frontend y backend se ejecutan por separado con recarga en caliente.
- **Prod:** `npm run build` deja el bundle en
  `backend/src/main/resources/static/`; Spring Boot sirve la SPA y la API desde
  `:8080`, por lo que CORS deja de ser necesario. `WebConfig` reenvía cualquier
  ruta que no sea `/api/**` ni un archivo a `index.html` para que React Router la
  resuelva en el cliente.

## Autenticación y seguridad

- **Login unificado** `POST /api/auth/login` con `{ correo, clave, rol }`. Si las
  credenciales son válidas devuelve `{ token, rol, id, nombre, correo }`.
- El **JWT** (HMAC-SHA256, JJWT 0.12) lleva como *claims* el rol y el id; expira a
  las 24 h (`jwt.expiration`). La clave de firma se lee de `jwt.secret`.
- `JwtAuthenticationFilter` se ejecuta antes del filtro estándar de Spring: lee el
  header `Authorization: Bearer …`, valida el token y coloca el `Authentication`
  (con `ROLE_<rol>`) en el `SecurityContext`.
- **Sesiones `STATELESS`**, CSRF deshabilitado (no hay cookies de sesión).
- Contraseñas con **BCrypt**. Cuentas de empresa/oferente nacen *pendientes* y no
  pueden iniciar sesión hasta que un admin las apruebe (respuesta `403` con
  mensaje explicativo mientras tanto).
- En el cliente, el token se guarda en `localStorage`; un interceptor de Axios lo
  adjunta a cada petición y, ante un `401`, limpia la sesión y redirige al inicio.

## Funcionalidades por rol

- **Público:** ver los 5 puestos públicos activos más recientes, buscar puestos
  por característica jerárquica y nivel, registrarse como empresa u oferente.
- **Empresa:** publicar puestos (características requeridas con nivel 1–5, salario,
  tipo público/privado), listar y desactivar sus puestos, buscar candidatos
  ordenados por % de coincidencia, ver el detalle de un candidato y descargar su
  CV.
- **Oferente:** gestionar habilidades (característica + nivel 1–5) navegando el
  árbol, subir/descargar su CV en PDF, ver puestos con su % de coincidencia.
- **Administrador:** aprobar empresas y oferentes pendientes, gestionar el
  catálogo jerárquico de características, generar un reporte PDF de puestos por
  año/mes.

## API REST

Prefijo común: `/api`. Las rutas `admin`, `empresa` y `oferente` exigen un JWT con
el rol correspondiente.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/login` | Login (los 3 roles) → JWT |
| POST | `/auth/registro/empresa` · `/auth/registro/oferente` | Registro (queda pendiente) |
| GET | `/publico/puestos/recientes` | Últimos 5 puestos públicos activos |
| GET | `/publico/puestos/buscar` | Búsqueda por característica + nivel |
| GET | `/publico/caracteristicas/arbol` | Árbol de características |
| GET | `/empresa/perfil` · `/empresa/puestos` | Datos y puestos de la empresa |
| POST | `/empresa/puestos` | Publicar puesto |
| PUT | `/empresa/puestos/{id}/desactivar` | Desactivar puesto |
| GET | `/empresa/candidatos?puestoId=` | Candidatos ordenados por coincidencia |
| GET | `/empresa/candidatos/{id}` · `/empresa/candidatos/{id}/cv` | Detalle / CV del candidato |
| GET/PUT | `/oferente/perfil` | Ver / actualizar perfil |
| GET/POST | `/oferente/habilidades` | Listar / agregar habilidad |
| PUT/DELETE | `/oferente/habilidades/{id}` | Actualizar / eliminar habilidad |
| POST | `/oferente/cv` (multipart) | Subir CV en PDF |
| GET | `/oferente/puestos` | Puestos con % de coincidencia del oferente |
| GET | `/admin/empresas/pendientes` · `/admin/oferentes/pendientes` | Listas pendientes |
| PUT | `/admin/empresas/{id}/aprobar` · `/admin/oferentes/{id}/aprobar` | Aprobar |
| GET/POST/DELETE | `/admin/caracteristicas` … `/{id}` | CRUD del árbol de características |
| GET | `/admin/reportes` · `/admin/reportes/pdf` | Reporte de puestos por mes (JSON / PDF) |

## Modelo de datos

Sin cambios de fondo respecto al Proyecto I:

| Tabla | Notas |
|---|---|
| `admin` | `identificacion`, `clave` (BCrypt), `nombre` |
| `empresa` | contacto + `aprobada`; `clave` BCrypt |
| `oferente` | datos personales + `curriculum_pdf` (ruta) + `aprobado` |
| `caracteristica` | árbol autorreferenciado (`padre_id` NULL = raíz) |
| `puesto` | de una `empresa`; `tipo` público/privado; `activo` |
| `puesto_caracteristica` | requisito de un puesto + `nivel_requerido` (1–5) |
| `oferente_caracteristica` | habilidad de un oferente + `nivel` (1–5) |

El enum `Rol` (`ADMIN`, `EMPRESA`, `OFERENTE`) se usa en el JWT y en las reglas de
autorización. Script de datos de prueba: [`database/BD.sql`](database/BD.sql).

**% de coincidencia** = `round(requisitos_cumplidos / requisitos_totales * 100)`,
donde un requisito se cumple si el oferente tiene esa característica con
**nivel ≥ nivel requerido**.

## Estructura del repositorio

```
.
├── backend/                     # Spring Boot (API REST + servidor del SPA)
│   ├── pom.xml, mvnw, .mvn/
│   └── src/main/
│       ├── java/progra4/proyecto1/
│       │   ├── config/          # SecurityConfig, WebConfig (SPA fallback)
│       │   ├── security/        # JwtService, JwtAuthenticationFilter
│       │   ├── data/            # Entidades JPA + repositorios + enum Rol
│       │   ├── logic/           # Services (negocio, coincidencia, PDF)
│       │   └── presentation/    # @RestController + dto/
│       └── resources/
│           ├── application.properties
│           └── static/          # (generado) bundle de React — ver .gitignore
├── frontend/                    # React SPA (Vite)
│   ├── package.json, vite.config.js, index.html
│   └── src/
│       ├── api/                 # cliente Axios + módulos por área
│       ├── context/            # AuthContext
│       ├── components/          # Navbar, Footer, ProtectedRoute, …
│       └── pages/               # público / empresa / oferente / admin
├── database/
│   └── BD.sql                   # datos de prueba (MySQL)
├── LICENSE
└── README.md
```

## Puesta en marcha

**Requisitos:** JDK 21+, Node 18+, MySQL 8.

### 1. Base de datos
No hay que crearla a mano: la URL usa `createDatabaseIfNotExist=true` y Hibernate
genera las tablas (`ddl-auto=update`). Ajustá credenciales en
`backend/src/main/resources/application.properties` si tu MySQL no usa
`root` / `root`. Revisá también `jwt.secret` antes de cualquier uso real.

### 2. Backend (API en `:8080`)
```bash
cd backend
./mvnw spring-boot:run
```

### 3. Frontend en desarrollo (`:5173`, con proxy a la API)
```bash
cd frontend
npm install
npm run dev
```
Abrir <http://localhost:5173>.

### 4. Build de producción (un solo servidor)
```bash
cd frontend
npm run build     # deja el bundle en backend/src/main/resources/static/
cd ../backend
./mvnw spring-boot:run
```
Ahora todo se sirve desde <http://localhost:8080>.

### 5. Datos de prueba (opcional)
Con las tablas ya creadas:
```bash
mysql -u root -p bolsaempleo < database/BD.sql
```

| Rol | Usuario | Clave |
|-----|---------|-------|
| Administrador | `Yoel03` (identificación) | `yoel123` |
| Empresa | `rh@techcorp.cr` | `tech123` |
| Oferente | `carlos.jimenez@gmail.com` | `carlos123` |

> Las claves se almacenan con BCrypt; las de la tabla anterior son los valores en
> texto plano que se escriben en el formulario de login. `jwt.secret` está en el
> archivo de propiedades por tratarse de un entorno académico local.

## Créditos

- Brenda Serrano
- Nicole Masis
- Yoel Hernández

Proyecto académico — Programación 4 (EIF209), Universidad Nacional de Costa Rica.

## Licencia

MIT — ver [`LICENSE`](LICENSE).
