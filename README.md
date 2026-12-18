# Product Management System (Java + Swing + JDBC + MySQL)

## Features
- Add a product
- View all products
- Update product details
- Delete a product
- Search by product name or category
- Input validation for price and quantity

## Requirements
- JDK 17 or later
- MySQL Server and MySQL Workbench
- Maven (Eclipse and VS Code can import Maven projects)

## Setup
1. Open MySQL Workbench and run the complete `database.sql` script.
2. Open `src/main/java/com/productmanagement/DBConnection.java`.
3. Change `PASSWORD` from `your_mysql_password` to your MySQL root password.
4. Import/open this folder as an existing Maven project in Eclipse or VS Code.
5. Wait for Maven to download MySQL Connector/J.
6. Run `ProductManagementApp.java`.

## Database details
- Database: `product_management`
- Table: `products`
- Columns: `id`, `name`, `category`, `price`, `quantity`

## Important
This is a learning/college mini-project starter. Do not use the sample root database credentials in a real deployed application.
