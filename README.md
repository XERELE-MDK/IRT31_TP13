# IRT31_TP13

Lab 13 — AOP (Aspect-Oriented Programming) with Spring Boot 4, `spring-boot-starter-aspectj`, JDK 25.

- `@Before`, `@AfterReturning`, `@AfterThrowing`, `@After`, `@Around` on `AccountDAO`, `MembershipDAO` and `TrafficFortuneService`.
- Named and combined pointcuts, externalized in `TestAopExpressions`, aspects ordered with `@Order`.
- One logging aspect across the 3 layers of an Employee CRUD app (controller, service, dao).

## Run

Console demo (exercises 5.1 to 5.9 and 5.11, no database needed):

```bash
mvn spring-boot:run
```

`@Around` variants (exercise 5.9):

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--aop.fortune.mode=RETHROW
mvn spring-boot:run -Dspring-boot.run.arguments=--aop.fortune.mode=SHORT_CIRCUIT
```

Wildcard expressions (a) to (g) of exercise 5.2:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=wildcards
```

Employee CRUD (exercise 5.10, MariaDB/MySQL): run `sql/employee-directory.sql`, then

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=crud
```

and open http://localhost:8080/employees/list. The aspect logs appear in the console.

## Files

- `RESPONSES.MD`: matching table (5.2), exercise 5.11 and answers to the questions (French).
- `LOGS.md`: annotated console output for each exercise (French).
