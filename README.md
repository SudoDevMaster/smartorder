# SmartOrder

Gestión de productos e inventario con dos microservicios en Spring Boot y una interfaz en Angular. Al registrar una compra, el servicio de inventario consulta el producto, comprueba las unidades disponibles sin contar las reservadas y descuenta la cantidad.

**Tecnologías:** Java 21, Spring Boot 3.5, Angular 15, MongoDB 7, MapStruct, OpenAPI, JUnit, Jasmine

## Arquitectura

```mermaid
flowchart LR
    UI[Angular] --> P[productos-ms :9091]
    UI --> I[inventario-ms :9092]
    I -->|consulta el producto| P
    P --> DP[(smart_product)]
    I --> DI[(smart_inventory)]
```

Cada microservicio tiene su propia base de datos y sigue una estructura hexagonal:

| Capa | Contenido |
|---|---|
| `domain` | Modelos y reglas de negocio, como la validación de existencias y reservas |
| `application` | Casos de uso y puertos |
| `infrastructure` | REST, MongoDB, cliente HTTP, seguridad y configuración |

## Decisiones técnicas

- **Reglas en el dominio.** `Inventory` valida sus existencias y reservas, así que esas reglas se prueban sin levantar Spring ni MongoDB.
- **Inventario como fuente de verdad.** Las compras se validan solo contra el inventario, no contra la cantidad que guarda el catálogo.
- **Una base de datos por servicio.** Inventario no lee los datos de productos: los pide por HTTP a través de un puerto que se puede sustituir en las pruebas.
- **Contratos documentados.** Las interfaces de la API definen la documentación OpenAPI, separada de los controladores.
- **Módulos bajo demanda.** Angular carga productos e inventario solo cuando se visitan.

## Ejecutar en local

Solo necesitas Docker:

```bash
docker compose up -d --build
```

Abre http://localhost:4300. La base de datos se crea con productos de ejemplo. Las credenciales incluidas son solo para desarrollo local.

Para cambiar la clave de la API, copia `.env.example` como `.env`, edita `API_SECRET` y repite el comando.

Para detenerlo, usa `docker compose down`. Con `docker compose down -v` borras también los datos.

<details>
<summary>Ejecutar los servicios sin contenedores</summary>

Necesitas Java 21, Node.js y Docker para MongoDB. Usa una terminal para cada servicio, desde la raíz del repositorio:

```bash
docker compose up -d mongodb
```

```bash
cd Backend/productos-ms && ./gradlew bootRun
```

```bash
cd Backend/inventario-ms && ./gradlew bootRun
```

```bash
cd Frontend/smartorder && npm install && npm start
```

</details>

## API

Todas las rutas empiezan por `/api/v1` y requieren la cabecera `X-API-SECRET`.

| Servicio | Método y ruta | Acción |
|---|---|---|
| Productos | `GET /product/{page}/{size}` | Listar por páginas |
| Productos | `GET /product/{uuid}` | Consultar |
| Productos | `POST /product` | Crear |
| Productos | `PATCH /product` | Actualizar |
| Productos | `DELETE /product/{uuid}` | Eliminar |
| Inventario | `GET /inventory/{productId}` | Consultar existencias |
| Inventario | `POST /inventory` | Crear registro |
| Inventario | `PATCH /inventory/{productId}?valueUpdateInventory={n}` | Descontar existencias |

Documentación interactiva: [productos](http://localhost:9091/api/v1/swagger-ui.html) e [inventario](http://localhost:9092/api/v1/swagger-ui.html).

## Pruebas

El proyecto tiene 225 pruebas automáticas: 108 en el backend y 117 en Angular.

```bash
(cd Backend/productos-ms && ./gradlew test)
(cd Backend/inventario-ms && ./gradlew test)
(cd Frontend/smartorder && npm install && npm test)
```

## Limitaciones y próximos pasos

- **Autenticación:** la clave compartida viaja en el navegador, por lo que no protege la API frente a usuarios externos. El siguiente paso es OAuth 2.0 o JWT.
- **Concurrencia:** dos compras simultáneas pueden leer las mismas existencias. Hace falta control de versiones o una actualización atómica.
- **Sincronización:** el inventario es la fuente de verdad y el diálogo de compra muestra sus unidades disponibles, pero la columna «Cantidad» de la lista conserva el valor del catálogo. Hoy el evento de compra solo se registra en el log; el puerto ya existe para publicarlo en un broker como Kafka.
- **Integración continua:** falta ejecutar las pruebas en cada cambio.

## Autor

**Rubén Consuegra**, ingeniero de software senior · [LinkedIn](https://www.linkedin.com/in/ruben-dario-consuegra-briceno)
