# TrackFit

**Sistema web transaccional para la gestión integral de gimnasios**

Proyecto Final · SC-403 Desarrollo de Aplicaciones Web y Patrones
Universidad Fidélitas · III Cuatrimestre 2026

> **Estado del proyecto:** funcional e integrado (todas las historias de usuario HU01–HU20 implementadas). Incluye autenticación con Spring Security y BCrypt, control de acceso dinámico por roles desde base de datos, auto-registro con activación por correo, recuperación de contraseña, gestión de roles y constantes, módulo de promociones dinámicas con Firebase Storage, identidad visual con logotipo y galería de instalaciones en el inicio, además de todos los módulos operativos (usuarios, clientes, planes, membresías, pagos, actividades, horarios, reservas, rutinas, progreso físico y reportes) con interfaz en español e inglés. Ver el [estado por historia de usuario](#10-estado-de-las-historias-de-usuario).

---

## Tabla de contenidos

1. [Descripción de la solución](#1-descripción-de-la-solución)
2. [Problema que resuelve](#2-problema-que-resuelve)
3. [Cliente potencial](#3-cliente-potencial)
4. [Usuarios meta y roles](#4-usuarios-meta-y-roles)
5. [Integrantes del equipo](#5-integrantes-del-equipo)
6. [Tecnologías utilizadas](#6-tecnologías-utilizadas)
7. [Organización del repositorio](#7-organización-del-repositorio)
8. [Acuerdo de trabajo con ramas](#8-acuerdo-de-trabajo-con-ramas)
9. [Ejecución del proyecto](#9-ejecución-del-proyecto)
10. [Estado de las historias de usuario](#10-estado-de-las-historias-de-usuario)
11. [Modelo de datos](#11-modelo-de-datos)
12. [Reglas de negocio implementadas](#12-reglas-de-negocio-implementadas)
13. [Pendientes y limitaciones conocidas](#13-pendientes-y-limitaciones-conocidas)

---

## 1. Descripción de la solución

**TrackFit** es una aplicación web que permite administrar las principales operaciones de un gimnasio en un solo lugar:

- Gestión de clientes
- Membresías y pagos
- Actividades y clases grupales
- Reservas con control de cupos
- Rutinas de entrenamiento
- Seguimiento del progreso físico
- Reportes de membresías, pagos y reservas

El sistema distingue **tres niveles de membresía: Standard, Premium y VIP**. Los beneficios, las actividades disponibles y la anticipación permitida para reservar dependen del plan contratado por cada cliente.

### Descripción de módulos

| Módulo | Responsabilidad principal | Rutas clave |
| --- | --- | --- |
| **Seguridad y Configuración** | Inicio/cierre de sesión, auto-registro con activación por correo, recuperación de contraseña, gestión de usuarios, roles dinámicos (`ruta`) y parámetros (`constante`). | `/login`, `/registro/**`, `/usuario/listado`, `/usuario_rol/mantenimiento`, `/constante/listado` |
| **Clientes** | Expediente de socios del gimnasio, búsqueda, estado activo/inactivo y foto de perfil en Firebase Storage. | `/cliente/listado` |
| **Membresías y Pagos** | Catálogo de planes y beneficios, asignación de membresías con cálculo automático de vencimiento, consulta de estado para el cliente y registro/historial de pagos. | `/plan/listado`, `/membresia/listado`, `/membresia/consulta`, `/pago/listado` |
| **Actividades, Horarios y Reservas** | Catálogo de clases grupales con imagen en Firebase, programación de sesiones y cupos máximos, reservas según plan/anticipación, cancelaciones y lista de inscritos. | `/actividad/listado`, `/horario/listado`, `/reserva/disponibles`, `/reserva/inscritos` |
| **Entrenamiento y Progreso** | Asignación de rutinas personalizadas con ejercicios, series, repeticiones y peso; registro y consulta del historial físico (peso y % de grasa). | `/rutina/listado`, `/rutina/mi-rutina`, `/progreso/listado`, `/progreso/nuevo` |
| **Reportes** | Reportes administrativos de membresías vigentes, ingresos por método/plan y ocupación por actividad en un rango de fechas, listos para imprimir. | `/reporte/listado` |
| **Marketing y Diseño Web** | Administración de promociones vigentes con carga de banners en Firebase Storage, carrusel dinámico y galería de instalaciones en la página de inicio. | `/`, `/promocion/listado` |

## 2. Problema que resuelve

En gimnasios pequeños y medianos es común administrar los servicios con cuadernos, hojas de cálculo y mensajería, lo que genera:

| Área                       | Dificultad actual                                                                                                                |
| -------------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| **Membresías y pagos**     | No se sabe en tiempo real quién tiene la membresía vigente, próxima a vencer o vencida; el historial de pagos es poco confiable. |
| **Reservas y actividades** | Sobreventa de cupos, conflictos de horarios y poco control de asistencia.                                                        |
| **Planes de membresía**    | Aplicar manualmente los beneficios y restricciones de cada plan produce errores.                                                 |
| **Rutinas y progreso**     | La información vive en papel o mensajes; el cliente no puede consultarla y el entrenador no mantiene un historial organizado.    |

TrackFit centraliza y automatiza estos procesos para mejorar el control administrativo y la experiencia de los clientes.

## 3. Cliente potencial

El proyecto nace como propuesta del equipo (no de un cliente específico). Se define como cliente potencial un **gimnasio pequeño o mediano de la Gran Área Metropolitana de Costa Rica**, con aproximadamente **50 a 300 socios**, que ofrezca actividades grupales y servicios adicionales, y que hoy gestione parte de sus operaciones con procesos manuales, hojas de cálculo o herramientas generales.

## 4. Usuarios meta y roles

| Rol                                   | Descripción                                                 | Funciones principales                                                                                                                     |
| ------------------------------------- | ----------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- |
| **Administrador**                     | Responsable de la configuración y administración general.   | Gestionar usuarios y roles, crear/modificar planes de membresía, gestionar actividades y promociones, consultar información general y generar reportes. |
| **Encargado de recepción**            | Responsable de las operaciones cotidianas con los clientes. | Registrar clientes, gestionar membresías, registrar pagos, consultar reservas y controlar información de clientes.                        |
| **Entrenador**                        | Responsable de rutinas y seguimiento del progreso.          | Crear rutinas, asignar ejercicios, registrar observaciones y datos de progreso.                                                           |
| **Cliente** (Standard, Premium o VIP) | Usuario final del gimnasio.                                 | Consultar su membresía y actividades, reservar y cancelar, consultar su rutina y su progreso.                                             |

En la base de datos los roles son `ADMINISTRADOR`, `RECEPCION`, `ENTRENADOR` y `CLIENTE`.

## 5. Integrantes del equipo

**Grupo 6**

| Nombre                     | Usuario de GitHub |
| -------------------------- | ----------------- |
| Daniel Barrientos Salas    | `@Daniels2405`    |
| Julianna Fonseca Rodríguez | `@julifonsecaa`   |
| John Derek Jensen Arguedas | `@jjensen20153`   |
| Víctor Hugo Mora Badilla   | `@vhmora-mb`      |

**Profesor:** Prof. Wilberth Molina Pérez
**Curso:** SC-403 Desarrollo de Aplicaciones Web y Patrones

## 6. Tecnologías utilizadas

| Capa / Tema                | Tecnología                                                                                                   |
| -------------------------- | ------------------------------------------------------------------------------------------------------------ |
| Lenguaje                   | Java 21                                                                                                      |
| Framework                  | Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation, JavaMailSender)        |
| Seguridad                  | Spring Security + BCrypt (autenticación, sesiones, autorización dinámica por rutas y roles en BD)            |
| Correo electrónico         | Spring Boot Starter Mail (envío SMTP HTML para activación de cuentas y recuperación de contraseña)            |
| Vistas                     | HTML5, CSS, JavaScript, Thymeleaf (plantillas, fragmentos y `thymeleaf-extras-springsecurity6`)              |
| Interfaz                   | Bootstrap 5.3.8, Font Awesome 7.3.0, jQuery 4.0.0, Popper 2.11.7 (vía WebJars)                               |
| Persistencia               | Hibernate/JPA + MySQL 8.0.16 o superior (conector `mysql-connector-j`)                                       |
| Productividad              | Lombok, Spring Boot DevTools                                                                                 |
| Internacionalización       | `messages.properties` (español), `messages_en.properties` (inglés) y selector de idioma por parámetro `lang` |
| Almacenamiento de imágenes | Firebase Admin SDK 9.11.0 (`StorageConfig` y `FirebaseStorageService` integrados en usuarios, clientes, planes, actividades, rutinas y promociones) |
| Arquitectura               | MVC en capas: Controller, Service, Repository, Domain y vistas                                               |
| Construcción               | Maven (el artefacto generado se llama `app.jar`)                                                             |
| Control de versiones       | Git y GitHub (trabajo colaborativo con ramas y pull requests)                                                |

## 7. Organización del repositorio

```
TrackFit/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/TrackFit/
    │   ├── TrackFitApplication.java      # Clase principal
    │   ├── ProjectConfig.java            # Idioma, mensajes, resolvedor y vistas base
    │   ├── SecurityConfig.java           # Spring Security, BCrypt y rutas dinámicas
    │   ├── StorageConfig.java            # Bean de Google Cloud Storage (Firebase)
    │   ├── controller/                   # Actividad, Cliente, Constante, Horario, Index,
    │   │                                 # Membresia, Pago, PlanBeneficio, PlanMembresia,
    │   │                                 # Progreso, Promocion, Registro, Reporte, Reserva,
    │   │                                 # Rutina, Usuario, UsuarioRol
    │   ├── service/                      # Lógica de negocio, seguridad (UsuarioDetailsService),
    │   │                                 # almacenamiento (FirebaseStorageService), correo y reglas
    │   ├── repository/                   # Interfaces Spring Data JPA (incluye Ruta, Constante y Promocion)
    │   └── domain/                       # Entidades JPA
    └── resources/
        ├── application.properties        # Configuración (puerto, BD, correo SMTP y Firebase)
        ├── creaTablas.sql                # Esquema, rutas, constantes, usuarios de BD y datos demo
        ├── messages.properties           # Textos de la interfaz (español)
        ├── messages_en.properties        # Textos de la interfaz (inglés)
        ├── firebase/                     # Credenciales JSON de Firebase (no versionar en producción)
        ├── static/                       # css/, js/, img/ (logo/, instalaciones/, defaults/, promociones/) y fav/
        └── templates/                    # Vistas Thymeleaf: index, login, acceso_denegado y módulos
                                          # actividad, cliente, constante, general, horario,
                                          # membresia, pago, plan, progreso, promocion, registro,
                                          # reporte, reserva, rutina, usuario, usuario_rol
```

## 8. Acuerdo de trabajo con ramas

El equipo trabaja en **un único repositorio colaborativo**, con todos los integrantes agregados como colaboradores.

1. **`main`** representa la versión estable e integrable. No se trabaja directamente sobre ella.
2. Cada funcionalidad, corrección o mejora se desarrolla en su **propia rama**:
   - `feature/autenticacion-roles`
   - `feature/gestion-membresias`
   - `fix/validacion-formulario`
3. Los **commits** deben ser significativos y descriptivos (qué se agregó, corrigió o modificó).
4. Al terminar, se publica la rama y se abre un **pull request** hacia `main`.
5. Todo pull request debe ser **revisado por al menos otro integrante** antes de aceptarse.
6. Se atienden observaciones y se resuelven conflictos antes de la unión.
7. Solo se acepta un cambio si es funcional, coherente con el proyecto y no afecta otras funcionalidades.
8. Cada integrante hace `pull` de `main` con frecuencia para evitar divergencias.

> No se suben contraseñas, llaves, tokens ni datos personales reales.

## 9. Ejecución del proyecto

### Requisitos

- JDK 21
- Maven 3.9 o superior (o el wrapper del IDE)
- MySQL 8.0.16 o superior (necesario para que se apliquen las restricciones `CHECK`)
- Acceso a una instancia MySQL (local o en la nube)

### 1. Clonar e instalar dependencias

```bash
git clone <url-del-repositorio>
cd TrackFit
```

Las dependencias de Java y WebJars se descargan automáticamente con Maven al compilar o ejecutar el proyecto.

### 2. Crear la base de datos

Ejecute el script `src/main/resources/creaTablas.sql` con un usuario administrador de MySQL. El script:

- Elimina y vuelve a crear la base de datos `trackfit` (**borra los datos existentes**; usar solo en desarrollo).
- Crea los usuarios de base de datos `trackfit_app` (lectura y escritura) y `trackfit_reportes` (solo lectura).
- Crea las tablas y carga datos ficticios de demostración.

```bash
mysql -u root -p < src/main/resources/creaTablas.sql
```

### 3. Configurar la conexión, correo y almacenamiento

Edite `src/main/resources/application.properties` con los datos de su entorno:

```properties
# Base de datos
spring.datasource.url=jdbc:mysql://localhost:3306/trackfit
spring.datasource.username=trackfit_app
spring.datasource.password=<contraseña definida en creaTablas.sql>

# Firebase Storage (StorageConfig lee este archivo desde classpath al iniciar)
firebase.bucket.name=<tu-bucket>.firebasestorage.app
firebase.storage.path=<carpeta-storage>
firebase.json.path=firebase
firebase.json.file=<archivo-credenciales-firebase>.json
```

Para las **credenciales de correo SMTP** (necesarias para activación de auto-registro y recuperación de contraseña), `application.properties` importa de forma opcional `src/main/resources/application-secrets.properties` (ignorado en `.gitignore` para no exponer secretos). Cree ese archivo localmente con:

```properties
spring.mail.username=<correo@gmail.com>
spring.mail.password=<contraseña de aplicación de 16 caracteres>
```

> **Nota sobre arranque y enlaces de correo:** `StorageConfig` carga el archivo indicado en `firebase.json.path` / `firebase.json.file` durante el inicio de Spring Boot; asegúrese de colocar ese JSON en `src/main/resources/firebase/`. Asimismo, la URL base usada en los correos de activación y recuperación se toma de la constante `servidor.http` en la tabla `constante` (por defecto `http://localhost`, editable desde `/constante/listado`).

### 4. Ejecutar

```bash
mvn spring-boot:run
```

O bien genere el JAR y ejecútelo:

```bash
mvn clean package
java -jar target/app.jar
```

La aplicación queda disponible en **http://localhost/** (el puerto configurado es el **80**; en Linux y macOS puede requerir privilegios elevados, o cambiar `server.port` a, por ejemplo, `8080`).

### Datos de demostración


| Rol           | Usuario                                   | Contraseña        |
| ------------- | ----------------------------------------- | ----------------- |
| Administrador | `admin`                                   | `Admin2026*`      |
| Recepción     | `recepcion`                               | `Recepcion2026*`  |
| Entrenador    | `maria.solano`, `andres.campos`           | `Entrenador2026*` |
| Cliente       | `carlos.rodriguez` (y los demás clientes) | `Cliente2026*`    |

> Estas cuentas son ficticias y están almacenadas con BCrypt en el script. Pueden utilizarse directamente en `/login` para probar cada rol del sistema.

### Rutas principales

| Ruta                                        | Módulo                                                                 |
| ------------------------------------------- | ---------------------------------------------------------------------- |
| `/`                                         | Inicio con carrusel de promociones vigentes, galería de instalaciones, planes y accesos por rol |
| `/login`                                    | Inicio de sesión (usuario o correo) y cierre de sesión (`/logout`)     |
| `/registro/nuevo`, `/registro/recordar`     | Auto-registro con activación por correo y recuperación de contraseña   |
| `/usuario/listado`                          | Administración de usuarios                                             |
| `/usuario_rol/mantenimiento`                | Mantenimiento y asignación de roles por usuario                        |
| `/constante/listado`                        | Administración de constantes del sistema (`dominio`, `servidor.http`)  |
| `/cliente/listado`                          | Clientes                                                               |
| `/plan/listado`                             | Planes de membresía y sus beneficios                                   |
| `/promocion/listado`                        | Administración de promociones y banners con carga en Firebase Storage  |
| `/membresia/listado`, `/membresia/consulta` | Asignación y consulta de membresías                                    |
| `/pago/listado`                             | Registro e historial de pagos                                          |
| `/actividad/listado`                        | Actividades                                                            |
| `/horario/listado`                          | Horarios y cupos                                                       |
| `/reserva/disponibles`                      | Consulta de actividades disponibles y reservas                         |
| `/rutina/listado`, `/rutina/mi-rutina`      | Rutinas (entrenador) y consulta de rutina (cliente)                    |
| `/progreso/listado`, `/progreso/nuevo`      | Historial y registro de mediciones de progreso físico                  |
| `/reporte/listado`                          | Reportes de membresías, pagos y reservas por rango de fechas           |

## 10. Estado de las historias de usuario

| ID   | Historia                                       | Prioridad | Estado                                                           |
| ---- | ---------------------------------------------- | --------- | ---------------------------------------------------------------- |
| HU01 | Registrar usuarios del sistema                 | Alta      | Implementada                                                     |
| HU02 | Iniciar sesión                                 | Alta      | Implementada                                                     |
| HU03 | Registrar y actualizar clientes                | Alta      | Implementada                                                     |
| HU04 | Crear y modificar planes de membresía          | Alta      | Implementada (incluye beneficios del plan)                       |
| HU05 | Asignar membresía a un cliente                 | Alta      | Implementada                                                     |
| HU06 | Consultar estado y vencimiento de la membresía | Alta      | Implementada                                                     |
| HU07 | Registrar pagos de membresías                  | Alta      | Implementada                                                     |
| HU08 | Consultar historial de pagos                   | Media     | Implementada (listado general de pagos)                          |
| HU09 | Crear actividades y clases                     | Alta      | Implementada                                                     |
| HU10 | Establecer horarios y cupos máximos            | Alta      | Implementada                                                     |
| HU11 | Consultar actividades disponibles              | Alta      | Implementada (filtra por plan y anticipación)                    |
| HU12 | Reservar un espacio en una actividad           | Alta      | Implementada                                                     |
| HU13 | Cancelar una reserva                           | Media     | Implementada (libera el espacio de inmediato)                    |
| HU14 | Consultar inscritos en una actividad           | Media     | Implementada (por sesión, desde el listado de horarios)          |
| HU15 | Crear rutinas de entrenamiento                 | Alta      | Implementada                                                     |
| HU16 | Consultar rutina de entrenamiento              | Alta      | Implementada                                                     |
| HU17 | Registrar datos de progreso                    | Media     | Implementada                                                     |
| HU18 | Consultar historial de progreso                | Media     | Implementada (con filtro por cliente)                            |
| HU19 | Reportes de membresías, pagos y reservas       | Media     | Implementada (filtro por rango de fechas)                        |
| HU20 | Control de permisos según el rol               | Alta      | Implementada                                                     |

## 11. Modelo de datos

El esquema `trackfit` (MySQL, `utf8mb4`) contiene 18 tablas agrupadas por módulo:

| Módulo                    | Tablas                                                  |
| ------------------------- | ------------------------------------------------------- |
| Seguridad y configuración | `rol`, `usuario`, `usuario_rol`, `ruta`, `constante`    |
| Membresías y pagos        | `plan_membresia`, `plan_beneficio`, `membresia`, `pago` |
| Actividades y reservas    | `actividad`, `actividad_plan`, `horario`, `reserva`     |
| Entrenamiento             | `ejercicio`, `rutina`, `rutina_ejercicio`, `progreso`   |
| Marketing y diseño web    | `promocion`                                             |

Relaciones principales:

- Un **usuario** puede tener varios **roles** (`usuario_rol`); el tipo de usuario (cliente, entrenador, etc.) se define por su rol.
- La tabla **`ruta`** define las reglas de autorización de Spring Security asociando cada patrón de URL con un **rol** o marcándolo como público (`requiere_rol = false`), y **`constante`** almacena parámetros configurables (`dominio`, `servidor.http`).
- Un **plan de membresía** tiene varios **beneficios** y define los días de anticipación para reservar (`anticipacion_reserva_dias`). La relación `actividad_plan` indica qué actividades permite cada plan.
- Una **membresía** asocia un cliente con un plan, con fecha de inicio, fecha de vencimiento y estado. Cada **pago** se asocia a una membresía y al usuario que lo registra.
- Una **actividad** tiene varios **horarios**, cada uno con fecha, hora de inicio y fin, cupo máximo y entrenador. Una **reserva** une a un cliente con un horario.
- Una **rutina** pertenece a un cliente y a un entrenador y contiene varios **ejercicios** (`rutina_ejercicio`) con series, repeticiones, peso y observaciones.
- El **progreso** registra, por cliente y fecha, el peso, el porcentaje de grasa y observaciones del entrenador.

- Una **promoción** almacena título, descripción, imagen en Firebase Storage (`ruta_imagen`), enlace opcional, estado `activo` y rango de vigencia (`fecha_inicio`, `fecha_fin`) para el carrusel del inicio.

Las entidades JPA (`domain/`) cubren `Usuario`, `Rol`, `Ruta`, `Constante`, `PlanMembresia`, `PlanBeneficio`, `Membresia`, `Pago`, `Actividad`, `Horario`, `Reserva`, `Ejercicio`, `Rutina`, `RutinaEjercicio`, `Progreso` y `Promocion`.

## 12. Reglas de negocio implementadas

- **Autenticación y auto-registro:** el inicio de sesión acepta nombre de usuario o correo electrónico únicamente para cuentas activas (`activo = true`), restringiendo a una sesión simultánea por usuario. En el auto-registro, la cuenta se crea inactiva con un token temporal y se envía un correo de activación; al completarla, la contraseña se cifra con **BCrypt** y se asigna automáticamente el rol `CLIENTE`. También permite recuperar contraseña por correo.
- **Autorización por roles:** `SecurityConfig` carga dinámicamente desde la tabla `ruta` los permisos por URL (heredando roles de comodines padre `/**` hacia rutas específicas y evaluando rutas específicas antes de `/**`) y redirige accesos no autorizados a `/acceso_denegado`. Además, los controladores restringen el alcance de datos según el rol autenticado (`CLIENTE` solo accede a su propia membresía, rutina vigente, progreso y reservas; `RECEPCION` queda registrado automáticamente como quien cobra cada pago; `ENTRENADOR` accede a rutinas, progreso e inscritos).
- **Promociones dinámicas:** en `/` solo se muestran promociones con `activo = true` cuya fecha actual se encuentre dentro de `[fecha_inicio, fecha_fin]` (o sin límite cuando las fechas son nulas). Al crear una promoción es obligatorio adjuntar una imagen, que se almacena en Firebase Storage.
- **Contraseñas:** las contraseñas se cifran con BCrypt al crear o actualizar usuarios, clientes y al activar cuentas; en ediciones con campo vacío se conserva el hash existente.
- **Reservas:** solo se puede reservar con una membresía vigente; se valida que existan espacios disponibles en el horario; la reserva se registra como `Confirmada`. El cliente puede cancelarla mientras la sesión no haya iniciado; al cancelarla pasa a `Cancelada` y el espacio queda libre.
- **Restricciones por plan:** el cliente solo ve horarios desde hoy hasta los días de anticipación de su plan y únicamente de las actividades que su plan permite. No se muestran horarios que ya iniciaron.
- **Cupos:** cada horario tiene un cupo máximo y el sistema calcula los espacios disponibles.
- **Actividades:** el nombre es obligatorio y no puede repetirse (sin distinguir mayúsculas).
- **Usuarios:** la cédula, el nombre de usuario y el correo deben ser únicos, y todo usuario requiere al menos un rol.
- **Rutinas:** el nombre es obligatorio, las series y repeticiones deben ser válidas y un ejercicio no puede repetirse dentro de la misma rutina.
- **Validaciones:** se usa Bean Validation en las entidades y los mensajes se toman de `messages.properties`.

## 13. Pendientes y limitaciones conocidas

- **Firebase Storage en catálogo de ejercicios:** `StorageConfig` y `FirebaseStorageService` ya permiten subir imágenes en usuarios, clientes, planes, actividades, rutinas y promociones; queda opcional el mantenimiento web de la tabla catálogo `ejercicio` con carga de imagen.
- **Datos registrados en un solo idioma:** la interfaz se traduce (`es` / `en`), pero el contenido que ingresan los usuarios (nombres de planes, beneficios, actividades, promociones) se muestra tal como se registró.
- **Pruebas automatizadas:** `src/test` aún no cuenta con pruebas unitarias ni de integración.
- **Puerto 80:** pensado para despliegue; en desarrollo local puede cambiarse a `8080` (y actualizar la constante `servidor.http` si se prueban enlaces de correo).

---

<sub>TrackFit · Grupo 6 · Universidad Fidélitas · III Cuatrimestre 2026</sub>
