# Wompi - Automatización de pruebas API (Nequi)

Pruebas de integración vía API del flujo de pago con **Nequi** en el sandbox de Wompi.

- **Repositorio:** [bermudezbcarmen/wompi-nequi-screenplay](https://github.com/bermudezbcarmen/wompi-nequi-screenplay/)
- **Lenguaje:** Java 21 (LTS)
- **Herramientas:** Maven, REST Assured, Cucumber (BDD) con Gherkin, JUnit 5, Jackson, AssertJ
- **Patrón de diseño:** Screenplay (ver `REVIEW.md` para la arquitectura, escenarios y decisiones técnicas)

## Requisitos

- JDK 21 (verifica con `java -version`)
- Maven 3.9 o superior (verifica con `mvn -version`)
- Credenciales del sandbox de Wompi (llaves pública, privada e integridad)

## Instalación y ejecución local

### 1. Clonar el repositorio

```bash
git clone https://github.com/bermudezbcarmen/wompi-nequi-screenplay.git
cd wompi-nequi-screenplay
```

### 2. Crear el archivo de variables de entorno

Windows (PowerShell o CMD):

```powershell
copy .env.example .env
```

macOS / Linux:

```bash
cp .env.example .env
```

Abre `.env` y reemplaza los valores de ejemplo por las llaves reales del sandbox y por los números de prueba de Nequi
(ver la documentación de Wompi: Métodos de pago > Nequi). Cada variable está descrita en `.env.example`.

> El archivo `.env` está en `.gitignore`. **Nunca subas llaves reales al repositorio.**

### 3. Ejecutar todas las pruebas

```bash
mvn clean test
```

Solo las pruebas unitarias del framework (sin red ni credenciales):

```bash
mvn test -Dtest='*UnitTest'
```

Solo los escenarios BDD contra el sandbox:

```bash
mvn clean test -Dtest='RunCucumberTest'
```

### 4. Ejecutar un subconjunto por etiqueta

```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@negativo"
mvn clean test -Dcucumber.filter.tags="@exitoso"
mvn clean test -Dcucumber.filter.tags="@autenticacion"
```

En PowerShell, si las comillas dan problemas, usa: `mvn clean test "-Dcucumber.filter.tags=@smoke"`.

### 5. Ver los reportes

Los reportes quedan en `target/cucumber-reports/`:

- `report.html` (ábrelo en el navegador)
- `report.json`

Las transacciones creadas exitosamente registran `transaction_id` en el log.

## Variables de entorno

| Variable | Descripción |
|----------|-------------|
| `WOMPI_BASE_URL` | URL base del sandbox |
| `WOMPI_PUBLIC_KEY` | Llave pública del comercio |
| `WOMPI_PRIVATE_KEY` | Llave privada del comercio |
| `WOMPI_INTEGRITY_KEY` | Llave de integridad (firma SHA-256) |
| `WOMPI_EVENTS_KEY` | Llave de eventos (webhooks); documentada, aún sin uso |
| `NEQUI_PHONE_APPROVED` | Número de prueba que aprueba la transacción |
| `NEQUI_PHONE_DECLINED` | Número de prueba que rechaza la transacción |
| `POLL_TIMEOUT_SECONDS` | Tiempo máximo de espera de un estado final (por defecto 60) |
| `POLL_INTERVAL_SECONDS` | Intervalo entre consultas (por defecto 3) |
| `HTTP_LOG` | `true` imprime cada petición HTTP (la cabecera `Authorization` se enmascara). Por defecto `false` |

Las variables también pueden definirse como variables de entorno del sistema; tienen prioridad sobre `.env`.

## Estructura

```
src/test/
├── java/com/wompi/automation/
│   ├── abilities/   # ApiClient (configura REST Assured: URL, JSON, timeouts, log enmascarado)
│   ├── actors/      # Actor, Cast, Task, Question, MemoryKey (memoria tipada), ActorMemory
│   ├── tasks/       # GetAcceptanceToken, CreateNequiTransaction, QueryTransaction
│   ├── interactions/ # GetRequest, PostRequest (envío HTTP)
│   ├── questions/   # ResponseCode, TransactionStatus, TransactionDetails, SubmittedRequest,
│   │                # AcceptanceTokenQuestion, LastResponse, ErrorType, ErrorReason,
│   │                # ValidationMessages
│   ├── models/      # Request / response (Jackson)
│   ├── utils/       # IntegritySignature, ReferenceGenerator, Polling, Json
│   ├── config/      # EnvConfig
│   ├── testdata/    # TransactionTestData, TestDataLoader, TransactionRequestFactory
│   ├── steps/
│   │   ├── AcceptanceTokenSteps.java
│   │   ├── NequiTransactionSteps.java
│   │   ├── TransactionQuerySteps.java
│   │   └── CommonValidationSteps.java
│   ├── hooks/       # Before / After
│   ├── runner/      # RunCucumberTest
│   └── unit/        # Pruebas unitarias del framework (*UnitTest, sin red)
└── resources/
    ├── features/    # Escenarios en Gherkin
    └── testdata/    # Datasets JSON (nequi_transacciones.json)
```

Los step definitions se organizan por responsabilidad:

- `AcceptanceTokenSteps`: obtiene el token de aceptación y valida los casos relacionados con su uso.
- `NequiTransactionSteps`: crea transacciones Nequi y compara la respuesta con la solicitud.
- `TransactionQuerySteps`: consulta transacciones y verifica su estado.
- `CommonValidationSteps`: valida códigos HTTP y errores compartidos por distintos escenarios.

## Datos de prueba

Los valores de cada caso (monto, moneda, correo, etc.) están en `src/test/resources/testdata/nequi_transacciones.json`.
Cada dataset declara solo lo que cambia respecto a `base`. Para agregar un caso, añade una entrada al JSON y úsala en un
`.feature`: `Cuando el comercio crea una transacción Nequi con los datos "mi_dataset"`.
Los resultados esperados quedan en el `.feature`. Las llaves y los números de prueba de Nequi no van en el dataset: están en `.env`.

## Integración continua

`.github/workflows/api-tests.yml` ejecuta primero las pruebas unitarias y luego los escenarios contra el sandbox,
y publica el reporte de Cucumber como artefacto. El job de integración usa el Environment `Wompi Sandbox`.
En GitHub, configúralo en **Settings > Environments > Wompi Sandbox**:

- **Environment secrets:** `WOMPI_PUBLIC_KEY`, `WOMPI_PRIVATE_KEY`, `WOMPI_INTEGRITY_KEY`, `WOMPI_EVENTS_KEY`
- **Environment variables:** `WOMPI_BASE_URL`, `NEQUI_PHONE_APPROVED`, `NEQUI_PHONE_DECLINED`
