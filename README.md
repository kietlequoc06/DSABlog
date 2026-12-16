# DSA Blog

A full-stack Java web application for publishing and managing Data Structures and Algorithms (DSA) articles. The project follows the MVC architectural pattern using Jakarta Servlet, JSP, JDBC, and Microsoft SQL Server, with a focus on secure authentication, role-based authorization, and content management.

This project was built to practice backend web development fundamentals, database design, security best practices, and Java EE application architecture.

> This is a three-person university team project.

> **Demo Project Notice**
>
> This project is built for educational, portfolio, and local demonstration purposes only.
> The default administrator account is intended strictly for local demo use, and the default database configuration is intended for development environments only.
> Using these default credentials or configurations in a production deployment is strongly discouraged.

---

## Overview

DSA Blog is a web-based blogging platform where users can publish, browse, and discuss algorithm-related content. Authors can create and manage articles written in Markdown, while administrators can moderate content, manage categories, and monitor platform statistics.

The application demonstrates the implementation of a traditional Java MVC architecture with Servlet controllers, JSP views, JDBC-based data access, SQL Server persistence, and common web security practices.

---

## Features

### Public Area

- Browse recent DSA articles from the homepage.
- Search articles by title.
- Filter articles by category and difficulty level.
- Navigate paginated results while preserving filters.
- View detailed article pages.
- Automatically track article views.
- Render Markdown articles with syntax highlighting.

### Authentication & Authorization

- User registration with BCrypt password hashing.
- Secure login and logout.
- Session fixation protection.
- Return URL support after successful login.
- Role-based access control (`ADMIN`, `AUTHOR`).
- Custom 403 access-denied handling.

### Comment System

- Allow authenticated users to post comments.
- Use the Post/Redirect/Get (PRG) pattern to prevent duplicate submissions.
- Support comment moderation and hiding.
- Enforce ownership-based moderation permissions.

### Content Management

- Create, edit, and delete blog posts.
- Toggle article visibility.
- Manage categories.
- Validate author ownership.
- Support administrative post moderation.

### Administration

- View user, post, and comment statistics.
- View category-based article statistics.
- View a dashboard of top-viewed articles.

### Security

- CSRF protection for all state-changing requests.
- SQL injection protection using prepared statements.
- XSS protection through output escaping and sanitization.
- Secure external URL validation.
- Custom error pages (403, 404, and 500).

---

## Technology Stack

| Layer | Technologies |
| --- | --- |
| Language | Java 21 |
| Web Framework | Jakarta Servlet, JSP |
| View Layer | JSP, JSTL, EL |
| Architecture | MVC |
| Build Tool | Maven |
| Application Server | Apache Tomcat 10.1 |
| Database | Microsoft SQL Server |
| Authentication | BCrypt |
| Frontend Libraries | Bootstrap, marked.js, DOMPurify, highlight.js |

---

## Architecture

The application follows a traditional MVC architecture.

```text
Browser
   |
   v
Servlet Controllers
   |
   v
DAO Layer
   |
   v
SQL Server Database
```

### Request Flow

1. Users interact with JSP pages.
2. Requests are handled by Servlet Controllers.
3. Controllers communicate with DAO classes.
4. DAO classes access SQL Server using JDBC.
5. Data is mapped into Model objects.
6. Results are forwarded to JSP views for rendering.

Cross-cutting concerns such as authentication, authorization, encoding, and CSRF protection are implemented using Servlet Filters.

---

## Project Structure

```text
DSABlog/
├── database/
│   └── setup.sql
├── images/
│   ├── HomePage.png
│   ├── ArticleList.png
│   ├── ArticleDetail.png
│   ├── AdminPostManagement.png
│   ├── CategoryManagement.png
│   └── StatisticsDashboard.png
├── src/
│   └── main/
│       ├── java/
│       │   └── dsablog/
│       │       ├── config/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── filter/
│       │       ├── model/
│       │       └── util/
│       ├── resources/
│       └── webapp/
│           ├── WEB-INF/
│           │   └── views/
│           └── css/
├── pom.xml
└── README.md
```

### Key Modules

| Module | Responsibility |
| --- | --- |
| `controller` | Handles HTTP requests. |
| `dao` | Contains database access logic. |
| `model` | Defines domain entities. |
| `filter` | Handles authentication, authorization, CSRF, and request processing. |
| `util` | Provides shared helper utilities. |
| `views` | Contains JSP pages and layouts. |
| `database` | Contains database initialization scripts. |

---

## Database Schema

The sample database contains the following core entities:

- `Users`
- `Category`
- `Post`
- `Comment`

The database initialization script is located at:

```text
database/setup.sql
```

---

## Application Preview

### Home Page

![DSA Blog home page](images/HomePage.png)

The landing page displays the latest DSA articles, categories, difficulty levels, authors, and view statistics.

### Article List

![Article list page](images/ArticleList.png)

Users can search articles by title, filter by category and difficulty level, and navigate through paginated results.

### Article Detail

![Article detail page](images/ArticleDetail.png)

The article detail page supports Markdown rendering, syntax highlighting, view tracking, and user comments.

### Admin Post Management

![Admin post management page](images/AdminPostManagement.png)

Administrative interface for creating, editing, hiding, publishing, and deleting articles.

### Category Management

![Category management page](images/CategoryManagement.png)

Administrator-only page for managing blog categories and organizing content.

### Statistics Dashboard

![Statistics dashboard](images/StatisticsDashboard.png)

Administrative dashboard showing platform statistics, category distribution, and top-viewed posts.

---

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- JDK 21
- Maven 3.9+
- Apache Tomcat 10.1+
- Microsoft SQL Server

### 1. Start SQL Server

You can run SQL Server using Docker:

```bash
docker run \
  -e ACCEPT_EULA=Y \
  -e MSSQL_SA_PASSWORD='YourPassword_123' \
  -p 1433:1433 \
  -d mcr.microsoft.com/mssql/server:2022-latest
```

> Replace `YourPassword_123` with a strong password that meets SQL Server's password requirements.

### 2. Create the Database

> **Warning:** Running `database/setup.sql` will **drop the existing `dsablog` database and permanently delete all its data** if it already exists before recreating it. Back up any existing data before executing this script, and only run it when you intend to initialize or reset the database for a local/demo environment.

Execute the following SQL script:

```text
database/setup.sql
```

You can run it using SQL Server Management Studio (SSMS), Azure Data Studio, or the `sqlcmd` command-line tool:

```bash
sqlcmd -S localhost -U sa -P "YourPassword_123" -C -f 65001 -i database/setup.sql
```

The script creates:

- The `dsablog` database.
- The `Users` table.
- The `Category` table.
- The `Post` table.
- The `Comment` table.
- Sample data.

### 3. Configure the Database Connection

Create a `db.properties` file at:

```text
src/main/resources/db.properties
```

Use `src/main/resources/db.properties.example` as the template.

Example configuration:

```properties
DB_HOST=localhost
DB_PORT=1433
DB_NAME=dsablog
DB_USER=sa
DB_PWD=your_password
```

> Do not commit your actual database credentials to Git. Keep `db.properties` out of version control and commit only the example configuration.

### 4. Build the Application

Run the following command from the project root:

```bash
mvn clean package
```

The generated WAR file is:

```text
target/dsa-blog.war
```

### 5. Deploy to Tomcat

Copy the generated WAR file:

```text
target/dsa-blog.war
```

to Tomcat's `webapps` directory:

```text
<TOMCAT_HOME>/webapps/
```

Start Tomcat and open the application in your browser:

```text
http://localhost:8080/dsa-blog/
```

---

## Demo Account

The sample database includes a preconfigured administrator account:

| Role | Email | Password |
| --- | --- | --- |
| `ADMIN` | `admin@example.com` | `ChangeMe123!` |

You can also register a new account through the application. Newly registered users are assigned the `AUTHOR` role.

> Change or remove the demo credentials before deploying the application to a public environment.

---

## Security Considerations

Implemented security measures include:

- BCrypt password hashing.
- CSRF protection.
- SQL injection prevention using prepared statements.
- XSS mitigation through output escaping and DOMPurify.
- Session fixation protection.
- Open redirect prevention.
- Server-side authorization checks.
- Custom error handling pages.

---

## Learning Outcomes

This project demonstrates practical experience with:

- Java Servlet and JSP development.
- MVC architecture implementation.
- JDBC-based database access.
- Filter-based request processing.
- Maven project management.
- Server-side validation and error handling.
- Authentication and role-based authorization.
- Relational database integration with Microsoft SQL Server.

---

## Known Limitations

This project is developed primarily for educational and portfolio purposes. It is intended to run in a local development environment rather than as a production-ready application.

Current limitations include:

- **Local Development:** Database configuration and application setup are designed for local execution.
- **Security:** Demo credentials and development-oriented configurations are provided for demonstration purposes. Additional security hardening is required before production use.
- **Testing:** Automated unit and integration test coverage is currently limited.
- **Scalability:** The application has not been optimized or tested for high traffic or large-scale deployment.
- **Deployment:** Production deployment, monitoring, and automated CI/CD pipelines are outside the current project scope.

These limitations reflect the project's current scope and may be addressed in future improvements.

---

## Team Project

Developed by a team of three students as a university project. The project demonstrates MVC web development, secure authentication and authorization, database integration, and content management.

---

## License

This project was developed for educational and portfolio purposes.
