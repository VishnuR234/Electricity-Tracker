
package com.codegnan.app.electricitytracker.user;

public abstract class User {

    private int id;
    private String name;

    public User(int id, String name) {

        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        name = name.trim();

        if (name.contains("|") || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Name cannot contain special line characters or |.");
        }

        this.id = id;
        this.name = name.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract void showProfile();
}
