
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
