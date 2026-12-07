# ms-personas

Microservicio del reto técnico AWS de Pragma. La HU01 permite guardar una persona y consultarla por su número de identificación. Cada registro contiene el número de identificación, el nombre y el correo electrónico.

## Tecnologías

- Java 21, Spring Boot 3.5.16 y Gradle Wrapper 8.14.8.
- Spring MVC y Jakarta Bean Validation para HTTP y validación.
- MapStruct 1.6.3 para el mapeo entre DTO y dominio.
- JUnit 5, Mockito y JaCoCo para pruebas y cobertura.
- SonarQube for IDE (antes SonarLint) para análisis estático local.

## Arquitectura

El proyecto conserva las capas del arquetipo hexagonal bajo `com.pragma.powerup`.

- `domain` contiene `Person`, los puertos de entrada y salida, `PersonUseCase` y las excepciones de negocio. Usa únicamente tipos de Java.
- `application` contiene los DTO, sus validaciones, el mapper y el handler que invoca el puerto de entrada.
- `infrastructure` contiene el controlador REST, el manejo global de errores, la configuración de beans y el adaptador de persistencia.

El adaptador usa un `ConcurrentHashMap` con la identificación como clave. La inserción con `putIfAbsent` es atómica. Los datos se pierden al reiniciar el proceso. En la HU02, un adaptador JPA para Amazon RDS podrá implementar `IPersonPersistencePort` y reemplazar el bean en memoria. La restricción de unicidad de la base de datos deberá conservar el comportamiento de la inserción concurrente.

## Ejecución local

Instala un JDK 21 y configura `JAVA_HOME` para apuntar al JDK. Desde la raíz del proyecto, ejecuta el Wrapper incluido.

```bash
./gradlew bootRun
```

En Windows, usa `.\gradlew.bat bootRun`. La API escucha en el puerto `8081`.

## API

### Guardar una persona

```bash
curl -i http://localhost:8081/persons \
  -H 'Content-Type: application/json' \
  -d '{"identificationNumber":"001234567890","name":"Juan Perez","email":"juan@example.com"}'
```

Devuelve `201 Created` con cuerpo vacío. Envía la identificación como cadena para preservar los ceros iniciales.

### Consultar una persona

```bash
curl -i http://localhost:8081/persons/001234567890
```

Devuelve `200 OK` con el registro.

```json
{
  "identificationNumber": "001234567890",
  "name": "Juan Perez",
  "email": "juan@example.com"
}
```

| Estado | Cuándo se devuelve | Cuerpo |
| --- | --- | --- |
| `400 Bad Request` | Faltan campos obligatorios, hay campos en blanco, el correo es inválido o el JSON no se puede leer | `{"message":"Invalid request data"}` |
| `404 Not Found` | La identificación consultada no existe | `{"message":"Person not found"}` |
| `409 Conflict` | La identificación ya está registrada | `{"message":"Identification number already exists"}` |
| `500 Internal Server Error` | Se produce un error inesperado | `{"message":"Unexpected server error"}` |

## Pruebas y cobertura

```bash
./gradlew clean build jacocoTestReport
```

En Windows, usa `.\gradlew.bat clean build jacocoTestReport`. El [informe de pruebas](build/reports/tests/test/index.html) y los informes JaCoCo [HTML](build/reports/jacoco/test/html/index.html) y [XML](build/reports/jacoco/test/jacocoTestReport.xml) se generan bajo `build/reports`.

## SonarQube for IDE en IntelliJ IDEA

1. Abre la raíz como proyecto Gradle, configura el SDK y el JVM de Gradle con Java 21 y sincroniza el proyecto.
2. En **Settings → Plugins → Marketplace**, instala **SonarQube for IDE** y reinicia IntelliJ IDEA si el IDE lo solicita.
3. Haz clic derecho en la raíz del proyecto y selecciona **SonarQube for IDE → Analyze with SonarQube for IDE**. Usa el modo local del plugin.
4. Revisa los hallazgos en la pestaña **Report** de la ventana **SonarQube for IDE**.

El análisis del plugin está pendiente de ejecución en IntelliJ IDEA. Consulta la [guía de análisis de SonarSource](https://docs.sonarsource.com/sonarqube-for-intellij/getting-started/running-an-analysis).
