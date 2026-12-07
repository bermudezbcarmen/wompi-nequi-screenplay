# REVIEW - Framework de automatización API Wompi (Nequi)

Documento técnico de revisión de la prueba **Reto de Automatización - Wompi**.

- **Autora:** Carmen Eduvina Bermúdez Bedoya
- **Repositorio:** [bermudezbcarmen/wompi-nequi-screenplay](https://github.com/bermudezbcarmen/wompi-nequi-screenplay/)
- **Alcance:** pruebas de integración vía API del flujo de pago con **Nequi** en el ambiente sandbox de Wompi
- **Stack:** Java 21 (LTS), Maven, REST Assured, Cucumber (BDD) con Gherkin, JUnit 5, Jackson, AssertJ
- **Patrón de diseño:** Screenplay

---

## 1. Resumen

El framework automatiza la creación y consulta de transacciones Nequi contra el sandbox de Wompi. Cubre el flujo exitoso (aprobada), el rechazo y escenarios negativos de validación, autenticación y recursos inexistentes. Los escenarios están escritos en Gherkin (BDD) y el framework sigue el patrón **Screenplay**: un actor con la habilidad de consumir la API ejecuta tareas y se le hacen preguntas sobre los resultados. Esto separa el negocio (escenarios) de los detalles técnicos (HTTP, firma, esperas).

## 2. Arquitectura

### 2.1 Capas

```
┌─────────────────────────────────────────────────────────────┐
│  Features (Gherkin)            src/test/resources/features  │  Qué se prueba, en lenguaje de negocio
├─────────────────────────────────────────────────────────────┤
│  Step definitions + Hooks      steps/, hooks/               │  Steps por token, transacción,
│                                                             │  consultas y validaciones comunes
├─────────────────────────────────────────────────────────────┤
│  Actor y Cast                  actors/                      │  Quién actúa y qué recuerda (token, id)
├─────────────────────────────────────────────────────────────┤
│  Tasks (qué hace el actor)     tasks/                       │  GetAcceptanceToken,
│                                                             │  CreateNequiTransaction,
│                                                             │  QueryTransaction
├─────────────────────────────────────────────────────────────┤
│  Interactions (cómo lo hace)   interactions/                │  GetRequest, PostRequest
├─────────────────────────────────────────────────────────────┤
│  Questions (qué se verifica)   questions/                   │  ResponseCode, TransactionStatus,
│                                                             │  ErrorType, ErrorReason, ValidationMessages
├─────────────────────────────────────────────────────────────┤
│  Abilities                     abilities/                   │  ApiClient (configura REST Assured)
├─────────────────────────────────────────────────────────────┤
│  Modelos (Jackson)             models/                      │  Request / Response tipados
├─────────────────────────────────────────────────────────────┤
│  Utilidades                    utils/                       │  IntegritySignature, Polling, ReferenceGenerator
├─────────────────────────────────────────────────────────────┤
│  Datos de prueba               testdata/                    │  Datasets JSON + TransactionRequestFactory
├─────────────────────────────────────────────────────────────┤
│  Configuración                 config/EnvConfig             │  Variables de entorno (secretos)
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                  API Wompi (sandbox, HTTPS)
```

### 2.2 Estructura del proyecto

```
repositorio/
├── README.md
├── REVIEW.md
├── .env.example
├── .gitignore
├── pom.xml
└── src/
    └── test/
        ├── java/com/wompi/automation/
        │   ├── abilities/     # Ability, ApiClient
        │   ├── actors/        # Actor, Cast, Task, Question, MemoryKey (memoria tipada), ActorMemory
        │   ├── tasks/         # GetAcceptanceToken, CreateNequiTransaction, QueryTransaction
        │   ├── interactions/  # Interaction, GetRequest, PostRequest
        │   ├── questions/     # ResponseCode, TransactionStatus, TransactionDetails, SubmittedRequest,
        │   │                  # AcceptanceTokenQuestion, ErrorType, ErrorReason, ValidationMessages
        │   ├── models/        # TransactionRequest, TransactionResponse, MerchantResponse
        │   ├── utils/         # IntegritySignature, ReferenceGenerator, Polling, Json
        │   ├── config/        # EnvConfig
        │   ├── testdata/      # TransactionTestData, TestDataLoader, TransactionRequestFactory
        │   ├── steps/         # AcceptanceTokenSteps, NequiTransactionSteps,
        │   │                  # TransactionQuerySteps, CommonValidationSteps
        │   ├── hooks/         # Hooks
        │   ├── runner/        # RunCucumberTest (Cucumber + JUnit 5)
        │   └── unit/          # Pruebas unitarias del framework (*UnitTest, sin red)
        └── resources/
            ├── junit-platform.properties
            ├── testdata/
            │   └── nequi_transacciones.json   # datasets de las transacciones
            └── features/
                ├── token_aceptacion.feature
                ├── transacciones_nequi_exitosas.feature
                └── transacciones_nequi_negativas.feature
```

La capa `steps` se divide por responsabilidad: `AcceptanceTokenSteps` cubre el token de aceptación;
`NequiTransactionSteps`, la creación de transacciones y la comparación de sus datos;
`TransactionQuerySteps`, las consultas y estados; y `CommonValidationSteps`, las respuestas HTTP y
los errores compartidos.

### 2.3 Flujo de la prueba principal

1. **Obtener el token de aceptación:** consulta del comercio con la llave pública. El `acceptance_token` es obligatorio al crear una transacción.
2. **Generar la referencia y la firma de integridad:** SHA-256 sobre referencia, monto en centavos, moneda y llave de integridad.
3. **Crear la transacción Nequi** con la llave privada. Estado inicial esperado: `PENDING`.
4. **Consultar la transacción con polling** (intervalo y tiempo máximo configurables) hasta un estado final: `APPROVED` o `DECLINED`.

## 3. Patrón de diseño y justificación

### Patrón elegido: Screenplay

Screenplay modela la prueba desde el punto de vista de quien actúa, no desde las clases técnicas. Sus piezas en este framework:

- **Actor:** el comercio que paga con Nequi. Tiene un nombre, recuerda datos entre pasos (token de aceptación, id de transacción, última respuesta) y puede tener habilidades.
- **Ability (habilidad):** `ApiClient` le da al actor la capacidad de hablar con la API. Encapsula la configuración de REST Assured (URL base, formato JSON, cabecera Bearer); no envía peticiones por sí sola.
- **Task (tarea):** acciones de negocio que el actor realiza, por ejemplo `GetAcceptanceToken`, `CreateNequiTransaction` y `QueryTransaction`. Una tarea no hace HTTP: arma los datos (a partir de un dataset y del `.env`) y los entrega a una interacción.
- **Interaction (interacción):** acciones de bajo nivel y reutilizables que usan una habilidad: `GetRequest` y `PostRequest` envían la petición con `ApiClient` y dejan la respuesta en la memoria del actor. Es la capa que separa "qué hace el negocio" de "cómo se envía la petición".
- **Question (pregunta):** consultas sobre lo ocurrido, por ejemplo `ResponseCode`, `TransactionStatus`, `ErrorType` y `ValidationMessages`. Los steps solo hablan con el actor a través de preguntas: no importan REST Assured ni leen JSON. Las verificaciones usan AssertJ.

### Por qué este patrón

- **Legibilidad:** los features y los steps se leen como una historia (el actor intenta crear una transacción y verifica el estado).
- **Reutilización:** las tareas y las preguntas se combinan en distintos escenarios sin duplicar código. Un negativo es el flujo feliz con una variación.
- **Mantenimiento:** un cambio en un endpoint, header o formato se corrige en una sola clase.
- **Responsabilidad única:** cada clase hace una sola cosa (una tarea, una pregunta, una habilidad), lo que facilita revisar y extender.

### Alternativas consideradas

- **Service Object + Builder:** es más corto de escribir, pero concentra la lógica en clases de servicio y mezcla "qué se hace" con "cómo se llama a la API". Screenplay lo separa mejor.
- **Llamadas HTTP directas en los steps:** más rápido de escribir, pero duplica código y mezcla el negocio con detalles técnicos.

### Contrapartida

Screenplay introduce más clases que un enfoque simple. Para un solo recurso de API es más estructura de la estrictamente necesaria, y se aceptó a cambio de claridad y de poder crecer a otros métodos de pago.

## 4. Escenarios de prueba

> **Nota:** los códigos HTTP y detalles de error de esta tabla corresponden a las aserciones de los features. La ejecución de integración requiere credenciales y datos válidos del sandbox. La columna *Automatizado* indica si el escenario está implementado en el código.

### 4.1 Escenarios exitosos

| ID | Escenario | Resultado esperado | Automatizado |
|----|-----------|--------------------|--------------|
| E1 | Transacción Nequi aprobada | 201; estado inicial `PENDING`; después de consultar, estado final `APPROVED` | Sí |
| E2 | La respuesta de la transacción coincide con la solicitud | 201; la respuesta incluye id y referencia, monto y moneda coinciden con la solicitud | Sí |
| E3 | Consultar una transacción creada por su id | 200; la respuesta incluye id y referencia, monto y moneda coinciden con la solicitud | Sí |
| E4 | Obtener el token de aceptación con la llave pública | 200 y `acceptance_token` no vacío | Sí |

### 4.2 Escenarios alternos y negativos

| ID | Escenario | Resultado esperado | Automatizado |
|----|-----------|--------------------|--------------|
| A1 | Crear una transacción Nequi con el número de prueba que rechaza y consultarla | Estado final `DECLINED` | Sí |
| A2 | Firma de integridad inválida | 422; `signature`: “La firma es inválida” | Sí |
| A3 | Solicitud sin `acceptance_token` | 422; `acceptance_token`: “No está presente” | Sí |
| A4 | Monto en cero | 422; `valid_amount_in_cents`: “El monto mínimo de una transacción es $1,500 exceptuando impuestos” | Sí |
| A5 | Monto negativo | 422; `amount_in_cents`: “Debe ser mayor o igual a 0”; “Debe ser menor o igual a 100000000000000” | Sí |
| A6 | Monto con decimales | 422; `amount_in_cents`: “Debe ser tipo integer”; “Debe ser mayor o igual a 0”; “Debe ser menor o igual a 100000000000000” | Sí |
| A7 | Moneda inválida | 422; `currency`: “Debe ser uno de estos: COP” | Sí |
| A8 | Correo del cliente con formato inválido | 422; `customer_email`: “Email inválido” | Sí |
| A9 | Número de celular con formato inválido | 422; `payment_method.messages.phone_number`: “El tamaño no puede ser menor que 10”; “El tamaño no puede ser mayor que 10” | Sí |
| A10 | Petición sin autenticación | 401; `INVALID_ACCESS_TOKEN`; razón: “Se esperaba una llave pública o privada pero no se recibió ninguna” | Sí |
| A11 | Llave privada incorrecta | 401; `INVALID_ACCESS_TOKEN`; razón: “La llave proporcionada no corresponde a este ambiente, se recibió: claveincorrecta” | Sí |
| A12 | Consultar una transacción inexistente | 404; `NOT_FOUND_ERROR`: “La entidad solicitada no existe” | Sí |
| A13 | Crear dos transacciones con la misma referencia | 422; `reference`: “La referencia ya ha sido usada” | Sí |
| A14 | Solicitud con token de aceptación que ya fue usado | Primera solicitud 201; al reutilizar el token, 422; `acceptance_token`: “El token de aceptación ya fue usado” | Sí |

Los escenarios están en `src/test/resources/features/`:

- `token_aceptacion.feature`: E4
- `transacciones_nequi_exitosas.feature`: E1, E2, E3 y A1
- `transacciones_nequi_negativas.feature`: A2 a A14 (A4, A5 y A6 son un *Esquema del escenario* con tres ejemplos de monto)

Etiquetas: `@smoke`, `@exitoso`, `@alterno`, `@negativo` y `@autenticacion`. La referencia duplicada (A13) ya valida el código 422 y el mensaje de `reference`; no está marcada como pendiente.

## 5. Decisiones técnicas

| Decisión | Motivo |
|----------|--------|
| **Java 21 (LTS)** | Requisito de la prueba: versión LTS de Java. Se configura con `maven.compiler.release=21`. |
| **Maven** | Gestión de dependencias y ejecución estándar. |
| **Cucumber con Gherkin** | Requisito de BDD. Los escenarios en Gherkin sirven como documentación ejecutable y los entiende también quien no programa. |
| **JUnit 5** | Motor de ejecución de las pruebas (JUnit Platform) mediante el runner de Cucumber. |
| **REST Assured** | Cliente HTTP con sintaxis fluida, encapsulado dentro de la habilidad `ApiClient`. |
| **Jackson** | Serialización de las peticiones y deserialización de las respuestas hacia modelos tipados. |
| **AssertJ** | Aserciones legibles y con mensajes de error claros, usadas en las preguntas y en los steps. |
| **Screenplay implementado en el propio proyecto** | Se evita una dependencia adicional y se muestra el diseño de cada pieza (actor, habilidad, tarea, interacción, pregunta). |
| **Capa de interacciones (`GetRequest`, `PostRequest`)** | Las tareas no llaman directo a REST Assured. Todo el envío HTTP está en dos clases pequeñas: un cambio de cabeceras, logging o reintentos se hace en un solo lugar y las tareas se leen como lógica de negocio. |
| **Datos de prueba en datasets JSON** | Los valores de cada caso (monto, moneda, correo, celular, firma inválida, etc.) viven en `src/test/resources/testdata/nequi_transacciones.json`, no en el código. Cada dataset declara solo lo que cambia respecto a `base`, así un negativo es la variación de un dato. Un error de tipeo en el JSON falla de inmediato (lectura estricta). Los resultados esperados se mantienen en los `.feature` para que el escenario se lea completo. |
| **Separación datos / secretos / comportamiento** | Datasets: valores de negocio no secretos. `.env`: llaves y números de prueba. Tareas: solo la lógica de cómo crear y consultar. Las constantes del protocolo (por ejemplo, el tipo de método de pago `NEQUI`) se mantienen en el código. |
| **Estado del actor en lugar de variables estáticas** | El actor recuerda el token de aceptación, el id de la transacción y la última respuesta. Se crea un actor por escenario, así las pruebas no comparten estado. |
| **Memoria del actor con claves tipadas (`MemoryKey<T>`)** | Guardar o leer un valor con el tipo equivocado falla al compilar, y `recordadoObligatorio` da un mensaje claro si un paso previo no guardó el dato. |
| **Steps sin REST Assured; errores como `Question`** | `ErrorType`, `ErrorReason` y `ValidationMessages` concentran la lectura del cuerpo de error. Si la API cambia la forma del error, se corrige en una clase y no en cada step. |
| **`TransactionRequestFactory`** | La tarea `CreateNequiTransaction` solo orquesta; armar el cuerpo (celular desde `.env`, firma, validación de la llave de integridad) vive en una fábrica. |
| **Timeouts HTTP y log enmascarado** | `ApiClient` define tiempos de conexión y lectura para que un sandbox lento no cuelgue la ejecución. Con `HTTP_LOG=true` se imprimen las peticiones sin la cabecera `Authorization`. |
| **Timeout de polling como fallo explícito** | Si la transacción sigue en `PENDING` al vencer el límite, la prueba falla con el id, el tiempo y el número de consultas, en lugar de un assert genérico sobre el estado. |
| **Pruebas unitarias del framework (`*UnitTest`)** | Firma, polling, memoria del actor y carga de datasets se verifican sin red ni credenciales (`mvn test -Dtest='*UnitTest'`). |
| **CI con GitHub Actions** | `.github/workflows/api-tests.yml`: job unitario y job de integración con llaves como *secrets*; publica el reporte de Cucumber. |
| **Variables de entorno** | `EnvConfig` lee primero las variables del sistema y, si no existen, un archivo `.env` local. Las llaves nunca se versionan: `.env` está en `.gitignore` y se documenta `.env.example`. |
| **Polling con tiempo máximo (utilidad propia)** | Una transacción Nequi no se aprueba al instante. Evita esperas fijas, que hacen las pruebas lentas e inestables. Intervalo y tiempo máximo son configurables. |
| **Referencia única por ejecución** | `ReferenceGenerator` combina marca de tiempo y valor aleatorio. Evita colisiones entre corridas, porque la referencia debe ser única. |
| **Firma en una utilidad aislada** | `IntegritySignature` calcula SHA-256 con `MessageDigest`. Es fácil de verificar contra la documentación. |
| **Negativos como variaciones de un caso válido** | Cada dataset negativo cambia un solo dato respecto a `base`, así el resultado se atribuye a esa causa. |
| **Etiquetas de Cucumber (`@smoke`, `@exitoso`, `@alterno`, `@negativo`, `@autenticacion`)** | Permiten ejecutar subconjuntos de las pruebas. |
| **Reporte HTML/JSON de Cucumber** | Evidencia de ejecución sin herramientas adicionales. |
| **Método de pago Nequi** | Flujo asíncrono simple, con casos de prueba claros para aprobación y rechazo. |

### Limitaciones y mejoras futuras

- La ejecución completa depende de la disponibilidad del sandbox y de credenciales y teléfonos de prueba válidos. Si Wompi cambia sus respuestas, deben actualizarse las aserciones correspondientes en los features.
- Añadir validación de esquema JSON de las respuestas con un archivo de esquema versionado.
- Validar el pipeline de CI (`.github/workflows/api-tests.yml`) con los *secrets* y variables reales del repositorio.
- Cubrir los webhooks de eventos (llave de eventos) y la validación de su firma.
- Añadir otros métodos de pago (por ejemplo PSE) reutilizando actor, habilidad y preguntas.
- Ejecución en paralelo y más datasets (por ejemplo, otros montos y métodos de pago) reutilizando el cargador de datos.

## 6. Instrucciones para ejecutar localmente

### Requisitos

- Java 21 (JDK)
- Maven 3.9 o superior
- Credenciales del sandbox de Wompi

### Pasos

```bash
# 1. Clonar el repositorio
git clone https://github.com/bermudezbcarmen/wompi-nequi-screenplay.git
cd wompi-nequi-screenplay

# 2. Verificar las versiones
java -version
mvn -version

# 3. Crear el archivo de variables de entorno
cp .env.example .env
# Editar .env y completar las llaves del sandbox (ver .env.example)

# 4. Ejecutar todas las pruebas
mvn clean test

# 5. Ejecutar solo un subconjunto por etiqueta
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@negativo"
```

### Variables de entorno

Todas están documentadas con su descripción en `.env.example`:

| Variable | Descripción |
|----------|-------------|
| `WOMPI_BASE_URL` | URL base del ambiente sandbox |
| `WOMPI_PUBLIC_KEY` | Llave pública del comercio (sandbox) |
| `WOMPI_PRIVATE_KEY` | Llave privada del comercio (sandbox) |
| `WOMPI_INTEGRITY_KEY` | Llave de integridad para la firma SHA-256 |
| `WOMPI_EVENTS_KEY` | Llave de eventos (webhooks) |
| `NEQUI_PHONE_APPROVED` | Número de prueba de Nequi que aprueba la transacción |
| `NEQUI_PHONE_DECLINED` | Número de prueba de Nequi que rechaza la transacción |
| `POLL_TIMEOUT_SECONDS` | Tiempo máximo de espera del estado final |
| `POLL_INTERVAL_SECONDS` | Intervalo entre consultas del polling |

### Resultados

Los reportes quedan en `target/cucumber-reports/` (HTML y JSON).

> **Seguridad:** no se incluyen llaves reales en el código ni en archivos versionados.

## 7. Uso de Inteligencia Artificial

### Herramientas utilizadas

- **Claude (Anthropic):** planeación de la prueba, diseño de escenarios, colección de Postman para explorar la API, borradores de código y de documentación.

### Cómo las aproveché

- **Planeación:** definir la arquitectura, el patrón de diseño y la lista de escenarios antes de escribir código.
- **Exploración de la API:** generar una colección de Postman con el flujo exitoso y los negativos, para entender las respuestas reales antes de pasar a Java.
- **Aceleración del código:** borradores de las tareas, preguntas, habilidad, la firma y los steps.
- **Documentación:** borradores de este documento y del README.

### Criterio propio: cómo revisé, ajusté y validé lo generado

- **Verificación contra la documentación oficial:** los endpoints, el orden de la firma, el cuerpo de `payment_method` y los números de prueba generados por la IA se contrastaron con `docs.wompi.co`, porque la IA no tenía acceso a la documentación oficial.
- **Validación en Postman:** el flujo se probó contra el sandbox antes de automatizarlo. Un error 401 inicial se debió a que las variables del entorno estaban vacías, no a un fallo del flujo.
- **Ejecución real:** todo el código generado se ejecutó contra el sandbox y se ajustó a las respuestas observadas.
- **Actualizaciones concretas de la implementación:**
  - Las pruebas negativas validan códigos HTTP y mensajes específicos para validación, autenticación, recursos inexistentes y referencias duplicadas.
  - El caso de referencia duplicada obtiene un token de aceptación nuevo antes de la segunda solicitud.
  - Las respuestas exitosas de creación registran `transaction_id` en el log.
  - Los datos de entrada de los escenarios se externalizaron a un dataset JSON (`nequi_transacciones.json`) y se eliminaron los valores quemados de `CreateNequiTransaction`.
  - Se agregó la capa de interacciones (`GetRequest`, `PostRequest`): las tareas dejaron de llamar directamente a la habilidad `ApiClient`.
- **Seguridad:** revisé que ninguna llave quedara en el código, en `.env.example` ni en el historial de commits.
- **Ronda de mejoras (revisión posterior):** usé Claude para revisar el repositorio contra el enunciado y proponer refactors (memoria tipada, preguntas de error, fábrica de la solicitud, timeout de polling, pruebas unitarias y CI). Los cambios son estructurales: no se modificaron los resultados esperados de los escenarios. Hay que volver a ejecutar `mvn clean test` contra el sandbox para validarlos.
