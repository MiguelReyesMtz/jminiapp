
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
                System.out.println("2. Look for events by month and year");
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
    
    public void lookForEventsByMonth(List<Event> events, int year, int month) {
        List<Event> results = new ArrayList<>();
        for (Event event : events) {
            LocalDate date = event.getDate();
            if (date.getYear() == year && date.getMonthValue() == month) {
                results.add(event);
            }
        }
        
        if(results.isEmpty()){
            System.out.println("\nThere are no events in that month of " + year + "\n");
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
