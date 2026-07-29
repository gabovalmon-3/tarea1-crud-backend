# Tarea 1 - CRUD Back-end

Proyecto desarrollado para el curso **Proyecto 3** del Bachillerato en Ingeniería del Software.

La aplicación implementa dos CRUD completos para las entidades **Producto** y **Categoría**, además de autenticación y registro de usuarios, utilizando Spring Boot, Spring Data JPA, Spring Security con JWT, configuración CORS y una base de datos PostgreSQL local ejecutada en Docker.

## Tecnologías utilizadas

* Java 21
* Spring Boot 3.5.15
* Maven
* Spring Web
* Spring Data JPA
* Spring Security
* JWT
* Hibernate
* PostgreSQL 16
* Docker / Docker Compose
* Lombok
* Jakarta Validation
* Postman

## Requisitos previos

Para ejecutar el proyecto se necesita:

* Java 21
* Docker Desktop
* Maven, o utilizar el Maven Wrapper incluido
* IntelliJ IDEA u otro IDE compatible con Spring Boot
* Postman para importar y ejecutar la colección de pruebas

## Base de datos

La base de datos se ejecuta en un contenedor de Docker definido en:

```text
docker/docker-compose.yml
```

Para levantarla, desde la raíz del proyecto:

```bash
docker compose -f docker/docker-compose.yml up -d
```

El contenedor crea automáticamente la base de datos `tarea_crud_backend`.

No es necesario crear las tablas manualmente.

Hibernate creará y actualizará automáticamente las tablas mediante la siguiente configuración:

```properties
spring.jpa.hibernate.ddl-auto=update
```

### Otros comandos útiles

```bash
# Detener la base de datos, conservando los datos
docker compose -f docker/docker-compose.yml stop

# Eliminar el contenedor, conservando los datos en el volumen
docker compose -f docker/docker-compose.yml down

# Eliminar el contenedor y el volumen, dejando la base vacía
docker compose -f docker/docker-compose.yml down -v

# Abrir la consola SQL
docker exec -it tarea_crud_postgres psql -U postgres -d tarea_crud_backend
```

## Configuración de conexión

El proyecto utiliza las siguientes propiedades:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tarea_crud_backend
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.datasource.driver-class-name=org.postgresql.Driver
```

Las credenciales por defecto coinciden con las definidas en el `docker-compose.yml`, por lo que no se requiere configuración adicional.

### Usuario y contraseña personalizados

Si se desea utilizar credenciales distintas, se deben definir las variables de entorno:

```text
DB_USERNAME
DB_PASSWORD
```

Para configurarlas desde IntelliJ IDEA:

1. Abrir el menú de ejecución de `CrudBackendApplication`.
2. Seleccionar `Edit Configurations`.
3. Buscar la sección `Environment variables`.
4. Agregar los valores correspondientes.

## Ejecución del proyecto

Antes de ejecutar la aplicación, la base de datos debe estar levantada.

### Desde IntelliJ IDEA

Ejecutar la clase:

```text
src/main/java/com/cenfotec/crudbackend/CrudBackendApplication.java
```

### Desde Windows

En una terminal ubicada en la raíz del proyecto:

```bash
mvnw.cmd spring-boot:run
```

### Desde Linux o macOS

```bash
./mvnw spring-boot:run
```

La aplicación se ejecutará en:

```text
http://localhost:8080
```

## Datos iniciales

Al iniciar la aplicación, se crean automáticamente:

* los dos roles requeridos;
* un usuario administrador;
* un usuario regular;
* las relaciones entre usuarios y roles.

No se crean categorías ni productos previamente.

La siembra se realiza mediante dos componentes independientes:

```text
logic/entity/rol/RolSeeder.java          crea los roles
logic/entity/usuario/UsuarioSeeder.java  crea los usuarios
```

Ambos son idempotentes: si los registros ya existen, no se duplican.

## Roles disponibles

La aplicación utiliza exactamente los siguientes roles:

```text
SUPER-ADMIN-ROLE
USER
```

## Usuarios precargados

### Usuario superadministrador

```text
Username: superadmin
Password: Admin123*
Rol: SUPER-ADMIN-ROLE
```

### Usuario regular

```text
Username: usuario
Password: User123*
Rol: USER
```

Las contraseñas se almacenan en la base de datos cifradas mediante BCrypt.

## Permisos

### Acceso público

* iniciar sesión;
* registrar un nuevo usuario.

### Ambos usuarios autenticados

Los usuarios con rol `SUPER-ADMIN-ROLE` o `USER` pueden:

* listar productos;
* consultar un producto por ID;
* listar categorías;
* consultar una categoría por ID.

### Solo SUPER-ADMIN-ROLE

Únicamente el usuario con rol `SUPER-ADMIN-ROLE` puede:

* registrar productos;
* actualizar productos;
* eliminar productos;
* registrar categorías;
* actualizar categorías;
* eliminar categorías;
* listar los usuarios registrados en el sistema.

## Autenticación JWT

Para obtener un token se debe utilizar:

```http
POST http://localhost:8080/api/auth/login
```

### Login del superadministrador

```json
{
  "username": "superadmin",
  "password": "Admin123*"
}
```

### Login del usuario regular

```json
{
  "username": "usuario",
  "password": "User123*"
}
```

La respuesta contiene un token JWT:

```json
{
  "token": "TOKEN_GENERADO",
  "tipo": "Bearer",
  "username": "superadmin",
  "roles": [
    "SUPER-ADMIN-ROLE"
  ]
}
```

El token debe enviarse en las solicitudes protegidas utilizando:

```http
Authorization: Bearer TOKEN_GENERADO
```

El token tiene una vigencia de una hora.

## Registro de usuarios

```http
POST /api/auth/signup
```

Es un endpoint público, no requiere token.

Ejemplo:

```json
{
  "username": "gabriel",
  "password": "Gabriel123*"
}
```

Respuesta:

```json
{
  "id": 3,
  "username": "gabriel",
  "activo": true,
  "roles": [
    "USER"
  ]
}
```

Consideraciones:

* el rol asignado es siempre `USER` y lo determina el servidor;
* la solicitud no acepta un rol enviado por el cliente;
* el username debe tener entre 4 y 100 caracteres;
* la contraseña debe tener al menos 6 caracteres;
* si el username ya existe, se responde `409 Conflict`;
* la contraseña se almacena cifrada con BCrypt;
* la respuesta nunca incluye la contraseña.

## Endpoints de Usuarios

### Listar usuarios

```http
GET /api/usuarios
```

Acceso restringido a `SUPER-ADMIN-ROLE`.

Admite paginación mediante parámetros opcionales:

```http
GET /api/usuarios?page=1&size=10
```

| Parámetro | Valor por defecto | Descripción |
| --- | --- | --- |
| `page` | `1` | Número de página, iniciando en 1 |
| `size` | `10` | Cantidad de registros por página |

Respuesta:

```json
{
  "message": "Usuarios obtenidos correctamente",
  "data": [
    {
      "id": 1,
      "username": "superadmin",
      "activo": true,
      "roles": [
        "SUPER-ADMIN-ROLE"
      ]
    }
  ],
  "meta": {
    "method": "GET",
    "url": "http://localhost:8080/api/usuarios",
    "totalPages": 1,
    "totalElements": 2,
    "pageNumber": 1,
    "pageSize": 10
  }
}
```

La respuesta nunca incluye la contraseña de los usuarios.

## Endpoints de Categorías

### Listar categorías

```http
GET /api/categorias
```

### Buscar categoría por ID

```http
GET /api/categorias/{id}
```

### Registrar categoría

```http
POST /api/categorias
```

Ejemplo:

```json
{
  "nombre": "Tecnología",
  "descripcion": "Productos tecnológicos y dispositivos electrónicos"
}
```

### Actualizar categoría

```http
PUT /api/categorias/{id}
```

Ejemplo:

```json
{
  "nombre": "Tecnología y electrónica",
  "descripcion": "Computadoras, accesorios y dispositivos electrónicos"
}
```

### Eliminar categoría

```http
DELETE /api/categorias/{id}
```

Una categoría no puede eliminarse mientras tenga productos asociados.

## Endpoints de Productos

### Listar productos

```http
GET /api/productos
```

### Buscar producto por ID

```http
GET /api/productos/{id}
```

### Registrar producto

```http
POST /api/productos
```

Ejemplo:

```json
{
  "nombre": "Laptop Lenovo",
  "descripcion": "Laptop para trabajo y estudio",
  "precio": 650000.00,
  "cantidadStock": 10,
  "categoria": {
    "id": 1
  }
}
```

La categoría debe existir antes de registrar el producto.

### Actualizar producto

```http
PUT /api/productos/{id}
```

Ejemplo:

```json
{
  "nombre": "Laptop Lenovo ThinkPad",
  "descripcion": "Laptop profesional para trabajo y estudio",
  "precio": 675000.00,
  "cantidadStock": 8,
  "categoria": {
    "id": 1
  }
}
```

### Eliminar producto

```http
DELETE /api/productos/{id}
```

## Relación entre entidades

Cada producto pertenece a una sola categoría.

Una categoría puede estar asociada con uno o varios productos.

La llave foránea se encuentra en la tabla `productos` mediante el campo:

```text
categoria_id
```

Un usuario puede tener uno o varios roles, mediante la tabla intermedia:

```text
usuarios_roles
```

## Códigos de respuesta

| Código | Situación |
| --- | --- |
| `200 OK` | Consulta o actualización exitosa |
| `201 Created` | Registro creado |
| `204 No Content` | Eliminación exitosa |
| `400 Bad Request` | Error de validación |
| `401 Unauthorized` | Credenciales incorrectas |
| `403 Forbidden` | Sin permisos para la operación |
| `404 Not Found` | Recurso inexistente |
| `409 Conflict` | Username duplicado, o categoría con productos asociados |

## Colección de Postman

La colección de pruebas se encuentra en la raíz del proyecto.

Archivo:

```text
Tarea1ProyectoCRUDPostman.JSON
```

Para importarla:

1. Abrir Postman.
2. Seleccionar `Import`.
3. Elegir `From File`.
4. Seleccionar el archivo JSON incluido en el proyecto.
5. Ejecutar primero una solicitud de login.
6. Copiar el token generado.
7. Utilizar el token como Bearer Token en las demás solicitudes.

La colección incluye pruebas para:

* iniciar sesión como administrador;
* iniciar sesión como usuario regular;
* registrar, actualizar, eliminar, listar y consultar categorías por ID;
* registrar, actualizar, eliminar, listar y consultar productos por ID.

Los endpoints `POST /api/auth/signup` y `GET /api/usuarios` no forman parte de la colección y deben probarse manualmente.

## Estado inicial de la base de datos

Al iniciar el proyecto:

* los roles se crean automáticamente;
* los usuarios se crean automáticamente;
* las contraseñas se almacenan cifradas;
* no se crean categorías;
* no se crean productos.

## Estructura general

El proyecto sigue una organización por dominio, separando la lógica de negocio de la capa de exposición HTTP.

```text
src/main/java/com/cenfotec/crudbackend
├── CrudBackendApplication.java
├── CorsConfig.java
├── logic
│   ├── entity
│   │   ├── auth
│   │   │   ├── ApplicationConfiguration.java
│   │   │   ├── SecurityConfiguration.java
│   │   │   ├── JwtService.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── categoria
│   │   │   ├── Categoria.java
│   │   │   ├── CategoriaRepository.java
│   │   │   └── CategoriaService.java
│   │   ├── http
│   │   │   ├── HttpResponse.java
│   │   │   ├── Meta.java
│   │   │   └── GlobalResponseHandler.java
│   │   ├── producto
│   │   │   ├── Producto.java
│   │   │   ├── ProductoRepository.java
│   │   │   └── ProductoService.java
│   │   ├── rol
│   │   │   ├── Rol.java
│   │   │   ├── RolRepository.java
│   │   │   └── RolSeeder.java
│   │   └── usuario
│   │       ├── Usuario.java
│   │       ├── UsuarioRepository.java
│   │       ├── UsuarioService.java
│   │       ├── UsuarioDetailsService.java
│   │       ├── UsuarioSeeder.java
│   │       ├── LoginRequest.java
│   │       ├── LoginResponse.java
│   │       ├── RegisterRequest.java
│   │       └── UsuarioResponse.java
│   └── exceptions
│       ├── GlobalExceptionHandler.java
│       └── ResourceNotFoundException.java
└── rest
    ├── auth
    │   └── AuthRestController.java
    ├── categoria
    │   └── CategoriaRestController.java
    ├── producto
    │   └── ProductoRestController.java
    └── usuario
        └── UsuarioRestController.java
```

## Autor

Gabriel Valverde Monge
