# ELEGANCE – Fashion Store Management System

## Project Description

Elegance Fashion Store is a fashion store management system developed to manage products, customers, sales, and online shopping activities.

The project includes a Java Swing desktop application and a web-based shopping interface connected through a Spring Boot REST API and MySQL database.

## Features

### Desktop Application
- User Login
- Product Management
- Customer Management
- Sales Management
- Automatic stock reduction
- Low stock monitoring
- Revenue tracking

### Web Application
- Fashion product display
- Product search
- Product stock availability
- Shopping cart
- Customer checkout
- Order history (My Orders)
- Responsive user interface

### Backend API
- Retrieve products from MySQL
- Process customer orders
- Calculate order totals
- Update product stock automatically
- Retrieve order history

## Technologies Used

- Java
- Java Swing
- HTML
- CSS
- JavaScript
- Spring Boot
- MySQL
- JDBC
- Maven
- Git and GitHub
- Postman
- Visual Studio Code

## Project Structure

```text
fashion-store/
│
├── src/
│   └── Java Desktop Application
│
├── web/
│   ├── index.html
│   ├── style.css
│   ├── script.js
│   ├── orders.html
│   └── orders.js
│
├── fashion-store-api/
│   └── fashion-store-api/
│       ├── pom.xml
│       └── src/
│
├── schema.sql
├── add_customers.sql
├── db.properties.example
└── README.md
```

## Database

Database Name: `fashion_store`

Main database tables:
- users
- products
- sales
- customers

## How to Run the Project

### 1. Clone the Repository

```bash
git clone https://github.com/hhkhdilhara/Fashion-Store.git
```

### 2. Open the Project

Open the cloned project folder using Visual Studio Code.

### 3. Configure MySQL

- Install and start MySQL Server.
- Create the `fashion_store` database by running `schema.sql`.
- Run `add_customers.sql` if required.
- Configure your local database username and password.

### 4. Run Spring Boot API

Open the terminal inside the folder containing `pom.xml`.

```bash
mvn spring-boot:run
```

The API runs at:

`http://localhost:8081`

Products API:

`http://localhost:8081/api/products`

Order History API:

`http://localhost:8081/api/sales/history`

### 5. Run the Website

Open `web/index.html` using the VS Code Live Server extension.

Make sure the Spring Boot API and MySQL server are running.

## Developer

Developed as a Fashion Store Management System project.

**Project Name:** ELEGANCE – Fashion Store


## Running the Project on Another Computer

To run this project on another computer, follow these steps.

### 1. Install Required Software

Install the following:
- JDK 21 or later
- MySQL Server
- Visual Studio Code
- Git
- Maven (if not using the Maven Wrapper)

### 2. Clone the Repository

```bash
git clone https://github.com/hhkhdilhara/Fashion-Store.git
```

Open the cloned `fashion-store` folder in VS Code.

### 3. Set Up the Database

1. Start MySQL Server.
2. Open `schema.sql` in VS Code or MySQL Workbench.
3. Run the SQL script.
4. Run `add_customers.sql` if required.

### 4. Configure the Desktop Application

1. Copy `db.properties.example`.
2. Rename the copy to `db.properties`.
3. Enter your own local MySQL username and password.
4. Save the file.

Do not upload `db.properties` to GitHub.

### 5. Configure the Spring Boot API

Create a local `application.properties` file inside:

`fashion-store-api/fashion-store-api/src/main/resources/`

Add the following configuration:

```properties
spring.application.name=fashion-store-api
spring.datasource.url=jdbc:mysql://localhost:3306/fashion_store
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
server.port=8081
```

Replace `YOUR_MYSQL_PASSWORD` with your own MySQL password.

Do not upload this file containing your password to GitHub.

### 6. Run the Spring Boot API

Open the terminal inside the folder containing `pom.xml`.

```bash
.\mvnw.cmd spring-boot:run
```

The API will run at:

`http://localhost:8081`

### 7. Run the Website

Open `web/index.html` using VS Code Live Server.

Make sure MySQL and the Spring Boot API are running before using the website.

### Important

Each computer needs its own local database configuration. Never share your actual database password through GitHub.

