
# EXAMORA – Online Examination & Quiz Management System

## About the Project
EXAMORA is a web-based online examination platform developed using Java Spring Boot and MySQL. It allows administrators to manage examinations and questions while students can attend exams and view their results.

## Features

### Admin
- Admin authentication
- Create and manage examinations
- Add and manage multiple-choice questions
- View student examination results

### Student
- Student registration and login
- View available examinations
- Attend timed examinations
- Automatic score calculation
- View examination results and history

## Technologies Used
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- Thymeleaf
- HTML
- CSS
- JavaScript
- Maven

## Application Architecture
Controller → Service → Repository → MySQL Database

## How to Run the Project

1. Clone the repository.
2. Open the project in VS Code or IntelliJ IDEA.
3. Configure your MySQL database in `application.properties`.
4. Set your local database username and password.
5. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

6. Open `http://localhost:8080` in your browser.

## Database
Database: `online_exam_db`

## Future Enhancements
- Exam scheduling
- More detailed performance analytics
- Enhanced examination security

## Author
Developed as a Java Full Stack Development project.
