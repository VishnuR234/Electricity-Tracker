
package com.codegnan.app.electricitytracker.main;

import java.io.IOException;
import java.util.Scanner;

import com.codegnan.app.electricitytracker.operations.Operator;
import com.codegnan.app.electricitytracker.operations.Resident;
import com.codegnan.app.electricitytracker.service.UsageService;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UsageService usageService = new UsageService();

        // Load previously saved resident data
        try {
            usageService.loadResidents();
        } catch (IOException e) {
            System.out.println("Error loading resident data: " + e.getMessage());
            sc.close();
            return;
        }

        Operator operator = new Operator();

        int choice;

        do {
            System.out.println("\n===== ELECTRICITY USAGE TRACKER =====");
            System.out.println("1. Operator");
            System.out.println("2. Resident");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt(sc);

            switch (choice) {
                case 1:
                    operatorMenu(sc, operator, usageService);
                    break;

                case 2:
                    residentMenu(sc, usageService);
                    break;

                case 0:
                    System.out.println("Thank you for using Electricity Usage Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 0);

        sc.close();
    }

    // Operator menu
    public static void operatorMenu(
            Scanner sc,
            Operator operator,
            UsageService usageService) {

        int choice;

        do {
            System.out.println("\n===== OPERATOR MENU =====");
            operator.showProfile();

            System.out.println("1. Register Resident");
            System.out.println("2. View All Residents");
            System.out.println("3. Record Monthly Reading");
            System.out.println("4. View Resident Usage");
            System.out.println("5. Calculate Total Usage");
            System.out.println("6. Save Report");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt(sc);

            try {
                switch (choice) {

                    case 1:
                        registerResident(sc, usageService);
                        break;

                    case 2:
                        usageService.showResidents();
                        break;

                    case 3:
                        recordReading(sc, usageService);
                        break;

                    case 4:
                        System.out.print("Enter Resident ID: ");
                        int residentId = readInt(sc);
                        usageService.showUsage(residentId);
                        break;

                    case 5:
                        int total = usageService.calculateTotalUsage();
                        System.out.println("Total Electricity Usage: "
                                + total + " units");
                        break;

                    case 6:
                        usageService.saveReport();
                        System.out.println("Report saved successfully.");
                        break;

                    case 0:
                        System.out.println("Returning to Main Menu...");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IOException e) {
                System.out.println("File operation failed: " + e.getMessage());
            }

        } while (choice != 0);
    }

    // Register a new resident
    public static void registerResident(
            Scanner sc,
            UsageService usageService) throws IOException {

        System.out.print("Enter Resident Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter Meter Number: ");
        String meterNumber = sc.nextLine().trim();

        if (meterNumber.isEmpty()) {
            System.out.println("Meter number cannot be empty.");
            return;
        }

        System.out.print("Enter Opening Reading: ");
        int openingReading = readInt(sc);

        if (openingReading < 0 || openingReading > 1000000) {
            System.out.println("Reading must be between 0 and 1000000.");
            return;
        }

        int residentId = usageService.getNextResidentId();

        Resident resident = new Resident(
                residentId,
                name,
                meterNumber,
                openingReading
        );

        usageService.registerResident(resident);
    }

    // Record monthly reading
    public static void recordReading(
            Scanner sc,
            UsageService usageService) throws IOException {

        System.out.print("Enter Resident ID: ");
        int residentId = readInt(sc);

        if (usageService.findResidentById(residentId) == null) {
            System.out.println("Resident not found!");
            return;
        }

        System.out.print("Enter New Meter Reading: ");
        int newReading = readInt(sc);

        usageService.recordReading(residentId, newReading);
    }

    // Resident menu
    public static void residentMenu(
            Scanner sc,
            UsageService usageService) {

        System.out.println("\n===== RESIDENT LOGIN =====");

        System.out.print("Enter your Resident ID: ");
        int residentId = readInt(sc);

        Resident resident = usageService.findResidentById(residentId);

        if (resident == null) {
            System.out.println("Resident not found!");
            return;
        }

        int choice;

        do {
            System.out.println("\n===== RESIDENT MENU =====");
            System.out.println("1. View My Profile");
            System.out.println("2. View My Electricity Usage");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt(sc);

            switch (choice) {

                case 1:
                    resident.showProfile();
                    break;

                case 2:
                    resident.displayUsage();
                    break;

                case 0:
                    System.out.println("Returning to Main Menu...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    // Read integer safely
    public static int readInt(Scanner sc) {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
