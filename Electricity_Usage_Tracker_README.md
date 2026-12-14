## ELECTRICITY USAGE TRACKER

Project Documentation

A Java-based console application for managing resident details, recording monthly electricity meter readings, calculating consumption, and generating usage reports.

## Project Overview

The Electricity Usage Tracker helps operators manage resident information and monitor electricity consumption. Operators can register residents, maintain meter readings, calculate monthly usage, and generate reports. Residents can view their profiles and electricity usage. Resident records are stored in text files so data can be loaded again when the application restarts.

## Key Features

| Feature | Description |
| --- | --- |
| Resident registration | Register residents with unique IDs and meter numbers. |
| Meter validation | Prevent duplicate meter numbers and validate readings. |
| Monthly readings | Record up to three monthly readings for each resident. |
| Consumption calculation | Calculate monthly and total electricity usage. |
| Resident management | View registered resident profiles and usage details. |
| Usage reports | Generate individual and grand-total consumption reports. |
| File persistence | Save and load resident records using text files. |
| Exception handling | Handle invalid input and file-operation errors. |

## Technologies Used

Java • Core Java • Object-Oriented Programming • Arrays • ArrayList • HashSet • Java Collections Framework • File Handling • Exception Handling

## Object-Oriented Programming Concepts

| Concept | Project implementation |
| --- | --- |
| Encapsulation | Private fields with public getter methods. |
| Inheritance | Resident and Operator extend the abstract User class. |
| Abstraction | User is defined as an abstract class. |
| Polymorphism | Resident and Operator override showProfile(). |

## Project Structure

Electricity-Tracker/ |-- src/


```
| `-- com/codegnan/app/electricitytracker/
| |-- file/FileManager.java
| |-- main/Main.java
| |-- operations/Operator.java
| |-- operations/Resident.java
| |-- service/UsageService.java
| `-- user/User.java
|-- data/ (created/used at runtime)
|-- .gitignore
`-- README.md
```

## Requirements

- Java Development Kit (JDK) 11 or later

- Eclipse IDE or another Java-compatible IDE

- Git (optional, for version control)

## How to Run

```
git clone https://github.com/VishnuR234/Electricity-Tracker.git
```

Import the cloned project into Eclipse as an existing Java project.

Open Main.java under src/com/codegnan/app/electricitytracker/main/ and run it as a Java Application.

Use the console menu to register residents, record readings, view usage, and save reports.

## Data Format

Resident records use a pipe-separated format with seven fields:

```
1|Ravi Das|M001|1200|1280|1280|1370
```

The fields are Resident ID, Resident Name, Meter Number, Opening Reading, Month 1 Reading, Month 2 Reading, and Month 3 Reading. A value of -1 indicates a monthly reading that has not yet been recorded.

## Sample Consumption Calculation

| Reading | Meter value |
| --- | --- |
| Opening reading | 1200 |
| Month 1 | 1280 |
| Month 2 | 1280 |
| Month 3 | 1370 |

Month 1: 1280 - 1200 = 80 units

Month 2: 1280 - 1280 = 0 units

Month 3: 1370 - 1280 = 90 units

Total consumption: 170 units

## Reports

The application saves a report to data/report.txt. It includes resident details, monthly consumption, each resident's total usage, the grand total, and the number of missing monthly readings.

## Learning Outcomes


This project demonstrates practical use of Java classes and packages, object-oriented design, arrays and collections, file input/output, validation, and exception handling.

## Author

## Vishnu Rachakonda

Computer Science and Engineering Graduate GitHub: https://github.com/VishnuR234
