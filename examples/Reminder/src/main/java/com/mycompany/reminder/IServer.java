
package com.mycompany.reminder;

import java.util.List;


public interface IServer {
    public List<Event> addEventService(List<Event> events);
    
    public List<Event> deleteEventService(List<Event> events);
    
    public void lookForEventService(List<Event> events);
    
    public void displayAllEventsService(List<Event> events);
}
