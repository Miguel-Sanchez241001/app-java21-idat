# Informe Técnico del Proyecto `app-java-21`

## 1. Descripción General

Este proyecto es un **Sistema de Gestión de Contenidos (CMS)** para **Alfin Banco**, construido con **Spring Boot 4.0.3** y **Java 21**. Permite gestionar usuarios con roles y permisos, y administrar contenido web organizado en sitios, secciones y recursos. La aplicación se ejecuta en el puerto **8082**.

---

## 2. Tecnologías y Versiones Utilizadas

| Tecnología | Versión | Propósito |
|---|---|---|
| **Java** | 21 | Lenguaje de programación. Java 21 es una versión LTS (soporte a largo plazo) que incluye mejoras como virtual threads, pattern matching y record patterns |
| **Spring Boot** | 4.0.3 | Framework principal. Simplifica la configuración y despliegue de aplicaciones Java, proporcionando autoconfiguración y un servidor embebido |
| **Spring Data JPA** | (incluido en Boot) | Capa de acceso a datos. Proporciona interfaces `JpaRepository` que generan automáticamente las consultas SQL a partir de nombres de métodos |
| **Spring MVC** | (incluido en Boot) | Framework web. Implementa el patrón Modelo-Vista-Controlador para manejar peticiones HTTP |
| **Thymeleaf** | 3.x | Motor de plantillas del lado del servidor. Genera HTML dinámico usando atributos especiales (`th:text`, `th:if`, etc.) directamente en archivos HTML |
| **Hibernate** | (incluido vía JPA) | ORM (Object-Relational Mapping). Mapea clases Java a tablas de base de datos automáticamente |
| **PostgreSQL** | 16 | Base de datos relacional. Almacena usuarios, roles, permisos, y contenido CMS |
| **Lombok** | (incluido en Boot) | Librería de generación de código. Elimina código repetitivo (getters, setters, constructores, builders) mediante anotaciones |
| **Jakarta Validation** | 3.0 | Validación de datos. Permite validar campos de formularios con anotaciones como `@NotBlank`, `@Email`, `@NotNull` |
| **Bootstrap** | 5.3.3 | Framework CSS para la interfaz visual. Proporciona estilos, componentes y un sistema de grid responsivo |
| **Bootstrap Icons** | 1.11.3 | Librería de iconos SVG para la interfaz |
| **Maven** | 4.0.3 | Herramienta de construcción. Gestiona dependencias, compilación, empaquetado y ejecución del proyecto |
| **Docker** | - | Contenedores. Se usa para levantar PostgreSQL 16 de forma aislada vía `docker-compose.yml` |
| **Spring Actuator** | (incluido en Boot) | Monitoreo en producción. Expone endpoints de salud y métricas de la aplicación |

---

## 3. Patrón Arquitectónico: Arquitectura por Capas (Layered MVC)

El proyecto sigue una **arquitectura por capas** con separación clara de responsabilidades. Cada capa tiene un rol específico y solo se comunica con las capas adyacentes:

```
┌──────────────────────────────────────────────────────┐
│                   VISTA (Templates)                  │
│         Thymeleaf + Bootstrap (HTML dinámico)        │
└──────────────────────┬───────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────┐
│              FILTRO (SessionFilter)                   │
│   Intercepta peticiones, valida sesión del usuario   │
└──────────────────────┬───────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────┐
│           CONTROLADOR (Controllers)                  │
│   Recibe peticiones HTTP, delega al servicio,        │
│   retorna vistas o JSON                              │
└──────────────────────┬───────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────┐
│             SERVICIO (Services)                      │
│   Lógica de negocio, validaciones, transacciones     │
└──────────────────────┬───────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────┐
│          REPOSITORIO (Repositories)                  │
│   Acceso a datos, consultas JPA                      │
└──────────────────────┬───────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────┐
│           ENTIDAD (Entities)                         │
│   Modelos de dominio mapeados a tablas               │
└──────────────────────────────────────────────────────┘
```

**Por qué este patrón:** La arquitectura por capas permite que cada componente tenga una sola responsabilidad. Si cambias la base de datos, solo modificas los repositorios. Si cambias la interfaz, solo tocas los controladores y templates. Esto facilita el mantenimiento y las pruebas.

---

## 4. Estructura de Paquetes

```
pe.com.alfinbanco.app/
├── AppJava21Application.java        → Punto de entrada
├── controller/                      → Controladores HTTP
├── entity/                          → Entidades JPA (tablas)
│   └── enums/                       →   Enumeraciones de dominio
├── filter/                          → Filtros HTTP
├── repository/                      → Interfaces de acceso a datos
├── service/                         → Lógica de negocio y servicios de seguridad
└── transversal/                     → Componentes transversales (cross-cutting)
    ├── constant/                    →   Constantes reutilizables
    ├── dto/                         →   Objetos de transferencia de datos
    │   ├── auth/                    →     DTOs de autenticación
    │   ├── cms/                     →     DTOs del CMS
    │   ├── session/                 →     DTOs de sesión
    │   └── user/                    →     DTOs de usuarios
    ├── mapper/                      →   Conversores entidad ↔ DTO
    └── thymeleaf/                   →   Helpers para plantillas
```

---

## 5. Capa de Entidades (Entity Layer)

Las entidades representan las tablas de la base de datos. Hibernate las mapea automáticamente usando anotaciones JPA.

### 5.1 `Usuario` — Tabla `usuarios`

**Para qué sirve:** Representa a un usuario del sistema (administrador, editor). Almacena credenciales y estado.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único auto-generado |
| `nombre` | String | Nombre completo del usuario |
| `correo` | String (unique) | Email, se usa como nombre de usuario para login |
| `passwordHash` | String | Contraseña cifrada con SHA-256 |
| `estado` | UserStatus (enum) | ACTIVO, INACTIVO o BLOQUEADO |
| `roles` | Set\<Rol\> (ManyToMany) | Roles asignados al usuario |
| `creadoEn` | Instant | Fecha de creación (auto-asignado con `@PrePersist`) |
| `actualizadoEn` | Instant | Última actualización (auto-asignado con `@PreUpdate`) |

### 5.2 `Rol` — Tabla `roles`

**Para qué sirve:** Agrupa permisos bajo un nombre. Ejemplo: el rol "ADMIN" tiene todos los permisos; "EDITOR_CMS" solo tiene permisos de contenido.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único |
| `nombre` | String (unique) | Nombre del rol (ej: ADMIN) |
| `descripcion` | String | Descripción legible |
| `permisos` | Set\<Permiso\> (ManyToMany) | Permisos que otorga este rol |

### 5.3 `Permiso` — Tabla `permisos`

**Para qué sirve:** Representa una acción concreta que un usuario puede o no realizar. Es la unidad más granular de control de acceso.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único |
| `codigo` | String (unique) | Código del permiso (ej: USER_CREATE, CMS_WEB_EDIT) |
| `descripcion` | String | Descripción del permiso |

### 5.4 `WebSite` — Tabla `webs`

**Para qué sirve:** Representa un sitio web gestionado en el CMS. Cada sitio tiene un alias único y contiene secciones.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único |
| `alias` | String (unique) | Identificador corto del sitio (ej: "portal-principal") |
| `descripcion` | String | Descripción del sitio web |
| `secciones` | List\<Seccion\> (OneToMany) | Secciones que pertenecen a este sitio |

### 5.5 `Seccion` — Tabla `secciones`

**Para qué sirve:** Agrupa recursos dentro de un sitio web. Ejemplo: "header", "footer", "banner-principal".

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único |
| `web` | WebSite (ManyToOne) | Sitio web al que pertenece |
| `nombre` | String | Nombre de la sección |
| `recursos` | List\<Recurso\> (OneToMany) | Recursos dentro de esta sección |

### 5.6 `Recurso` — Tabla `recursos`

**Para qué sirve:** Es el contenido real del CMS. Puede ser texto, un enlace, una imagen o HTML. Pertenece a una sección.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | Long (PK) | Identificador único |
| `seccion` | Seccion (ManyToOne) | Sección a la que pertenece |
| `tipo` | ResourceType (enum) | TEXTO, LINK, IMAGEN o HTML |
| `titulo` | String | Título del recurso |
| `contenido` | String (TEXT) | Contenido del recurso |

### Modelo de Relaciones

```
Usuario ←[N:M]→ Rol ←[N:M]→ Permiso

WebSite ←[1:N]→ Seccion ←[1:N]→ Recurso
```

---

## 6. Capa de Repositorios (Repository Layer)

Los repositorios extienden `JpaRepository<T, Long>` de Spring Data. **No necesitas escribir SQL**: Spring genera las consultas automáticamente a partir del nombre del método.

| Repositorio | Métodos Custom | Para qué sirve |
|---|---|---|
| **UsuarioRepository** | `findByCorreo()`, `existsByCorreo()`, `existsByCorreoAndIdNot()`, `findAllByOrderByNombreAsc()` | Buscar usuarios por email, validar duplicados. Usa `@EntityGraph` para cargar roles y permisos en una sola consulta (evita el problema N+1) |
| **RolRepository** | `findAllByOrderByNombreAsc()`, `findByIdIn(Set<Long>)` | Listar roles y buscar múltiples por IDs |
| **PermisoRepository** | (solo CRUD básico) | Operaciones básicas sobre permisos |
| **WebSiteRepository** | `findAllByOrderByAliasAsc()`, `findByAliasIgnoreCase()` | Listar sitios ordenados y buscar por alias |
| **SeccionRepository** | `findByWebIdOrderByIdAsc()`, `findByWebIdAndNombreIgnoreCase()` | Buscar secciones de un sitio web |
| **RecursoRepository** | `findBySeccionIdOrderByIdAsc()` | Buscar recursos de una sección |

**Concepto clave — `@EntityGraph`:** Cuando cargas un `Usuario`, sus `roles` y `permisos` se cargan con LAZY loading por defecto (solo cuando los accedes). Esto puede generar múltiples consultas SQL (problema N+1). `@EntityGraph` fuerza la carga en una sola consulta con JOINs.

---

## 7. Capa de Servicios (Service Layer)

Los servicios contienen la **lógica de negocio**. Coordinan repositorios, validan datos y gestionan transacciones.

### 7.1 `AuthService`

**Para qué sirve:** Maneja la autenticación de usuarios.

- `authenticate(LoginRequestDto)` → Busca el usuario por email, verifica la contraseña con `HashService`, valida que el estado sea ACTIVO, y retorna un `SessionUserDto` con los roles y permisos aplanados en Sets de Strings.

### 7.2 `UserService`

**Para qué sirve:** CRUD completo de usuarios.

- `listUsers()` → Lista todos los usuarios ordenados por nombre
- `save(UserFormDto)` → Crea o actualiza un usuario, asigna roles, hashea contraseña
- `disableUser(Long)` → Cambia el estado a INACTIVO
- Valida que no existan correos duplicados

### 7.3 `CmsService`

**Para qué sirve:** Gestión de contenido del CMS.

- CRUD de sitios web, secciones y recursos
- `findResourcesByWebAliasAndSection()` → Consulta pública para la API REST

### 7.4 `PermissionService`

**Para qué sirve:** Verificación de permisos en los controladores.

- `hasPermission(session, codigoPermiso)` → Retorna `true/false`
- `requirePermission(session, codigoPermiso)` → Lanza `AccessDeniedException` (HTTP 403) si el usuario no tiene el permiso

**Anotaciones de transacciones:**

- `@Transactional` → Para operaciones de escritura (create, update, delete)
- `@Transactional(readOnly = true)` → Para consultas (optimiza rendimiento)

---

## 8. Capa de Controladores (Controller Layer)

Los controladores reciben las peticiones HTTP y devuelven vistas (HTML) o datos (JSON).

### 8.1 `AuthController` (`@Controller`)

| Ruta | Método | Acción |
|---|---|---|
| `GET /login` | `loginPage()` | Muestra el formulario de login |
| `POST /login` | `doLogin()` | Procesa el login, crea sesión HTTP |
| `GET /logout` | `logout()` | Invalida la sesión y redirige a login |

### 8.2 `DashboardController` (`@Controller`)

| Ruta | Método | Acción |
|---|---|---|
| `GET /` | `root()` | Redirige a `/dashboard` |
| `GET /dashboard` | `dashboard()` | Muestra el panel principal |

### 8.3 `UserController` (`@Controller`)

| Ruta | Método | Permiso Requerido |
|---|---|---|
| `GET /usuarios` | `list()` | USER_VIEW |
| `GET /usuarios/nuevo` | `newUser()` | USER_CREATE |
| `GET /usuarios/{id}/editar` | `editUser()` | USER_EDIT |
| `POST /usuarios` | `saveUser()` | USER_CREATE o USER_EDIT |
| `POST /usuarios/{id}/desactivar` | `disableUser()` | USER_DISABLE |

### 8.4 `CmsController` (`@Controller`)

Gestiona sitios web, secciones y recursos del CMS. Cada operación de escritura requiere el permiso correspondiente (`CMS_WEB_EDIT`, `CMS_SECTION_EDIT`, `CMS_RESOURCE_EDIT`).

### 8.5 `CmsApiController` (`@RestController`)

**Para qué sirve:** Expone una API REST pública (sin autenticación) para consumir contenido del CMS.

| Ruta | Respuesta |
|---|---|
| `GET /api/cms/webs/{alias}/secciones/{seccion}/recursos` | JSON con `{web, seccion, total, recursos}` |

Esta API es la que consumiría un frontend o sitio web externo para mostrar el contenido gestionado.

### 8.6 `ViewModelAdvice` (`@ControllerAdvice`)

**Para qué sirve:** Agrega atributos globales a todos los modelos de las vistas. Inyecta automáticamente:

- `sessionUser` → El usuario de la sesión actual
- `requestPath` → La ruta de la petición actual (para resaltar el menú activo)

---

## 9. Capa de DTOs (Data Transfer Objects)

**Para qué sirven los DTOs:** Son objetos simples que transportan datos entre capas. Evitan exponer las entidades JPA directamente a las vistas, lo que:

- Previene la exposición de datos sensibles (ej: `passwordHash`)
- Desacopla la estructura de la base de datos de la interfaz
- Permite validar formularios sin ensuciar las entidades

| DTO | Usado en | Campos principales |
|---|---|---|
| `LoginRequestDto` | Formulario de login | correo (@Email), password (@NotBlank) |
| `SessionUserDto` | Sesión HTTP | id, nombre, correo, roles (Set), permisos (Set) |
| `UserDto` | Lista de usuarios | id, nombre, correo, estado, roles |
| `UserFormDto` | Formulario crear/editar usuario | id, nombre, correo, password, estado, roleIds |
| `RoleOptionDto` | Selector de roles | id, nombre |
| `WebFormDto` | Formulario de sitio web | id, alias, descripcion |
| `SeccionFormDto` | Formulario de sección | webId, nombre |
| `RecursoFormDto` | Formulario de recurso | seccionId, tipo, titulo, contenido |

---

## 10. Mappers (Conversores)

| Clase | Propósito |
|---|---|
| **UserMapper** | Convierte `Usuario` → `UserDto`, `UserFormDto`, `SessionUserDto`. Aplana las relaciones ManyToMany: extrae los nombres de roles y códigos de permisos en Sets de Strings |
| **CmsMapper** | Convierte `WebSite` → `WebDto`, `Seccion` → `SeccionDto`, `Recurso` → `RecursoDto` |

Ambos usan `@UtilityClass` de Lombok (clase final con métodos estáticos, sin instanciar).

---

## 11. Seguridad y Filtros

### 11.1 `SessionFilter` (OncePerRequestFilter)

**Para qué sirve:** Es un filtro HTTP que se ejecuta **antes** de cada petición. Funciona como un guardia:

1. Si la ruta es pública (`/login`, `/api/*`, `/css/*`, `/actuator`, etc.) → deja pasar
2. Si existe `SESSION_USER` en la sesión HTTP → deja pasar
3. Si no hay sesión → redirige a `/login`

### 11.2 `HashService`

**Para qué sirve:** Cifra y verifica contraseñas usando SHA-256.

- `hash(password)` → Retorna el hash hexadecimal de la contraseña
- `matches(raw, hash)` → Compara una contraseña en texto plano con su hash

### 11.3 `PermissionViewHelper`

**Para qué sirve:** Permite verificar permisos directamente en las plantillas Thymeleaf:

```html
<li th:if="${@permissionHelper.has('USER_VIEW')}">
    <a href="/usuarios">Usuarios</a>
</li>
```

Así, los elementos del menú solo se muestran si el usuario tiene el permiso correspondiente.

### Modelo de Permisos

| Permiso | Descripción |
|---|---|
| USER_VIEW | Ver lista de usuarios |
| USER_CREATE | Crear usuarios |
| USER_EDIT | Editar usuarios |
| USER_DISABLE | Desactivar usuarios |
| CMS_WEB_VIEW | Ver sitios web del CMS |
| CMS_WEB_EDIT | Crear/editar sitios web |
| CMS_SECTION_EDIT | Crear/editar secciones |
| CMS_RESOURCE_EDIT | Crear/editar recursos |

### Roles Predefinidos

| Rol | Permisos |
|---|---|
| ADMIN | Todos (8 permisos) |
| EDITOR_CMS | CMS_WEB_VIEW, CMS_WEB_EDIT, CMS_SECTION_EDIT, CMS_RESOURCE_EDIT |

---

## 12. Capa de Vistas (Templates Thymeleaf)

| Plantilla | Descripción |
|---|---|
| `auth/login.html` | Formulario de login con validación visual de errores |
| `dashboard.html` | Panel principal que muestra módulos según permisos del usuario |
| `users/list.html` | Tabla de usuarios con badges de estado y botones de acción por permisos |
| `users/form.html` | Formulario para crear/editar usuarios con selector de roles y estados |
| `cms/webs.html` | Gestión de sitios web (crear, listar, navegar a secciones) |
| `cms/sections.html` | Gestión de secciones dentro de un sitio |
| `cms/resources.html` | Gestión de recursos (texto, link, imagen, HTML) dentro de una sección |
| `fragments/head.html` | Fragmento reutilizable con CSS de Bootstrap y estilos |
| `fragments/navbar.html` | Barra de navegación con menú dinámico por permisos |
| `fragments/toast.html` | Notificaciones toast para mensajes de éxito/error |
| `error/404.html` | Página de error "no encontrado" |
| `error/500.html` | Página de error interno del servidor |

---

## 13. Flujo del Modelo: del Controlador a la Vista (Thymeleaf)

Esta sección explica **cómo los datos viajan desde el controlador Java hasta el HTML** que ve el usuario, y qué palabras reservadas de Thymeleaf se usan para renderizar esos datos.

### 13.1 Cómo el Controlador envía datos a la Vista

En Spring MVC, el controlador usa el objeto `Model` para agregar atributos (datos) que la vista podrá leer. Cada atributo tiene un **nombre** (String) y un **valor** (cualquier objeto Java).

**Ejemplo real del proyecto — `UserController.list()`:**

```java
@GetMapping
public String list(Model model, HttpSession session) {
    permissionService.requirePermission(session, "USER_VIEW");
    model.addAttribute("users", userService.listUsers());   // ← agrega la lista al modelo
    return "users/list";                                      // ← nombre de la plantilla a renderizar
}
```

**Qué sucede paso a paso:**

```
1. El usuario accede a GET /usuarios
2. Spring MVC ejecuta el método list()
3. El método agrega al Model un atributo llamado "users" con valor List<UserDto>
4. Retorna el String "users/list", que Spring traduce a la plantilla templates/users/list.html
5. Thymeleaf recibe el Model, procesa la plantilla y reemplaza las expresiones th:* con los datos
6. El HTML final se envía al navegador del usuario
```

**Diagrama del flujo:**

```
  Controlador (Java)                    Thymeleaf (HTML)                   Navegador
  ┌─────────────────┐                  ┌─────────────────┐               ┌───────────┐
  │ model.addAttribute │ ──"users"──→  │ ${users}        │ ──HTML───→   │ Tabla con  │
  │   ("users", lista) │               │ th:each, th:text│               │ datos      │
  │ return "users/list"│               │ th:if, th:href  │               │ renderizados│
  └─────────────────┘                  └─────────────────┘               └───────────┘
```

### 13.2 Tipos de datos que se envían al modelo

En este proyecto, los controladores envían estos tipos de datos:

| Controlador | `model.addAttribute(...)` | Tipo de dato | Plantilla que lo recibe |
|---|---|---|---|
| `UserController` | `"users"` | `List<UserDto>` | `users/list.html` |
| `UserController` | `"userForm"` | `UserFormDto` | `users/form.html` |
| `UserController` | `"isEdit"` | `boolean` | `users/form.html` |
| `UserController` | `"roles"` | `List<RoleOptionDto>` | `users/form.html` |
| `CmsController` | `"webs"` | `List<WebDto>` | `cms/webs.html` |
| `CmsController` | `"webForm"` | `WebFormDto` | `cms/webs.html` |
| `CmsController` | `"sections"` | `List<SeccionDto>` | `cms/sections.html` |
| `CmsController` | `"resources"` | `List<RecursoDto>` | `cms/resources.html` |
| `ViewModelAdvice` | `"sessionUser"` | `SessionUserDto` | **Todas las vistas** (global) |
| `ViewModelAdvice` | `"requestPath"` | `String` | **Todas las vistas** (global) |

**`ViewModelAdvice`** es un `@ControllerAdvice` que se ejecuta **antes de cada controlador** y agrega `sessionUser` y `requestPath` a todas las vistas automáticamente.

**`@ModelAttribute` en métodos:** Cuando un método está anotado con `@ModelAttribute`, su valor se agrega al modelo automáticamente en cada petición de ese controlador:

```java
@ModelAttribute("userStatuses")
public UserStatus[] userStatuses() {
    return UserStatus.values();  // ← disponible como ${userStatuses} en TODAS las vistas de este controlador
}
```

### 13.3 Palabras reservadas de Thymeleaf usadas en el proyecto

Thymeleaf usa atributos HTML especiales que empiezan con `th:`. Estos son los que usa este proyecto:

#### Mostrar texto y contenido

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:text` | Reemplaza el contenido del elemento con el valor de la expresión | `<td th:text="${item.nombre}"></td>` → Muestra el nombre del usuario |
| `th:utext` | Igual que `th:text` pero permite HTML sin escapar (cuidado con XSS) | Usado para contenido HTML del CMS |

#### Condicionales (mostrar/ocultar elementos)

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:if` | Muestra el elemento **solo si** la condición es verdadera | `<a th:if="${@permissionHelper.has('USER_CREATE')}">Nuevo</a>` → Solo muestra el botón si tiene permiso |
| `th:unless` | Muestra el elemento **solo si** la condición es falsa (opuesto a `th:if`) | Alternativa a `th:if` para lógica inversa |

#### Iteración (recorrer listas)

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:each` | Recorre una colección y repite el elemento HTML por cada ítem | `<tr th:each="item : ${users}">` → Crea una fila `<tr>` por cada usuario de la lista |

#### Formularios y binding de datos

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:object` | Vincula un formulario a un DTO del modelo. Permite usar `*{campo}` dentro del formulario | `<form th:object="${userForm}">` → Vincula el formulario al UserFormDto |
| `th:field` | Conecta un campo `<input>` con una propiedad del DTO. Genera automáticamente `id`, `name` y `value` | `<input th:field="*{nombre}">` → Se conecta a `userForm.nombre` |
| `th:action` | Define la URL de envío del formulario | `<form th:action="@{/usuarios/guardar}">` |
| `th:errors` | Muestra los mensajes de error de validación de un campo específico | `<div th:errors="*{nombre}"></div>` → Muestra "no puede estar vacío" si falla la validación |

#### URLs y enlaces

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:href` | Genera URLs dinámicas para enlaces | `<a th:href="@{'/usuarios/' + ${item.id} + '/editar'}">Editar</a>` |
| `th:src` | Genera URLs dinámicas para recursos (imágenes, scripts) | Para cargar archivos estáticos |

#### Estilos dinámicos

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:classappend` | Agrega clases CSS condicionalmente sin reemplazar las existentes | `th:classappend="${item.estado.name() == 'ACTIVO' ? 'text-bg-success' : 'text-bg-secondary'}"` → Badge verde si activo, gris si no |
| `th:placeholder` | Establece el placeholder de un input dinámicamente | `th:placeholder="${isEdit} ? 'Dejar vacío...' : 'Ingrese contraseña'"` |

#### Fragmentos y reutilización de plantillas

| Atributo | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `th:fragment` | Define un bloque HTML reutilizable (como un componente) | `<nav th:fragment="navbar">` → Define el fragmento "navbar" |
| `th:replace` | Reemplaza el elemento actual con un fragmento de otra plantilla | `<div th:replace="~{fragments/navbar :: navbar}">` → Inserta el navbar aquí |

### 13.4 Sintaxis de expresiones Thymeleaf

| Sintaxis | Nombre | Para qué sirve | Ejemplo |
|---|---|---|---|
| `${...}` | Expresión de variable | Accede a atributos del modelo | `${users}`, `${item.nombre}`, `${isEdit}` |
| `*{...}` | Expresión de selección | Accede a campos del objeto vinculado con `th:object` | `*{nombre}`, `*{correo}`, `*{roleIds}` |
| `@{...}` | Expresión de URL | Genera URLs relativas al contexto de la app | `@{/usuarios}`, `@{/css/app.css}` |
| `~{...}` | Expresión de fragmento | Referencia fragmentos de otras plantillas | `~{fragments/head :: common('Título')}` |
| `#{...}` | Expresión de mensaje | Accede a textos internacionalizados (i18n) | No usado en este proyecto |

### 13.5 Objetos utilitarios de Thymeleaf

Thymeleaf provee objetos especiales accesibles con `#`:

| Objeto | Para qué sirve | Ejemplo del proyecto |
|---|---|---|
| `#strings` | Operaciones con Strings | `${#strings.listJoin(item.roles, ', ')}` → Une la lista de roles con coma |
| `#lists` | Operaciones con listas | `${#lists.isEmpty(users)}` → Verifica si la lista está vacía |
| `#fields` | Acceso a errores de validación | `${#fields.hasErrors('nombre')}` → Verifica si el campo "nombre" tiene errores |

### 13.6 Acceso a Spring Beans desde Thymeleaf

Thymeleaf permite acceder a beans de Spring usando `@nombreBean`:

```html
<li th:if="${@permissionHelper.has('USER_VIEW')}">
```

Aquí `@permissionHelper` es el bean `PermissionViewHelper` (anotado con `@Component("permissionHelper")`). Esto permite verificar permisos directamente en el HTML.

### 13.7 Ejemplo completo: del controlador al HTML renderizado

**1. Controlador agrega datos:**

```java
model.addAttribute("users", List.of(
    UserDto(1, "Juan", "juan@mail.com", ACTIVO, Set.of("ADMIN")),
    UserDto(2, "María", "maria@mail.com", INACTIVO, Set.of("EDITOR_CMS"))
));
```

**2. Thymeleaf procesa la plantilla:**

```html
<tr th:each="item : ${users}">
    <td th:text="${item.id}"></td>
    <td th:text="${item.nombre}"></td>
    <td>
        <span class="badge"
              th:classappend="${item.estado.name() == 'ACTIVO' ? 'text-bg-success' : 'text-bg-secondary'}"
              th:text="${item.estado}"></span>
    </td>
    <td th:text="${#strings.listJoin(item.roles, ', ')}"></td>
</tr>
```

**3. HTML final que recibe el navegador:**

```html
<tr>
    <td>1</td>
    <td>Juan</td>
    <td><span class="badge text-bg-success">ACTIVO</span></td>
    <td>ADMIN</td>
</tr>
<tr>
    <td>2</td>
    <td>María</td>
    <td><span class="badge text-bg-secondary">INACTIVO</span></td>
    <td>EDITOR_CMS</td>
</tr>
```

### 13.8 Flash Attributes (mensajes entre redirecciones)

Cuando un controlador hace un `redirect:`, los datos del `Model` se pierden. Para enviar mensajes de éxito o error entre redirecciones se usa `RedirectAttributes`:

```java
redirectAttributes.addFlashAttribute("successMessage", "Usuario guardado correctamente");
return "redirect:/usuarios";
```

El valor de `"successMessage"` sobrevive **una sola redirección** y es leído por el fragmento `toast.html` para mostrar la notificación.

---

## 14. Scripts SQL del Esquema

Los archivos SQL en `src/main/resources/db/migration/` contienen la definición del esquema y datos iniciales de la base de datos:

| Archivo | Contenido |
|---|---|
| `V1__create_core_schema.sql` | Crea 8 tablas: usuarios, roles, permisos, usuario_roles, rol_permisos, webs, secciones, recursos |
| `V2__seed_security_data.sql` | Inserta datos iniciales: 8 permisos, 2 roles (ADMIN, EDITOR_CMS), 1 usuario admin (`admin@cms.local` / `admin123`) |

---

## 15. Flujo de una Petición (Ejemplo: Login)

```
1. Usuario envía POST /login con email y contraseña
2. SessionFilter → ruta /login es pública → deja pasar
3. AuthController.doLogin() → recibe LoginRequestDto
4. AuthService.authenticate() →
   a. UsuarioRepository.findByCorreo() con @EntityGraph (carga roles+permisos)
   b. HashService.matches() → verifica contraseña
   c. Valida que estado == ACTIVO
   d. UserMapper.toSessionDto() → crea SessionUserDto con permisos aplanados
5. Se guarda SessionUserDto en HttpSession con clave "SESSION_USER"
6. Redirige a /dashboard
7. Próximas peticiones → SessionFilter encuentra SESSION_USER → permite acceso
```

---

## 16. Configuración (`application.properties`)

| Propiedad | Valor | Descripción |
|---|---|---|
| `server.port` | 8082 | Puerto de la aplicación |
| `spring.datasource.url` | jdbc:postgresql://localhost:5432/bd_cms | URL de conexión a PostgreSQL |
| `spring.jpa.hibernate.ddl-auto` | validate | Solo valida que las entidades coincidan con las tablas (no crea ni modifica tablas) |
| `spring.jpa.open-in-view` | false | Desactiva Open Session in View (buena práctica para evitar consultas lazy en la vista) |
| `spring.thymeleaf.cache` | false | Desactiva el caché de plantillas (para desarrollo, ver cambios sin reiniciar) |

---

## 17. Docker

El archivo `docker-compose.yml` levanta PostgreSQL 16 en un contenedor:

- **Contenedor:** `bd_cms`
- **Puerto:** 5432
- **Credenciales:** `cms_user` / `cms_password`
- **Volumen:** `bd_cms_data` (persiste datos entre reinicios)

---

## 18. Resumen

Este proyecto es un ejemplo completo de una aplicación web empresarial moderna en Java que demuestra:

1. **Separación de responsabilidades** con arquitectura por capas
2. **Seguridad basada en sesiones** con modelo de roles y permisos granular
3. **Persistencia con JPA/Hibernate** y optimización con EntityGraph
4. **Validación de datos** con Jakarta Validation en DTOs
5. **Renderizado server-side** con Thymeleaf + Bootstrap
6. **Flujo Controlador → Vista** con el objeto `Model` y palabras reservadas de Thymeleaf
7. **API REST pública** para consumo externo del contenido
8. **Infraestructura como código** con Docker Compose
