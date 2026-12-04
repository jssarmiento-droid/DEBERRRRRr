# API de pedidos

API REST desarrollada con Spring Boot, Kotlin, PostgreSQL y Flyway.

## Nota sobre la base inicial

La estructura inicial del proyecto fue compartida por un compañero como punto de
partida. Sobre esa base se desarrolló la implementación de esta entrega: gestión
de clientes y pedidos, conexión a dos bases de datos, migraciones de Flyway,
reglas de negocio, validaciones, endpoints y pruebas de la API.

## Bases de datos

- Base principal (`MAIN_DB_URL`): contiene `product` y `pedido`.
- Base de clientes (`CLIENT_DB_URL`): contiene `cliente`.

Por defecto se usan `databhm` y `clientesdb`, ambas en PostgreSQL local. Las
credenciales se configuran mediante variables de entorno o en la configuración
local del proyecto.

## Endpoints

### Clientes

```http
POST /clients
Content-Type: application/json

{"name":"Ana"}
```

### Productos

```http
POST /product/guardar
Content-Type: application/json

{"name":"Teclado","description":"Teclado mecánico","stock":10}
```

```http
GET /product
```

### Pedidos

```http
POST /orders
Content-Type: application/json

{
  "customerName":"Ana",
  "products":[
    {"productName":"Teclado","quantity":2}
  ]
}
```

```http
GET /orders
PATCH /orders/{id}/send
```

Para recibir un pedido se debe enviar el código generado por el sistema:

```http
PATCH /orders/{id}/receive
Content-Type: application/json

{"verificationCode":"123456"}
```

Flyway crea las tablas automáticamente al iniciar la aplicación. No se deben
crear las tablas manualmente.
