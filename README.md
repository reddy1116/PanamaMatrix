# PanamaMatrix

PanamaMatrix is a Spring Boot and Vaadin option-pricing dashboard. It calculates European option values using analytic, binomial, Monte Carlo, and experimental machine-learning pricing engines, persists each valuation, and shows position and valuation summaries.

## Requirements

- Java 25
- Maven (the Maven Wrapper is included)

## Run

```powershell
$env:JAVA_HOME="C:\Path\To\JDK-25"
.\mvnw.cmd spring-boot:run
```

Run with the Generational ZGC implementation:

```powershell
$env:JAVA_HOME="C:\Path\To\JDK-25"
.\mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-XX:+UseZGC -XX:+ZGenerational --enable-preview --add-modules=jdk.incubator.vector --enable-native-access=ALL-UNNAMED"
```

Run the native-math benchmark CLI:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--benchmark --iterations=1000000"
```

The application starts with an in-memory H2 database and is available at `http://localhost:8080`.

## MySQL

Set the following environment variables to use MySQL instead of H2:

```powershell
$env:DB_URL="jdbc:mysql://127.0.0.1:3306/panamamatrix?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="<your-password>"
$env:DB_DRIVER="com.mysql.cj.jdbc.Driver"
```

## Test

```powershell
.\mvnw.cmd test
```
