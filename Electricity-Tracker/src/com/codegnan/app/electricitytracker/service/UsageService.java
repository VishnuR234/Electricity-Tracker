
package com.codegnan.app.electricitytracker.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.codegnan.app.electricitytracker.file.FileManager;
import com.codegnan.app.electricitytracker.operations.Resident;

public class UsageService {

    private final ArrayList<Resident> residents = new ArrayList<>();
    private final Set<String> meterNumbers = new HashSet<>();
    private final FileManager fileManager = new FileManager();

    // Load residents from file
    public void loadResidents() throws IOException {

        List<Resident> loadedResidents = fileManager.loadResidents();

        residents.clear();
        meterNumbers.clear();

        for (Resident resident : loadedResidents) {
            residents.add(resident);

            meterNumbers.add(
                    resident.getMeterNumber().trim().toUpperCase(Locale.ROOT)
            );
        }

        System.out.println("Resident data loaded successfully.");
    }

    // Save residents into file
    private void saveResidents() throws IOException {
        fileManager.saveResidents(residents);
    }



    // Register a new resident
    public boolean registerResident(Resident resident) throws IOException {


        if (resident == null) {
            throw new IllegalArgumentException("Resident cannot be null");
        }

        String meterNumber = resident.getMeterNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (meterNumbers.contains(meterNumber)) {
            System.out.println("Meter number already exists!");
            return false;
        }

        residents.add(resident);
        meterNumbers.add(meterNumber);

        try {
            saveResidents();
        } catch (IOException e) {
            residents.remove(resident);
            meterNumbers.remove(meterNumber);
            throw e;
        }

        System.out.println("Resident registered successfully!");
        return true;
    }

    // Find resident using ID
    public Resident findResidentById(int id) {

        if (id <= 0) {
            return null;
        }

        for (Resident resident : residents) {
            if (resident.getId() == id) {
                return resident;
            }
        }

        return null;
    }

    // Record the next month's reading
    public boolean recordReading(int residentId, int newReading)
            throws IOException {

        Resident resident = findResidentById(residentId);

        if (resident == null) {
            System.out.println("Resident not found!");
            return false;
        }

        int[] oldReadings = resident.getReadings();

        if (!resident.recordNextMonth(newReading)) {
            return false;
        }

        try {
            saveResidents();
        } catch (IOException e) {
            resident.restoreReadings(oldReadings);
            throw e;
        }

        return true;
    }

    // Display all residents
    public void showResidents() {

        if (residents.isEmpty()) {
            System.out.println("No residents registered.");
            return;
        }

        for (Resident resident : residents) {
            resident.showProfile();
            System.out.println("------------------");
        }
    }

    // Display resident usage
    public void showUsage(int residentId) {

        Resident resident = findResidentById(residentId);

        if (resident == null) {
            System.out.println("Resident not found!");
            return;
        }

        resident.displayUsage();
    }

    // Calculate total usage
    public int calculateTotalUsage() {

        int totalUsage = 0;

        for (Resident resident : residents) {
            totalUsage += resident.calculateUsage();
        }

        return totalUsage;
    }

    // Save usage report
    public void saveReport() throws IOException {
        fileManager.saveReport(residents);
    }


    // Generate the next resident ID
    public int getNextResidentId() {

        int maxId = 0;

        for (Resident resident : residents) {
            if (resident.getId() > maxId) {
                maxId = resident.getId();
            }
        }

        return maxId + 1;
    }
}
