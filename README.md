# Tienda Apex

Tienda Apex es un sistema de gestion de E-commerce desarrollado con Java 17, Spring Boot, MySQL y un front-end de HTML, CSS y JavaScript. La página inicial es una tienda donde se pueden explorar productos y armar un carrito; las herramientas de productos, inventario, categorías y pedidos están separadas en el panel **Administración**.

## Requisitos previos

- JDK 17 configurado en `JAVA_HOME`.
- MySQL 8 o Docker con Docker Compose.
- Git.
- No es necesario instalar Maven: se incluye Maven Wrapper.

## Como ejecutarlo

### 1. Clonar y entrar al proyecto

```bash
git clone <URL-DEL-REPOSITORIO>
cd Pre-entrega-mvn
```

### 2. Configurar MySQL

Inicia MySQL Server y confirma que está escuchando en el puerto `3306`. La aplicación se conecta a `localhost` y crea la base `tienda_apex_db` al iniciar, siempre que el usuario tenga permiso para crear bases de datos.

La configuración predeterminada es:

- Base: `tienda_apex_db`
- Host: `localhost:3306`
- Usuario: `root`
- Contraseña: `root`

**Reemplaza `DB_USER` y `DB_PASSWORD` por el usuario y la contraseña de tu propio MySQL.** `root/root` solo sirve si esas son las credenciales configuradas en tu servidor. El usuario MySQL necesita permiso `CREATE` para que la base se cree automáticamente. Como alternativa, puedes crear `tienda_apex_db` previamente y otorgar al usuario permisos sobre esa base.

No escribas las credenciales reales en `application.properties` ni las subas al repositorio. Define las variables en la misma terminal donde ejecutarás la aplicación.

Windows CMD:

```cmd
set "DB_USER=USUARIO_MYSQL"
set "DB_PASSWORD=CONTRASENA_MYSQL"
mvnw.cmd spring-boot:run
```

PowerShell:

```powershell
$env:DB_USER="USUARIO_MYSQL"
$env:DB_PASSWORD="CONTRASENA_MYSQL"
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export DB_USER=USUARIO_MYSQL
export DB_PASSWORD=CONTRASENA_MYSQL
./mvnw spring-boot:run
```

Si configuraste tu usuario MySQL con contraseña `root`, puedes ejecutar el wrapper sin definir variables. Spring Boot crea o actualiza las tablas y carga los datos de muestra. Cuando aparezca `Tomcat started on port 8080`, abre [http://localhost:8080](http://localhost:8080).

## Opcion con Docker

Si no tienes MySQL instalado, Docker puede levantar solamente MySQL:

```bash
docker compose up -d
```

Espera a que `docker compose ps` muestre el servicio `mysql` como `healthy`. La base `tienda_apex_db` se crea automáticamente y queda disponible en `localhost:3306`. El usuario y contraseña por defecto son `root` y `root`.

Para conectar MySQL Workbench usa:

- Hostname: `127.0.0.1`
- Port: `3306`
- Username: `root`
- Password: `root`

Pulsa **Test Connection** y, si ya tenías Workbench abierto, usa **Refresh All** en el panel **Schemas**. La base aparece al inicializar el contenedor. Al iniciar la aplicación también se crean o actualizan sus tablas y se cargan los datos de ejemplo.

Si tu MySQL local ya ocupa el puerto `3306`, levanta el contenedor en el puerto alternativo `3307`. Usa la misma ventana de terminal para ambos comandos.

Windows CMD:

```cmd
set "MYSQL_HOST_PORT=3307"
docker compose up -d
set "DB_PORT=3307"
mvnw.cmd spring-boot:run
```

PowerShell:

```powershell
$env:MYSQL_HOST_PORT="3307"
docker compose up -d
$env:DB_PORT="3307"
.\mvnw.cmd spring-boot:run
```

En Workbench conecta a `127.0.0.1`, puerto `3307`, usuario `root`, contraseña `root`.

La contraseña del contenedor puede cambiarse con `DB_PASSWORD`:

```bash
DB_PASSWORD=tu_clave docker compose up -d
```

En Windows CMD:

```cmd
set DB_PASSWORD=root
docker compose up -d
```

## Datos de ejemplo

Al iniciar se crean, si no existen:

- Categorias: Tecnologia y Perifericos.
- Productos: Notebook Apex 15, Teclado Mecanico Apex y Mouse Gamer Apex.
- Usuario de prueba: `demo@tiendaapex.com`.
- Un pedido de muestra.
- El Teclado Mecanico Apex tiene stock bajo para visualizar la alerta.

## Lista completa de endpoints

Todos los endpoints usan la base `http://localhost:8080`. Las rutas GET se pueden probar directamente en el navegador; para POST, PUT, PATCH y DELETE usa la interfaz, Postman o una herramienta HTTP equivalente. Los errores de validación devuelven un cuerpo JSON con el mensaje y los campos inválidos.

### Productos

| Metodo | Ruta | Descripcion | Respuestas |
|---|---|---|---|
| GET | `/api/productos` | Lista todos los productos | 200 |
| GET | `/api/productos?nombre=teclado` | Busca productos por nombre | 200 |
| GET | `/api/productos/{id}` | Obtiene un producto por ID | 200, 404 |
| POST | `/api/productos` | Crea un producto | 201, 400 |
| PUT | `/api/productos/{id}` | Actualiza un producto completo | 200, 400, 404 |
| PUT | `/api/productos/{id}/precio-stock?precio=100&stock=10` | Actualiza precio y/o stock | 200, 400, 404 |
| DELETE | `/api/productos/{id}` | Elimina un producto | 204, 404 |
| GET | `/api/productos/stock-bajo?minimo=5` | Reporta productos con stock menor o igual al minimo | 200 |

### Categorias

| Metodo | Ruta | Descripcion | Respuestas |
|---|---|---|---|
| GET | `/api/categorias` | Lista categorias | 200 |
| GET | `/api/categorias/{id}` | Obtiene una categoria | 200, 404 |
| POST | `/api/categorias` | Crea una categoria | 201, 400 |
| PUT | `/api/categorias/{id}` | Actualiza una categoria | 200, 400, 404 |
| DELETE | `/api/categorias/{id}` | Elimina una categoria | 204, 404 |

### Usuarios

| Metodo | Ruta | Descripcion | Respuestas |
|---|---|---|---|
| GET | `/api/usuarios` | Lista usuarios | 200 |
| GET | `/api/usuarios/{id}` | Obtiene un usuario | 200, 404 |
| POST | `/api/usuarios` | Crea un usuario | 201, 400 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204, 404 |

### Pedidos

| Metodo | Ruta | Descripcion | Respuestas |
|---|---|---|---|
| GET | `/api/pedidos` | Lista todos los pedidos | 200 |
| GET | `/api/pedidos?usuarioId={id}` | Lista el historial de un usuario | 200, 404 |
| GET | `/api/pedidos/{id}` | Obtiene un pedido | 200, 404 |
| POST | `/api/pedidos` | Crea un pedido pendiente y calcula el total; el stock se descuenta al confirmar | 201, 400, 404 |
| PATCH | `/api/pedidos/{id}/estado?estado=CONFIRMADO` | Cambia el estado del pedido | 200, 400, 404 |

Estados disponibles: `PENDIENTE`, `CONFIRMADO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`.

Ejemplo de pedido:

```json
{
  "usuarioId": 1,
  "lineas": [
    { "productoId": 1, "cantidad": 1 },
    { "productoId": 2, "cantidad": 2 }
  ]
}
```

### Comprobación rápida

Con la aplicación iniciada, abre estas rutas para comprobar que la API responde:

- [Productos](http://localhost:8080/api/productos)
- [Categorías](http://localhost:8080/api/categorias)
- [Usuarios de muestra](http://localhost:8080/api/usuarios)
- [Pedidos](http://localhost:8080/api/pedidos)
- [Productos con stock bajo](http://localhost:8080/api/productos/stock-bajo?minimo=5)

La portada de la tienda está en [http://localhost:8080](http://localhost:8080). El panel administrativo se abre con el botón **Administración** del encabezado.

## Estructura de carpetas

```text
src/
  main/
    java/tienda_pre_entrega/demo/
      categorias/
      configuracion/
      excepciones/
      pedidos/
      productos/
      usuarios/
      DemoApplication.java
    resources/
      static/
        index.html
        styles.css
        app.js
      application.properties
  test/
docker-compose.yml
mvnw
mvnw.cmd
pom.xml
README.md
```

## Solucion de problemas

### Puerto 8080 ocupado

Deten el proceso que usa el puerto o inicia Spring Boot en otro puerto:

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Luego abre `http://localhost:8081`.

### Error de credenciales MySQL

Workbench y la aplicación deben conectarse al mismo host y puerto con credenciales válidas. Comprueba **Test Connection** en Workbench y configura `DB_USER` y `DB_PASSWORD` con ese usuario y clave en la terminal. No compartas ni subas la contraseña. Si usas Docker, configura la misma clave para el contenedor y para la aplicación.

Si aparece `Access denied for user`, la contraseña no coincide o ese usuario no tiene permisos suficientes. La base no se crea hasta que la conexión se complete correctamente.

### Version de Java incorrecta

El proyecto usa JDK 17. Verifica:

```bash
java -version
```

Si tienes varias versiones, configura `JAVA_HOME` para apuntar a JDK 17.

### Maven no reconocido

No uses un Maven global. Ejecuta siempre `mvnw.cmd` en Windows o `./mvnw` en Linux/macOS.

### Acceso denegado al wrapper

En PowerShell ejecuta:

```powershell
& .\mvnw.cmd spring-boot:run
```

Si persiste, abre CMD y usa:

```cmd
call mvnw.cmd spring-boot:run
```
