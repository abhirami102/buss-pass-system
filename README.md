🚌 College Bus Pass Generator (OOP Java Project)
This project is a functional, full-stack application developed using Java Swing and fundamental Object-Oriented Programming (OOP) principles. Its purpose is to automate the process of generating weekend bus passes for college hostel students, ensuring efficient data validation and permanent record keeping.

✨ Features Implemented
The application is built around the Model-Service-View (MSV) architectural pattern for clean separation of concerns.

Professional GUI: A clean, high-contrast, sky-blue and dark-blue theme developed using Java Swing and custom RoundedBorder components.

Data Validation: Strict input validation using Regular Expressions to ensure data integrity (e.g., preventing numbers in the Name field, checking that the Return Date is strictly after the Travel Date).

Automated Fare Calculation: Fare automatically calculates (to a fixed default amount of ₹100) once the destination is entered.

OOP Structure: The application logic is separated into three robust tiers (Model-Service-View).

Data Persistence: All generated passes are permanently saved to a local file (pass_registry.csv) for future retrieval and auditing.

Download Functionality: Simulates generating a final, ready-to-print PDF pass containing all student and trip details.

🛠️ Technology Stack
Component	Technology	Role
Front-end / GUI	Java Swing, AWT	User interface design and event handling.
Language / Logic	Java SE 17+	Core application logic and validation.
Persistence	Java java.io (CSV File Handling)	Permanent storage and retrieval of pass records.
Build Tool	Standard Javac / Eclipse	Compilation and execution.

Export to Sheets

⚙️ How to Run the Project
Clone the Repository:

Bash

git clone https://github.com/JuditJeby/buss-pass-system.git
cd buss-pass-system
Open in Eclipse/IntelliJ:

Import the project as an existing Java Project.

Ensure the source package is named helloname.

Execute the Application:

Locate the main class file: BusPass.java.

Right-click the file and select Run As → Java Application.

The application will launch and automatically create the pass_registry.csv file in the project root upon its first run (if it doesn't already exist).

👥 Authors
JUDIT JEBY

ABHIRAMI BALAKRISHNAN

LIYA BINU

ANNA MARIYA SHIBU
