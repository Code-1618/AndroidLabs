package com.example.androidlabs;

public class Todo {
    long id;
    String message;
    boolean urgent;

    public Todo(long id, String message, boolean urgent) {
        this.id = id;
        this.message = message;
        this.urgent = urgent;
    }
}
