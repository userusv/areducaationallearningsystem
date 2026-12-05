# AR Educational Learning System

A role-based educational web application that combines course management, lessons, quizzes, student progress tracking, and augmented-reality learning resources.

## 1. Project overview

The application provides separate workflows for **Students**, **Teachers**, and **Administrators**.

- **Students** can browse published courses, enroll, access lessons, view AR resources, attempt quizzes, and review learning progress.
- **Teachers** can manage courses, lessons, AR resources, quizzes, questions, and their profile.
- **Administrators** can manage student and teacher accounts.

AR resource records support the resource types `IMAGE`, `MODEL_3D`, `VIDEO`, and `WEB_AR`. The web application includes 3D model assets under `src/main/webapp/models/`.


### Landing page

![AR Learning System landing page](docs/screenshots/landing.jpg)

### Student registration

![Student registration page](docs/screenshots/register.jpg)

### Login

![Login page](docs/screenshots/login.jpg)

### Teacher dashboard

![Teacher dashboard with course cards](docs/screenshots/teacher.jpg)

### Course creation

![Create new course form](docs/screenshots/course.jpg)

### Interactive 3D learning resource

![Interactive 3D human heart model](docs/screenshots/heart.jpg)

### Administrator dashboard

![Administrator dashboard with sensitive account details obscured](docs/screenshots/admin.jpg)

## 2. Technology requirements

| Component | Version / details |
|---|---|
| Java | JDK 25 (the Maven compiler source and target are set to 25) |
| Build tool | Apache Maven |
| Web container | Apache Tomcat 11 (Jakarta Servlet 6.1 compatible) |
| Database | MySQL 8.x recommended |
| Database driver | MySQL Connector/J 9.4.0 (declared in `pom.xml`) |
| Web layer | Jakarta Servlet 6.1, JSP and JSTL 3 |
| Password hashing | jBCrypt 0.4 |
| Browser | Recent Chromium, Firefox or Safari-based browser |

> **Important:** The project declares Jakarta Servlet API **6.1.0**. Use a Servlet 6.1-compatible container such as **Tomcat 11**. Tomcat 10 implements Servlet 6.0 and may not be compatible with this project as configured.

## 3. Project structure

```text
AR-Educational-Learning-System/
├── pom.xml
├── README.md
├── database/
│   ├── schema.sql
│   └── sample-data.sql
├── docs/
│   └── screenshots/       # Application screenshots shown below
└── src/
    └── main/
        ├── java/com/areducation/
        │   ├── controller/    # Servlet endpoints; receive requests and coordinate workflows
        │   ├── dao/           # SQL queries and persistence operations
        │   ├── exception/     # Application-specific exception types
        │   ├── filter/        # Authentication and role-based route protection
        │   ├── model/         # Java domain objects (User, Course, Lesson, Quiz, etc.)
        │   ├── service/       # Business rules for users, courses, lessons, AR, quizzes,
        │   │                  # quiz attempts, enrollment and progress
        │   └── util/          # Shared utilities, including DBConnection and PasswordUtil
        ├── resources/
        │   └── db.properties  # Local database connection settings (do not commit secrets)
        └── webapp/
            ├── WEB-INF/web.xml
            ├── admin/         # Administrator JSP views
            ├── css/           # Shared, AR viewer and student-learning stylesheets
            ├── images/        # UI image assets
            ├── js/            # Browser-side scripts
            ├── models/        # 3D assets: heart.glb, lungs.glb, liver.glb, vessels.glb
            ├── student/       # Student dashboard, course, lesson, quiz, AR, profile views
            ├── teacher/       # Teacher dashboard and course/lesson/quiz authoring views
            ├── index.jsp      # Landing page
            ├── login.jsp     # Login page
            ├── register.jsp  # Student registration page
            └── error.jsp     # Application error view
```

### What each Java package does

| Package | Responsibility | Representative files |
|---|---|---|
| `controller` | Maps HTTP requests to application actions and selects the next view | `LoginServlet`, `RegisterServlet`, `StudentCourseServlet`, `TeacherCourseServlet`, `StudentQuizServlet`, `AdminUserServlet` |
| `service` | Applies business rules and coordinates related DAO operations | `UserService`, `CourseService`, `LessonService`, `ARService`, `QuizService`, `QuizAttemptService`, `EnrollmentService`, `ProgressService` |
| `dao` | Reads and writes application data in MySQL | `UserDAO`, `CourseDAO`, `LessonDAO`, `ARResourceDAO`, `QuizDAO`, `QuestionDAO`, `OptionDAO`, `QuizAttemptDAO`, `EnrollmentDAO`, `ProgressDAO` |
| `model` | Represents database/application entities | `User`, `Student`, `Teacher`, `Admin`, `Course`, `Lesson`, `ARResource`, `Quiz`, `Question`, `Option`, `Progress`, `Enrollment` |
| `filter` | Enforces login and role-specific access restrictions | `AuthenticationFilter`, `StudentFilter`, `TeacherFilter`, `AdminFilter` |
| `util` | Shared infrastructure helpers | `DBConnection`, `PasswordUtil` |
| `exception` | Consistent application error types | `DatabaseException`, `ValidationException`, `AuthenticationException` |

### Main web views

- `student/`: dashboard, course and lesson pages, quiz and quiz-result pages, AR viewer, enrollments and profile.
- `teacher/`: dashboard, course create/edit/archive workflows, lesson authoring, AR resource creation, quiz and question management, profile.
- `admin/`: administrator dashboard and user management.
- `WEB-INF/web.xml`: web application descriptor and error-page mappings.

## 4. Database design

The schema is defined in `database/schema.sql`. It creates the `ar_learning_system` database and these tables:

| Table | Purpose |
|---|---|
| `users` | Student, teacher and admin accounts |
| `courses` | Teacher-owned courses and publication state |
| `lessons` | Ordered lessons belonging to a course |
| `ar_resources` | Lesson-linked image, 3D model, video or WebAR resources |
| `enrollments` | Student-to-course enrollment and status |
| `quizzes` | Lesson-linked assessments and passing score |
| `questions` | Questions belonging to a quiz |
| `options` | Answer options and correct-answer flag |
| `quiz_attempts` | Student quiz scores and percentages |
| `student_progress` | Per-student, per-lesson completion percentage and status |
| `activity_logs` | Student activity against AR resources |

Key relationships:
- One teacher account can own multiple courses.
- A course contains multiple lessons.
- A lesson can have multiple AR resources and quizzes.
- A quiz contains multiple questions; a question contains multiple options.
- Students connect to courses through `enrollments`.
- Quiz attempts and lesson progress are associated with students.
- AR activity records connect a student to an AR resource.

Foreign keys, uniqueness constraints and indexes are defined in `schema.sql`.

## 5. Setup on Ubuntu / Linux

### Step 1 — Install and verify prerequisites

Install Java, Maven and MySQL using your distribution's package manager. On Ubuntu:

```bash
sudo apt update
sudo apt install openjdk-25-jdk maven mysql-server
```

Check versions:

```bash
java -version
mvn -version
mysql --version
```

If JDK 25 is not available in your Ubuntu package sources, install a JDK 25 distribution and make sure `java -version` reports version 25.

Install **Apache Tomcat 11** separately and note its installation directory. Tomcat 11 is required for the Servlet 6.1 API used by this project.

### Step 2 — Create the database and application user

Start MySQL:

```bash
sudo systemctl enable --now mysql
sudo mysql
```

In the MySQL prompt, create a dedicated local application account. Replace the example password with a strong password of your own:

```sql
CREATE USER 'ar_app'@'localhost' IDENTIFIED BY 'CHANGE_THIS_TO_A_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON ar_learning_system.* TO 'ar_app'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

Import the schema from the project root:

```bash
mysql -u root -p < database/schema.sql
```

If your MySQL root account uses socket authentication, run:

```bash
sudo mysql < database/schema.sql
```

Optional: load demonstration records only into a local development database:

```bash
mysql -u root -p ar_learning_system < database/sample-data.sql
```

Do not import demonstration data into a production database. Review `sample-data.sql` before use and change any demonstration credentials.

### Step 3 — Configure the database connection

The application loads `db.properties` from the Java classpath. Create:

`src/main/resources/db.properties`

with your local settings:

```properties
db.url=jdbc:mysql://localhost:3306/ar_learning_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=ar_app
db.password=YOUR_LOCAL_DATABASE_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

The credentials above are examples. Use the same password you set when creating the MySQL user.

**Security:** `db.properties` contains secrets. Do not commit it to a public repository. The current source archive includes a populated `db.properties`; replace those values with your own local credentials before running, and remove the real file from Git tracking. Keep a sanitized example file for collaborators.

### Step 4 — Build the WAR

From the project root (the directory containing `pom.xml`):

```bash
mvn clean package
```

The build output should be:

```text
target/ar-educational-learning-system.war
```

### Step 5 — Deploy to Tomcat 11

Copy the WAR into Tomcat's `webapps` directory. Adjust the path to match your Tomcat installation:

```bash
sudo cp target/ar-educational-learning-system.war \
  /path/to/apache-tomcat-11/webapps/
```

Start Tomcat:

```bash
/path/to/apache-tomcat-11/bin/startup.sh
```

Or, if you installed Tomcat 11 as a system service, start the service name configured on your machine.

Open:

```text
http://localhost:8080/ar-educational-learning-system/
```

The context path is based on the WAR filename. If you rename the WAR, the URL context path changes accordingly.

### Step 6 — Stop Tomcat

```bash
/path/to/apache-tomcat-11/bin/shutdown.sh
```

## 6. Application workflows

### Student
1. Register a student account and sign in.
2. Browse published courses and enroll.
3. Open course lessons.
4. View lesson-linked AR resources.
5. Attempt lesson quizzes and view the result.
6. Review enrollments and lesson progress.

### Teacher
1. Sign in with a teacher account created through the administrator workflow.
2. Create, edit, publish or archive courses.
3. Add and edit lessons.
4. Add AR resources to lessons.
5. Create quizzes, questions and answer options.
6. Review and update profile details.

### Administrator
1. Sign in with an administrator account provisioned for the system.
2. Create student or teacher accounts.
3. Search registered users and manage account details/status.

Public registration is intended for student accounts; teacher and admin accounts are managed separately.

## 7. Security and repository hygiene

Before publishing to GitHub:

- Replace the database password in the local `db.properties`.
- Remove `src/main/resources/db.properties` from Git tracking and add it to `.gitignore`.
- Do not publish real credentials, private user data, or production database dumps.
- Treat `database/sample-data.sql` as optional demo content; exclude it from public distribution if it contains credentials or personal-looking sample records.
- Remove generated `target/` files and old `.bak` / `.before-*` source copies from the repository.
- Keep `database/schema.sql`, sanitized configuration examples, and this README.
- Review the repository history if secrets were committed previously; changing the file alone does not remove old secret values from Git history.

Suggested `.gitignore` entries:

```gitignore
# Build output
target/

# Local credentials
src/main/resources/db.properties

# IDE / OS files
.idea/
.vscode/
*.iml
.DS_Store

# Logs
*.log
```

## 8. Current project notes

- Build configuration: `pom.xml`
- Database schema: `database/schema.sql`
- Optional sample records: `database/sample-data.sql`
- Runtime database configuration: `src/main/resources/db.properties`
- Web deployment descriptor: `src/main/webapp/WEB-INF/web.xml`
- The application is packaged as a WAR for deployment to a Servlet container.
