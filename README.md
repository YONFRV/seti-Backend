# BTG Pactual — Plataforma de Gestión de Fondos de Inversión

> API REST que permite a los clientes de BTG Pactual gestionar sus fondos de inversión de forma autónoma, sin necesidad de contactar a un asesor.

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-brightgreen)](https://spring.io/projects/spring-boot)
[![AWS Lambda](https://img.shields.io/badge/AWS-Lambda-FF9900?logo=amazonaws)](https://aws.amazon.com/lambda/)
[![DynamoDB](https://img.shields.io/badge/AWS-DynamoDB-4053D6?logo=amazondynamodb)](https://aws.amazon.com/dynamodb/)
[![Cognito](https://img.shields.io/badge/AWS-Cognito-DD344C?logo=amazonaws)](https://aws.amazon.com/cognito/)

---

## Tabla de Contenidos

- [Descripción del Negocio](#descripción-del-negocio)
- [Arquitectura](#arquitectura)
- [Stack Tecnológico](#stack-tecnológico)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Requisitos Previos](#requisitos-previos)
- [Instalación y Ejecución Local](#instalación-y-ejecución-local)
- [Variables de Entorno](#variables-de-entorno)
- [Endpoints de la API](#endpoints-de-la-api)
- [Manejo de Errores](#manejo-de-errores)
- [Reglas de Negocio](#reglas-de-negocio)
- [Fondos Disponibles](#fondos-disponibles)
- [Seguridad y Autenticación](#seguridad-y-autenticación)
- [Notificaciones](#notificaciones)
- [Pruebas Unitarias](#pruebas-unitarias)
- [Infraestructura AWS (Producción)](#infraestructura-aws-producción)
- [Decisiones de Arquitectura](#decisiones-de-arquitectura)

---

## Descripción del Negocio

BTG Pactual necesita una plataforma que permita a sus clientes gestionar fondos de inversión de forma autónoma. Las funcionalidades implementadas son:

| # | Funcionalidad | Descripción |
|---|---|---|
| 1 | **Apertura** | Suscribirse a un nuevo fondo de inversión |
| 2 | **Cancelación** | Cancelar la suscripción a un fondo activo y recuperar el saldo |
| 3 | **Historial** | Ver todas las transacciones del cliente |
| 4 | **Notificaciones** | Envío automático por email o SMS al operar un fondo |

---

## Arquitectura

El proyecto implementa **Arquitectura Hexagonal (Ports & Adapters)**, que garantiza que la lógica de negocio esté completamente aislada de los detalles de infraestructura.

```
┌─────────────────────────────────────────────────────────────────┐
│                        INFRASTRUCTURE                           │
│                                                                 │
│  ┌──────────────┐    ┌──────────────────────────────────────┐  │
│  │  API Gateway │    │           AWS Cognito                │  │
│  │  + Lambda    │    │        (Autenticación JWT)           │  │
│  └──────┬───────┘    └──────────────────────────────────────┘  │
│         │                                                       │
│  ┌──────▼───────────────────────────────────────────────────┐  │
│  │              REST Controllers (Entrypoints)              │  │
│  │   AuthController │ CustomerController │ FundController   │  │
│  │                  TransactionController                   │  │
│  └──────┬───────────────────────────────────────────────────┘  │
│         │                                                       │
│ ════════╪════════════════════ APPLICATION ════════════════════ │
│  ┌──────▼───────────────────────────────────────────────────┐  │
│  │                     Use Cases                            │  │
│  │  TransactionUseCase │ FundUseCase │ CustomerUseCase      │  │
│  └──────┬───────────────────────────────────────────────────┘  │
│         │                                                       │
│ ════════╪═══════════════════════ DOMAIN ═════════════════════ │
│  ┌──────▼───────────────────────────────────────────────────┐  │
│  │           Domain Services + Models                       │  │
│  │  CustomerDomainService │ FundService │ TransactionService │  │
│  │  CustomerModel (debit/credit) │ FundModel │ Transaction  │  │
│  └──────┬───────────────────────────────────────────────────┘  │
│         │  (interfaces / ports)                                │
│ ════════╪══════════════════ ADAPTERS (OUT) ════════════════════│
│  ┌──────▼─────────────────┐  ┌──────────────────────────────┐ │
│  │   DynamoDB Adapters    │  │   SnsNotificationAdapter     │ │
│  │  Fund │ Customer       │  │   (Email / SMS via SNS)      │ │
│  │  Transaction │ Config  │  └──────────────────────────────┘ │
│  └────────────────────────┘                                    │
└─────────────────────────────────────────────────────────────────┘
```

### Flujo de una apertura de fondo

```
POST /api/v1/transaccion/apertura
        │
        ▼
[CognitoJwtFilter] ── valida JWT ──► 401 si inválido
        │
        ▼
[TransactionController]
        │
        ▼
[TransactionUseCase]
   1. findById(customerId)        ──► 404 NotFoundException
   2. findById(fundId)            ──► 404 NotFoundException
   3. valida amount >= minAmount  ──► 400 InvalidDataException
   4. valida balance >= amount    ──► 400 "No tiene saldo disponible..."
   5. crea TransactionModel (APERTURA o RECAUDO)
   6. debitBalance(customer)
   7. createTransaction(txn)      ──► DynamoDB
   8. notifySubscription()        ──► AWS SNS
        │
        ▼
   HTTP 201 Created + TransactionResponseDto
```

---

## Stack Tecnológico

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3 |
| Base de datos | AWS DynamoDB (NoSQL) |
| Autenticación | AWS Cognito + JWT (nimbus-jose-jwt) |
| Notificaciones | AWS SNS (Email / SMS) |
| Despliegue | AWS Lambda + API Gateway |
| Artifacts | AWS S3 |
| Documentación API | Swagger / OpenAPI 3 |
| Testing | JUnit 5 + Mockito + AssertJ |
| Build | Maven |

---

## Estructura del Proyecto

```
src/main/java/com/seti/btg/funds/
│
├── BtgApplication.java
│
├── application/
│   ├── auth/                      # AuthService (integración con Cognito)
│   ├── dto/
│   │   ├── request/               # TransactionRequestDto, FundRequestDto, CustomerRequestDto...
│   │   └── response/              # TransactionResponseDto, FundResponseDto, CustomerResponseDto...
│   ├── mapper/                    # TransactionMapper, FundMapper, CustomerMapper
│   ├── port/                      # CognitoPort
│   └── usecase/                   # FundUseCase, TransactionUseCase, CustomerUseCase
│
├── domain/
│   ├── exception/                 # NotFoundException, AlreadyExistsException, InvalidDataException
│   ├── model/                     # CustomerModel (debit/credit), FundModel, TransactionModel
│   ├── port/
│   │   ├── in/                    # AuthUseCase
│   │   └── out/                   # NotificationPort
│   ├── repository/                # Interfaces: FundRepository, CustomerRepository, TransactionRepository
│   └── service/                   # FundService, TransactionService, CustomerDomainService
│
└── infrastructure/
    ├── adapters/                  # FundRepositoryAdapter, CustomerRepositoryAdapter,
    │                              #   TransactionAdapter, SnsNotificationAdapter, CognitoAuthAdapter
    ├── config/                    # AwsConfig, CognitoConfig, SecurityConfig, DomainConfig, SwaggerConfig
    ├── entrypoints/               # AuthController, FundController, TransactionController, CustomerController
    ├── exception/                 # GlobalExceptionHandler, SaldoInsuficienteException, PersistenceException
    ├── filter/                    # CognitoJwtFilter
    └── lambda/                    # LambdaHandler (AWS Lambda entry point)
```

---

## Requisitos Previos

- **Java 17** o superior
- **Maven 3.8+**
- **AWS CLI** configurado con credenciales válidas
- **Docker** (opcional, para DynamoDB local)
- Acceso a los servicios AWS: DynamoDB, Cognito, SNS, Lambda, API Gateway

---

## Instalación y Ejecución Local

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/btg-funds.git
cd btg-funds
```

### 2. (Opcional) Levantar DynamoDB local con Docker

```bash
docker run -p 8000:8000 amazon/dynamodb-local
```

### 3. Configurar `application.yml`

```yaml
aws:
  region: us-east-1
  endpoint: http://localhost:8000   # Solo para local. Vaciar en producción.
  access-key: YOUR_LOCAL_ACCESS_KEY
  secret-key: YOUR_LOCAL_SECRET_KEY
  sns:
    topic-arn: arn:aws:sns:us-east-1:978430483844:fundModel-subscription-notifications

cognito:
  user-pool-id: us-east-1_6X0S6kZXp
  client-id: mjb4l2j750r4jip45udo743oo
  region: us-east-1
```

### 4. Compilar y ejecutar

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

### 5. Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

## Variables de Entorno

### Configuración de la aplicación

| Variable | Valor Producción | Descripción |
|---|---|---|
| `aws.region` | `us-east-1` | Región AWS |
| `aws.endpoint` | *(vacío)* | Solo para DynamoDB local |
| `aws.access-key` | *(IAM Role en Lambda)* | Clave de acceso AWS |
| `aws.secret-key` | *(IAM Role en Lambda)* | Clave secreta AWS |
| `aws.sns.topic-arn` | `arn:aws:sns:us-east-1:978430483844:fundModel-subscription-notifications` | ARN del topic SNS |
| `cognito.user-pool-id` | `us-east-1_6X0S6kZXp` | ID del User Pool de Cognito |
| `cognito.client-id` | `mjb4l2j750r4jip45udo743oo` | Client ID de la app en Cognito |

### Recursos AWS desplegados en producción

| Recurso | Identificador |
|---|---|
| **API Gateway URL** | `https://f5iui9xs33.execute-api.us-east-1.amazonaws.com/` |
| **Lambda Function** | `btg-funds-api` |
| **S3 Bucket (artifacts)** | `btg-funds-lambda-artifacts` |
| **DynamoDB — Clientes** | `Customers` |
| **DynamoDB — Fondos** | `Funds` |
| **DynamoDB — Transacciones** | `Transactions` |
| **DynamoDB — Configuración** | `ConfigurationSoft` |
| **SNS Topic ARN** | `arn:aws:sns:us-east-1:978430483844:fundModel-subscription-notifications` |
| **Cognito User Pool** | `us-east-1_6X0S6kZXp` |
| **Cognito Client ID** | `mjb4l2j750r4jip45udo743oo` |

---

## Endpoints de la API

**Base URL (Producción):** `https://f5iui9xs33.execute-api.us-east-1.amazonaws.com`

Todos los endpoints excepto `/auth/**` requieren:
```
Authorization: Bearer <JWT_TOKEN>
```

---

### 🔐 Autenticación — `/auth`

#### `POST /auth/register` — Registrar usuario
```json
// Request
{ "email": "usuario@email.com", "password": "MiPassword123!", "role": "CUSTOMER" }

// Response 201 Created — sin body
```

#### `POST /auth/login` — Iniciar sesión
```json
// Request
{ "email": "usuario@email.com", "password": "MiPassword123!" }

// Response 200 OK
{ "accessToken": "eyJraWQiOiJ...", "refreshToken": "eyJjdHkiOiJ...", "expiresIn": 3600 }
```

#### `POST /auth/refresh` — Refrescar token
```json
// Request
{ "refreshToken": "eyJjdHkiOiJ..." }

// Response 200 OK
{ "accessToken": "eyJraWQiOiJ...", "refreshToken": "eyJjdHkiOiJ...", "expiresIn": 3600 }
```

---

### 👤 Clientes — `/api/v1/customers`

| Método | Endpoint | Descripción | Rol requerido |
|---|---|---|---|
| `POST` | `/api/v1/customers` | Crear cliente | ADMIN, CUSTOMER |
| `GET` | `/api/v1/customers/{id}` | Obtener por ID | ADMIN, CUSTOMER |
| `GET` | `/api/v1/customers?email=` | Obtener por email | ADMIN, CUSTOMER |

```json
// POST /api/v1/customers — Request
{ "name": "Juan Pérez", "email": "juan.perez@email.com", "phone": "3001234567" }

// Response 201 Created
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Juan Pérez",
  "email": "juan.perez@email.com",
  "phone": "3001234567",
  "availableBalance": 500000
}
```

---

### 💰 Fondos — `/api/v1/fund`

| Método | Endpoint | Descripción | Rol requerido |
|---|---|---|---|
| `POST` | `/api/v1/fund` | Crear fondo | ADMIN |
| `GET` | `/api/v1/fund/{id}` | Obtener por ID | ADMIN |
| `GET` | `/api/v1/fund/all-founts` | Listar todos | ADMIN, CUSTOMER |

```json
// GET /api/v1/fund/all-founts — Response 200 OK
[
  { "id": "uuid-1", "name": "FPV_BTG_PACTUAL_RECAUDADORA", "minAmount": 75000,  "category": "FPV" },
  { "id": "uuid-2", "name": "FPV_BTG_PACTUAL_ECOPETROL",   "minAmount": 125000, "category": "FPV" },
  { "id": "uuid-3", "name": "DEUDAPRIVADA",                 "minAmount": 50000,  "category": "FIC" },
  { "id": "uuid-4", "name": "FDO-ACCIONES",                 "minAmount": 250000, "category": "FIC" },
  { "id": "uuid-5", "name": "FPV_BTG_PACTUAL_DINAMICA",     "minAmount": 100000, "category": "FPV" }
]
```

---

### 📋 Transacciones — `/api/v1/transaccion`

| Método | Endpoint | Descripción | Rol requerido |
|---|---|---|---|
| `POST` | `/api/v1/transaccion/apertura` | Suscribirse a un fondo | ADMIN, CUSTOMER |
| `DELETE` | `/api/v1/transaccion/cancelacion/{transactionId}` | Cancelar suscripción | ADMIN, CUSTOMER |
| `GET` | `/api/v1/transaccion/historial/{usuarioId}` | Ver historial | ADMIN, CUSTOMER |

```json
// POST /api/v1/transaccion/apertura — Request
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "fundId": "661f9511-f30c-52e5-b827-557766551111",
  "amount": 75000,
  "notificationPreference": "email"
}

// Response 201 Created
{
  "id": "772a0622-g41d-63f6-c938-668877662222",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "fundId": "661f9511-f30c-52e5-b827-557766551111",
  "nameFund": "FPV_BTG_PACTUAL_RECAUDADORA",
  "amount": 75000,
  "type": "APERTURA",
  "notificationPreference": "email",
  "date": 1718900000000
}

// Response 400 — Saldo insuficiente
{
  "status": 400,
  "error": "Bad Request",
  "message": "No tiene saldo disponible para vincularse al fondo FPV_BTG_PACTUAL_RECAUDADORA",
  "timestamp": "2025-06-20T10:00:00Z"
}
```

```json
// DELETE /api/v1/transaccion/cancelacion/{transactionId} — Response 200 OK
{
  "id": "883b1733-h52e-74g7-d049-779988773333",
  "type": "CANCELACION",
  "nameFund": "FPV_BTG_PACTUAL_RECAUDADORA",
  "amount": 75000,
  "transactionCancele": "772a0622-g41d-63f6-c938-668877662222",
  "notificationPreference": "email",
  "date": 1718900500000
}
```

---

## Manejo de Errores

Todas las respuestas de error siguen el formato:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Descripción legible del error",
  "details": { "campo": "mensaje de validación" },
  "timestamp": "2025-06-20T10:00:00Z"
}
```

| Excepción | HTTP | Cuándo ocurre |
|---|---|---|
| `NotFoundException` | `404 Not Found` | Fondo o cliente no encontrado por ID/email |
| `AlreadyExistsException` | `409 Conflict` | Email o teléfono ya registrado |
| `InvalidDataException` | `400 Bad Request` | Saldo insuficiente, monto menor al mínimo |
| `MethodArgumentNotValidException` | `400 Bad Request` | Fallos en validaciones `@Valid` (incluye detalle de campos) |
| `InvalidCredentialsException` | `401 Unauthorized` | Credenciales incorrectas en login |
| `AuthorizationDeniedException` | `403 Forbidden` | Rol sin permiso para el endpoint |
| `PersistenceException` | `503 Service Unavailable` | Error al conectar con DynamoDB |
| `Exception` (catch-all) | `500 Internal Server Error` | Error interno inesperado |

---

## Reglas de Negocio

- El saldo inicial de cada cliente es **COP $500.000** (configurable en la tabla `ConfigurationSoft`).
- Cada transacción tiene un **UUID único** generado automáticamente.
- El monto enviado debe ser **mayor o igual al monto mínimo del fondo** elegido.
- Si el saldo no alcanza, se retorna el mensaje exacto:
  > `"No tiene saldo disponible para vincularse al fondo <Nombre del fondo>"`
- Si el cliente ya tiene una suscripción activa al mismo fondo, la transacción se registra como **RECAUDO** (no APERTURA).
- Al cancelar, el monto de vinculación se **acredita de vuelta** al saldo disponible del cliente.
- Una transacción ya cancelada **no puede cancelarse nuevamente**.

---

## Fondos Disponibles

| ID | Nombre | Monto Mínimo | Categoría |
|---|---|---|---|
| 1 | `FPV_BTG_PACTUAL_RECAUDADORA` | COP $75.000 | FPV |
| 2 | `FPV_BTG_PACTUAL_ECOPETROL` | COP $125.000 | FPV |
| 3 | `DEUDAPRIVADA` | COP $50.000 | FIC |
| 4 | `FDO-ACCIONES` | COP $250.000 | FIC |
| 5 | `FPV_BTG_PACTUAL_DINAMICA` | COP $100.000 | FPV |

---

## Seguridad y Autenticación

### Flujo completo

```
1. Cliente llama  POST /auth/login  con email + password
2. AuthService valida contra AWS Cognito (USER_PASSWORD_AUTH)
3. Cognito retorna  accessToken + refreshToken
4. Cliente incluye el accessToken en cada request:
       Authorization: Bearer <accessToken>
5. CognitoJwtFilter intercepta el request:
   ├── Parsea el JWT con nimbus-jose-jwt
   ├── Extrae  cognito:groups  del payload
   ├── Convierte grupos → ROLE_ADMIN / ROLE_CUSTOMER
   └── Inyecta la autenticación en el SecurityContext de Spring
6. @PreAuthorize en cada endpoint valida el rol requerido
```

### Endpoints públicos (sin token)

```
POST  /auth/login
POST  /auth/register
POST  /auth/refresh
GET   /swagger-ui/index.html
```

### Control de acceso por rol

| Rol | Acceso |
|---|---|
| `ADMIN` | Todos los endpoints |
| `CUSTOMER` | Listar fondos, crear cliente, apertura, cancelación, historial |

---

## Notificaciones

Las notificaciones se envían a través de **AWS SNS** al topic:
```
arn:aws:sns:us-east-1:978430483844:fundModel-subscription-notifications
```

| Evento | Mensaje |
|---|---|
| Apertura | `"Te has suscrito exitosamente al fondo {nombre} por un monto de ${monto} COP"` |
| Cancelación | `"Has cancelado tu suscripción al fondo {nombre}. Se reintegraron ${monto} COP a tu cuenta."` |

El canal se elige por la preferencia del cliente en el momento de la transacción:
- `"email"` → se envía al correo registrado del cliente.
- `"sms"` → se envía al número de teléfono registrado del cliente.

---

## Pruebas Unitarias

| Clase | Capa | Escenarios cubiertos |
|---|---|---|
| `CustomerModelTest` | Domain Model | `debit` suficiente/insuficiente por cada fondo BTG, `credit` acumulativo, saldo en cero |
| `CustomerDomainServiceTest` | Domain Service | Creación con saldo inicial, email nulo/inválido/duplicado, teléfono duplicado, `debitBalance`, `creditBalance` |
| `FundServiceTest` | Domain Service | Crear fondo, buscar por ID, `NotFoundException`, listar los 5 fondos |
| `TransactionUseCaseTest` | Application | Apertura (APERTURA y RECAUDO), saldo insuficiente (mensaje BTG exacto), monto bajo mínimo, SMS vs email, cancelación exitosa, ya cancelada, historial vacío y con datos |

### Ejecutar pruebas

```bash
# Todas las pruebas
mvn test

# Una clase específica
mvn test -Dtest=TransactionUseCaseTest

# Con reporte de cobertura (Jacoco)
mvn verify
# Reporte en: target/site/jacoco/index.html
```

---

## Infraestructura AWS (Producción)

```
AWS — us-east-1
│
├── API Gateway
│   └── https://f5iui9xs33.execute-api.us-east-1.amazonaws.com/
│       └── ANY /{proxy+}  →  Lambda: btg-funds-api
│
├── Lambda
│   └── btg-funds-api
│       ├── Runtime : Java 17
│       ├── Handler : com.seti.btg.funds.infrastructure.lambda.LambdaHandler
│       └── Artifact: s3://btg-funds-lambda-artifacts/btg-funds.jar
│
├── DynamoDB
│   ├── Funds              — fondos de inversión
│   ├── Customers          — clientes y saldo disponible
│   ├── Transactions       — historial de transacciones
│   └── ConfigurationSoft  — parámetros configurables (ej: saldo inicial)
│
├── Cognito
│   ├── User Pool : us-east-1_6X0S6kZXp
│   ├── Client ID : mjb4l2j750r4jip45udo743oo
│   └── Grupos    : ADMIN, CUSTOMER
│
└── SNS
    └── Topic: fundModel-subscription-notifications
        ├── Protocolo EMAIL → correo del cliente
        └── Protocolo SMS   → teléfono del cliente
```

### Despliegue / actualización

```bash
# 1. Compilar y empaquetar
mvn clean package -DskipTests

# 2. Subir el artifact a S3
aws s3 cp target/btg-funds.jar \
    s3://btg-funds-lambda-artifacts/btg-funds.jar

# 3. Actualizar el código de la Lambda
aws lambda update-function-code \
    --function-name btg-funds-api \
    --s3-bucket btg-funds-lambda-artifacts \
    --s3-key btg-funds.jar

# 4. (Opcional) Con Terraform
cd terraform/
terraform init
terraform plan
terraform apply
```

---

## Decisiones de Arquitectura

### ¿Por qué Arquitectura Hexagonal?

El dominio (reglas de negocio de BTG) está completamente aislado de la infraestructura. Se puede cambiar DynamoDB por otro motor de base de datos, o AWS SNS por otro proveedor de notificaciones, sin modificar ni una línea de lógica de negocio. Además, facilita las pruebas unitarias puras con mocks, sin necesidad de levantar infraestructura real.

### ¿Por qué DynamoDB (NoSQL)?

El modelo de acceso es predecible: siempre por `userId` o `fundId`. DynamoDB escala automáticamente con la carga, tiene latencia de un dígito en milisegundos y se integra de forma nativa con AWS Lambda sin necesidad de gestionar connection pools ni VPCs.

### ¿Por qué AWS Lambda + API Gateway?

Arquitectura serverless: se paga solo por invocación, escala a cero en inactividad y elimina completamente la gestión de servidores. El `LambdaHandler` usa `SpringBootLambdaContainerHandler` para reutilizar el contexto de Spring entre invocaciones y reducir los cold starts.

### ¿Por qué AWS Cognito?

Delegación completa de la gestión de identidad: registro, login, refresh de tokens, grupos/roles y emisión de JWTs estándar. El `CognitoJwtFilter` extrae los grupos `cognito:groups` del token y los convierte en `ROLE_ADMIN` / `ROLE_CUSTOMER` para Spring Security, sin almacenar estado de sesión en el servidor.

### ¿Por qué existe el tipo RECAUDO?

Un cliente puede realizar múltiples aportes al mismo fondo. La primera transacción se registra como `APERTURA` (vinculación inicial); los aportes subsiguientes al mismo fondo se registran como `RECAUDO`, permitiendo distinguir en el historial entre la apertura y los aportes adicionales sin necesidad de consultas adicionales.
