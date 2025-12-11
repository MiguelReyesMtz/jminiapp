package com.jminiapp.examples.greeting;

import com.jminiapp.core.engine.JMiniAppRunner;

public class GreetingAppRunner {
    public static void main(String[] args) {
        JMiniAppRunner
            .forApp(GreetingApp.class)
            .withState(Greeting.class)
            .run(args);
    }
}