# Syllabus mapping (CS23322 Object Oriented Programming Laboratory)

| Lab topic | Where it is used in this project |
|---|---|
| Classes and objects (Ex 4) | Camper.java, BookingService.java, BookingLog.java |
| Inheritance and polymorphism (Ex 5) | Site.java is the base class. TwoPersonSite, FourPersonSite and SixPersonSite extend it and give their own capacity() and type() |
| Interfaces (Ex 6) | Reservable.java (implemented by BookingGrid) and Storage.java (implemented by Db and MemoryStorage) |
| Exception handling (Ex 7) | BookingException.java and StorageException.java, with try-catch in BookingService.java and Main.java |
| Multithreading (Ex 8) | BookingLoader.java extends Thread. Main.java uses a thread pool so several requests run together. synchronized methods protect the booking grid |
| Generics (Ex 9) | Cache.java is a generic class Cache<K, V> |
| Collections | ArrayList and HashMap in MemoryStorage.java and Cache.java |
| Arrays | BookingGrid.java uses a 2D array of 8 campsites x 7 days |
| File handling | BookingLog.java writes every booking and status change to logs/bookings.log |
| Sockets and networking (Ex 10) | The HTTP server in Main.java runs on a socket on port 8080. The ESP32 and the web page connect to it |
| JDBC with MySQL (Ex 11) | Db.java uses DriverManager, PreparedStatement and ResultSet |

Not used: RMI, Swing and JavaFX. They are not needed for this project.
