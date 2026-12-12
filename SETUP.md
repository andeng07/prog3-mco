# Stationary Eatery Kiosk (JavaFX + MySQL)

## Requirements
- JDK 22 or newer (the original code uses `_` unnamed variables; JDK 25 is fine)
- MySQL 8.x
- Gradle is bundled (`gradlew`)

## 1. Create the database
Run `database/schema.sql` in MySQL Workbench (File > Open SQL Script > Execute).
It creates the `kiosk` database, all tables, and sample data. Re-running it is safe.

## 2. Tell the app how to connect
Copy `kiosk.properties.example` to `kiosk.properties` (same folder as `build.gradle.kts`) and set `db.user` / `db.password`.
Alternatively set the environment variables `KIOSK_DB_URL`, `KIOSK_DB_USER`, `KIOSK_DB_PASSWORD`.
`kiosk.properties` is git-ignored. Do not hard-code passwords in source.

## 3. Run
    ./gradlew run          (Windows: gradlew.bat run)

## Sample logins (password for all: hello123)
| Sign in as | Email              | Notes                        |
|------------|--------------------|------------------------------|
| Admin      | admin@kiosk.ph     | manage eateries and accounts |
| Eatery     | potima@gmail.com   | Jollibee staff               |
| Eatery     | aisha@gmail.com    | McDonald's staff             |
| Customer   | (no login)         | "Order as a Customer" button |

## Where things moved from the Swing version
| Swing class                    | JavaFX replacement                                   |
|--------------------------------|------------------------------------------------------|
| LogInPanel                     | login-view.fxml / LoginController                    |
| CustomerPanel                  | customer/customer-entry.fxml / CustomerEntryController |
| OrderDashboard                 | customer/customer-orders.fxml / CustomerOrdersController |
| PlaceOrderPanel                | customer/place-order.fxml / PlaceOrderController     |
| EateryDashboard                | eatery/dashboard.fxml + eatery/orders.fxml           |
| ManageMenuPanel                | eatery/menu.fxml / MenuController                    |
| ManageIngredientsPanel         | eatery/ingredients.fxml / IngredientsController      |
| Repository (ArrayLists)        | persistence/*Repository (MySQL)                      |

Order stages: Placed/Preparing/Ready/Completed became PENDING/CONFIRMED/PREPARING/READY/COMPLETED
(plus REJECTED/CANCELLED), following the transition rules already in `Order.java`.
