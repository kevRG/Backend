# AguaAlerta · API

API REST del sistema **AguaAlerta**, una plataforma para monitorear la red hídrica municipal: depósitos, sensores, reportes ciudadanos, técnicos, colonias y usuarios.

- **API publicada (Render):** `<URL de Render>`
- **Frontend:** [github.com/kevRG/Frontend](https://github.com/kevRG/Frontend)

## Descripción

AguaAlerta ayuda al municipio a ver el estado de la red de agua y a atender más rápido problemas como fugas, falta de agua o baja presión.

- **Problema que resuelve:** los reportes de problemas con el agua se reciben y atienden de forma lenta y desordenada.
- **Objetivos:**
  - Registrar los reportes de los ciudadanos y atenderlos en orden de llegada.
  - Consultar los depósitos, sus sensores y su nivel actual.
  - Gestionar técnicos, asignaciones, colonias, roles y usuarios.

Los datos se guardan en **PostgreSQL (Neon)** y se consultan con **JdbcTemplate**. Los valores siempre se pasan con `?`, nunca concatenados en el SQL.

## Tecnologías

- Java 17 y Spring Boot 4 (Web MVC, JDBC y Validation)
- PostgreSQL en Neon
- JWT (`com.auth0:java-jwt`) y BCrypt (`spring-security-crypto`)
- Gradle, Docker y Render
- Postman

## Integrantes

- **Kevin Reyes González** · GitHub: [@kevRG](https://github.com/kevRG)
- **Mikel Novas** · GitHub: [@MikeelNov](https://github.com/MikeelNov)

## Estructura del proyecto

```
src/main/java/com/example/springb/
├── controllers/   # Reciben la petición y regresan la respuesta
├── services/      # Reglas y validaciones (por ejemplo, 404 si no existe)
├── repositories/  # Consultas SQL con JdbcTemplate
├── models/        # Lo que se lee de la base
├── dto/           # Lo que manda el cliente y lo que regresa la autenticación
├── security/      # JWT, @RequiereRol, roles y CORS
├── errors/        # ManejadorErrores: todos los errores responden { "message": "..." }
└── structures/    # Lista ligada y cola propias
sql/               # Scripts de la base de datos
postman/           # Colección de Postman
```

## Requisitos

- JDK 17 o superior (Gradle viene incluido con `gradlew`)
- Una base de datos PostgreSQL (Neon) con las tablas del sistema
- Postman, para probar los endpoints

## Variables de entorno

Copia `.env.example` a `.env` y escribe tus valores. El `.env` está en `.gitignore` y **nunca se sube**.

| Variable | Para qué sirve |
|---|---|
| `DB_URL` | URL JDBC de Neon, por ejemplo `jdbc:postgresql://<host>/<base>?sslmode=require` |
| `DB_USER` | Usuario de la base |
| `DB_PASSWORD` | Contraseña de la base |
| `JWT_SECRET` | Texto secreto con el que se firman los tokens |
| `CORS_ORIGENES` | Dirección del frontend en Vercel. En local ya se acepta `http://localhost:*` |
| `PORT` | Opcional; por defecto 8080. Render lo asigna solo |
| `JWT_EXPIRACION_HORAS` | Opcional; horas que dura el token (por defecto 8) |

## Base de datos

Las tablas se crean con el script del diseño de la base de datos. Después, en el SQL Editor de Neon y **una sola vez**:

1. `sql/auth.sql`: agrega los roles `administrador`, `tecnico` y `ciudadano`, y hace únicos el correo y el nombre del rol.
2. `sql/evidencias.sql`: permite guardar las fotos de los reportes.

## Cómo correrlo

```bash
git clone https://github.com/kevRG/Backend.git
cd Backend
./gradlew bootRun
```

En Windows usa `gradlew.bat bootRun`. La API queda en `http://localhost:8080`; comprueba `GET /api/health` y `GET /api/health/db`.

## Autenticación y roles

1. `POST /api/auth/registro` crea una cuenta. No permite crear administradores.
2. `POST /api/auth/login` regresa `token` y `user`.
3. El token se manda en cada petición: `Authorization: Bearer <token>`.

Todas las rutas `/api/**` piden token, menos login, registro, `/api/health/**` y `/api/publico/**`. Sin token o con uno inválido responden **401**. Si el rol no tiene permiso, **403**.

| Rol | Qué puede hacer |
|---|---|
| `administrador` | Todo: usuarios, roles, catálogos, infraestructura, depósitos, técnicos, viviendas, reportes y asignaciones |
| `tecnico` | Consultar depósitos, sensores, técnicos, reportes, viviendas y asignaciones; cambiar el estado de un reporte, atender la cola, registrar lecturas, subir evidencias y marcar notificaciones |
| `ciudadano` | Iniciar sesión, consultar reportes, colonias y roles, y levantar reportes |

El primer administrador se crea registrando una cuenta y cambiando su rol en Neon:

```sql
UPDATE usuarios
SET id_rol = (SELECT id_rol FROM roles WHERE nombre_rol = 'administrador')
WHERE correo = '<correo>';
```

## Errores

Todos los errores responden `{ "message": "..." }`: **400** datos inválidos, **401** sin sesión, **403** sin permiso, **404** no existe y **409** registro repetido o con datos relacionados.

## Endpoints

Leer = administrador y técnico. Gestionar = crear, editar y eliminar, solo administrador.

| Ruta | Métodos | Permisos |
|---|---|---|
| `/api/health`, `/api/health/db` | GET | Público |
| `/api/publico/resumen`, `/api/publico/colonias` | GET | Público |
| `/api/auth/registro`, `/api/auth/login` | POST | Público |
| `/api/auth/yo` | GET | Cualquier sesión |
| `/api/usuarios`, `/{id}` | GET, POST, PUT, DELETE; `PATCH /{id}/estado` | Administrador |
| `/api/roles`, `/{id}` | GET (cualquier sesión), POST, PUT, DELETE | Gestionar: administrador |
| `/api/colonias`, `/{id}` | GET (cualquier sesión), POST, PUT, DELETE | Gestionar: administrador |
| `/api/municipios`, `/api/fuentes` | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/codigos-postales` (`?idMunicipio=`), `/{codigo}` | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/redes`, `/api/tuberias` (`?idRed=`) | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/redes-colonias` (`?idRed=`, `?idColonia=`), `/{idRed}/{idColonia}` | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/depositos`, `/{id}` | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/modelos-sensor`, `/api/sensores` (`?idDeposito=`) | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/lecturas` (`?idSensor=`, `?idDeposito=`) | GET, POST (también técnico), PUT, DELETE | Leer / gestionar |
| `/api/abastecimientos` (`?idDeposito=`, `?idFuente=`) | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/tecnicos`, `/{id}` | GET, POST, PUT, DELETE | Leer / gestionar |
| `/api/especialidades` | GET | Administrador |
| `/api/categorias`, `/api/ciudadanos` | GET, GET `/{id}` | Leer |
| `/api/viviendas` (`?idCiudadano=`), `/{id}` | GET, POST, PUT | Leer / gestionar |
| `/api/reportes`, `/{id}` | GET y POST (cualquier sesión), PUT, DELETE | Gestionar: administrador |
| `/api/reportes/{id}/estado` | PATCH | Administrador y técnico |
| `/api/reportes/pendientes`, `/pendientes/atender` | GET, POST | Administrador y técnico |
| `/api/reportes/{id}/asignaciones` | POST | Administrador |
| `/api/asignaciones` (`?idReporte=`, `?idTecnico=`), `/{id}` | GET | Leer |
| `/api/reportes/{id}/evidencias`, `/api/evidencias` (`?idReporte=`) | POST y PUT (también técnico), GET, DELETE | Leer / gestionar |
| `/api/notificaciones` (`?leida=`), `/{id}` | GET, POST, PUT, DELETE; `PATCH /leidas` y `/{id}/leida` (también técnico) | Leer / gestionar |
| `/api/catalogos` | GET | Leer |

## Estructuras de datos

- **`CustomLinkedList<T>`** (con `Node<T>`): lista ligada simple propia.
- **`Cola<T>`**: cola FIFO. `ReporteService` arma la cola de reportes "Sin asignar" desde la base; `POST /api/reportes/pendientes/atender` atiende el que llegó primero y lo marca "En proceso".

## Despliegue en Render

1. El proyecto incluye `Dockerfile` y `.dockerignore`.
2. En Render: **New → Web Service**, conectar este repositorio, rama `main` y entorno **Docker**.
3. En **Environment**, agregar `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` y `CORS_ORIGENES` (con la URL de Vercel).
4. Comprobar `GET <URL de Render>/api/health` y `GET <URL de Render>/api/health/db`.

## Postman

Importa `postman/AguaAlerta.postman_collection.json`:

1. Cambia la variable `baseUrl` si usas la API de Render (por defecto `http://localhost:8080`).
2. Escribe tu correo y contraseña en las variables `correo` y `password` (no las subas a GitHub).
3. Ejecuta **Auth → Iniciar sesión**: el token se guarda solo en la variable `token`.

Todas las peticiones usan `Bearer {{token}}`, menos Health, Público, registro y login.
