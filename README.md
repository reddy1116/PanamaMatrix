# PanamaMatrix

PanamaMatrix is a Spring Boot and Vaadin option-pricing dashboard. It calculates European option values using analytic, binomial, Monte Carlo, and experimental machine-learning pricing engines, persists each valuation, and shows position and valuation summaries.

## Requirements

- Java 21 or newer
- Maven (the Maven Wrapper is included)

## Run

```powershell
$env:JAVA_HOME="C:\Path\To\JDK-21"
.\mvnw.cmd spring-boot:run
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
