
package com.mycompany.reminder;

import com.jminiapp.core.adapters.JSONAdapter;



public class ReminderJSONAdapter implements JSONAdapter<Event> {
    @Override
    public Class<Event> getstateClass() {
        return Event.class;
    }
    

}