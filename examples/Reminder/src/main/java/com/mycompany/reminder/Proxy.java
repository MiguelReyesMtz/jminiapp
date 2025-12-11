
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
