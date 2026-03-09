# CityStyle Footwear - Inventory Management System

A Java-based desktop application designed for managing shoe inventory, processing sales, and handling returns for CityStyle Footwear.

## Features

- **Inventory Selection & Search**: View the entire inventory and search for specific models or brands.
- **Stock Management**: 
    - Add new shoes to the system with detailed specifications (Model, Brand, Size, Color, Price).
    - **Validation**: Enforces non-negative pricing and a minimum stock of 1 for new additions.
- **Pricing Control**:
    - Manage standard and promotional pricing.
    - Bulk price updates for specific brands.
- **Sales & Checkout**: Process shoe purchases with automatic stock reduction.
- **Returns Processing**: Handle customer returns by restock-ing items based on precise matching (Model, Brand, Size, Color).
- **Manager Dashboard**: Centralized control for managers to edit details, manage requests, and oversee suppliers.

## Technical Details

- **Language**: Java
- **UI Framework**: Swing (AWT)
- **Database**: PostgreSQL (via JDBC)
- **Architecture**: DAO (Data Access Object) pattern for clean separation of database logic.

## Recent Updates

### Input Validation
- Added strict validation to `AddShoeUI` and `EditShoeUI`.
- Prevents negative values for Price, Stock, and Promotional Price.
- Ensures all numeric fields receive valid number inputs, providing clear error popups otherwise.
- **Requirement**: New shoes must be added with a stock quantity of at least 1.

## Getting Started

1. Ensure a PostgreSQL database is running.
2. Configure database credentials in `src/DBConnection.java`.
3. Run `src/Main.java` to start the application (or specific UI classes like `AddShoeUI`).

---
*Developed for CityStyle Footwear Inventory Control.*
