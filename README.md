# GameStore – Backend

API REST de **GameStore** hecha con Spring Boot. Gestiona usuarios, autenticación con **JWT** y control de acceso por roles. Documentada con Swagger.

Proyecto de la asignatura **DSY1104 – Desarrollo Fullstack II** (Evaluación Final Transversal).

- Frontend: https://github.com/phariciencadeau/gamestore-frontend

## Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje y framework | Java, Spring Boot 4.1 (Web, Data JPA, Validation) |
| Base de datos | MySQL 8 (la base `gamestore` se crea sola) |
| Seguridad | Spring Security sin estado, JWT (jjwt 0.12), contraseñas con BCrypt |
| Documentación | Swagger UI (springdoc) |
| Pruebas | JUnit 5, MockMvc y H2 en memoria |

## Cómo ejecutarlo

Requisitos: **JDK 17 o superior** y **MySQL** corriendo en `localhost:3306`.

1. Inicia MySQL.
2. Desde la carpeta del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows se necesita la variable `JAVA_HOME`; también se puede arrancar desde VS Code con la extensión de Java o Spring Boot Dashboard.

El servidor queda en http://localhost:8080.

Al iniciar, si la tabla de usuarios está vacía, se cargan 5 usuarios de prueba (ver más abajo).

### Configuración

Está en `src/main/resources/application.yaml`. Estos dos valores se pueden cambiar con variables de entorno, sin tocar el archivo:

| Variable | Valor por defecto | Para qué sirve |
|---|---|---|
| `DB_PASSWORD` | `1234` | Contraseña del usuario `root` de MySQL |
| `JWT_SECRET` | clave de ejemplo | Clave con la que se firman los tokens (mínimo 32 caracteres) |

> Los valores por defecto son solo para desarrollo local. No publiques contraseñas ni claves reales en el repositorio.

## Documentación de la API (Swagger)

Con el backend en marcha: http://localhost:8080/swagger-ui.html

Para probar rutas protegidas: haz login en `POST /api/v1/auth/login`, copia el valor de `token` y pégalo en el botón **Authorize**.

## Endpoints

Todas las rutas llevan el prefijo `/api/v1`.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/auth/login` | Público | Inicia sesión y devuelve el token JWT |
| POST | `/auth/registro` | Público | Crea una cuenta nueva con rol cliente |
| GET | `/usuarios` | Administrador | Lista todos los usuarios |
| GET | `/usuarios/{id}` | Administrador | Obtiene un usuario |
| POST | `/usuarios` | Administrador | Crea un usuario |
| PUT | `/usuarios/{id}` | Administrador | Actualiza un usuario |
| DELETE | `/usuarios/{id}` | Administrador | Elimina un usuario |

Las rutas protegidas exigen el encabezado `Authorization: Bearer <token>`. El token vence a la hora.

### Códigos de respuesta

| Código | Significado |
|---|---|
| 200 / 201 | Operación correcta / recurso creado |
| 400 | Datos inválidos (el mensaje indica el campo y el motivo) |
| 401 | Sin token, token inválido o credenciales incorrectas |
| 403 | El rol del usuario no permite esa operación |
| 404 | El recurso no existe |
| 409 | RUN o correo ya registrados |

## Roles

- **administrador:** acceso total.
- **vendedor:** acceso reducido al panel (solo consulta).
- **cliente:** solo la tienda.

## Reglas de validación

- **Correo:** obligatorio, máximo 100 caracteres, solo `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`.
- **Contraseña:** de 4 a 10 caracteres (se guarda con BCrypt, nunca en texto plano ni en las respuestas).
- **RUN:** de 7 a 9 caracteres, sin puntos ni guion, con dígito verificador correcto.
- **Nombre:** obligatorio, máximo 50. **Apellidos:** obligatorio, máximo 100.
- **Dirección:** obligatoria, máximo 300. **Fecha de nacimiento:** opcional.

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| administrador | admin@duoc.cl | admin123 |
| vendedor | luis@duoc.cl | 1234 |
| cliente | ana@gmail.com | 1234 |
| cliente | maria@gmail.com | 1234 |
| cliente | carlos@profesor.duoc.cl | 1234 |

## Pruebas

```bash
./mvnw test
```

Son 11 pruebas con una base H2 en memoria, así que no tocan tu MySQL:

- `SeguridadTests`: login inválido, acceso sin token, token falso, rol cliente (403) y rol administrador (200).
- `ValidacionesTests`: RUN con dígito verificador incorrecto, dominio de correo no permitido, contraseña corta y larga, y creación válida.
- `DemoApplicationTests`: la aplicación arranca.

## Estructura

```
src/main/java/com/example/demo/
  config/       CORS, Swagger, codificador de contraseñas y datos iniciales
  security/     JWT (generación y filtro) y reglas de acceso
  controller/   AuthController, UsuarioController y manejador de errores
  service/      lógica de negocio y validaciones
  model/        entidad Usuario
  repository/   acceso a la base de datos
src/test/       pruebas automáticas
```

## Autor

- Pharicien Cadeau
