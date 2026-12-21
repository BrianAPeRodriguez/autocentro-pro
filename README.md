# Autocentro · Wiki del Proyecto

> **POO 2026 — Grupo 20**
> Sistema backend para la gestión integral de un centro de servicios automotrices.

[Inicio](#inicio) · [Equipo](#equipo) · [Proyecto](#proyecto) · [Arquitectura](#arquitectura) · [Sprint 2](#sprint-2) · [Sprint 3](#sprint-3) · [Sprint 4](#sprint-4) · [API REST](#api-rest) · [Reportes](#reportes-exportables) · [Modelo de dominio](#modelo-de-dominio) · [Servicios](#capa-de-servicios) · [Reglas de negocio](#reglas-de-negocio) · [Puesta en marcha](#puesta-en-marcha) · [Pruebas](#pruebas) · [Documentación](#documentación)

---

## Inicio

| Dato | Detalle |
|---|---|
| **Proyecto** | Autocentro — Centro de servicios automotrices |
| **Materia** | Programación Orientada a Objetos (POO) 2026 |
| **Facultad** | Facultad de Ingeniería — Universidad Nacional de Jujuy (UNJu) |
| **Grupo** | Grupo 20 |
| **Integrantes** | Danna Eugenia Rios Carlos · Brian Adrian Peña Rodriguez |
| **Tecnologías principales** | Java 25 · Spring Boot 3.5.7 · Spring Data JPA · Hibernate · MySQL · H2 · API REST · Apache POI · OpenPDF · springdoc-openapi |
| **Repositorio** | [gitlab.com/poo2026-grupo20-group/poo2026-grupo20](https://gitlab.com/poo2026-grupo20-group/poo2026-grupo20) |
| **Entrega actual** | Sprint 4 |

---

## Equipo

| Integrante |
|---|
| Danna Eugenia Rios Carlos |
| Brian Adrian Peña Rodriguez |

**Grupo:** 20
**Materia:** Programación Orientada a Objetos — 2026
**Facultad:** Facultad de Ingeniería — Universidad Nacional de Jujuy (UNJu)

---

## Proyecto

**Autocentro** es un sistema backend desarrollado en Java con Spring Boot para administrar las operaciones de un centro de servicios automotrices. Permite gestionar clientes, catálogo de productos y servicios de taller, ventas de contado y financiadas, control de stock, cuotas, estado de cuenta y cobranza.

Desde el Sprint 3 la lógica de negocio se expone mediante una **API RESTful**: una capa de controladores opera siempre sobre DTOs de request/response (nunca sobre entidades persistentes) y se integra con servicios externos simulados de procesamiento de pagos (tarjeta, billetera virtual y MercadoPago).

Desde el Sprint 4 el sistema incorpora un **motor de reportes exportables** que genera los reportes de ventas, mora y rotación en **PDF** y **Excel**, y publica la documentación interactiva de la API con **Swagger UI**.

### Alcance funcional

- Alta, actualización, baja y búsqueda de clientes.
- Administración de categorías, marcas, productos y servicios de taller.
- Registro de ventas de contado y financiadas.
- Cálculo de descuentos, recargos, totales y cuotas.
- Control y descuento de stock con protección ante concurrencia.
- Gestión de cuotas: pago, anulación, vencimiento y mora.
- Estado de cuenta por cliente y saldo pendiente.
- Cobranza automática mediante tareas programadas.
- Parámetros configurables almacenados en base de datos.
- Exposición de clientes, ventas y cobros vía endpoints REST.
- Cobro de cuotas con pasarelas simuladas de tarjeta y billetera.
- Integración con MercadoPago (Checkout Pro y webhook de confirmación).
- Manejo centralizado de errores de negocio con códigos HTTP y JSON homogéneo.
- Reportes exportables de ventas, cuotas en mora y rotación de catálogo, en PDF y Excel.
- Documentación interactiva de la API con Swagger UI (OpenAPI).

---

## Arquitectura

El código sigue una arquitectura por capas dentro del paquete base `com.autocentro`:

```text
src/main/java/com/autocentro
├── config        → inicialización de parámetros y configuración de OpenAPI
├── controller    → endpoints REST, advice de excepciones y webhooks
├── dto
│   ├── request   → datos de entrada a los servicios
│   └── response  → datos de salida desacoplados de las entidades
├── entity        → modelo de dominio persistente (JPA)
├── exception     → excepciones de negocio
├── mapper        → conversión entidad ↔ DTO
├── reporte       → motor de reportes exportables (PDF y Excel)
├── repository    → acceso a datos con Spring Data JPA
├── scheduler     → tareas programadas de cobranza
└── service
    ├── impl          → implementaciones de los servicios
    ├── pago          → estrategias de cálculo de pago
    ├── pasarela      → estrategias de cobro externo simuladas
    └── mercadopago   → integración con la API de MercadoPago
```

| Capa | Responsabilidad |
|---|---|
| **Dominio** | Entidades, enums y objeto de valor `Dinero`. Contiene reglas propias del negocio. |
| **Repositorios** | Consultas y persistencia mediante interfaces de Spring Data JPA. |
| **Servicios** | Casos de uso, validaciones, transacciones y coordinación entre repositorios y dominio. |
| **DTOs y mappers** | Desacoplan la API interna de las entidades y evitan exponer el modelo persistente. |
| **Controladores** | Exponen la API REST sobre DTOs de request/response; nunca reciben ni devuelven entidades JPA. |
| **Manejo de errores** | `GlobalExceptionHandler` intercepta las excepciones de negocio y las mapea a códigos HTTP con `ErrorResponse`. |
| **Scheduler** | Ejecuta la rutina diaria de cobranza. |
| **Configuración** | Siembra los parámetros iniciales del sistema al arrancar la aplicación y define la documentación OpenAPI. |
| **Reportes** | Genera los reportes en PDF y Excel a través de `ReporteFacade`, con una fábrica y un generador por formato. |

### Paquete `reporte`

```text
reporte
├── datos      → servicios que reúnen los datos de cada reporte (ventas, mora, rotación)
├── dto        → ReporteDocumento (modelo genérico) y ArchivoReporte (resultado)
├── fabrica    → FabricaReportes, FabricaPdf y FabricaExcel
└── generador  → GeneradorReporte, GeneradorPdf (OpenPDF) y GeneradorExcel (Apache POI)
```

---

## Sprint 2

Durante el Sprint 2 se incorporó la capa de servicios completa sobre el modelo de dominio y los repositorios existentes.

| Funcionalidad | Implementación |
|---|---|
| **Interfaces de servicio** | `ClienteService`, `CatalogoService`, `VentaService`, `StockService`, `EstadoCuentaService`, `CobranzaService`, `ParametroService`. |
| **Implementaciones** | Clases en `service/impl` anotadas con `@Service` y `@Transactional`. |
| **DTOs** | Paquetes `dto/request` y `dto/response` para clientes, catálogo, ventas y cuotas. |
| **Mappers** | Conversión entre entidades y DTOs para cliente, categoría, marca, producto, servicio, venta, detalle, cuota y estado de cuenta. |
| **Validaciones de negocio** | Datos obligatorios, DNI/CUIT único, precios positivos, stock no negativo, cantidades mayores a cero y fechas coherentes. |
| **Manejo de errores** | `RecursoNoEncontradoException`, `ClienteNoEncontradoException`, `DniCuitDuplicadoException`, `StockInsuficienteException` y `FaltanteStock`. |
| **Estrategias de pago** | Patrón Strategy con `CalculadoraPago`, `PagoContado`, `PagoFinanciado`, `ResultadoPago` y `CuotaCalculada`. |
| **Control de concurrencia** | Bloqueo pesimista al validar stock y control optimista con `@Version` en `ItemComercializable`. |
| **Estado de cuenta y mora** | Cálculo de días de mora, importe con mora y saldo pendiente por cliente. |
| **Cobranza automática** | `CobranzaScheduler` con ejecución diaria a las 02:00 para marcar cuotas vencidas y detectar próximos vencimientos. |
| **Parámetros del sistema** | Valores configurables en base de datos, sembrados al iniciar la aplicación salvo en el perfil de pruebas. |
| **Pruebas automatizadas** | Pruebas de entidades, repositorios, servicios, estrategias de pago y concurrencia sobre H2. |

---

## Sprint 3

En el Sprint 3 se construyó la capa web: controladores REST sobre DTOs, cobros con pasarelas simuladas, integración con MercadoPago y manejo centralizado de errores HTTP.

| Funcionalidad | Implementación |
|---|---|
| **Controladores** | `ClienteController`, `VentaController`, `PagoController` y `MercadoPagoWebhookController`. |
| **Clientes y estado de cuenta** | CRUD de clientes y recurso `GET /clientes/{id}/estado-cuenta` con historial de ventas y cuotas. |
| **Ventas por API** | Registro multi-ítem de venta de contado y financiada; consultas con filtros por fechas, cliente y estado. |
| **Cobros** | `POST /ventas/{ventaId}/cobros/tarjeta`, `/billetera` y `/mercadopago`. |
| **Pasarelas simuladas** | Patrón Strategy con `PasarelaPago`, `PasarelaTarjeta`, `PasarelaBilletera` y `ResultadoPasarela`. |
| **MercadoPago** | `MercadoPagoService` crea la preferencia de Checkout Pro; el cobro se confirma por webhook. |
| **Desacoplamiento estricto** | Los controladores solo usan objetos de transferencia (`ClienteRequest`, `VentaRequest`, `PagoTarjetaRequest`, `*Response`); nunca entidades JPA. |
| **Errores globales** | `GlobalExceptionHandler` (`@RestControllerAdvice`) mapea excepciones de negocio a códigos HTTP con JSON homogéneo `ErrorResponse`. |
| **Excepciones nuevas** | `ClienteInhabilitadoException`, `PagoRechazadoException` y `MercadoPagoException`. |
| **Entidad de medio de pago** | Enum `MedioPago` (`TARJETA`, `BILLETERA`, `MERCADO_PAGO`) asociado a cada cobro. |
| **Pruebas de API** | Tests de controladores, flujos de pago, pasarelas, webhook y manejo de excepciones. |

---

## Sprint 4

En el Sprint 4 se construyó el motor de reportes exportables y se documentó la API con Swagger UI.

| Funcionalidad | Implementación |
|---|---|
| **Endpoint único de reportes** | `GET /api/v1/reportes/{tipo}?formato=pdf\|excel` devuelve el archivo como descarga. |
| **Reportes** | Ventas, Mora y Rotación de catálogo, cada uno en PDF y en Excel. |
| **Abstract Factory** | `FabricaReportes` con `FabricaPdf` y `FabricaExcel`: cada fábrica crea el generador de su formato. |
| **Singleton** | `EstilosReporte` (enum con instancia única) centraliza colores, fuentes y formatos de fecha y moneda. |
| **Facade** | `ReporteFacade` es la única puerta de entrada: recibe tipo, formato y fechas, y devuelve el archivo. |
| **Modelo genérico** | `ReporteDocumento` (título, resumen, columnas y filas) desacopla los datos del formato de salida. |
| **Extensibilidad** | Cada reporte es un `@Component` que implementa `ReporteDatos`: agregar uno nuevo no modifica el Facade. |
| **Librerías** | Apache POI (Excel `.xls`) y OpenPDF (PDF). |
| **Documentación** | Swagger UI en `/swagger-ui.html` y especificación OpenAPI en `/v3/api-docs`. |
| **Pruebas** | Tests de generadores, fábricas, Facade, controlador e integración de los reportes. |

---

## API REST

Resumen de los endpoints expuestos (la implementación detallada está en `com.autocentro.controller`):

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/clientes` | Alta de cliente (201). |
| `PUT` | `/clientes/{id}` | Modificación de datos de contacto. |
| `GET` | `/clientes/{id}` | Búsqueda por identificador. |
| `GET` | `/clientes?texto=` | Listado; filtro opcional por nombre o razón social. |
| `DELETE` | `/clientes/{id}` | Baja de cliente (204). |
| `GET` | `/clientes/{id}/estado-cuenta` | Historial de ventas y estado de cuotas. |
| `POST` | `/ventas/contado` | Venta de contado con descuento y una cuota (201). |
| `POST` | `/ventas/financiada` | Venta Ahora 12 con recargo y 12 cuotas (201). |
| `GET` | `/ventas?desde=&hasta=&clienteId=&estado=` | Listado de ventas con filtros combinables. |
| `POST` | `/ventas/{ventaId}/cobros/tarjeta` | Cobro de la cuota pendiente con tarjeta simulada. |
| `POST` | `/ventas/{ventaId}/cobros/billetera` | Cobro de la cuota pendiente con billetera simulada. |
| `POST` | `/ventas/{ventaId}/cobros/mercadopago` | Crea la preferencia de Checkout Pro y devuelve el link de pago. |
| `POST` | `/webhooks/mercadopago` | Recibe la notificación de MercadoPago y confirma el cobro. |
| `GET` | `/api/v1/reportes/{tipo}?formato=&desde=&hasta=` | Descarga un reporte (`ventas`, `mora`, `rotacion` o `demo`) en PDF o Excel. |

### Manejo de errores

Toda excepción de negocio lanzada desde la capa de servicios se intercepta en `GlobalExceptionHandler` y se responde con `ErrorResponse` (mensaje y, cuando aplica, lista de detalles):

```json
{
  "mensaje": "Stock insuficiente",
  "detalles": ["Falta 2 unidades de Motor V6"]
}
```

| Excepción | Código HTTP |
|---|---|
| `RecursoNoEncontradoException`, `ClienteNoEncontradoException`, ruta inexistente | `404 Not Found` |
| `DniCuitDuplicadoException`, `StockInsuficienteException`, `IllegalStateException`, violación de integridad | `409 Conflict` |
| `ClienteInhabilitadoException`, `PagoRechazadoException` | `422 Unprocessable Entity` |
| `MercadoPagoException` (pasarela externa inaccesible) | `502 Bad Gateway` |
| Validación de campos, JSON inválido, parámetros inválidos | `400 Bad Request` |
| Cualquier otra excepción no prevista | `500 Internal Server Error` |

---

## Reportes exportables

El endpoint `GET /api/v1/reportes/{tipo}` genera el reporte y lo devuelve como archivo descargable.

| Parámetro | Obligatorio | Descripción |
|---|---|---|
| `tipo` (ruta) | Sí | `ventas`, `mora`, `rotacion` o `demo`. |
| `formato` | Sí | `pdf` o `excel`. |
| `desde` | Según el tipo | Fecha inicial, formato `YYYY-MM-DD`. Obligatoria en `ventas` y `rotacion`. |
| `hasta` | Según el tipo | Fecha final, formato `YYYY-MM-DD`. Obligatoria en `ventas` y `rotacion`. |

| Reporte | Contenido | Requiere fechas |
|---|---|---|
| **Ventas** | Detalle por venta con descuento por pago de contado, recargo del plan Ahora 12 y totales. | Sí |
| **Mora** | Cuotas vencidas e impagas con días de atraso, mora calculada e importe a cobrar. | No |
| **Rotación** | Unidades vendidas y recaudación por producto o servicio, con el stock remanente. | Sí |

Ejemplos:

```text
GET /api/v1/reportes/ventas?formato=pdf&desde=2026-11-01&hasta=2026-11-30
GET /api/v1/reportes/mora?formato=excel
GET /api/v1/reportes/rotacion?formato=pdf&desde=2026-01-01&hasta=2026-12-31
```

Los archivos se descargan como `reporte-ventas-2026-11-01_2026-11-30.pdf` o `.xls`. El Excel se genera en formato `.xls` (HSSF, tipo `application/vnd.ms-excel`).

Si un parámetro es inválido (tipo o formato desconocido, fechas faltantes o `desde` posterior a `hasta`), la API responde `400 Bad Request` con el JSON homogéneo `ErrorResponse`. El tipo `cobros` está previsto pero todavía no implementado, y también responde `400`.

---

## Modelo de dominio

| Entidad | Descripción |
|---|---|
| `Cliente` | Persona física o jurídica identificada por DNI/CUIT. |
| `ItemComercializable` | Clase abstracta base de productos y servicios. |
| `Producto` | Artículo comercializable con marca, categoría, stock y garantía. |
| `ServicioTaller` | Servicio con duración y requerimiento de equipo especial. |
| `Marca` | Marca asociada a los productos. |
| `Categoria` | Categoría de clasificación de productos. |
| `Venta` | Operación comercial con comprobante, cliente, detalles, cuotas y estado. |
| `DetalleVenta` | Ítem, cantidad, precio unitario y subtotal de una venta. |
| `Cuota` | Importe, vencimiento y estado de cada cuota de una venta. |
| `ParametroSistema` | Parámetro configurable identificado por clave. |
| `Dinero` | Objeto de valor para normalizar y operar importes monetarios. |

### Enumeraciones

| Enum | Valores |
|---|---|
| `TipoCliente` | Tipos de cliente admitidos. |
| `TipoVenta` | `CONTADO`, `AHORA_12`. |
| `EstadoVenta` | `ABIERTA`, `CERRADA`. |
| `EstadoCuota` | `ADEUDADA`, `VENCIDA`, `PAGADA`, `ANULADA`. |
| `MedioPago` | `TARJETA`, `BILLETERA`, `MERCADO_PAGO`. |

---

## Capa de servicios

| Servicio | Operaciones principales |
|---|---|
| **ClienteService** | Registrar, actualizar, eliminar, buscar por ID, buscar por DNI/CUIT, buscar por nombre o razón social y listar. |
| **CatalogoService** | Guardar categorías, marcas, productos y servicios; consultar productos por categoría, marca o rango de precio; consultar servicios por nombre o duración. |
| **VentaService** | Registrar venta de contado y financiada; consultar historial por cliente, ventas entre fechas y ventas por tipo. |
| **StockService** | Verificar stock, validar disponibilidad, descontar, reponer y detectar productos con stock crítico. |
| **EstadoCuentaService** | Consultar cuotas pendientes, pagadas y vencidas; calcular saldo; pagar o anular cuotas; cobrar en orden. |
| **CobranzaService** | Marcar cuotas vencidas y listar cuotas próximas a vencer. |
| **ParametroService** | Leer parámetros decimales y enteros, guardar valores y sembrar los valores iniciales. |
| **PagoService** | Coordinar el cobro de la cuota pendiente: calcula el importe con mora, delega en la pasarela elegida y, si aprueba, impacta el pago. |
| **MercadoPagoService** | Crear la preferencia de Checkout Pro y procesar la notificación del webhook para confirmar el cobro. |

---

## Reglas de negocio

### Ventas

- **Contado:** aplica un descuento del **10%** sobre el subtotal y genera una cuota con vencimiento en la fecha de la venta.
- **Financiada (Ahora 12):** aplica un recargo del **20%** sobre el subtotal y genera **12 cuotas** con vencimientos cada 30 días.
- El total y los importes se normalizan mediante `Dinero`.
- El código de comprobante se genera con el prefijo `VTA-` y un fragmento de UUID.
- Una venta se cierra automáticamente cuando todas sus cuotas activas están pagadas o anuladas.

### Stock

- No se permite vender una cantidad mayor al stock disponible.
- La validación utiliza bloqueo pesimista para evitar condiciones de carrera.
- El stock crítico se considera a partir de **5 unidades**.
- Las cantidades deben ser mayores a cero.

### Cuotas y mora

- Una cuota adeudada pasa a vencida cuando su fecha de vencimiento es anterior a la fecha actual.
- La tasa de mora diaria por defecto es **0,15%**.
- No se puede pagar una cuota anulada ni anular una cuota pagada.
- El pago en orden respeta la numeración correlativa de las cuotas pendientes.

### Pagos

- El cobro siempre se aplica sobre la **cuota correlativa pendiente** de menor número (adeudada o vencida), con mora si corresponde; si no hay pendientes se responde `409 Conflict`.
- **Tarjeta (simulada):** requiere número de 16 dígitos y CVV de 3. Si el número termina en `0` la pasarela rechaza; si aprueba devuelve un código de autorización `AUT-XXXXXXXX`.
- **Billetera (simulada):** requiere token no vacío; token `RECHAZADO` o terminado en `0` implica rechazo, con la misma generación de código `AUT-…`.
- **MercadoPago:** `POST /cobros/mercadopago` solo crea la preferencia de Checkout Pro; la cuota se paga cuando el webhook recibe la confirmación de pago aprobado.
- Un rechazo de la pasarela nunca impacta la cuota: se lanza `PagoRechazadoException` y se responde `422`.
- Cuando el medio externo confirma el pago, el sistema marca la cuota como pagada y cierra la venta si todas sus cuotas activas quedaron pagadas o anuladas.

### Parámetros iniciales

| Clave | Valor por defecto | Descripción |
|---|---|---|
| `mora.tasaDiaria` | `0.15` | Tasa de interés diaria por mora, en porcentaje. |
| `alerta.diasAnticipacion` | `3` | Días de anticipación para detectar cuotas por vencer. |
| `venta.descuentoContado` | `10` | Descuento de venta de contado, en porcentaje. |
| `venta.recargoAhora12` | `20` | Recargo del plan Ahora 12, en porcentaje. |

---

## Puesta en marcha

### Requisitos

- JDK 25
- Maven 3.9 o superior
- MySQL 8 (para ejecución local)

### Base de datos

La aplicación utiliza por defecto una base MySQL local:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/poo2026?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=poo2026
spring.datasource.password=poo2026
```

La base `poo2026` se crea automáticamente si no existe. Las credenciales pueden ajustarse en `src/main/resources/application.properties`.

### MercadoPago

La integración con MercadoPago se configura mediante variables de entorno (con valor por defecto vacío para no romper el arranque si no se usan):

```properties
mercado-pago.access-token=${MERCADO_PAGO_ACCESS_TOKEN:}
mercado-pago.base-url=https://api.mercadopago.com
mercado-pago.notification-url=
```

| Variable | Descripción |
|---|---|
| `MERCADO_PAGO_ACCESS_TOKEN` | Access token de la cuenta de MercadoPago. |
| `mercado-pago.base-url` | URL base de la API externa. |
| `mercado-pago.notification-url` | URL pública a la que MercadoPago envía el webhook de confirmación. |

Sin token configurado, las operaciones de Checkout responden con error controlado (`MercadoPagoException` → `502`) en lugar de fallar al iniciar la aplicación.

### Comandos

```bash
# Compilar y ejecutar todas las pruebas
mvn clean test

# Iniciar la aplicación
mvn spring-boot:run
```

Con la aplicación iniciada:

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| Especificación OpenAPI | `http://localhost:8080/v3/api-docs` |

---

## Pruebas

Las pruebas se ejecutan con **JUnit 5** y **Spring Boot Test**. La configuración de test utiliza una base **H2 en memoria**, por lo que no es necesario tener MySQL disponible para correrlas.

```bash
mvn test
```

| Área | Clases de prueba |
|---|---|
| **Entidades** | `DineroTest` |
| **Repositorios** | `ClienteRepositoryTest`, `CatalogoRepositoryTest`, `VentaRepositoryTest` |
| **Clientes** | `ClienteServiceTest`, `ClienteHabilitadoTest` |
| **Catálogo** | `CatalogoServiceTest` |
| **Ventas** | `VentaServiceTest`, `VentaConcurrenciaTest` |
| **Stock** | `StockServiceTest` |
| **Estado de cuenta** | `EstadoCuentaServiceTest` |
| **Cobranza** | `CobranzaServiceTest` |
| **Parámetros** | `ParametroServiceTest` |
| **Estrategias de pago** | `PagoContadoTest`, `PagoFinanciadoTest` |
| **Pagos** | `PagoServiceTest`, `PagoServiceImplTest`, `PagoServiceFlujosTest`, `PagoRequestValidacionTest` |
| **Pasarelas** | `PasarelaTarjetaTest`, `PasarelaBilleteraTest`, `ResultadoPasarelaTest` |
| **MercadoPago** | `MercadoPagoServiceTest` |
| **Controladores** | `ClienteControllerTest`, `ClienteInhabilitadoApiTest`, `VentaControllerClienteInhabilitadoTest`, `GlobalExceptionHandlerTest` |
| **API de cobros** | `PagoControllerTest`, `PagoControllerMercadoPagoTest`, `PagoControllerErroresTest`, `PagoApiIntegrationTest`, `PagoApiCobrosTest`, `MercadoPagoWebhookControllerTest` |
| **Reportes** | `TipoReporteTest`, `FormatoReporteTest`, `EstilosReporteTest`, `FabricaReportesTest`, `GeneradorPdfTest`, `GeneradorExcelTest`, `ReporteFacadeTest`, `ReporteVentasTest`, `ReporteMoraTest`, `ReporteRotacionTest`, `ReporteVentasServiceTest`, `ReporteMoraServiceTest`, `ReporteRotacionServiceTest` |
| **API de reportes y Swagger** | `ReporteControllerTest`, `ReporteApiIntegrationTest`, `DocumentacionApiTest` |

Para ejecutar una prueba puntual:

```bash
mvn -Dtest=VentaServiceTest test
```

---

## Documentación

El diagrama de clases y arquitectura del proyecto se encuentra en la raíz del repositorio:

![Diagrama de clases de Autocentro](docsautocentro.png)

- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (con la aplicación en ejecución).

---


**Grupo 20** · POO 2026 · Facultad de Ingeniería — UNJu