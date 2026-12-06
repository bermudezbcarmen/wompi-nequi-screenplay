# Wompi Nequi API Automation

Framework Maven inicial para pruebas API de Wompi Colombia usando Java, REST Assured,
Cucumber BDD, JUnit 5 y una arquitectura basada en el patrón Screenplay.

## Requisitos

- Java 25 LTS
- Maven 3.9 o superior
- Git
- Acceso opcional a un entorno Sandbox de Wompi

## Configuración

1. Clona el repositorio y entra a su directorio.
2. Instala Java 25 y Maven.
3. Verifica las herramientas:

```powershell
java -version
mvn -version
```

4. Copia el ejemplo de variables:

```powershell
Copy-Item .env.example .env
```


## Ejecución

Compilar:

```powershell
mvn clean compile
```

Ejecutar todas las pruebas y generar reportes:

```powershell
mvn test
```

Ejecutar por etiqueta Cucumber:

```powershell
mvn test "-Dcucumber.filter.tags=@smoke"
```

Los reportes HTML y JSON se generan en `target/cucumber-reports/`.

## Arquitectura

```text
com.wompi
├── abilities       # Configuración y capacidad HTTP del actor
├── actors          # Actores y construcción de su estado
├── interactions    # Operaciones técnicas REST Assured
├── tasks           # Acciones futuras de alto nivel
├── questions       # Extracción de datos desde el estado/respuesta
├── models
│   ├── request     # DTOs futuros de solicitud
│   └── response    # DTOs futuros de respuesta
├── config          # Configuración tipada y variables de entorno
└── utils           # Utilidades pequeñas y redacción segura
```

Los Step Definitions traducen Gherkin a acciones; no contienen lógica HTTP.
Los Hooks mantienen el actor en `ThreadLocal`, aislado por escenario.

## Reportes y seguridad

- Cucumber genera HTML y JSON.
- `.env` está excluido de Git.
- Las llaves no tienen valores predeterminados.
- El logging de depuración debe redactar autorización y secretos antes de registrarse.
- Las transacciones reales no están incluidas en esta fase.
