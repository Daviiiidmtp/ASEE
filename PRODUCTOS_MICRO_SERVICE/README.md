# Microservicio de Productos

Propietario del **catálogo de merchandising, el carrito y las compras** de
Subsonic Festival. Implementado con NestJS (TypeScript) y MongoDB (Mongoose).
El contrato de la API está en `OpenApi/PRODUCTOS_MICROSERVICE.yaml`.

## Puesta en marcha

Requisitos: Node.js 20 o superior y Docker Desktop (para MongoDB).

Todos los comandos se ejecutan desde la carpeta `PRODUCTOS_MICRO_SERVICE`,
porque ahí se lee el `.env`.

### 1. Instalar y configurar (solo la primera vez)

```powershell
npm install
copy .env.example .env
```

En Linux/macOS: `cp .env.example .env`.

### 2. Arrancar MongoDB

La primera vez (crea el contenedor; más detalles en [mongo/README.md](mongo/README.md)):

```powershell
docker run -d --name productos-mongo -p 127.0.0.1:27017:27017 -v productos-mongo-datos:/data/db mongo:8.0
```

Las siguientes veces basta con `docker start productos-mongo`.

### 3. Arrancar el servicio

```powershell
npm run start:dev
```

- API: http://localhost:8084/api (por ejemplo, http://localhost:8084/api/productos)
- Con `start:dev` el servicio se reinicia solo cada vez que se guarda un fichero.

Si MongoDB no está arrancado, el servicio lo reintenta durante un rato y lo
avisa en la consola (`Unable to connect to the database`).

## Datos de ejemplo

Al arrancar, si la colección `productos` está vacía, se cargan los tres
productos que tenía la tienda original (`src/datos/datos-iniciales.ts`):
Camiseta Oficial (`M001`), Gorra Black (`M002`) y Sudadera Red (`M003`, sin
stock). Si ya hay productos no se toca nada, así que no se duplican al reiniciar.

## Configuración (.env)

| Variable | Descripción |
|---|---|
| `PORT` / `HOST` | Puerto y dirección (por defecto `127.0.0.1:8084`). |
| `PRODUCTOS_DATABASE_URL` | URL de MongoDB. Vacía = `mongodb://127.0.0.1:27017/productos`. |
| `USUARIO_URL` | URL base de Usuario. Vacía = `http://127.0.0.1:8081/api`. Valida los tokens con `GET /users`. |
| `REMOTE_TIMEOUT_MS` | Espera máxima de las llamadas a otros servicios (3000). |
| `CORS_ORIGINS` | Orígenes del frontend permitidos (por defecto `http://localhost:5173`). |

## Pruebas

Para poder arrancarlo primero hace falta asegurarse de que este comando está ejecutado.

```
npm rebuild mongodb-memory-server --foreground-scripts
```
Una vez que tengamos asegurado que esta dependencia está instalada ya podremos ejecutar normalmente los test.

```powershell
npm test
```

Las pruebas arrancan el microservicio completo con un MongoDB en memoria
(`mongodb-memory-server`) y sustituyen a Usuario por un simulado: no hace falta
tener arrancado Docker ni ningún otro servicio, y no tocan la base de datos de
desarrollo. La primera vez, `npm install` descarga el MongoDB de pruebas, así
que tarda un poco más.

| Fichero | Qué prueba |
|---|---|
| `test/productos.api.spec.ts` | Catálogo público |
| `test/administracion.api.spec.ts` | Alta, cambio y baja de productos; permisos y validación |
| `test/carrito.api.spec.ts` | Carrito del cliente |
| `test/compras.api.spec.ts` | Compras y control de stock |
| `test/usuario.client.spec.ts` | Cliente HTTP de Usuario (respuestas 401, 403, 500, tiempo de espera…) |

## Estructura

```
src/
├── main.ts                 # Arranque: prefijo /api, CORS y puerto
├── app.module.ts           # Módulo raíz: une configuración, MongoDB y todas las piezas
├── config/
│   └── configuracion.ts    # Variables del .env con sus valores por defecto
├── controllers/            # Rutas HTTP: reciben la petición y devuelven la respuesta
│   ├── productos.controller.ts       # Catálogo público
│   ├── administracion.controller.ts  # Alta, cambio y baja de productos (admin)
│   ├── carrito.controller.ts         # Carrito del cliente
│   ├── compras.controller.ts         # Compra de un producto (cliente)
│   └── filtro-errores.ts   # Convierte los errores en {"mensaje": "..."}
├── services/               # Reglas de negocio
│   ├── producto.service.ts
│   ├── carrito.service.ts
│   ├── compra.service.ts
│   ├── validaciones.ts     # Comprueba los cuerpos de las peticiones (400 si no cumplen)
│   ├── mappers.ts          # Documento de MongoDB -> JSON de la especificación
│   └── error-servicio.ts   # Errores de negocio con su código HTTP
├── security/               # Identificación del usuario a partir del token
│   ├── autenticacion.guard.ts
│   ├── requiere-rol.decorator.ts     # @RequiereRol('admin') protege una ruta
│   └── usuario-actual.decorator.ts   # @UsuarioActual() entrega el usuario identificado
├── clients/
│   └── usuario.client.ts   # Llamadas al microservicio de Usuario
├── repositories/           # Único acceso a MongoDB
│   ├── producto.repository.ts
│   ├── carrito.repository.ts
│   └── compra.repository.ts
├── models/
│   ├── dto/                # DTO: uno por cada esquema de la especificación OpenAPI
│   └── entities/           # Documentos de MongoDB (esquemas de Mongoose)
└── datos/
    └── datos-iniciales.ts  # Productos de ejemplo (solo si el catálogo está vacío)
test/                       # Pruebas de la API (ver Pruebas)
└── apoyo.ts                # Arranca el servicio con MongoDB en memoria y Usuario simulado
mongo/
└── README.md               # MongoDB con Docker
```

Flujo de una petición: `controller` → `service` → `repository` → MongoDB.

El esqueleto inicial (rutas y DTO) se generó con OpenAPI Generator 7.26.0
(`typescript-nestjs-server`) y después se reorganizó en estas capas, las mismas
que usan el resto de microservicios.

## Endpoints

| Método | Ruta | Descripción | Estado |
|---|---|---|---|
| GET | `/api/productos` | Catálogo de productos | Hecho |
| GET | `/api/productos/{id_producto}` | Detalle de un producto | Hecho |
| GET | `/api/merchandising` | Catálogo en el formato de la tienda | Hecho |
| POST | `/api/productos` | Crear un producto (admin) | Hecho |
| PUT | `/api/productos/{id_producto}` | Actualizar un producto (admin) | Hecho |
| DELETE | `/api/productos/{id_producto}` | Eliminar un producto (admin) | Hecho |
| GET | `/api/carrito` | Carrito del cliente | Hecho |
| POST | `/api/carrito/items` | Añadir un producto al carrito | Hecho |
| PUT | `/api/carrito/items/{id_producto}` | Cambiar la cantidad de un producto del carrito | Hecho |
| DELETE | `/api/carrito/items/{id_producto}` | Quitar un producto del carrito | Hecho |
| POST | `/api/merchandising/comprar` | Comprar un producto (cliente) | Hecho |

## Reglas del carrito

- Cada cliente tiene un carrito, guardado en la colección `carritos` con su id de Usuario.
- Añadir un producto que ya está en el carrito suma las unidades a las que había.
- No se pueden llevar más unidades de las que hay en stock (400).
- Cambiar o quitar un producto que no está en el carrito responde 404.
- Si un administrador elimina un producto del catálogo, desaparece de todos los carritos.

## Reglas de la compra

- Comprar descuenta las unidades del stock y deja la compra registrada en la colección
  `compras` (cliente, producto, cantidad, precio del momento, total y fecha).
- Si no hay stock suficiente responde 400; si el producto no existe, 404.
- El stock se comprueba y se descuenta en una sola operación de MongoDB, así que dos
  compras simultáneas no pueden llevarse la misma unidad.
- La compra es independiente del carrito: no lo modifica.

## Autenticación

Las operaciones protegidas esperan la cabecera `Authorization: Bearer <token>`.
Productos no valida el token por su cuenta: se lo pasa a Usuario, que responde
quién es el usuario y qué rol tiene.

| Respuesta | Cuándo |
|---|---|
| 401 | Falta el token o Usuario no lo reconoce. |
| 403 | El token es válido pero el usuario no tiene el rol que pide la operación, o su cuenta está desactivada. |
| 500 | Usuario no responde o devuelve algo inesperado. |

## Comunicación con otros microservicios

| Operación | Llamada |
|---|---|
| Operaciones protegidas | Usuario `GET /users` (identidad y rol). Síncrona, consulta. |
