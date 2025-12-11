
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