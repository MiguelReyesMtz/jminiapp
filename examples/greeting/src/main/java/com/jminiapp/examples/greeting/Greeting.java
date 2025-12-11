package com.jminiapp.examples.greeting;

public class Greeting {
    private String message;

    public Greeting() {
        this.message = "Hello, JMiniApp!";
    }

    public Greeting(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}