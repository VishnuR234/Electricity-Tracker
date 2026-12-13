
package com.codegnan.app.electricitytracker.operations;

import java.util.Locale;

import com.codegnan.app.electricitytracker.user.User;

public class Resident extends User {

    private String meterNumber;
    private int[] readings;

    // Constructor for registering a new resident
    public Resident(int id, String name, String meterNumber, int openingReading) {

        super(id, name);

        // Validate meter number
        this.meterNumber = validateMeterNumber(meterNumber);

        // Validate opening reading
        if (openingReading < 0 || openingReading > 1000000) {
            throw new IllegalArgumentException(
                    "Opening reading must be between 0 and 1000000.");
        }

        // Initialize readings array
        // Index 0 = Opening reading
        // Index 1, 2, 3 = Monthly readings
        readings = new int[4];

        readings[0] = openingReading;
        readings[1] = -1;
        readings[2] = -1;
        readings[3] = -1;
    }

    // Constructor for loading an existing resident from file
    public Resident(int id, String name, String meterNumber, int[] readings) {

        super(id, name);

        // Validate meter number
        this.meterNumber = validateMeterNumber(meterNumber);

        // Validate and copy readings
        validateReadings(readings);

        this.readings = readings.clone();
    }

    // Validate and normalize meter number
    private String validateMeterNumber(String meterNumber) {

        if (meterNumber == null || meterNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Meter number cannot be empty.");
        }

        meterNumber = meterNumber.trim();

        if (meterNumber.contains("|")
                || meterNumber.contains("\n")
                || meterNumber.contains("\r")) {
            throw new IllegalArgumentException(
                    "Invalid meter number.");
        }

        return meterNumber.toUpperCase(Locale.ROOT);
    }

    // Validate readings array
    private void validateReadings(int[] readings) {

        if (readings == null || readings.length != 4) {
            throw new IllegalArgumentException(
                    "Readings must contain exactly 4 values.");
        }

        // Validate opening reading
        if (readings[0] < 0 || readings[0] > 1000000) {
            throw new IllegalArgumentException(
                    "Invalid opening reading.");
        }

        boolean missingMonthFound = false;

        // Validate monthly readings
        for (int i = 1; i < readings.length; i++) {

            // Check for unrecorded month
            if (readings[i] == -1) {
                missingMonthFound = true;
                continue;
            }

            // No recorded month is allowed after a missing month
            if (missingMonthFound) {
                throw new IllegalArgumentException(
                        "Monthly readings must be recorded sequentially.");
            }

            // Validate reading range
            if (readings[i] < 0 || readings[i] > 1000000) {
                throw new IllegalArgumentException(
                        "Invalid monthly reading.");
            }

            // Validate reading sequence
            if (readings[i] < readings[i - 1]) {
                throw new IllegalArgumentException(
                        "Monthly reading cannot be less than previous reading.");
            }
        }
    }

    // Getter for meter number
    public String getMeterNumber() {
        return meterNumber;
    }

    // Getter for readings (defensive copy)
    public int[] getReadings() {
        return readings.clone();
    }

    // Record the next month's reading
    public boolean recordNextMonth(int newReading) {

        // Validate reading range
        if (newReading < 0 || newReading > 1000000) {
            System.out.println(
                    "Reading must be between 0 and 1000000.");
            return false;
        }

        // Find the first unrecorded month
        int index = -1;

        for (int i = 1; i < readings.length; i++) {

            if (readings[i] == -1) {
                index = i;
                break;
            }
        }

        // All three months are completed
        if (index == -1) {
            System.out.println(
                    "All three months are already recorded.");
            return false;
        }

        // Validate against previous reading
        int previousReading = readings[index - 1];

        if (newReading < previousReading) {
            System.out.println(
                    "New reading cannot be less than previous reading.");
            return false;
        }

        // Save the reading
        readings[index] = newReading;

        // Calculate usage
        int unitsUsed = newReading - previousReading;

        System.out.println("Month " + index + " saved.");
        System.out.println("Units used: " + unitsUsed);

        return true;
    }

    // Calculate total recorded usage
    public int calculateUsage() {

        int total = 0;

        for (int month = 1; month < readings.length; month++) {

            // Stop when a month has not been recorded
            if (readings[month] == -1) {
                break;
            }

            int units = readings[month] - readings[month - 1];

            total += units;
        }

        return total;
    }

    // Display readings and monthly usage
    public void displayUsage() {

        int total = 0;

        for (int month = 1; month < readings.length; month++) {

            if (readings[month] == -1) {
                System.out.println(
                        "Month " + month + ": Not recorded");
                continue;
            }

            int units = readings[month] - readings[month - 1];

            System.out.println(
                    "Month " + month + ": " + units + " units");

            total += units;
        }

        System.out.println("Total recorded units: " + total);
    }

    // Override parent method
    @Override
    public void showProfile() {

        System.out.println("Resident ID: " + getId());
        System.out.println("Resident Name: " + getName());
        System.out.println("Meter Number: " + meterNumber);
    }

    // Restore readings if file saving fails
    public void restoreReadings(int[] oldReadings) {

        validateReadings(oldReadings);

        this.readings = oldReadings.clone();
    }
}
