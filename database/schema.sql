CREATE DATABASE IF NOT EXISTS ar_learning_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE ar_learning_system;

-- =========================================
-- USERS
-- =========================================

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'TEACHER', 'ADMIN') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- COURSES
-- =========================================

CREATE TABLE courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    subject VARCHAR(100) NOT NULL,
    teacher_id INT NOT NULL,
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED')
        NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_courses_teacher
        FOREIGN KEY (teacher_id)
        REFERENCES users(user_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- =========================================
-- LESSONS
-- =========================================

CREATE TABLE lessons (
    lesson_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    content LONGTEXT,
    sequence_no INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_lessons_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- AR RESOURCES
-- =========================================

CREATE TABLE ar_resources (
    ar_id INT AUTO_INCREMENT PRIMARY KEY,
    lesson_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    marker_code VARCHAR(100) NOT NULL UNIQUE,
    resource_type ENUM('IMAGE', 'MODEL_3D', 'VIDEO', 'WEB_AR')
        NOT NULL DEFAULT 'WEB_AR',
    resource_url VARCHAR(500),
    instructions TEXT,
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED')
        NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ar_lesson
        FOREIGN KEY (lesson_id)
        REFERENCES lessons(lesson_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- ENROLLMENTS
-- =========================================

CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ACTIVE', 'COMPLETED', 'DROPPED')
        NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- QUIZZES
-- =========================================

CREATE TABLE quizzes (
    quiz_id INT AUTO_INCREMENT PRIMARY KEY,
    lesson_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    time_limit INT DEFAULT 10,
    passing_score DECIMAL(5,2) DEFAULT 50.00,

    CONSTRAINT fk_quiz_lesson
        FOREIGN KEY (lesson_id)
        REFERENCES lessons(lesson_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- QUESTIONS
-- =========================================

CREATE TABLE questions (
    question_id INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id INT NOT NULL,
    question_text TEXT NOT NULL,
    marks INT NOT NULL DEFAULT 1,

    CONSTRAINT fk_question_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quizzes(quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- OPTIONS
-- =========================================

CREATE TABLE options (
    option_id INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT NOT NULL,
    option_text VARCHAR(500) NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_option_question
        FOREIGN KEY (question_id)
        REFERENCES questions(question_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- QUIZ ATTEMPTS
-- =========================================

CREATE TABLE quiz_attempts (
    attempt_id INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id INT NOT NULL,
    student_id INT NOT NULL,
    score DECIMAL(10,2) NOT NULL DEFAULT 0,
    percentage DECIMAL(5,2) NOT NULL DEFAULT 0,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_attempt_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quizzes(quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_attempt_student
        FOREIGN KEY (student_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- STUDENT PROGRESS
-- =========================================

CREATE TABLE student_progress (
    progress_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    lesson_id INT NOT NULL,
    completion_percentage DECIMAL(5,2)
        NOT NULL DEFAULT 0,
    status ENUM('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')
        NOT NULL DEFAULT 'NOT_STARTED',
    last_accessed TIMESTAMP NULL DEFAULT NULL,

    CONSTRAINT uq_student_lesson
        UNIQUE (student_id, lesson_id),

    CONSTRAINT fk_progress_student
        FOREIGN KEY (student_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_progress_lesson
        FOREIGN KEY (lesson_id)
        REFERENCES lessons(lesson_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- ACTIVITY LOGS
-- =========================================

CREATE TABLE activity_logs (
    activity_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    ar_id INT NOT NULL,
    activity_type VARCHAR(100) NOT NULL,
    activity_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_activity_student
        FOREIGN KEY (student_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_activity_ar
        FOREIGN KEY (ar_id)
        REFERENCES ar_resources(ar_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================================
-- INDEXES
-- =========================================

CREATE INDEX idx_courses_teacher
    ON courses(teacher_id);

CREATE INDEX idx_lessons_course
    ON lessons(course_id);

CREATE INDEX idx_ar_lesson
    ON ar_resources(lesson_id);

CREATE INDEX idx_enrollment_student
    ON enrollments(student_id);

CREATE INDEX idx_enrollment_course
    ON enrollments(course_id);

CREATE INDEX idx_quiz_lesson
    ON quizzes(lesson_id);

CREATE INDEX idx_question_quiz
    ON questions(quiz_id);

CREATE INDEX idx_attempt_student
    ON quiz_attempts(student_id);

CREATE INDEX idx_progress_student
    ON student_progress(student_id);

CREATE INDEX idx_activity_student
    ON activity_logs(student_id);
