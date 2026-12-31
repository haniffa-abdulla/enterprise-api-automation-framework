# Enterprise API Automation Framework

A REST API test automation framework built with Java 17, REST Assured and TestNG. It tests the Posts, Comments and
Users resources of the public [JSONPlaceholder](https://jsonplaceholder.typicode.com/) API and separates configuration,
request setup, API calls, data models and tests into layers.

> **JSONPlaceholder simulates write operations.** POST, PUT, PATCH and DELETE return realistic responses, but nothing is
> stored on the server. The tests therefore check the response to each write and never expect a later request to show
> the change.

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
- Internet access to Maven Central and `jsonplaceholder.typicode.com`

Maven does not need to be installed, because the Maven Wrapper downloads it on first use.

## Installation and setup

From the folder that contains your copy of the project:

```bash
cd enterprise-api-automation-framework
./mvnw clean test
```

On Windows, use `.\mvnw.cmd clean test`.

## Folder structure

```text
enterprise-api-automation-framework/
├── .github/workflows/api-automation-ci.yml
├── .mvn/wrapper/maven-wrapper.properties
├── src/
│   ├── main/java/com/automation/
│   │   ├── config/ApiConfig.java
│   │   ├── models/
│   │   │   ├── Comment.java
│   │   │   ├── Post.java
│   │   │   └── User.java
│   │   ├── services/
│   │   │   ├── CommentsService.java
│   │   │   ├── PostService.java
│   │   │   └── UsersService.java
│   │   ├── specifications/RequestSpecifications.java
│   │   └── utils/
│   │       ├── ApiLoggingFilter.java
│   │       └── JsonResource.java
│   └── test/
│       ├── java/com/automation/
│       │   ├── assertions/ResponseAssertions.java
│       │   ├── listeners/TestLoggingListener.java
│       │   └── tests/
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
└── testng.xml
```

## Framework architecture

| Layer | Class | Responsibility |
|---|---|---|
| Configuration | `ApiConfig` | Loads and validates settings for the selected environment |
| Specification | `RequestSpecifications` | Builds the shared base URL, headers, timeouts and logging |
| Service | `PostService`, `CommentsService`, `UsersService` | Each owns the endpoints and HTTP calls of one resource |
| Model | `Post`, `Comment`, `User` | Request and response data |
| Utility | `JsonResource` | Reads JSON test data into objects |
| Utility | `ApiLoggingFilter` | Logs calls and masks sensitive headers |
| Assertion | `ResponseAssertions` | Checks status, content type and empty JSON objects |
| Listener | `TestLoggingListener` | Logs test results, and full call details on failure |
| Test | `*ApiTests` | Functional behaviour of one resource |
| Test | `*ContractTests` | Schemas and headers of one resource |

Design decisions:

- **Services return the raw `Response`.** Tests can check error responses as easily as successful ones.
- **No global REST Assured state.** Each service receives its own request specification, so services for other APIs can be
  added without affecting this one.
- **The listener is registered in `META-INF/services`.** It stays active when `-Dtest` bypasses `testng.xml`.

## Execution flow

1. Surefire reads `testng.xml`, and TestNG finds the test classes in `com.automation.tests`.
2. Each test class loads `ApiConfig`, builds a request specification and creates the service it tests.
3. A test calls a service method, which sends the request.
4. `ApiLoggingFilter` logs the call and keeps its details.
5. The test checks the response.
6. `TestLoggingListener` logs the result. If the test failed, it also logs the full request and response.
7. Surefire writes the reports, and the build fails if any test failed.

## Test scenarios

The suite runs 34 tests: 16 for Posts, 10 for Comments and 8 for Users.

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

Every test is independent and can run alone or in any order.

## Maven execution commands

These commands use an installed Maven. Without one, replace `mvn` with `./mvnw`, or `.\mvnw.cmd` on Windows.

| Command | Purpose |
|---|---|
| `mvn clean test` | Clean build and full suite |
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
`Authorization`, `Proxy-Authorization`, `Cookie`, `Set-Cookie` and `X-Api-Key` headers are masked. Logged bodies are cut
off after 2,000 characters.

## GitHub Actions

`.github/workflows/api-automation-ci.yml` runs on every push and pull request. It sets up Java 17, runs the suite through
the Maven Wrapper and uploads the reports and logs as the `api-test-reports` artifact, including when tests fail. A failed
test fails the workflow. No credentials are needed.

## Known limitations

- **Writes are simulated**, so create, read, update and delete cannot be tested as one connected flow.
- **The tests need the live public API.** An outage or network problem fails the run, and there are no automatic retries.
- **Some checks rely on JSONPlaceholder's fixed data**, such as the number of records and the content of
  record 1 of each resource.
- **Filters are exact and case-sensitive.** `?username=Bret` finds a user but `?username=bret` returns an empty list.
- **Only headers are masked in logs.** Extend `ApiLoggingFilter` before testing an API that carries secrets in URLs or
  bodies.
- **Only one environment is configured**, because JSONPlaceholder has only one.
- **Tests run one at a time.** Parallel execution is not configured.
