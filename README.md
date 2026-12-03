Complaint Management System

A desktop application for submitting, assigning and tracking student complaints, built with Java Swing and SQLite. It includes peer feedback that gives each complaint a credibility score.

Features
Student registration and role-based login (Student, Admin, Staff)
Complaint submission by category: Infrastructure, Academic, Hostel, Other
Staff assignment and status tracking: PENDING → ONGOING → RESOLVED
Search by complaint ID or student name, and filter by status
Summary counts of total, pending, ongoing, resolved and unassigned complaints
Peer credibility rating, with an admin review list for low-scoring complaints
User Roles
Role	What they can do
Student	Register, submit complaints, view all complaints, rate other students' complaints
Admin	View all complaints, add staff, assign complaints to staff, review low-credibility complaints
Staff	View assigned complaints, start work on them, mark them resolved

Assigning or reassigning a complaint sets its status to PENDING. Resolved complaints cannot be reassigned from the dashboard.

Credibility Score

Students can rate another student's complaint once, with an optional comment.

Rating	Points
Credible	100
Partially Credible	50
Not Credible	0

The score is the average of all ratings for a complaint.

Score	Label
70 and above	High credibility
40 to below 70	Moderate credibility
Below 40	Review required
No ratings	Not yet rated
Tech Stack
Java (JDK 9 or later)
Swing for the user interface
SQLite through JDBC

Project Structure
src/
├── module-info.java
└── cms/
    ├── Main.java
    ├── db/        # Database connection and repositories
    ├── model/     # User, Student, Admin, Staff, Complaint, Feedback
    ├── service/   # Application logic
    └── ui/        # Login, registration and dashboard windows

Run from an IDE (Eclipse)
Clone the repository and import it as a Java project.
Add the SQLite JDBC JAR (and slf4j-api, if needed) to the project's Classpath.
Run cms.Main.
Run from the command line

Place the JAR files in a lib/ folder, then run these from the project root.

Linux / macOS

bash
javac -d out $(find src -name "*.java")
java -cp "out:lib/*" cms.Main

Windows (PowerShell)

powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" cms.Main

Database

The application creates complaints.db and its tables automatically in the working directory on first run.

Table   	          Contents
users	              Accounts and roles
complaints          Complaint details, status and assignment
complaint_feedback	Credibility ratings and comments

Default Admin Account
Email	Password
admin@cms.com	admin123

This account is for local development and demos only.

Known Limitations
Passwords are stored in plain text.
The default admin credentials are hard-coded, and there is no screen to change passwords.
Students can see all complaints, including other students' names and email addresses.
Feedback comments are saved but not displayed in the application.
Possible Improvements
Hash passwords with a salted algorithm such as bcrypt or PBKDF2
Add password change and reset
Hide student identities from other students
Show feedback comments to the admin
Add Maven or Gradle for dependency management
Add unit tests
