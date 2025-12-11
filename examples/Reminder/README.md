# Reminder Example
A modular event scheduler application built upon JMiniApp that implements a request-response workflow.

## Overview
This example demonstrates how to build a client-server style project. It uses a Proxy to decouple the client from the business logic. Users can schedule, search, delete, and add events.

## Features
- **Modular Design:** Implements the Proxy design pattern to separate concerns.
- **Event Management:** Add, delete, and display events with automatic sorting.
- **Advanced Search:** Find events by title, specific date, year, or date range.

## Project directory

```
Reminder/
├── target
├── pom.xml
├── README.md
└── src/main/java/com/mycompany/reminder/
    ├── ReminderApp.java                # Client: Main menu
    ├── ReminderAppRunner.java          # Bootstrap configuration and execution
    ├── Event.java                      # State Model
    ├── DateTime.java                   # Helper class for Date/Time
    ├── ReminderJSONAdapter.java        # JSON persistence adapter
    ├── Proxy.java                      # Middle-man between client and services
    ├── Server.java                     # Business Logic
    ├── IServer.java                    # Interface defining available services
    └── ValueOutOfLimitsException.java  # Custom exception
```

## Essential components

### Data: ```Event``` and ```DateTime```

Represents the core state. Holds the title, description, date, and time.

### Client: ```ReminderApp```

The entry point for the user. It handles the menu loop and some degree of visual output but leaves all data manipulation requests to the Proxy.

### The Proxy Pattern: ```Proxy```, ```IServer```, ```Server```

- IServer: Defines the contract for services (add, delete, search).

- Proxy: Intercepts client requests and forwards them to the Server.

- Server: Contains the heavy lifting: search algorithms, date sorting logic, and validation rules.

### Persistence: ```ReminderJSONAdapter```

Connects the Event objects with the JMiniApp core to ensure data is saved to data.json on shutdown and loaded on startup.
## Building and Running 
### Prerequisites

    Java 23+

    Maven 3.6+

### Build the project

```
mvn clean install
```
Run the application

```
mvn exec:java -Dexec.mainClass="com.mycompany.reminder.ReminderAppRunner
```


## Usage Example

Main user interface

```

      REMINDER APP
---------------------------
Events this month: 

Event: Doctor Appointment
Date: 2023-10-25 at 14:30
Description: Annual checkup

---------------------------
Pick an option:
1. Add new event
2. Delete event
3. Look for event
4. Display all events
*. Select any other number to exit

```

Adding an Event

```
Pick an option:
1. Add new event
2. Delete event
3. Look for event
4. Display all events
*. Select any other number to exit
1

---------------------------
ADDING NEW EVENT

Enter the title of the event: Team Meeting
Enter the description of the event: Project
Enter the year: 2025
Enter the month (1-12): 11
Enter the day: 15
```