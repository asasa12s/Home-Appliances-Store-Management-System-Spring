# Home Appliances Store Management System

### Struts 2, Spring MVC & MyBatis Implementation

A Java-based e-commerce web application designed for managing an online home appliances store. This project is the second implementation of the Home Appliances Store Management System, featuring the same user interface, design, styling, and core functionality as the original version, but developed using a different set of Java frameworks and database technologies.

## Overview

The application provides an online shopping platform where customers can browse home appliances, view product details, manage shopping carts, and place orders. It also includes administrative functionality for managing products, customer accounts, and store operations.

This implementation demonstrates the use of multiple Java web frameworks and database technologies to develop a complete web-based e-commerce application.

## Technologies Used

- **Java 17** – Core application programming language
- **Struts 2** – Web application framework
- **Spring MVC** – Model-View-Controller architecture and request handling
- **MyBatis** – SQL mapping and database persistence
- **MariaDB** – Relational database management system
- **JSP** – Dynamic web page rendering
- **HTML5 & CSS3** – Frontend structure and styling
- **JavaScript** – Client-side functionality and interactions
- **XML** – Application and framework configuration
- **Apache Maven** – Dependency management and build automation
- **Apache Tomcat** – Web application server

## Key Features

- **User Authentication:** Customer registration and login functionality.
- **Product Catalogue:** Browse home appliances and view product details.
- **Shopping Cart:** Add, remove, and manage selected products.
- **Checkout:** Submit orders through the checkout process.
- **Order Management:** Process and manage customer orders.
- **User Management:** Manage customer accounts and profile information.
- **Product Management:** Administrative controls for managing store products.
- **Admin Dashboard:** Centralized administrative functionality.
- **Database Integration:** MariaDB integration using MyBatis for database operations.

## Application Architecture

The application combines multiple Java frameworks:

- **Struts 2** handles storefront pages, shopping cart operations, order submission, and administrative functionality.
- **Spring MVC** manages account-related requests and REST-style JSON endpoints.
- **Spring Dependency Injection** manages application services and their dependencies.
- **MyBatis** maps Java interfaces to SQL statements for database operations.
- **MariaDB** stores application data, including products, users, orders, and other records.

Spring also manages checkout operations within a database transaction.

## Project Structure

```text
Home-Appliances-Store-Management-System-Spring/
│
├── database/
│   └── schema.sql
│
├── dist/
│   └── home-appliances-store.war
│
├── src/
│   └── main/
│       ├── java/
│       ├── resources/
│       └── webapp/
│
├── pom.xml
├── Start Store.cmd
├── Stop Store.cmd
├── Store.ps1
└── README.md
```

## Getting Started

### Prerequisites

- JDK 17 or compatible Java 17 distribution
- Apache Maven 3.9 or compatible version
- MariaDB
- Apache Tomcat compatible with the application

### Installation and Setup

1. Clone this repository.
2. Install the required Java development environment and application server.
3. Install and configure MariaDB.
4. Create and configure the application database using the provided `database/schema.sql` script.
5. Configure the database connection settings according to your local MariaDB installation.
6. Open the project in IntelliJ IDEA or another compatible Java IDE.
7. Import the project as a Maven project and resolve dependencies.
8. Build the application using Maven:

   ```bash
   mvn clean package
   ```

9. Deploy the generated WAR file to your configured Tomcat server.
10. Start the server and access the application through your browser.

**Note:** The `_redist/` directory containing bundled Java, MariaDB, Tomcat, and Maven distributions is excluded from this repository. These dependencies must be installed separately.

## Original vs. Second Implementation

This project is the second implementation of the Home Appliances Store Management System. Both versions share the same user interface, design, styling, and core application functionality. The primary difference is their underlying technology stack.

| Original Implementation | Second Implementation |
|---|---|
| Java Servlets | Struts 2 |
| JSP | JSP |
| JDBC | MyBatis |
| MySQL | MariaDB |

The second implementation additionally uses Spring MVC and Spring Dependency Injection.

## Learning Objectives

This project provided practical experience in:

- Developing Java-based web applications.
- Implementing MVC architecture using different frameworks.
- Integrating Struts 2 and Spring MVC.
- Performing database operations using MyBatis.
- Working with MariaDB and relational database design.
- Managing application dependencies using Maven.
- Building and deploying Java web applications.

## Project Purpose

Developed as an academic Computer Science project to explore Java enterprise web development, framework integration, database connectivity, and the implementation of the same application using alternative technology stacks.

