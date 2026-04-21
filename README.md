# TopShop Shopping Cart – Test Framework

Automated test framework for the **TopShop Shopping Cart** application, covering REST API and UI functional testing. Built with Java 17, TestNG, REST Assured, Selenium, and Allure reporting.

---

## Tech Stack

| Tool / Library     | Purpose                              |
|--------------------|--------------------------------------|
| Java 17            | Core language                        |
| Maven 3.*          | Build & dependency management        |
| TestNG             | Test execution framework             |
| REST Assured       | API testing                          |
| Selenium WebDriver | UI / browser automation              |
| WebDriverManager   | Automatic browser driver setup       |
| Allure             | Test reporting                       |
| Jackson Databind   | JSON serialisation / deserialisation |
| Lombok             | Syntatic sugar reduction             |

---

## Prerequisites

- **Java 17** – [Download](https://adoptium.net/)
- **Maven 3.6+** – [Download](https://maven.apache.org/download.cgi)
- **Allure CLI** *(for local reports)* – [Install guide](https://allurereport.org/docs/v2/install/)
- A running instance of the application (default: `http://localhost:3000`)
- For UI tests: **Chrome** installed locally

---

## Configuration

### `src/test/resources/config.properties`

```properties
base.url=http://localhost:3000
```

### `src/test/resources/environment.properties`

```properties
env=stage
response_timeout_ms=5000
enable_logs=true
browser=chrome
```

| Property              | Description                                        | Default  |
|-----------------------|----------------------------------------------------|----------|
| `env`                 | Target environment (`stage` or `prod`)             | `stage`  |
| `response_timeout_ms` | Max API response wait time in milliseconds         | `5000`   |
| `enable_logs`         | Enable REST Assured request/response logging       | `true`   |
| `browser`             | Browser for UI tests (`chrome`, `firefox`, `edge`) | `chrome` |

All properties can be overridden at runtime via JVM system properties:

```bash
mvn test -Denv=prod -Dtimeout=10000 -Dlogs=false
```

---

## Running Tests

### Run smoke tests

```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/builds/SmokeTests.xml
```

### Run all API tests

```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/builds/ApiTests.xml
```

### Run UI tests only

```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/builds/UITests.xml
```

### Run with custom settings

```bash
mvn test \
  -Dsurefire.suiteXmlFiles=src/test/resources/builds/ApiTests.xml \
  -Denv=stage \
  -Dtimeout=10000 \
  -Dlogs=false
```

---

## Allure Report

Test results are saved to `target/allure-results` after each run.

### Generate and open the report in a browser

```bash
mvn allure:serve
```

### Generate a static report only

```bash
mvn allure:report
# Output: target/site/allure-maven-plugin/index.html
```

### Using the Allure CLI

```bash
allure serve target/allure-results
```

---

## Discount Codes

Valid discount codes accepted by the API (case-sensitive, uppercase only):

| Code     | Discount |
|----------|----------|
| `SAVE10` | 10%      |
| `SAVE20` | 20%      |
| `HALF`   | 50%      |

