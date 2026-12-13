
package com.codegnan.app.electricitytracker.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.codegnan.app.electricitytracker.operations.Resident;

public class FileManager {

    private final Path dataDirectory = Path.of("data");
    private final Path residentsFile = dataDirectory.resolve("residents.txt");
    private final Path reportFile = dataDirectory.resolve("report.txt");

    // Save all residents
    public void saveResidents(List<Resident> residents) throws IOException {

        Files.createDirectories(dataDirectory);

        Path tempFile = dataDirectory.resolve("residents.tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    tempFile, StandardCharsets.UTF_8)) {

                for (Resident resident : residents) {

                    StringBuilder line = new StringBuilder();

                    line.append(resident.getId()).append("|");
                    line.append(resident.getName()).append("|");
                    line.append(resident.getMeterNumber());

                    for (int reading : resident.getReadings()) {
                        line.append("|").append(reading);
                    }

                    writer.write(line.toString());
                    writer.newLine();
                }
            }

            try {
                Files.move(tempFile, residentsFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(tempFile, residentsFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Load residents from file
    public List<Resident> loadResidents() throws IOException {

        List<Resident> residents = new ArrayList<>();

        if (!Files.exists(residentsFile)) {
            return residents;
        }

        Set<Integer> ids = new HashSet<>();
        Set<String> meters = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                residentsFile, StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                try {
                    String[] parts = line.split("\\|", -1);

                    if (parts.length != 7) {
                        throw new IllegalArgumentException(
                                "Expected exactly 7 fields");
                    }

                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1].trim();
                    String meterNumber = parts[2]
                            .trim().toUpperCase(Locale.ROOT);

                    if (id <= 0 || name.isEmpty() || meterNumber.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Invalid ID, name or meter number");
                    }

                    if (!ids.add(id)) {
                        throw new IllegalArgumentException("Duplicate ID");
                    }

                    if (!meters.add(meterNumber)) {
                        throw new IllegalArgumentException(
                                "Duplicate meter number");
                    }

                    int[] readings = new int[4];

                    for (int i = 0; i < 4; i++) {
                        readings[i] = Integer.parseInt(parts[i + 3]);
                    }

                    // Validate opening reading
                    if (readings[0] < 0 || readings[0] > 1000000) {
                        throw new IllegalArgumentException(
                                "Invalid opening reading");
                    }

                    // Validate monthly readings
                    boolean missingReadingFound = false;

                    for (int i = 1; i < 4; i++) {

                        if (readings[i] == -1) {
                            missingReadingFound = true;
                        } else {

                            if (missingReadingFound) {
                                throw new IllegalArgumentException(
                                        "Monthly readings are not sequential");
                            }

                            if (readings[i] < 0
                                    || readings[i] > 1000000
                                    || readings[i] < readings[i - 1]) {

                                throw new IllegalArgumentException(
                                        "Invalid monthly reading");
                            }
                        }
                    }

                    Resident resident = new Resident(
                            id, name, meterNumber, readings);

                    residents.add(resident);

                } catch (RuntimeException e) {
                    throw new IOException(
                            "Invalid data at line " + lineNumber
                                    + ": " + e.getMessage(), e);
                }
            }
        }

        return residents;
    }

    // Save usage report

    // Save usage report
    public void saveReport(List<Resident> residents)
            throws IOException {

        Files.createDirectories(dataDirectory);

        try (BufferedWriter writer = Files.newBufferedWriter(
                reportFile, StandardCharsets.UTF_8)) {

            int grandTotal = 0;
            int totalMissingMonths = 0;

            writer.write("ELECTRICITY USAGE REPORT");
            writer.newLine();
            writer.write("========================");
            writer.newLine();
            writer.newLine();

            for (Resident resident : residents) {

                int[] readings = resident.getReadings();
                int totalUsage = resident.calculateUsage();

                grandTotal += totalUsage;

                writer.write("Resident ID: " + resident.getId());
                writer.newLine();

                writer.write("Name: " + resident.getName());
                writer.newLine();

                writer.write("Meter Number: " + resident.getMeterNumber());
                writer.newLine();

                for (int i = 1; i < 4; i++) {

                    if (readings[i] == -1) {

                        writer.write("Month " + i + ": Not recorded");

                        // Count missing months
                        totalMissingMonths++;

                    } else {

                        int usage = readings[i] - readings[i - 1];

                        writer.write("Month " + i + ": "
                                + usage + " units");
                    }

                    writer.newLine();
                }

                writer.write("Total Usage: " + totalUsage + " units");
                writer.newLine();

                writer.write("------------------------");
                writer.newLine();
            }

            writer.write("Grand Total Usage: "
                    + grandTotal + " units");
            writer.newLine();

            writer.write("Total Missing Months: "
                    + totalMissingMonths);
            writer.newLine();
        }
    }

}
