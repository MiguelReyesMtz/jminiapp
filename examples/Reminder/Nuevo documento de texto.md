# Reminder App
A modular event scheduler application built upon **JMiniApp** that implementa un flujo modular de solicitud-respuesta utilizando el **Patrón Proxy**.

## Overview
This example demonstrates how to build a client-server style architecture within a local CLI application. It uses a **Proxy** to decouple the user interface (Client) from the business logic (Server). Users can schedule, search, delete, and persist events automatically.

## Features
- **Modular Design:** Implements the Proxy design pattern to separate concerns.
- **Event Management:** Add, delete, and display events with automatic chronological sorting.
- **Advanced Search:** Find events by title, specific date, year, or date range.
- **Input Validation:** Robust handling of dates and times (e.g., preventing past dates).
- **Persistent State:** Events are automatically saved and loaded from JSON.

## Project Structure

```
reminder/
├── pom.xml
├── README.md
└── src/main/java/com/mycompany/reminder/
    ├── ReminderApp.java         # Client: Main UI and Menu
    ├── ReminderAppRunner.java   # Bootstrap configuration
    ├── Event.java               # State Model (Data)
    ├── DateTime.java            # Helper class for Date/Time
    ├── ReminderJSONAdapter.java # JSON Persistence logic
    ├── Proxy.java               # Middle-man (Interceptor)
    ├── Server.java              # Business Logic (Sorting/Searching)
    └── IServer.java             # Interface defining available service
```