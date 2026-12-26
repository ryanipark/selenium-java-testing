# Selenium Java Test Automation

UI and REST API test automation framework built with **Java**, **Selenium WebDriver**, **Maven**, and **JUnit 5**.

## Tech Stack
- **Language:** Java
- **Framework:** Selenium WebDriver, JUnit 5
- **Build Tool:** Maven
- **CI/CD:** GitHub Actions
- **Pattern:** Page Object Model (POM)

## Project Structure
```text
.
├── .github/workflows/
│   └── api-tests.yml        # GitHub Actions CI workflow (API tests)
├── src/
│   └── test/java/
│       ├── pages/           # Page Object Model classes (LoginPage, InventoryPage)
│       └── tests/           # Test classes (BaseTest, LoginTest, InventoryTest, GoRestApi)
├── pom.xml                  # Maven dependencies and build configuration
└── README.md