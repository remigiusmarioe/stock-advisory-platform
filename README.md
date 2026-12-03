# Stock Advisory Platform

A full-stack stock market advisory application built with **Spring
Boot** and **Angular**. The platform includes advisor account
management, stock-market data integration, stock recommendations,
dashboards, and report generation.

> Configure your own database credentials, mail account, JWT secret, and
> Alpha Vantage API key before running the application. Never commit
> real secrets to GitHub.

## Technology Stack

### Backend

-   Java and Spring Boot
-   Spring Data JPA / Hibernate
-   MySQL
-   Spring Security and JWT authentication
-   Maven
-   SMTP mail integration
-   Alpha Vantage API integration

### Frontend

-   Angular
-   TypeScript
-   HTML and CSS

## Project Structure

``` text
stock-advisory-platform/
├── backend/
│   └── stock-advisory-backend/
│       ├── src/main/java/
│       ├── src/main/resources/
│       │   └── application-example.yaml
│       └── pom.xml
├── frontend/
│   └── stock-advisory-frontend/
│       ├── src/
│       ├── angular.json
│       └── package.json
└── .gitignore
```

## Main Features

-   Advisor registration, login, and account management
-   JWT-based authentication and protected API endpoints
-   Password-change and password-reset functionality
-   Stock information and market-data integration through Alpha Vantage
-   Stock recommendation management
-   Report creation and report-template management
-   Dashboard summaries and stock-related charts
-   Target-price and stop-loss fields in recommendation/report templates

## Prerequisites

-   Java
-   MySQL Server
-   Node.js and npm
-   Maven (or use the Maven wrapper included in the backend)

## Backend Setup

1.  Open a terminal in the backend directory:

    ``` bash
    cd backend/stock-advisory-backend
    ```

2.  Create the database:

    ``` sql
    CREATE DATABASE stock_advisory_db;
    ```

3.  Copy `src/main/resources/application-example.yaml` to
    `src/main/resources/application.yaml`.

4.  Update the local `application.yaml` with your database, mail, JWT,
    and Alpha Vantage configuration. For example:

    ``` yaml
    spring:
      datasource:
        url: jdbc:mysql://localhost:3306/stock_advisory_db
        username: ${DB_USERNAME:root}
        password: ${DB_PASSWORD}
      mail:
        host: ${MAIL_HOST:smtp.gmail.com}
        port: ${MAIL_PORT:587}
        username: ${MAIL_USERNAME}
        password: ${MAIL_PASSWORD}

    server:
      port: 8080

    jwt:
      secret: ${JWT_SECRET}
      expiration: 86400000

    alphavantage:
      api-key: ${ALPHAVANTAGE_API_KEY}
    ```

    Use the committed `application-example.yaml` as the definitive list
    of required properties. Keep real credentials in your local
    configuration or environment variables.

5.  Run the backend:

    **Windows**

    ``` powershell
    .\mvnw.cmd spring-boot:run
    ```

    **macOS / Linux**

    ``` bash
    ./mvnw spring-boot:run
    ```

The example configuration uses port `8080`.

## Frontend Setup

1.  Open a second terminal:

    ``` bash
    cd frontend/stock-advisory-frontend
    ```

2.  Install dependencies:

    ``` bash
    npm install
    ```

3.  Start Angular:

    ``` bash
    npx ng serve
    ```

4.  Open the local URL printed in the terminal (commonly
    `http://localhost:4200`).

If the frontend API URL or proxy configuration differs, update it to
point to the backend.

## Security Notes

-   The real `application.yaml` is excluded from Git.
-   Do not commit database passwords, API keys, mail credentials, or JWT
    secrets.
-   Use environment variables or a secrets manager for sensitive values.
-   If any real credential was exposed, revoke or rotate it.

## Git Workflow

``` bash
git add .
git commit -m "Describe your changes"
git push
```

## Author

**Remigius Marioe**

GitHub: [@remigiusmarioe](https://github.com/remigiusmarioe)

## Disclaimer

This project is intended for educational and software-development
purposes. Stock-market information and recommendations are not
guaranteed investment outcomes or personalized financial advice.
