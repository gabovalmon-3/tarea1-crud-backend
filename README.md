# Tarea 1 - CRUD Back-end

Proyecto desarrollado para el curso **Proyecto 3** del Bachillerato en Ingeniería del Software.

La aplicación implementa dos CRUD completos para las entidades **Producto** y **Categoría**, utilizando Spring Boot, Spring Data JPA, Spring Security con JWT, configuración CORS y una base de datos MySQL local.

## Tecnologías utilizadas

* Java 21
* Spring Boot 3.5.15
* Maven
* Spring Web
* Spring Data JPA
* Spring Security
* JWT
* Hibernate
* MySQL
* Lombok
* Jakarta Validation
* Insomnia

## Requisitos previos

Para ejecutar el proyecto se necesita:

* Java 21
* MySQL Server ejecutándose localmente
* Maven, o utilizar el Maven Wrapper incluido
* IntelliJ IDEA u otro IDE compatible con Spring Boot
* Insomnia para importar y ejecutar la colección de pruebas

## Creación de la base de datos

Antes de iniciar la aplicación, se debe crear una base de datos local en MySQL.

Ejecutar el siguiente script:

```sql
CREATE DATABASE tarea_crud_backend
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

No es necesario crear las tablas manualmente.

Hibernate creará y actualizará automáticamente las tablas mediante la siguiente configuración:

```properties
spring.jpa.hibernate.ddl-auto=update
```

## Configuración de conexión

El proyecto utiliza las siguientes propiedades:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tarea_crud_backend?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
```

### Usuario de MySQL

Por defecto, el proyecto utiliza:

```text
root
```

Si se utiliza otro usuario, se debe definir la variable de entorno:

```text
DB_USERNAME
```

### Contraseña de MySQL

La contraseña no se encuentra escrita directamente en el proyecto.

Se debe definir la variable de entorno:

```text
DB_PASSWORD
```

Ejemplo:

```text
DB_PASSWORD=MiContrasenaMySQL
```

Si el usuario `root` no utiliza contraseña, no es necesario configurar esta variable.

## Configuración en IntelliJ IDEA

Para configurar la contraseña desde IntelliJ IDEA:

1. Abrir el menú de ejecución de `CrudBackendApplication`.
2. Seleccionar `Edit Configurations`.
3. Buscar la sección `Environment variables`.
4. Agregar:

```text
DB_PASSWORD=MiContrasenaMySQL
```

Si se utiliza un usuario diferente de `root`, agregar también:

```text
DB_USERNAME=MiUsuarioMySQL
```

## Ejecución del proyecto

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

No existe ningún endpoint para registrar usuarios.

## Permisos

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
* eliminar categorías.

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

## Colección de Insomnia

La colección de pruebas se encuentra en la raíz del proyecto.

Archivo:

```text
Tarea-1-Proyecto-3-CRUD-Insomnia-GabrielValverde.yaml
```

Para importarla:

1. Abrir Insomnia.
2. Seleccionar `Import`.
3. Elegir `From File`.
4. Seleccionar el archivo JSON incluido en el proyecto.
5. Ejecutar primero una solicitud de login.
6. Copiar el token generado.
7. Utilizar el token como Bearer Token en las demás solicitudes.

La colección incluye pruebas para:

* registrar productos;
* registrar categorías;
* actualizar productos;
* actualizar categorías;
* eliminar productos;
* eliminar categorías;
* listar productos;
* listar categorías;
* consultar productos por ID;
* consultar categorías por ID;
* iniciar sesión como administrador;
* iniciar sesión como usuario regular.

## Estado inicial de la base de datos

Al iniciar el proyecto:

* los roles se crean automáticamente;
* los usuarios se crean automáticamente;
* las contraseñas se almacenan cifradas;
* no se crean categorías;
* no se crean productos.

## Estructura general

```text
src/main/java/com/cenfotec/crudbackend
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
├── service
└── CrudBackendApplication.java
```

## Autor

Gabriel Valverde Monge
