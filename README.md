# Condominio API REST

API REST robusta y escalable desarrollada para la gestión integral y administrativa de condominios residenciales. Permite centralizar la información de residentes, incidencias, paquetería, finanzas, mantenimientos y áreas comunes, optimizando la convivencia y administración del recinto.

## Stack Tecnológico

- **Lenguaje:** Java 21
- **Framework Core:** Spring Boot 3.3.13
- **Base de Datos:** PostgreSQL
- **Seguridad:** Spring Security 6 & JWT (`jjwt` 0.11.5 con firma HMAC-SHA256 y autorización por verbo HTTP y rol)
- **ORM / Persistencia:** Spring Data JPA / Hibernate (`ddl-auto: update`)
- **Inteligencia Artificial:** Spring AI (`1.0.0-M3`, conectado a Google Gemini `gemini-2.5-flash` mediante endpoint compatible con OpenAI)
- **Tiempo Real y Mensajería:** WebSocket (STOMP sobre SockJS) y Spring Mail (SMTP)
- **Construcción:** Maven (`mvnw`)

## Características Principales (Key Features)

- **Autenticación y Control de Acceso por Roles:** Login con tokens JWT *stateless* y autorización granular por método HTTP para los roles `ADMINISTRADOR`, `PROPIETARIO`, `RESIDENTE` y `CONSERJERIA`. El registro público asigna exclusivamente el rol `RESIDENTE` por defecto (la asignación de roles administrativos o de conserjería está restringida a un `ADMINISTRADOR` autenticado).
- **Finanzas, Prorrateo y Pagos:** Registro de gastos fijos y extraordinarios, distribución por unidad (partes iguales, coeficiente por área en $\text{m}^2$ o cobro directo), generación mensual de estados de cuenta y aprobación/rechazo de pagos con evidencias.
- **Comunicación, Asambleas en Vivo e IA:** Comunicados segmentados (global, condominio, torre o unidad) con redacción asistida por IA (Spring AI + Gemini), y asambleas con votación única por unidad y difusión de resultados en tiempo real vía WebSockets (`/topic/asambleas/{id}`).
- **Gestión de Unidades, Ocupantes e Historial:** Administración de condominios, torres, unidades, propietarios y residentes con trazabilidad automática en historial de titularidad.
- **Áreas Comunes y Calificaciones:** Reservas con validación anti-solapamiento de horarios y cálculo automático del estado/ranking del área común según calificaciones, incidencias y checklists.
- **Control de Incidencias, Visitas y Paquetería:** Reporte polimórfico de incidencias con evidencias, flujo de pre-registro e ingreso/salida de visitas, y recepción/entrega de paquetes con notificación por correo electrónico.
- **Mantenimiento, Salud Ambiental y Dashboard:** Control de stock de insumos (con autogeneración de gastos contables al ejecutar tareas), evaluación de checklists ambientales y reportes gerenciales de morosidad y gastos.

## Prerrequisitos y Variables de Entorno

Antes de ejecutar el proyecto, asegúrate de tener instalado:
- **Java 21** o superior.
- **Maven** (o usa el wrapper incluido `mvnw`).
- **PostgreSQL** corriendo en tu máquina local o servidor.

Configura tus variables de entorno. Puedes crear un archivo `.env` o configurarlas en tu IDE/sistema basándote en la siguiente estructura (`.env.example`):

```env
# Configuración de Base de Datos
DB_URL=jdbc:postgresql://localhost:5432/condominio_db
DB_USERNAME=postgres
DB_PASSWORD=tu_password

# Autenticación y Seguridad
JWT_SECRETO=tu_secreto_super_seguro_y_largo_de_al_menos_256_bits

# Correo (SMTP)
MAIL_USERNAME=tu_correo@gmail.com
MAIL_PASSWORD=tu_app_password

# Inteligencia Artificial
AI_API_KEY=tu_api_key_de_gemini_u_openai
```

## Tabla de Endpoints API (Resumen Clave)

A continuación, se listan algunos de los endpoints principales expuestos por el sistema:

| Método | Ruta | Descripción | Autenticación |
|---|---|---|---|
| `POST` | `/api/auth/login` | Autentica a un usuario y retorna un token JWT | No |
| `POST` | `/api/auth/registro` | Registro público con rol `RESIDENTE` por defecto (otros roles requieren JWT de `ADMINISTRADOR`) | No / Admin |
| `GET`  | `/api/usuarios/me` | Obtiene el perfil completo del usuario autenticado | Sí |
| `GET`  | `/api/unidades` | Lista todas las unidades habitacionales paginadas | Sí |
| `POST` | `/api/incidencias/unidad` | Reporta una nueva incidencia ligada a una unidad | Sí (`ADMINISTRADOR`, `PROPIETARIO`, `RESIDENTE`) |
| `POST` | `/api/visitas/ingreso` | Registra oficialmente la entrada de una visita en portería | Sí (`ADMINISTRADOR`, `CONSERJERIA`) |
| `GET`  | `/api/paqueteria` | Lista los paquetes del condominio según el usuario autenticado | Sí |
| `GET`  | `/api/reportes/dashboard` | Obtiene las métricas generales y reportes del condominio | Sí (`ADMINISTRADOR`) |

## Instrucciones de Instalación y Ejecución Local

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/TuUsuario/condominio-backend-api.git
   cd condominio-backend-api/backend-api
   ```

2. **Configurar la base de datos:**
   Asegúrate de crear una base de datos llamada `condominio_db` en tu instancia local de PostgreSQL. Spring Data JPA se encargará de crear e inicializar las tablas automáticamente al iniciar.

3. **Instalar dependencias:**
   ```bash
   ./mvnw clean install
   ```
   *(Si usas Windows CMD, usa `mvnw.cmd clean install`)*

4. **Configurar variables de entorno:**
   Establece las variables mencionadas en la sección de *Prerrequisitos* en tu entorno de desarrollo local.

5. **Ejecutar el proyecto:**
   ```bash
   ./mvnw spring-boot:run
   ```
   La API REST estará escuchando peticiones en `http://localhost:8080`.

## Arquitectura y Flujo de Datos

El proyecto sigue una **arquitectura en capas modularizada por dominio (*Package-by-Feature*)** para mantener alta cohesión por módulo funcional y separación clara de responsabilidades. El sistema se organiza en 14 paquetes bajo `dominios/` (`areascomunes`, `calificaciones`, `comunicacion`, `condominio`, `finanzas`, `historial`, `incidencias`, `mantenimiento`, `paqueteria`, `reportes`, `saludambiental`, `seguridad`, `unidades`, `visitas`), donde cada módulo estructura sus propias capas de:
- **Controllers:** Punto de entrada para peticiones HTTP REST y validación de entrada (`@Valid`).
- **Services:** Lógica de negocio, validaciones de dominio y demarcación transaccional (`@Transactional`).
- **Repositories:** Persistencia e interacción con PostgreSQL mediante Spring Data JPA y consultas JPQL.
- **Models (Entities), DTOs y Enums:** Entidades relacionales JPA y objetos de transferencia de entrada/salida (`request`/`response`).

## Contacto y Autor

- **Desarrollador:** Diego Alexander García (Stardust)
- **LinkedIn:** [Diego Alexander García Espinoza](https://www.linkedin.com/in/diego-alexander-garcia-espinoza/)
- **Correo:** [stardust.axl25@gmail.com](mailto:stardust.axl25@gmail.com)
