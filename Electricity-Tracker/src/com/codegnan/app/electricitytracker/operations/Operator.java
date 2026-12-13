
package com.codegnan.app.electricitytracker.operations;

import com.codegnan.app.electricitytracker.user.User;

public class Operator extends User {

    public Operator() {
        super(0, "Operator");
    }

    @Override
    public void showProfile() {

        System.out.println("Operator ID: " + getId());
        System.out.println("Operator Name: " + getName());
    }
}
