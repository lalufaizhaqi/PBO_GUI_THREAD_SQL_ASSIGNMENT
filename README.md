![App Screenshot](screenshot.png)

# Movie List Management

A desktop application built with **Java Swing** for managing a movie collection. It provides CRUD (Create, Read, Update, Delete) operations, search functionality by title, director, or genre, as well as release year and movie rating management.

### Thread Usage

Threads are used for database operations through the `runDb()` method. Operations such as loading, adding, updating, and deleting data run in a *background thread* (`db-film-worker`) to keep the user interface responsive and prevent freezing. Action buttons are temporarily disabled during execution, and `SwingUtilities.invokeLater()` is used to safely update the UI once the database task finishes.

### SQL Usage

MySQL is used as the database to store movie information, with database connectivity handled through JDBC using `PreparedStatement` and database transactions (`commit` and `rollback`). The `schema.sql` file creates the `db_film` database and `film` table, as well as inserts some initial movie records.

### Technologies

* Java Swing
* Java Threads
* MySQL
* JDBC
