# Fashion Store Management System

A Java Swing and MySQL based Fashion Store Management System.

## Features
- Admin Login
- Product Management
- Sales Management
- Automatic Stock Updates
- Customer Management
- Customer Purchase History
- Daily Sales Reports
- Top 5 Best-Selling Products

## Technologies
- Java
- Java Swing
- MySQL
- Maven

## Installation

1. Install Java JDK 21 or later.
2. Install MySQL Server.
3. Clone this repository.
4. Open the project in VS Code.
5. Create the database by running `schema.sql`.
6. Run `add_customers.sql` after `schema.sql` to create the customers table.
7. Create a file named `db.properties` in the project root folder.

Add your own database details to `db.properties`:

```properties
url=jdbc:mysql://localhost:3306/fashion_store
user=root
password=YOUR_PASSWORD
```

Replace `YOUR_PASSWORD` with your own MySQL password.

**Never upload your actual `db.properties` file or database password to GitHub.**

## Run the Project

Run the following Maven command:

```bash
mvn clean compile
mvn exec:java "-Dexec.mainClass=com.fashionstore.Main"
```

## Default Login

- Username: admin
- Password: admin123

Change the default password before using this application in a real environment.