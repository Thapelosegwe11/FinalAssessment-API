# FinalAssessment-API

A Java-based API automation test suite for validating the Ndosiautomation assessment API. The project uses REST Assured for HTTP requests, TestNG for test orchestration and assertions, MySQL for test-data setup, Java Faker for generated data, and Allure for reporting.

The suite covers the end-to-end user lifecycle:

1. Retrieve an available test group.
2. Create a random user and save its credentials to MySQL.
3. Register the user through the API.
4. Log in as an administrator.
5. Approve the pending user.
6. Promote the user to the `admin` role.
7. Log in with the generated user and verify the updated role.

## Features

- REST Assured request and response handling
- TestNG dependency-based test execution
- JSON request payload generation
- Dynamic test data using Java Faker
- MySQL-backed test credential persistence
- Hamcrest response assertions
- Allure HTML test reporting
- GitHub Actions and GitHub Pages publishing
- Scheduled API test execution

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Build tool | Apache Maven |
| API testing | REST Assured 6.0.1 |
| Test framework | TestNG 7.12.0 |
| JSON | JSON.simple 1.1.1, Gson 2.14.0 |
| Assertions | Hamcrest via REST Assured/TestNG |
| Database | MySQL Connector/J 9.7.0 |
| Test data | Java Faker 1.0.2 |
| Reporting | Allure TestNG 2.35.4 and Allure CLI |
| CI/CD | GitHub Actions |
| Hosting | GitHub Pages |

## Project Structure

```text
FinalAssessment-API/
├── .github/
│   └── api-tests.yml          # CI workflow: test, report, and publish to Pages
├── src/test/java/
│   ├── RequestBuilder/
│   │   ├── AdminRequestBuilder.java  # Administrator login, approval, role update
│   │   └── UserRequestBuilder.java   # Group lookup, registration, login
│   ├── commons/
│   │   └── Routes.java               # Base URL and database configuration
│   ├── payloadsBuilder/
│   │   ├── AdminPayload.java         # Administrator JSON payloads
│   │   └── UserPayload.java          # Registration and login JSON payloads
│   ├── testRunners/
│   │   └── UserTests.java            # End-to-end TestNG test flow
│   └── utils/
│       └── DBConnection.java          # MySQL connection and test-user persistence
├── pom.xml                    # Maven configuration and dependencies
└── README.md
```

## Test Flow

The tests in `UserTests` run in a strict sequence:

```text
setupData()
  ├── Fetch the "Do Not Use" group ID
  ├── Generate a random name, email, and password
  ├── Insert the credentials into the DoNotTouch table
  └── Read the saved credentials back from MySQL
        ↓
testUserRegistration()
        ↓
testAdminLogin()
        ↓
testUserApproval()
        ↓
testUserRoleUpdate()
        ↓
testUserLoginAndAdminRole()
```

The TestNG annotations `@BeforeClass` and `dependsOnMethods` ensure that generated data and authentication state are available to the dependent tests.

## API Endpoints

The project currently targets `https://www.ndosiautomation.co.za` with these endpoint paths:

| Operation | Method | Path |
|---|---|---|
| Get groups | `GET` | `/APIDEV/groups` |
| Register user | `POST` | `/APIDEV/register` |
| User/admin login | `POST` | `/APIDEV/login` |
| Approve user | `PUT` | `/APIDEV/admin/users/{id}/approve` |
| Update user role | `PUT` | `/APIDEV/admin/users/{id}/role` |

Admin operations require a Bearer token obtained through `AdminLogin`.

## Prerequisites

- Java JDK 21
- Apache Maven 3.8 or newer
- Network access to `https://www.ndosiautomation.co.za`
- Access to the configured MySQL database
- Node.js and npm only if generating Allure reports locally from the CLI

Verify Java and Maven installations:

```bash
java -version
mvn -version
```

## Run Locally

Clone the repository:

```bash
git clone https://github.com/Thapelosegwe11/FinalAssessment-API.git
cd FinalAssessment-API
```

Run all Maven tests:

```bash
mvn clean test
```

The Maven build compiles the project with Java 21 and executes TestNG tests discovered under `src/test/java`.

## Generate an Allure Report

After running the tests, install the Allure command-line tool and generate the report:

```bash
npm install -g allure-commandline
allure generate allure-results --clean -o allure-report
```

Open the report locally:

```bash
allure open allure-report
```

If Allure CLI is unavailable, Maven test execution still creates raw results in `allure-results` for later processing.

## GitHub Actions

The `.github/api-tests.yml` workflow runs on:

- Every push
- A scheduled cron expression: `0 22 * * *`
- Manual workflow dispatch

The workflow:

1. Checks out the repository.
2. Sets up Temurin Java 21 with Maven caching.
3. Runs `mvn clean test`.
4. Installs Allure CLI.
5. Generates an Allure report, even when tests fail.
6. Uploads and deploys the report through GitHub Pages.

The workflow has `contents: read`, `pages: write`, and `id-token: write` permissions for Pages deployment.

## Configuration

Configuration is currently stored as constants in [`src/test/java/commons/Routes.java`](src/test/java/commons/Routes.java):

- API base URL
- JDBC URL
- Database username
- Database password

Administrator credentials are also currently stored as constants in [`src/test/java/RequestBuilder/AdminRequestBuilder.java`](src/test/java/RequestBuilder/AdminRequestBuilder.java).

> **Security warning:** Database credentials and administrator credentials are currently committed in source code. Before using this project in a shared or production-like environment, move secrets to environment variables or GitHub Actions secrets and remove them from the repository and Git history. Rotate any credentials that may already have been exposed.

A recommended improvement is to read values through system properties or environment variables:

```java
String adminUsername = System.getenv("API_ADMIN_USERNAME");
String adminPassword = System.getenv("API_ADMIN_PASSWORD");
String dbUrl = System.getenv("DB_URL");
String dbUsername = System.getenv("DB_USERNAME");
String dbPassword = System.getenv("DB_PASSWORD");
```

For the GitHub workflow, these values can then be supplied with repository secrets or environment variables.

## Test Assertions

The suite validates more than HTTP status codes. Example checks include:

- Successful registration returns `201` and `success: true`.
- Registration is pending administrator approval.
- The created user belongs to the `Do Not Use` group.
- Administrator login succeeds with HTTP `200`.
- User approval updates `approvalStatus` to `approved`.
- Role update changes the role to `admin`.
- The generated user's subsequent login reports `role: admin`.

## Database Table

`DBConnection` reads and writes to a table named `DoNotTouch` with at least these fields:

| Column | Usage |
|---|---|
| `email` | Generated or retrieved user login email |
| `password` | Generated or retrieved user login password |

The setup inserts data before registration and retrieves it again using the generated email. This keeps the credentials used for registration and login consistent.

## Contributing

1. Create a feature branch.
2. Keep request, payload, and test concerns separated under their existing packages.
3. Add or update TestNG assertions for every new API behavior.
4. Avoid committing secrets or real credentials.
5. Run `mvn clean test` before opening a pull request.

## License

No license has been added to this repository. All rights may remain with the repository owner until a license is explicitly provided.
