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