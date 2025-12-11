# Reminder 
A simple event scheduler app built upon JMiniApp that implements a modular request-response flow.
## Features
- Simple workflow based on service requests.
- Stylized console-based menu interface with input validation
- Variety of search algorithms and automatic sorting of dates.
## Set up
Easy installation once JMiniApp is installed in your local Maven repository.

### You will need
- Maven 3.6+
- Java 23+

```
cd \...\jminiapp\examples\Reminder
mvn clean install
mvn exec:java -Dexec.mainClass="com.mycompany.reminder.ReminderAppRunner
```
## Modules
### State model
Class that represents the state of the app, it contains the essential data for the events. From the day and time to the title and description of the event.

<details open>
<summary>Event class</summary>
    
```
package com.mycompany.reminder;

import java.time.LocalDate;
import java.time.LocalTime;

public class Event extends DateTime{
    private String title;
    private String description;

    public Event(String title, String description, LocalDate date, LocalTime time) {
        super(date, time);
        this.title = title;
        this.description = description;
    }    
    
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
    
    public String getEvent(){
        return "Event: " + getTitle() + "\nDate: " + getDate() + " at " + getTime() + "\nDescription: " + getDescription();
    }
}

```
</details>

It extends another class that imports the basic date and time capabilities.

<details>
<summary>DateTime class</summary>

```
package com.mycompany.reminder;

import java.time.LocalDate;
import java.time.LocalTime;

public class DateTime {

    private LocalDate date;
    private LocalTime time;

    public DateTime(LocalDate date, LocalTime time) {
        this.date = date;
        this.time = time;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }
}

```
</details>

### Application flow
JMiniApp's lifecycle is based on initialization of data stored in JSON, execution of the app with a focus on data persistence during shutdown. In this case it was adapted to serve as a client that requests services from a ```Proxy```.
- **initialize()**: extract contents from a JSON file and into a ```List``` that will store the events and be manipulated.
- **run()**: executes the main functionalities of the app by starting the menu, asking the user to choose an option and requesting a service based on the choosing.
- **shutdown()**: takes the data from the event's ```List```  and attempts to export it into JSON.
<details open>
<summary>ReminderApp class</summary>

```java
package com.mycompany.reminder;

import com.jminiapp.core.api.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner; 
import java.time.LocalDate; 

public class ReminderApp extends JMiniApp {
    private List<Event> events;
    private boolean areThereEvents;
    Proxy myProxy = new Proxy();

    public ReminderApp(JMiniAppConfig config) {
        super(config);
    }
    
    @Override
    protected void initialize() {
        events = context.getData();
        if (events.isEmpty()) {
            events = new ArrayList<>();
            areThereEvents = false;
        } else {
            areThereEvents = true;
        }
    }
    
    @Override
    protected void run() {
        int currentMonth = LocalDate.now().getMonthValue();
        boolean eventThisMonth = false;
        int selectedOption;
        
        showStartingMenu(currentMonth, eventThisMonth);
        do{
            selectedOption = selectOption();
            runService(selectedOption);
        } while(selectedOption >= 1 && selectedOption<= 4);
    }
    
    @Override
    protected void shutdown() {
        
        context.setData(events);
        try {
            context.exportData("json");
        } catch (IOException ex) {
            System.getLogger(ReminderApp.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void showStartingMenu(int currentMonth, boolean eventThisMonth){
        System.out.println("\n       REMINDER APP");
        System.out.println("---------------------------");
        if(areThereEvents){
            for(Event event : events){
                if(event.getDate().getMonthValue() == currentMonth){
                    // Se asegura de que sea la primera vez que se encuentra una fecha en el mes actual
                    if(eventThisMonth == false){
                        System.out.println("Events this month: \n");
                        eventThisMonth = true;
                    }
                    System.out.println(event.getEvent() + "\n");
                }
            }
            if(!eventThisMonth){
                System.out.println("\nThere are no registered events this month\n");
            }  
        } else {
            System.out.println("\nThere are no registered events.\n");
        }
        System.out.println("---------------------------");
    }
    
    private int selectOption(){ 
        Scanner scanner = new Scanner(System.in);
        
        while(true){
            System.out.println("Pick an option:");
            System.out.println("1. Add new event");
            if(areThereEvents){
                System.out.println("2. Delete event");
                System.out.println("3. Look for event");
                System.out.println("4. Display all events");
            }
            System.out.println("*. Select any other number to exit");

            try{
                String input = scanner.nextLine();
                int selectedOption = Integer.parseInt(input);
                if(!areThereEvents && selectedOption != 1){
                    selectedOption = 5;
                }
                return selectedOption;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid input.\n");
            }
        }
    }
    
    private void runService(int selectedOption){
        switch(selectedOption){
            case 1: 
                events = myProxy.addEventService(events);
                if (!events.isEmpty()) {
                    areThereEvents = true;
                }
                break;
            case 2:
                events = myProxy.deleteEventService(events);
                if (events.isEmpty()) {
                    areThereEvents = false;
                }
                break;
            case 3:
                myProxy.lookForEventService(events);
                break;
            case 4:
                myProxy.displayAllEventsService(events);
                break;
            default:
                break;
        }
    }
}
```
</details>

### The Middle Man

A ```Proxy``` class acts as an intermediary between the client and the actual business logic, keeping the design modular.
1. Recieves request from the client ```(ReminderApp)```
2. Calls the server to execute the requested service
3. In case of data manipulation (addition or deletion of events), it returns the modified ```List``` recieved from the server and back into the client.

<details open>
<summary>Proxy class</summary>

```
package com.mycompany.reminder;

import java.util.List;

public class Proxy implements IServer{

    Server myServer = new Server();
    
    @Override
    public List<Event> addEventService(List<Event> events) {
        List<Event> modifiedEventList = myServer.addEventService(events);
        return modifiedEventList;
    }
    
    @Override
    public List<Event> deleteEventService(List<Event> events) {
        List<Event> modifiedEventList = myServer.deleteEventService(events);
        return modifiedEventList;
    }

    @Override
    public void lookForEventService(List<Event> events) {
        myServer.lookForEventService(events);
    }

    @Override
    public void displayAllEventsService(List<Event> events) {
        myServer.displayAllEventsService(events);
    } 
}

```

</details>

It implements an interface that states which methods, or services, are available, decoupling the services from their implementation.

<details>
<summary>IServer class</summary>

```java
package com.mycompany.reminder;

import java.util.List;

public interface IServer {
    public List<Event> addEventService(List<Event> events);
    
    public List<Event> deleteEventService(List<Event> events);
    
    public void lookForEventService(List<Event> events);
    
    public void displayAllEventsService(List<Event> events);
}

```

</details>

### Logic and services

Upon request, the ```Server``` provides services that read, delete, sort, search, create and display events, encapsulating most of the app's logic. Essentially, it processes requests and returns the updated list of events.

- **addEventService**: recieves a ```List``` and adds an event given a title, description, year, month, day, hour and minutes. It validates that the date and time are valid and haven't passed already. Returns the modified list.
- **deleteEventService**: recieves a ```List```, verifies that it isnt empty, sorts it and prints each of them with a unique index starting at one, from nearest to furthest. It then deletes the event chosen by the user based on the index and returns the modified list.
- **lookForEventService**: recieves a ```List``` and performs one out of four search algorithms based on the selection of the user and displays the result.
  - lookForEventsByTitle
  - lookForEventsByYear
  - lookForEventsByDate
  - lookForEventsBetweenDates

- **displayAllEventsService**: recieves a ```List``` and displays each and every event sorted top-down from nearest to furthest.

<details >
<summary>Server class</summary>

```

package com.mycompany.reminder;

import java.time.DateTimeException;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate; 
import java.time.LocalTime; 
import java.util.ArrayList;
import java.util.Comparator;


public class Server implements IServer{

    @Override
    public List<Event> addEventService(List<Event> events) {
        Scanner scanner = new Scanner(System.in);
        String input;
        String selectedTitle;
        String selectedDescription;
        
        int selectedYear;
        int selectedMonth;
        int selectedDay;
        LocalDate newEventDate;
        
        int selectedHour;
        int selectedMinutes;
        LocalTime newEventTime;

        System.out.println("\n---------------------------");
        System.out.println("ADDING NEW EVENT");
        
        System.out.println("\nEnter the title of the event");
        input = scanner.nextLine();
        selectedTitle = input;
        
        System.out.println("\nEnter the description of the event");
        input = scanner.nextLine();
        selectedDescription = input;
        
        while(true){
            System.out.println("\nEnter the year:");
            try{
                input = scanner.nextLine();
                selectedYear = Integer.parseInt(input);
                if(selectedYear<LocalDate.now().getYear() || selectedYear > LocalDate.now().getYear() + 1000){
                    throw new ValueOutOfLimitsException("\nError: the year is out of limits.\n");
                }
                break;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid year input.\n");
            } catch (ValueOutOfLimitsException e2){
                System.out.println(e2.getMessage());
            }
        }
        
        while(true){
            System.out.println("\nEnter the month (between 1 - 12):");
            try{
                input = scanner.nextLine();
                selectedMonth = Integer.parseInt(input);
                
                if(selectedMonth>12 || selectedMonth<1){
                    throw new ValueOutOfLimitsException("\nError: the month is out of limits.\n");
                }
                
                if(selectedYear == LocalDate.now().getYear() && selectedMonth < LocalDate.now().getMonthValue()){
                    throw new ValueOutOfLimitsException("\nError: the selected month of the current year has already passed\n");
                }
                
                break;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid month input.\n");
            } catch (ValueOutOfLimitsException e2){
                System.out.println(e2.getMessage());
            }
        }
        
        while(true){
            System.out.println("\nEnter the day:");
            try{
                input = scanner.nextLine();
                selectedDay = Integer.parseInt(input);
                
                if(selectedDay<1){
                    throw new ValueOutOfLimitsException("\nError: the selected day is less than 1\n");
                }
                
                if(selectedYear == LocalDate.now().getYear() && selectedMonth == LocalDate.now().getMonthValue() && selectedDay<LocalDate.now().getDayOfMonth()){
                    throw new ValueOutOfLimitsException("\nError: the selected day has already passed\n");
                }
                
                newEventDate = LocalDate.of(selectedYear, selectedMonth, selectedDay);
                break;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid day input.\n");
            } catch (DateTimeException e2){
                System.out.println("\nError: invalid day.\n");
            } catch (ValueOutOfLimitsException e3){
                System.out.println(e3.getMessage());
            }
        }
        
        while(true){
            System.out.println("\nEnter the hour of the event");
            try{
                input = scanner.nextLine();
                selectedHour = Integer.parseInt(input);
                
                if(selectedHour<0 || selectedHour>23){
                    throw new ValueOutOfLimitsException("\nError: the hour is out of limits\n");
                }
                
                if(LocalDate.now().equals(newEventDate) && selectedHour < LocalTime.now().getHour()){
                    throw new ValueOutOfLimitsException("\nError: the selected hour has already passed\n");
                }
                
                break;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid hour input.\n");
            } catch (ValueOutOfLimitsException e2){
                System.out.println(e2.getMessage());
            }
        }
        
        while(true){
            System.out.println("\nEnter the minutes of the selected hour\n");
            try{
                input = scanner.nextLine();
                selectedMinutes = Integer.parseInt(input);
                
                if(selectedMinutes < 0 || selectedMinutes > 59 ){
                    throw new ValueOutOfLimitsException("\nError: the minutes are out of limits\n");
                }
                
                newEventTime = LocalTime.of(selectedHour, selectedMinutes);
                
                if(LocalDate.now().equals(newEventDate) && LocalTime.now().isAfter(newEventTime)){
                    throw new ValueOutOfLimitsException("\nError: the selected minutes of this date have already passed, cancelling operation and returning to the main menu\n");
                }
                break;
            } catch (NumberFormatException e1){
                System.out.println("\nError: invalid minutes input.\n");
            } catch (ValueOutOfLimitsException e2){
                System.out.println(e2.getMessage());
                return events;
            } 
        }
        
        events.add(new Event(selectedTitle, selectedDescription, newEventDate, newEventTime));
        events = sortEvents(events);
        return events;
    }

    @Override
    public List<Event> deleteEventService(List<Event> events) {
        Scanner scanner = new Scanner(System.in);
        int index = 1;
        int indexToDelete = -1;
        
        events = sortEvents(events);
        
        if(events.isEmpty()){
            System.out.println("\nThere are no events: cancelling operation\n");
            return events;
        } 
        System.out.println("\n---------------------------");
        System.out.println("DELETING EVENT\n");
        
        for(Event event : events){
            System.out.println("Index: " + index);
            System.out.println(event.getEvent() + "\n");
            index++;
        }
        
        System.out.println("These are all registered events with their respective index (unique number).");
        System.out.println("Please enter the index of the event you want to delete");
        System.out.println("If you wish to cancel this operation, enter: x");
        
        while(true){
            try{
            String input = scanner.nextLine();
            if(input.equalsIgnoreCase("x")){
                return events;
            }
            indexToDelete = Integer.parseInt(input);
            indexToDelete--;
            
            if(indexToDelete >= 0 && indexToDelete <= events.size()){
                events.remove(indexToDelete);
                System.out.println("Event with index: '" + indexToDelete+1 + "' was deleted");
                events = sortEvents(events);
                return events;
            } else {
                throw new ValueOutOfLimitsException("\nError: the selected index does not exist\n");
            }

            }catch (NumberFormatException e1){
                System.out.println("\nError: input is not a number.\n");
            }catch (IndexOutOfBoundsException e2){
                System.out.println("Error: the selected index is out of bounds");
            } catch (ValueOutOfLimitsException e3){
                System.out.println(e3.getMessage());
            } 
        }
    }

    @Override
    public void lookForEventService(List<Event> events) {
        Scanner scanner = new Scanner(System.in);
        int selectedOption;
        boolean exit = false;
        String input;
        
        System.out.println("\n---------------------------");
        System.out.println("LOOKING FOR REGISTERED EVENTS");
        
        while(true){

            while(true){
                
                System.out.println("\nPick an option:");
                System.out.println("1. Look for events by title");
                System.out.println("2. Look for events by year");
                System.out.println("3. Look for events in a particular date");
                System.out.println("4. Look for events between two dates");
                System.out.println("*. Select any other number to exit this sub-menu");
                
                try{
                    input = scanner.nextLine();
                    selectedOption = Integer.parseInt(input);
                    break;
                } catch (NumberFormatException e1){
                    System.out.println("\nError: invalid input.\n");
                }
            }
            
            System.out.println("\n");
            switch(selectedOption){
                case 1:
                    System.out.println("Enter the title:");
                    String titleSearch = scanner.nextLine();
                    lookForEventsByTitle(events, titleSearch);
                    break;
                case 2:
                    System.out.println("Enter the year:");
                    try{
                        input = scanner.nextLine();
                        int yearSearch = Integer.parseInt(input);
                        lookForEventsByYear(events, yearSearch);
                    } catch (NumberFormatException e1){
                        System.out.println("\nError: invalid input.\n");
                    }
                    break;
                case 3:
                    try{
                        System.out.println("Enter the year of the date:");
                        input = scanner.nextLine();
                        int dateYear = Integer.parseInt(input);
                        if(dateYear<0){
                            throw new ValueOutOfLimitsException("\nError: the year is out of limits\n");
                        }

                        System.out.println("\nEnter the month of the date:");
                        input = scanner.nextLine();
                        int dateMonth = Integer.parseInt(input);
                        if(dateMonth < 1 || dateMonth > 12){
                            throw new ValueOutOfLimitsException("\nError: the month is out of limits\n");
                        }

                        System.out.println("\nEnter the day of the date:");
                        input = scanner.nextLine();
                        int dateDay = Integer.parseInt(input);
                        
                        LocalDate oneDateSearch = LocalDate.of(dateYear, dateMonth, dateDay);
                        
                        lookForEventsByDate(events, oneDateSearch);
                    }catch (NumberFormatException e1){
                        System.out.println("\nError: invalid number input.\n");
                    }catch (DateTimeException e2){
                        System.out.println("\nError: invalid date.\n");
                    }catch (ValueOutOfLimitsException e3){
                        System.out.println(e3.getMessage());
                    } 
                    break;
                case 4:
                    try{
                        // Starting date
                        System.out.println("Enter the year of the starting date:");
                        input = scanner.nextLine();
                        int startingDateYear = Integer.parseInt(input);
                        if(startingDateYear<0){
                            throw new ValueOutOfLimitsException("\nError: the year is out of limits\n");
                        }

                        System.out.println("\nEnter the month of the starting date:");
                        input = scanner.nextLine();
                        int startingDateMonth = Integer.parseInt(input);
                        if(startingDateMonth < 1 || startingDateMonth > 12){
                            throw new ValueOutOfLimitsException("\nError: the month is out of limits\n");
                        }

                        System.out.println("\nEnter the day of the starting date:");
                        input = scanner.nextLine();
                        int startingDateDay = Integer.parseInt(input);
                        
                        LocalDate startingDate = LocalDate.of(startingDateYear, startingDateMonth, startingDateDay);
                        
                        // End date
                        System.out.println("\nEnter the year of the end date:");
                        input = scanner.nextLine();
                        int endDateYear = Integer.parseInt(input);
                        if(endDateYear<0){
                            throw new ValueOutOfLimitsException("\nError: the year is out of limits\n");
                        }

                        System.out.println("\nEnter the month of the date:");
                        input = scanner.nextLine();
                        int endDateMonth = Integer.parseInt(input);
                        if(endDateMonth < 1 || endDateMonth > 12){
                            throw new ValueOutOfLimitsException("\nError: the month is out of limits\n");
                        }

                        System.out.println("\nEnter the day of the date:");
                        input = scanner.nextLine();
                        int endDateDay = Integer.parseInt(input);
                        
                        LocalDate endDate = LocalDate.of(endDateYear, endDateMonth, endDateDay);
                        
                        if(startingDate.isBefore(endDate)){
                            lookForEventsBetweenDates(events, startingDate, endDate);
                        } else {
                            throw new ValueOutOfLimitsException("\nError: the starting date has to be set before the end date\n");
                        }
                        
                        
                    }catch (NumberFormatException e1){
                        System.out.println("\nError: invalid number input.\n");
                    }catch (DateTimeException e2){
                        System.out.println("\nError: invalid date.\n");
                    }catch (ValueOutOfLimitsException e3){
                        System.out.println(e3.getMessage());
                    } 
                    break;
                default:
                    exit = true;
                    break;
                    
            }
            if(exit){
                break;
            }
        }
   
    }

    @Override
    public void displayAllEventsService(List<Event> events) {
        
        System.out.println("\n---------------------------");
        System.out.println("DISPLAYING ALL REGISTERED EVENTS\n");
        
        events = sortEvents(events);
        for(Event event : events){
            System.out.println(event.getEvent() + "\n");
        }
    }
    
    public List<Event> sortEvents(List<Event> events) {
        events.sort(
            Comparator.comparing(Event::getDate)
                      .thenComparing(Event::getTime)
        );

        return events;
    }
    
    public void lookForEventsByTitle(List<Event> events, String titleSearch) {
        List<Event> results = new ArrayList<>();

        for (Event event : events) {
            if (event.getTitle().toLowerCase().contains(titleSearch.toLowerCase())) {
                results.add(event);
            }
        }

        if(results.isEmpty()){
            System.out.println("\nThere are no events with a title similar to your search\n");
        } else {
            for(Event event : results){
                System.out.println(event.getEvent() + "\n");
            }
        }
    }
    
    public void lookForEventsByYear(List<Event> events, int year) {
        List<Event> results = new ArrayList<>();
        for (Event event : events) {
            if (event.getDate().getYear() == year) {
                results.add(event);
            }
        }
        
        if(results.isEmpty()){
            System.out.println("\nThere are no events in the selected year\n");
        } else {
            for(Event event : results){
                System.out.println(event.getEvent() + "\n");
            }
        }
    }
    
    public void lookForEventsByDate(List<Event> events, LocalDate date) {
        List<Event> results = new ArrayList<>();
        for (Event event : events) {
            if (event.getDate().equals(date)) {
                results.add(event);
            }
        }
        
        if(results.isEmpty()){
            System.out.println("\nThere are no events on that date\n");
        } else {
            for(Event event : results){
                System.out.println(event.getEvent() + "\n");
            }
        }
        
    }

    public void lookForEventsBetweenDates(List<Event> events, LocalDate startingDate, LocalDate endDate) {
        List<Event> results = new ArrayList<>();
        for (Event event : events) {
            LocalDate date = event.getDate();
            if ((date.isEqual(startingDate) || date.isAfter(startingDate)) && (date.isEqual(endDate) || date.isBefore(endDate))) {
                results.add(event);
            }
        }
        
        if(results.isEmpty()){
            System.out.println("\nThere are no events between those dates\n");
        } else {
            for(Event event : results){
                System.out.println(event.getEvent() + "\n");
            }
        }
    }

}


```
</details>

It also uses a custom unchecked exception that encapsulates specific errors when faced with invalid user inputs.

<details>
<summary>ValueOutOfLimitsException class</summary>

```
package com.mycompany.reminder;


public class ValueOutOfLimitsException extends RuntimeException{
    public ValueOutOfLimitsException(String message){
        super(message);
    }
}

```
</details>

### Format adapter

This class acts as a bridge between the ````Event```` objects and JSON file storage. It tells the JMiniApp framework that ````Event```` is the type of object that can be serialized and deserialized using the JSON adapter.

- The class implements JSONAdapter, so it handles ````Event```` objects.
- It overrides ````getstateClass()```` to tell the framework that this adapter works with Event.
- When the app saves or loads state, it will use this adapter to convert ````Event```` objects to/from JSON.

<details open>
<summary>ReminderJSONAdapter class</summary>

```

package com.mycompany.reminder;

import com.jminiapp.core.adapters.JSONAdapter;

public class ReminderJSONAdapter implements JSONAdapter<Event> {
    @Override
    public Class<Event> getstateClass() {
        return Event.class;
    }
}
```

</details>

### Configuration and launch
The app runner configures the app: declaring the persistent state type ````(Event)````, connecting the format adapter ````ReminderJSONAdapter```` for saving/loading events, specifying the principal app class ````(ReminderApp)```` and running the app from the very start.
- **forApp(ReminderApp.class)**: points out to the class that needs to be executed.
- **named("Reminder")**: assigns a name to the app.
- **withState(Event.class)**: indicates that the app's state will be managed using objects of type ````Event````.
- **withAdapters(new ReminderJSONAdapter())**: points out to the class that will serve as the format adapter between the state object ````(Event)```` and the JSON format.
- **run(args)**: It actually runs the application over at the ````ReminderApp```` class, passing the command-line arguments.

<details open>
<summary>ReminderAppRunner class</summary>

```
package com.mycompany.reminder;

import com.jminiapp.core.engine.JMiniAppRunner;

public class ReminderAppRunner {
    public static void main(String[] args) {
        JMiniAppRunner
            .forApp(ReminderApp.class)
            .named("Reminder")
            .withState(Event.class)
            .withAdapters(new ReminderJSONAdapter())
            .run(args);
    }
}
```
</details>

## Run demonstration

When first running it you will be greeted by the upcoming events on the current month. If you got some events registered prior to the execution you will get more options right from the start.

```
       REMINDER APP
---------------------------

There are no registered events.

---------------------------
Pick an option:
1. Add new event
*. Select any other number to exit
```

Adding a new event.

```
Pick an option:
1. Add new event
*. Select any other number to exit
1

---------------------------
ADDING NEW EVENT

Enter the title of the event
Christmas

Enter the description of the event
A happy holiday

Enter the year:
2025

Enter the month (between 1 - 12):
12

Enter the day:
25

Enter the hour of the event
0

Enter the minutes of the selected hour

0
```
Full interactive menu once there is at least one event registered.
```
Pick an option:
1. Add new event
2. Delete event
3. Look for event
4. Display all events
*. Select any other number to exit
```
Displaying all registered events, automatically sorted top-down from closest to furthest
```
Pick an option:
1. Add new event
2. Delete event
3. Look for event
4. Display all events
*. Select any other number to exit
4

---------------------------
DISPLAYING ALL REGISTERED EVENTS

Event: Math homework
Date: 2025-12-14 at 23:59
Description: Vector calculus homework, from the book "An illustrative guide to multivariable and Vector Calculus" pages 120 to 138

Event: Christmas
Date: 2025-12-25 at 00:00
Description: A happy holiday

Event: Milaneso's birthday
Date: 2026-05-27 at 10:30
Description: The birthday of my beloved cat
```

Easy event deletion based on unique indexes.

```
Pick an option:
1. Add new event
2. Delete event
3. Look for event
4. Display all events
*. Select any other number to exit
2

---------------------------
DELETING EVENT

Index: 1
Event: Math homework
Date: 2025-12-14 at 23:59
Description: Vector calculus homework, from the book "An illustrative guide to multivariable and Vector Calculus" pages 120 to 138

Index: 2
Event: Christmas
Date: 2025-12-25 at 00:00
Description: A happy holiday

Index: 3
Event: Milaneso's birthday
Date: 2026-05-27 at 10:30
Description: The birthday of my beloved cat

These are all registered events with their respective index (unique number).
Please enter the index of the event you want to delete
If you wish to cancel this operation, enter: x
1
Event with index: '01' was deleted
```
