# Spring Example – Authors & Messages REST API

A small Spring Boot REST API for **authors** and their **messages**, used as a teaching example. It shows a layered architecture (controller → service → repository), DTOs, MapStruct mapping, validation, and RFC 9457 `ProblemDetail` error responses, backed by PostgreSQL.

## Requirements

- Java 27 (see `java.version` in `pom.xml`)
- PostgreSQL running on `localhost:5432` with a database named `lesdemo1`
  (user `postgres`, password `postgres`)
- IntelliJ IDEA (preferred IDE to run the project)
- No separate Maven install needed; the project includes the Maven wrapper (`./mvnw`), which you can also use from the command line.

## Getting started

1. Start PostgreSQL and create the database. With Docker:

   ```sh
   docker run --name lesdemo1-db -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=lesdemo1 -p 5432:5432 -d postgres
   ```

2. Run the application with the `dev` profile:

   ```sh
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

   The `dev` profile (`src/main/resources/application-dev.yml`) configures the local database connection, recreates the schema on every start (`ddl-auto: create-drop`), and activates `DataSeeder`, which fills the database with 10 fake authors and 30 messages.

   `data-seeder.author-probability` (default `0.8`) determines the fraction of authors eligible to receive messages. The subset is the first authors in generation order, with its size rounded to the nearest whole number. It must be between `0` and `1`, and must select at least one author when messages are generated.

### Running with the `dev` profile in IntelliJ IDEA

1. Open the project (File → Open → select `pom.xml`) and let Maven import finish.
2. Open `Demoles1Application` and click the green ▶ next to `main`, then choose **Modify Run Configuration…** (or Run → Edit Configurations…).
3. Under **Modify options**, enable **Active profiles**, then enter `dev` in the new **Active profiles** field.
   (Alternative: add `-Dspring.profiles.active=dev` under **VM options**, or `spring.profiles.active=dev` under **Environment variables**.)
4. Click **OK** and run (▶) or debug (🐞) the configuration.

> Note: JetBrains Rider does not support Java/Spring Boot projects. Use IntelliJ IDEA (the Community edition is enough to run this project; it is also what the `.idea` folder in this repo comes from).


3. The API is now available at <http://localhost:8080>.

Without the `dev` profile no datasource is configured, so the app will not start.



## Try it out

Ready-made requests are in `src/test/AuthorController.http` and `src/test/MessageConroller.http` (run them from IntelliJ). Or use curl:

```sh
curl http://localhost:8080/api/authors/1
curl http://localhost:8080/api/authors/includeMessages
```

### Endpoints

| Resource | Endpoints |
|----------|-----------|
| `/api/authors` | `GET /includeMessages`, `GET /byName`, `GET /byNameIncludeMessages`, `GET /{id}`, `GET /byIndex`, `PUT /{id}`, `PATCH /{id}`, `DELETE /{id}` |
| `/api/messages` | `POST /`, `GET /{id}`, `GET /byIndex`, `PUT /{id}`, `PATCH /{id}`, `DELETE /{id}` |

Check the controllers in `src/main/java/.../controller` for the exact parameters and request bodies.

## Tests

`AuthorServiceTests` runs without a database. The service integration and controller
end-to-end tests start isolated PostgreSQL containers, so Docker must be running.
The end-to-end tests also start the application on a random HTTP port.

```sh
./mvnw -Dtest=AuthorServiceTests test
./mvnw -Dtest=AuthorServiceIntegrationTests test
./mvnw -Dtest=AuthorControllerEndToEndTests test
```

The existing `Demoles1ApplicationTests` context-load test needs a configured
datasource when running the full `./mvnw test` suite.

## Project structure

Root package: `com.nhlstenden.ict.demoles1`

| Package | Purpose |
|---------|---------|
| `controller` | REST endpoints (`AuthorController`, `MessageController`) |
| `service` | Business logic and transactions; `DataSeeder` (dev only) |
| `repository` | Spring Data JPA repositories (`MessageInMemoryRepository` is a legacy demo, not used by the API) |
| `model` | JPA entities: `Author` has many `Message`s |
| `dto` | Request/response records (validated with `@Valid`) |
| `mapper` | MapStruct mappers (`AuthorMapper`) |
| `exception` | `ValidationExceptionHandler` turns errors into `ProblemDetail` responses |

Controllers never return entities directly, only DTOs.

## Documentation

The C4 architecture documentation is in
[`docs/architecture/workspace.dsl`](docs/architecture/workspace.dsl). To view it, open the
[Structurizr Playground](https://playground.structurizr.com/) and paste in the contents of
`workspace.dsl`. The Playground generally produces better results than the Structurizr plugin
available for IntelliJ.

Alternatively, run the workspace locally with Structurizr Lite in Docker:

```sh
docker run -it --rm -p 8081:8080 -v "$PWD/docs/architecture":/usr/local/structurizr structurizr/lite
```

Then open <http://localhost:8081>.

## Tech stack

Spring Boot 4.1, Spring Web MVC, Spring Data JPA (Hibernate), PostgreSQL, Bean Validation, MapStruct, Spring Boot Actuator, Datafaker.
