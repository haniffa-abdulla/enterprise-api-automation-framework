# Enterprise API Automation Framework

A REST API test automation framework built with Java 17, REST Assured and TestNG. It tests two public APIs:

- [JSONPlaceholder](https://jsonplaceholder.typicode.com/): Posts, Comments and Users
- [Restful Booker](https://restful-booker.herokuapp.com/apidoc/index.html): authentication and bookings

Configuration, request setup, API calls, data models and tests are kept in separate layers.

> **JSONPlaceholder simulates write operations.** POST, PUT, PATCH and DELETE return realistic responses, but nothing is
> stored on the server. The tests therefore check the response to each write and never expect a later request to show
> the change.

## Technical documentation

Full architecture, design decisions, execution lifecycle, diagrams and interview notes are available in:

- [Technical Documentation (PDF)](documentation/Enterprise_API_Automation_Framework_Technical_Documentation.pdf)
- [Technical Documentation (Word)](documentation/Enterprise_API_Automation_Framework_Technical_Documentation.docx)
- [Mermaid diagram sources and PNGs](documentation/diagrams/)

## Technology stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 17 | Language level |
| Maven (through the wrapper) | 3.9.16 | Build |
| REST Assured | 6.3.0 | HTTP client and response validation |
| REST Assured JSON Schema Validator | 6.3.0 | Response schema validation |
| TestNG | 7.13.0 | Test runner |
| AssertJ | 3.27.7 | Assertions |
| Jackson | 2.22.4 | JSON serialization and deserialization |
| SLF4J / Logback | 2.0.20 / 1.6.10 | Logging |
| Maven Surefire Plugin | 3.5.6 | Test execution and reports |

AssertJ is used because TestNG 7.13 deprecates `org.testng.Assert`. TestNG already depends on AssertJ, so it does not add
a library to the build.

## Prerequisites

- JDK 17 or later, with `JAVA_HOME` pointing to it
- Git
- Internet access to Maven Central, `jsonplaceholder.typicode.com` and `restful-booker.herokuapp.com`

Maven does not need to be installed, because the Maven Wrapper downloads it on first use.

## Installation and setup

From the folder that contains your copy of the project:

```bash
cd enterprise-api-automation-framework
./mvnw clean test -Pjsonplaceholder
```

On Windows, use `.\mvnw.cmd clean test -Pjsonplaceholder`. This runs the JSONPlaceholder tests, which need no credentials.

### Restful Booker credentials

The full suite and the Restful Booker tests read their login from two environment variables. The public demo login is
listed in the [Restful Booker documentation](https://restful-booker.herokuapp.com/apidoc/index.html).

PowerShell:

```powershell
$env:BOOKER_USERNAME = "<username>"
$env:BOOKER_PASSWORD = "<password>"
.\mvnw.cmd clean test
```

Bash:

```bash
export BOOKER_USERNAME="<username>"
export BOOKER_PASSWORD="<password>"
./mvnw clean test
```

Do not pass them with `-D`, because Surefire writes system properties to its XML reports. If a variable is missing, the
Restful Booker tests that need it fail with a message that names it.

## Folder structure

```text
enterprise-api-automation-framework/
├── .github/workflows/api-automation-ci.yml
├── .mvn/wrapper/maven-wrapper.properties
├── src/
│   ├── main/java/com/automation/
│   │   ├── auth/BookerAuthenticator.java
│   │   ├── config/
│   │   │   ├── ApiConfig.java
│   │   │   └── BookerConfig.java
│   │   ├── models/
│   │   │   ├── AuthRequest.java, AuthResponse.java
│   │   │   ├── Booking.java, BookingDates.java, CreatedBooking.java
│   │   │   ├── Comment.java
│   │   │   ├── Post.java
│   │   │   └── User.java
│   │   ├── services/
│   │   │   ├── BookingService.java
│   │   │   ├── CommentsService.java
│   │   │   ├── PostService.java
│   │   │   └── UsersService.java
│   │   ├── specifications/
│   │   │   ├── BookerRequestSpecifications.java
│   │   │   └── RequestSpecifications.java
│   │   └── utils/
│   │       ├── ApiLoggingFilter.java
│   │       └── JsonResource.java
│   └── test/
│       ├── java/com/automation/
│       │   ├── assertions/
│       │   │   ├── ApiAvailability.java
│       │   │   └── ResponseAssertions.java
│       │   ├── listeners/TestLoggingListener.java
│       │   └── tests/
│       │       ├── authentication/AuthenticationApiTests.java
│       │       ├── booking/
│       │       │   ├── BookingApiTests.java
│       │       │   ├── BookingContractTests.java
│       │       │   ├── BookingSchemaTests.java
│       │       │   └── BookingTestBase.java
│       │       ├── CommentsApiTests.java
│       │       ├── CommentsContractTests.java
│       │       ├── PostApiTests.java
│       │       ├── PostContractTests.java
│       │       ├── UsersApiTests.java
│       │       └── UsersContractTests.java
│       └── resources/
│           ├── META-INF/services/org.testng.ITestNGListener
│           ├── config/qa.properties
│           ├── schemas/
│           ├── testdata/
│           └── logback-test.xml
├── mvnw, mvnw.cmd
├── pom.xml
├── testng.xml
├── testng-jsonplaceholder.xml
└── testng-restful-booker.xml
```

## Framework architecture

| Layer | Class | Responsibility |
|---|---|---|
| Configuration | `ApiConfig` | Loads and validates settings for the selected environment |
| Configuration | `BookerConfig` | Provides the Restful Booker URL, and its credentials from environment variables |
| Authentication | `BookerAuthenticator` | Logs in to Restful Booker and returns a token |
| Specification | `RequestSpecifications` | Builds the shared base URL, headers, timeouts and logging |
| Specification | `BookerRequestSpecifications` | Adapts the shared request setup to Restful Booker |
| Service | `PostService`, `CommentsService`, `UsersService` | Each owns the endpoints and HTTP calls of one resource |
| Service | `BookingService` | Owns the Restful Booker endpoints and HTTP calls |
| Model | Records in `models/` | Request and response data |
| Utility | `JsonResource` | Reads JSON test data into objects |
| Utility | `ApiLoggingFilter` | Logs calls and masks sensitive values |
| Assertion | `ResponseAssertions` | Checks status, content type and empty JSON objects |
| Assertion | `ApiAvailability` | Stops a live test class early if its API is down |
| Listener | `TestLoggingListener` | Logs test results, and full call details on failure |
| Test | `*ApiTests` | Functional behaviour of one resource |
| Test | `*ContractTests` | Schemas and headers of one resource |
| Test | `BookingSchemaTests` | Proves that the booking schemas reject invalid documents |
| Test | `BookingTestBase` | Login, booking creation and cleanup for live booking tests |

Design decisions:

- **Services return the raw `Response`.** Tests can check error responses as easily as successful ones.
- **No global REST Assured state.** Each service receives its own request specification, so services for other APIs can be
  added without affecting this one.
- **The listener is registered in `META-INF/services`.** It stays active when `-Dtest` bypasses `testng.xml`.

## Execution flow

1. Surefire reads `testng.xml`, which includes one suite file per provider. A Maven profile selects just one of them.
2. Each live test class loads its configuration, checks that its API is available, and creates the service it tests.
   The live booking classes also log in.
3. A test calls a service method, which sends the request.
4. `ApiLoggingFilter` logs the call and keeps its details.
5. The test checks the response.
6. `TestLoggingListener` logs the result. If the test failed, it also logs the full request and response.
7. Surefire writes the reports, and the build fails if any test failed.

## Test scenarios

The suite runs 76 tests: 34 for JSONPlaceholder (16 Posts, 10 Comments, 8 Users) and 42 for Restful Booker (6
authentication, 36 bookings).

### Posts

`PostApiTests` runs 11 tests:

| Scenario | Expected result |
|---|---|
| GET all posts | 200, 100 posts with unique ids |
| GET a post by id | 200, all fields match the known post |
| GET an unknown id (-1, 0, 101, 99999) | 404, empty JSON object |
| POST a new post | 201, submitted values plus a generated id |
| GET a post after creating it | 404, because the write is simulated |
| PUT a post | 200, all fields replaced and id unchanged |
| PATCH a title | 200, only the title changes |
| DELETE a post | 200, empty JSON object |

`PostContractTests` runs 5 tests:

| Scenario | Expected result |
|---|---|
| GET all posts | Matches `post-list-schema.json` |
| GET a post by id | Matches `post-schema.json` |
| POST a new post | Matches `post-schema.json` |
| GET response headers | Expected `Content-Type` and `X-Content-Type-Options` |
| POST response headers | `Location` points to the created post |

### Comments

`CommentsApiTests` runs 9 tests and `CommentsContractTests` runs 1:

| Scenario | Expected result |
|---|---|
| GET all comments | 200, 500 comments with unique ids |
| GET a comment by id | 200, all fields match the known comment |
| GET an unknown id (-1, 0, 501) | 404, empty JSON object |
| Filter by `postId` | 200, only the five comments on that post |
| Filter by `email` | 200, only the matching comment |
| Filter by an unknown `postId` or `email` | 200, empty list |
| Contract of GET all comments | Matches `comment-list-schema.json` |

### Users

`UsersApiTests` runs 7 tests and `UsersContractTests` runs 1:

| Scenario | Expected result |
|---|---|
| GET all users | 200, 10 users with unique ids and usernames |
| GET a user by id | 200, all fields match, including address and company |
| GET an unknown id (-1, 0, 11) | 404, empty JSON object |
| Filter by `username` | 200, only the matching user |
| Filter by an unknown `username` | 200, empty list |
| Contract of GET all users | Matches `user-list-schema.json` |

### Restful Booker authentication

`AuthenticationApiTests` runs 6 tests:

| Scenario | Expected result |
|---|---|
| Valid credentials | 200 with a token |
| Wrong password | 200 with `Bad credentials` and no token |
| Unknown username | 200 with `Bad credentials` and no token |
| Missing username, password or both | 200 with `Bad credentials` and no token |

### Restful Booker bookings

`BookingApiTests` runs 16 tests:

| Scenario | Expected result |
|---|---|
| List booking ids | 200, includes a booking created by the test |
| GET a booking by id | 200, all details match |
| POST a booking | 200, generated id and submitted details |
| PUT a booking | 200, all fields replaced, confirmed by a GET |
| PATCH two fields | 200, only those fields change, confirmed by a GET |
| DELETE a booking | 201 |
| GET a deleted booking | 404 |
| GET an unknown id (-1, 0, 2147483647) | 404 |
| PUT, PATCH and DELETE with a missing or invalid token | 403, booking unchanged |

`BookingContractTests` runs 6 tests against live responses:

| Scenario | Expected result |
|---|---|
| GET booking ids | Matches `booking-list-schema.json` |
| GET a booking by id | Matches `booking-schema.json` |
| GET a booking created without `additionalneeds` | Matches `booking-schema.json` |
| POST a booking | Matches `created-booking-schema.json`, including the nested booking |
| PUT and PATCH a booking | Matches `booking-schema.json` |

`BookingSchemaTests` runs 14 tests without calling the API. Each takes a valid document, breaks one field and checks that
the schema rejects it. They cover missing fields, wrong types, a wrong date format and an undocumented field.

The booking schemas reject undocumented fields, so a new field in the API is reported as a contract change.

Each live test creates the booking it needs. The booking is deleted afterwards, even if the test fails.

Every test is independent and can run alone or in any order.

## Maven execution commands

These commands use an installed Maven. Without one, replace `mvn` with `./mvnw`, or `.\mvnw.cmd` on Windows.

| Command | Purpose |
|---|---|
| `mvn clean test` | Clean build and full suite |
| `mvn clean test -Pjsonplaceholder` | JSONPlaceholder tests only, no credentials needed |
| `mvn clean test -Prestful-booker` | Restful Booker tests only |
| `mvn test` | Full suite |
| `mvn test -Dtest=PostApiTests` | One test class |
| `mvn test "-Dtest=PostApiTests#getPostByIdReturnsRequestedPost"` | One test method |
| `mvn test -Denv=qa` | Select an environment (`qa` is the default) |
| `mvn test "-Dbase.url=https://example.com"` | Override a single setting |

The quotes are needed in PowerShell, which otherwise splits arguments that contain a dot.

To add an environment, create `src/test/resources/config/<name>.properties` with the same keys as `qa.properties` and run
with `-Denv=<name>`.

## Logging and reporting

After a run, the output is in `target/`:

| Path | Contents |
|---|---|
| `target/surefire-reports/index.html` | TestNG HTML report |
| `target/surefire-reports/emailable-report.html` | Single-page summary |
| `target/surefire-reports/TEST-*.xml` | JUnit-style XML for CI tools |
| `target/logs/api-tests.log` | Full request and response of every call |

The console shows one line per call, plus the full request and response for a failed test. Values of the
`Authorization`, `Proxy-Authorization`, `Cookie`, `Set-Cookie` and `X-Api-Key` headers are masked, as are all request
cookies, `password` and `token` fields in JSON bodies, and `username` fields in request bodies. Logged bodies are cut off
after 2,000 characters.

Each live test class checks its API first, with up to three attempts. If the API does not respond correctly, the tests of
that class are reported as skipped with an `API UNAVAILABLE` message and the build fails. This separates an outage from a
real test failure.

## GitHub Actions

`.github/workflows/api-automation-ci.yml` runs on every push and pull request. Each provider has its own job, so a problem
with one does not hide the result of the other. Both jobs use Java 17 and the Maven Wrapper, and upload their reports and
logs as `api-test-reports-<provider>`, including when tests fail. A failed test fails its job.

The Restful Booker job needs two repository secrets, added under **Settings > Secrets and variables > Actions**:

- `BOOKER_USERNAME`
- `BOOKER_PASSWORD`

GitHub does not pass secrets to pull requests from forks, so the Restful Booker job fails for those.

## Known limitations

- **JSONPlaceholder writes are simulated**, so create, read, update and delete cannot be tested as one connected flow.
- **Restful Booker is a shared demo.** Its data changes constantly and is reset regularly, so a reset during a run can cause
  a failure. Its writes are visible to later requests but are not permanent.
- **Restful Booker uses unusual status codes**, such as 200 for a rejected login and 201 for a delete. The tests check this
  actual behaviour.
- **The tests need the live public APIs.** An outage or network problem fails the run, and there are no automatic retries.
- **Some JSONPlaceholder checks rely on its fixed data**, such as the number of records and the content of
  record 1 of each resource.
- **JSONPlaceholder filters are exact and case-sensitive.** `?username=Bret` finds a user but `?username=bret` returns an empty list.
- **Secrets in URLs are not masked in logs.** Extend `ApiLoggingFilter` before testing an API that uses them.
- **Only one environment is configured**, because each API has only one.
- **Tests run one at a time.** Parallel execution is not configured.
