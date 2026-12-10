![Build Status](https://github.com/ramiayoub585/mini-survey-monkey/actions/workflows/maven.yml/badge.svg)

# Mini-SurveyMonkey (SYSC4806 Milestone Project)
The Mini-SurveyMonkey is a small web app where a surveyor creates a survey with questions, users fill it out, and the surveyor closes it to see the compiled results.

## Azure Live App
[Mini-SurveyMonkey Link](https://mini-survey-monkey-sysc4806-cfdjhqdddzf2ckhu.westus-01.azurewebsites.net)

## Team Members (Group 25)
- Rami Ayoub
- Mohammad Ahmadi
- Naomi Amaya Lovett 
- Liam Bennet 
- Andrew Tawfik 

## How to Run
Requires Java 23 or later and Maven.
```
git clone https://github.com/ramiayoub585/mini-survey-monkey.git
cd mini-survey-monkey
mvn package
java -jar target/Mini-SurveyMonkey-1.0-SNAPSHOT.jar
```
To start with sample surveys (one open and one closed), run the app with the `dev` profile instead:
```
java -jar target/Mini-SurveyMonkey-1.0-SNAPSHOT.jar --spring.profiles.active=dev
```
### Production database
The deployed app runs with the `prod` profile and uses an Azure Database for PostgreSQL
Flexible Server (`msm-group25-db`, Canada Central). Data persists across restarts.
Local runs and tests still use the in-memory H2 database by default.

The `prod` profile reads its connection settings from environment variables
(set in the Azure App Service → Environment variables, never committed):

| Variable | Value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:postgresql://<server>.postgres.database.azure.com:5432/surveydb?sslmode=require` |
| `DB_USERNAME` | database admin login |
| `DB_PASSWORD` | database password |
| `SURVEYOR_PASSWORD` | password for the surveyor login |

To run locally against the Azure database, set those variables and add your IP
to the server's firewall (Azure portal → server → Networking).

### Surveyor login
The surveyor pages (`/surveyor`, creating and closing surveys, questions and results) need a login.
Respondent pages (`/respondent` and filling out a survey) stay open to everyone.

There is one shared surveyor password. It is read from the `surveyor.password` property, which
Spring also fills from the `SURVEYOR_PASSWORD` environment variable. It is never committed.

- **Deployed app:** `SURVEYOR_PASSWORD` is set in the Azure App Service environment variables. Ask a team member for it.
- **Running locally:** pass a password of your choice when starting the app, then log in with it at `/login`:
  ```
  java -jar target/Mini-SurveyMonkey-1.0-SNAPSHOT.jar --surveyor.password=<choose-one>
  ```
  In IntelliJ, add `--surveyor.password=<choose-one>` to the run configuration's program arguments.
  If no password is set, every login attempt is rejected.

## Milestone 1 (Completed)
An early prototype of the application. The application is not fully polished but the main functionalities are working and are the following: 

- **Survey Creation:** A surveyor is able to create a survey and manage a list of the created surveys. 
- **Questions:** A surveyor can add a question (3 types: Text, Number, Choice) for the respondents to answer. 
- **Filling Out Survey:** A respondent selects from the list of open surveys and fills out all questions for that survey. Once the survey is closed, they can no longer answer. 
- **Closing and Results:** The surveyor closes the survey which becomes unavailable for the respondents. A results page is shown to the surveyor with the complied answers to the survey questions. The text answers are listed and number and choice answers are counted.
- **Tests and Sample Data:** Startup tests run CI, integration tests are also added (see test folders). A sample survey can be loaded using the dev profile (DevSampleSurveys). 

### Milestone 2 Plan (from Milestone 1)
- Adding a method for surveyor authentication, ie. login credentials.
- Displaying the results of the survey through charts (example: histogram, pie charts, etc.).
- Giving confirmation to the user once they have successfully answered a survey. 
- Having the ability to edit/delete a question from a survey. 
- Styling the different pages making them look nicer and aligning them together. 
- Handle some bugs, ie. remove the ability to add a question when a survey is closed, displaying min/max values to respondent for number questions, etc.
- Tests for the new features ensuring functionality of the program remains consistent. 

## Milestone 2 (Completed)
The alpha release. Everything from Milestone 1 works, plus the features and fixes from the TA's feedback:

- **Surveys:** A surveyor creates surveys and manages them from one list, with each survey marked Open or Closed.
- **Questions:** A surveyor adds text, number (with a min and max) and multiple-choice questions, and can edit or delete them. Questions are locked once a survey is closed or has answers.
- **Filling Out a Survey:** A respondent picks an open survey, answers every question and sees a confirmation page. Answers are checked on the server, and number questions show their allowed range. Closed surveys can no longer be answered.
- **Closing and Results:** The surveyor closes a survey after confirming. The results page lists text answers, shows a histogram for number questions and a pie chart for multiple-choice questions, with the counts underneath.
- **Navigation and Styling:** Every page shares a header with links home, to Manage surveys and to Take a survey. All pages use one stylesheet, work at phone width, and show a friendly page for errors such as a missing or closed survey.
- **Database:** Data is stored in a persistent database on Azure, so surveys and responses survive a restart.
- **Tests:** Unit and integration tests are split into files by behaviour and run in CI on every pull request. Sample surveys load with the `dev` profile (`DevSampleSurveys`).

Surveyor login, from the Milestone 2 plan above, was moved to Milestone 3.

## Milestone 3 (Final Release)
The final release, shown at the final demo on December 10. Everything from Milestones 1 and 2 still works, plus:

- **Surveyor login:** Surveyor pages are behind a login page with one shared surveyor password (see How to Run). The login is kept in the HTTP session, and a Log out button ends it. Respondents still answer surveys without an account. We chose a single shared password over per-surveyor accounts so the login needed no new entity and no database changes.
- **Shared theme:** One team palette (olive buttons, brown and cream pages), the Nunito font and the team logo in the top-left header of every page.
- **Home page:** Two large buttons, "I'm a Surveyor" and "I'm a Respondent", replace the old text links.
- **Restyled pages:** The surveyor, respondent, results and error pages all use the shared theme. Links that act like actions are now buttons, and duplicate "Back to..." links that the header already covers were removed.
- **No dangling links:** Every link and button leads to a working page.
- **Milestone 2 feedback:** The confirmation ("Response recorded") page now uses the shared styling, weekly scrum updates moved to one issue per week, and pull requests have two reviewers who comment.
- **Spring Boot 4 features:** API versioning, JSpecify/NullAway, `@Retryable` and `@ConcurrencyLimit` from our group presentation are merged into the app (see Spring Boot 4 Features below).
- **Tests:** New tests for the surveyor login, the Spring Boot 4 features, question validation and the respondent flow, and CI stays green on every pull request.

### Milestone 3 sprint
The work was split into five bundles tracked as GitHub issues (#53 to #70): surveyor login (Andrew), shared theme and home page (Mohammad), surveyor pages (Rami), results and error pages plus the Spring Boot 4 merge (Liam), and respondent pages, Milestone 2 feedback and documentation (Naomi). The shared theme merged first so everyone could restyle their pages on top of it, followed by a code freeze on December 8 and a run-through on the live Azure site on December 9.

## Spring Boot 4 Features

- **API Versioning:** Supports multiple versions of the survey results API using the `X-API-Version` header. Implemented in `ResultsApiController.java`.

- **JSpecify/NullAway:** Uses nullability annotations and compile-time static analysis to detect potential null-related errors. Configured in `package-info.java` and `pom.xml`.

- **@Retryable:** Automatically retries survey response saves when transient database failures occur. Implemented in `ResponseService.java`.

- **@ConcurrencyLimit:** Limits simultaneous survey results calculations to two per application instance by default. Implemented in `ResultsService.java`.

All four features are covered by automated tests. Retry, concurrency and API versioning settings are configurable in `application.properties`.

## UML Diagram
The class diagram for Milestone 3 shows the whole application, grouped into packages: the **Model** (the four JPA entities, the `QuestionType` enum, and the `QuestionResult` and `OptionParser` helpers), **Repositories**, **Services** (`ResponseService` with `@Retryable`, `ResultsService` with `@ConcurrencyLimit`), **Controllers** (including `LoginController` and the versioned `ResultsApiController`) and **Config** (`WebConfig`, `SurveyorLoginInterceptor`, `ResilienceConfig`). The model classes did not change in Milestone 3: the surveyor login was built without a new entity.

![UML Class Diagram](docs/uml-class-diagram.png)

The Milestone 1 diagram is kept in [docs/uml-class-diagram-milestone1.png](docs/uml-class-diagram-milestone1.png). The Milestone 2 diagram source is in `docs/uml-class-diagram.puml`.

## Database Schema
Mini-SurveyMonkey uses Spring Data JPA with Hibernate as its ORM. The tables are generated
from the JPA entity classes. This diagram was generated from the production PostgreSQL database.
The entity classes did not change in Milestone 3 (the surveyor login stores nothing in the database), so it still matches the final release.

![Database Schema](docs/schema-diagram.png)

### Main Entities
This table lists the entities and fields in the database.

| Entity | Fields | Description                                                                           |
|---|---|---------------------------------------------------------------------------------------|
| `Survey` | `id`, `title`, `active` | Stores a survey's identifier, title, and whether it is accepting responses.           |
| `Question` | `id`, `text`, `questionType`, `minValue`, `maxValue` | Stores questions belonging to surveys, including their type and number constraints.   |
| `SurveyResponse` | `id`, `survey` | Stores a completed survey submission referenced to the survey the submission answers. |
| `Answer` | `id`, `question`, `answer` | Stores an individual answer referenced to the question it answers.                    |

### Database Relationships
- **Survey → Question:** One-to-many. Each survey contains a list of questions. Questions are persisted using cascading operations.
- **Survey → SurveyResponse:** One-to-many. Each submitted response references a survey using a many-to-one relationship.
- **SurveyResponse → Answer:** One-to-many. Each response contains a list of answers, which are persisted using cascading operations.
- **Question → Answer:** One-to-many. Each answer references a question using a many-to-one relationship.

### Additional Database Tables
Hibernate also generates additional tables to persist collections and relationships:

- **`survey_questions`**: join table linking each survey to its questions; `questions_order` keeps their order (`@OneToMany` + `@OrderColumn`).
- **`question_options`**: one row per multiple-choice option; `options_order` keeps their order (`@ElementCollection` + `@OrderColumn`).
- **`survey_response_answers`**: join table linking each response to its answers (`@OneToMany` without `mappedBy`).

- **Enums:** `questionType` is stored as its name in a text column (`@Enumerated(EnumType.STRING)`), so the column holds `TEXT`, `NUMBER` or `CHOICE` rather than a number.
- **Ids:** every entity uses a generated `long` id (`@Id @GeneratedValue`).

### Question Types
Questions use the `QuestionType` enumeration, which has the following options:

- `TEXT`: Text responses.
- `NUMBER`: Numeric responses with optional min and max constraints.
- `CHOICE`: Multiple choice responses with a list of options.

### Database Configuration
Spring Boot configures the database connection, and Hibernate (the JPA ORM) creates and
updates the tables from the entity mappings (`spring.jpa.hibernate.ddl-auto=update`).

- **Local runs and tests:** in-memory H2 database. Its contents are lost when the application stops.
- **Deployed app (`prod` profile):** Azure Database for PostgreSQL Flexible Server. Data persists
  across restarts and redeploys. Connection settings come from environment variables (see How to Run).

## Project Status
[Mini-SurveyMonkey Board](https://github.com/users/ramiayoub585/projects/2)

| Column | Items |
|---|---|
| Completed | Milestone 1 Jobs 1-5, Milestone 2 Bundles 1-5, M3 Shared theme, logo and home page, M3 Surveyor login and tests, M3 Surveyor pages restyle, M3 Respondent pages restyle, M3 Results and error pages restyle, M3 No dangling links, Merge Spring Boot 4 demo work, M3 Milestone 2 feedback (#68), M3 README, UML and DB schema (#69) |
| In progress |  |
| Backlog | |

## Development Process
- Every feature is built on its own branch.
- Each change goes through a pull request reviewed by at least two other team members.
- CI (GitHub Actions) must pass before merging.
- Merged changes to `main` are deployed to Azure automatically.
- Weekly updates are posted in the "Weekly scrum" issues.

## Testing

The project uses JUnit 5 and Spring Boot MockMVC for automated testing. Tests are split by functionality to improve organization and make it easier to add new tests in the future.

All test files are located in `src/test/java/org/minisurveymonkey/`.

- **ApplicationTests.java** - Application startup and home page tests.
- **SurveyControllerTests.java** - Survey creation, listing, closing, and results tests.
- **QuestionControllerTests.java** - Question creation and validation tests.
- **ResponseControllerTests.java** - Survey submission and response persistence tests.
- **ErrorHandlingTests.java** - Error handling and invalid request tests.
- **QuestionDeleteAndAddTest.java** - Editing, deleting and locking questions.
- **OptionParserTests.java** - Parsing multiple-choice options.
- **QuestionResultsTests.java** - Results counts, histograms and pie chart data.
- **HeaderTests.java** - Shared header and navigation on every page.
- **ErrorPageTests.java** - Friendly 404, 403 and generic error pages.
- **LoginTests.java** - Surveyor login: redirects when logged out, wrong and correct passwords, respondent pages stay open.
- **QuestionValidationTests.java** - Unit tests for `Question.validate()` (number ranges, choice options, blank text, missing type).
- **RespondentFlowTests.java** - Respondent flow: closed surveys hidden, styled confirmation page, out-of-range numbers rejected, valid answers saved.
- **ApiVersioningDemoTests.java** - Versioned results API (`X-API-Version` header).
- **RetryDemoTests.java** - `@Retryable` on saving responses.
- **ConcurrencyLimitDemoTests.java** - `@ConcurrencyLimit` on computing results.
- **ResilienceExceptionHandlerTests.java** - Response when a request is rejected by the concurrency limit.
- **TestHelpers.java** - Shared helper methods for creating test surveys and questions.

### Running Tests

To run all tests:

```
mvn clean test
```

To run a specific test class:

```
mvn -Dtest=ResponseControllerTests test
```

Maven automatically discovers and executes all test classes.

