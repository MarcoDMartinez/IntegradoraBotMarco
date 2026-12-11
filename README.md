# Catalogo con bot de Telegram

Proyecto de catalogo con:

- Servicio principal en Java/Spring Boot.
- Servicio auxiliar de descuentos en Node.js.
- Bot de Telegram desarrollado en Java.

## Repositorio

- GitHub: https://github.com/MarcoDMartinez/IntegradoraBotMarco

## Servicios desplegados

El servicio auxiliar ya esta desplegado en Render. Falta sustituir el marcador del servicio principal por su URL publica:

- Servicio principal: `https://TU-SERVICIO-PRINCIPAL`
- Servicio auxiliar de descuentos: `https://integradorabotmarco.onrender.com`

Ejemplo de endpoints del servicio principal:

- `GET /productos`
- `GET /productos/{id}`
- `GET /categorias`
- `GET /categorias/{id}/productos`
- `POST /productos`

Endpoint del servicio auxiliar:

- `GET https://integradorabotmarco.onrender.com/descuento?precio=100`

## Bot de Telegram

- Username: `@MarcoDDMBot`

Comandos disponibles:

```text
listar
buscar <id>
categorias
agregar Nombre | precio | categoriaId
```

## Credenciales de prueba

Las credenciales Basic Auth para escribir productos son:

- Usuario: `marcoDominguez`
- Contrasena: `marco1234`

Formato para el archivo local `credenciales.txt`:

```text
marcoDominguez:marco1234
```

## Descuentos por categoria

El servicio auxiliar devuelve un porcentaje global de descuento. El servicio principal usa ese porcentaje para todas las respuestas de productos.

| Categoria | Porcentaje de descuento |
|---|---:|
| General | 10% |
| Bebidas | 10% |
| Electronica | 10% |

El valor predeterminado del auxiliar es `10`. Puede cambiarse durante el despliegue con la variable `DESCUENTO_PORCENTAJE`.

## Ejecutar el bot localmente

Requisitos:

- Java 17.
- Maven.
- El servicio principal y el archivo `token.txt`.

1. Coloca el token de Telegram en `token.txt`, en la raiz del repositorio.
2. Coloca las credenciales Basic Auth en `credenciales.txt`, en la raiz del repositorio.
3. Configura la API principal:

```powershell
$env:API_URL="https://TU-SERVICIO-PRINCIPAL"
```

La URL del servicio auxiliar esta configurada en `services/api-principal/application-local.properties` como `DISCOUNT_SERVICE_URL`. Para el despliegue del servicio principal, configura esa misma variable con `https://integradorabotmarco.onrender.com`.

4. Compila y ejecuta:

```powershell
mvn clean compile
mvn exec:java -Dexec.mainClass="bot.Main"
```

El programa debe seguir ejecutandose mientras quieras usar el bot. Para probar sin Telegram:

```powershell
mvn exec:java -Dexec.mainClass="bot.ModoConsola"
```

## Ejecutar los servicios localmente

### Servicio auxiliar

```powershell
cd services\descuentos
npm install
$env:DESCUENTO_PORCENTAJE="10"
npm start
```

Escucha en `http://localhost:3001`.

### Servicio principal

Desde `services\api-principal`:

```powershell
$env:DISCOUNT_SERVICE_URL="http://localhost:3001"
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/catalogo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:SPRING_DATASOURCE_USERNAME="TU_USUARIO_MYSQL"
$env:SPRING_DATASOURCE_PASSWORD="TU_CONTRASENA_MYSQL"
mvn spring-boot:run
```

Escucha en `http://localhost:8080`.

## Variables de despliegue

### Servicio principal

- `PORT`: puerto asignado por la plataforma.
- `DISCOUNT_SERVICE_URL`: `https://integradorabotmarco.onrender.com`.
- `SPRING_DATASOURCE_URL`: URL JDBC de MySQL.
- `SPRING_DATASOURCE_USERNAME`: usuario de MySQL.
- `SPRING_DATASOURCE_PASSWORD`: contrasena de MySQL.

### Servicio auxiliar

- `PORT`: puerto asignado por la plataforma.
- `DESCUENTO_PORCENTAJE`: porcentaje global de descuento; usa `10`.

### Bot

- `API_URL`: URL publica del servicio principal.
- `token.txt`: token privado de Telegram.
- `credenciales.txt`: usuario y contrasena Basic Auth.

## Evidencias solicitadas

La coleccion de Postman se encuentra en `services/postman/Catalogo.postman_collection.json`.

Antes de exportar la evidencia, configura en Postman:

```text
baseUrl = URL publica del servicio principal
username = marcoDominguez
password = marco1234
```

Capturas necesarias:

1. GET lista de productos.
2. GET producto por id.
3. GET por id inexistente con 404.
4. GET relacion de categoria con sus productos.
5. POST sin credenciales con 401.
6. POST con credenciales malas con 401.
7. POST correcto con 201.
8. Respuesta del principal mostrando `descuentoPorcentaje` y `precioFinal`.

Capturas necesarias de Telegram:

1. Comando `listar`.
2. Comando `buscar <id>`.
3. Comando `categorias`.
4. Comando `agregar Nombre | precio | categoriaId`.
