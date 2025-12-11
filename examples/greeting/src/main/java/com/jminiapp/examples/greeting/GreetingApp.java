package com.jminiapp.examples.greeting;

import com.jminiapp.core.api.*;
import java.util.*;

public class GreetingApp extends JMiniApp {
    private Greeting greeting;

    // Required constructor
    public GreetingApp(JMiniAppConfig config) {
        super(config);
    }

    @Override
    protected void initialize() {
        // Phase 1: Setup - Load existing data or create new
        List<Greeting> data = context.getData();
        greeting = data.isEmpty() ? new Greeting() : data.get(0);
        System.out.println("Loaded greeting: " + greeting.getMessage());
    }

    @Override
    protected void run() {
        // Phase 2: Main logic - Get user input
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a new greeting message: ");
        String input = scanner.nextLine();

        if (!input.trim().isEmpty()) {
            greeting.setMessage(input);
            System.out.println("Message updated!");
        }
    }

    @Override
    protected void shutdown() {
        // Phase 3: Cleanup - Save data for next run
        context.setData(List.of(greeting));
        System.out.println("Goodbye!");
    }
}