USE ar_learning_system;


-- Demo login credentials:
-- ADMIN:   admin@areducation.com   / admin123
-- TEACHER: teacher@areducation.com / teacher123
-- STUDENT: student@areducation.com / student123


-- =========================================
-- USERS
-- =========================================

INSERT INTO users
(name, email, password, role, status)
VALUES
('System Administrator',
 'admin@areducation.com',
 '$2y$12$A7VinWf9LHpcrYCG7m0CIePkiqelXWvShewcbyjfNgwzhPDkuTTB.',
 'ADMIN',
 'ACTIVE'),

('Dr. Priya Sharma',
 'teacher@areducation.com',
 '$2y$12$.v8eO5xel/7RKVtdUA2mLe5jK5tPNcHM2fRl0yTPkF9RZ4uaQthhy',
 'TEACHER',
 'ACTIVE'),

('Rahul Kumar',
 'student@areducation.com',
 '$2y$12$GPu/5iS1mu1oFI1m6gVeOOav2ANgSmnZ92uOGImQFA/VPeU4qOUUK',
 'STUDENT',
 'ACTIVE');

-- =========================================
-- COURSE
-- =========================================

INSERT INTO courses
(title, description, subject, teacher_id, status)
VALUES
(
    'Introduction to Human Anatomy',
    'Learn the basic structure and functions of the human body through interactive educational content and augmented reality.',
    'Biology',
    (
        SELECT user_id
        FROM users
        WHERE email = 'teacher@areducation.com'
    ),
    'PUBLISHED'
);

-- =========================================
-- LESSONS
-- =========================================

INSERT INTO lessons
(course_id, title, description, content, sequence_no)
VALUES
(
    (
        SELECT course_id
        FROM courses
        WHERE title = 'Introduction to Human Anatomy'
    ),
    'The Human Heart',
    'Learn about the structure and function of the human heart.',
    'The human heart is a muscular organ that pumps blood throughout the body. It contains four chambers: two atria and two ventricles.',
    1
);

INSERT INTO lessons
(course_id, title, description, content, sequence_no)
VALUES
(
    (
        SELECT course_id
        FROM courses
        WHERE title = 'Introduction to Human Anatomy'
    ),
    'The Circulatory System',
    'Understand how blood circulates through the human body.',
    'The circulatory system consists of the heart, blood vessels and blood. It transports oxygen, nutrients and other substances throughout the body.',
    2
);

-- =========================================
-- AR RESOURCES
-- =========================================

INSERT INTO ar_resources
(
    lesson_id,
    title,
    description,
    marker_code,
    resource_type,
    resource_url,
    instructions,
    status
)
VALUES
(
    (
        SELECT lesson_id
        FROM lessons
        WHERE title = 'The Human Heart'
    ),
    '3D Human Heart',
    'Interactive educational representation of the human heart.',
    'HEART_AR_001',
    'MODEL_3D',
    '/resources/ar/heart-model.glb',
    'Scan the heart marker and explore the chambers and major blood vessels.',
    'PUBLISHED'
);

INSERT INTO ar_resources
(
    lesson_id,
    title,
    description,
    marker_code,
    resource_type,
    resource_url,
    instructions,
    status
)
VALUES
(
    (
        SELECT lesson_id
        FROM lessons
        WHERE title = 'The Circulatory System'
    ),
    'Circulatory System Visualization',
    'Educational visualization of blood circulation.',
    'CIRCULATION_AR_001',
    'WEB_AR',
    '/resources/ar/circulatory-system',
    'Start the AR experience and follow the blood circulation pathway.',
    'PUBLISHED'
);

-- =========================================
-- ENROLLMENT
-- =========================================

INSERT INTO enrollments
(student_id, course_id, status)
VALUES
(
    (
        SELECT user_id
        FROM users
        WHERE email = 'student@areducation.com'
    ),
    (
        SELECT course_id
        FROM courses
        WHERE title = 'Introduction to Human Anatomy'
    ),
    'ACTIVE'
);

-- =========================================
-- QUIZ
-- =========================================

INSERT INTO quizzes
(
    lesson_id,
    title,
    description,
    time_limit,
    passing_score
)
VALUES
(
    (
        SELECT lesson_id
        FROM lessons
        WHERE title = 'The Human Heart'
    ),
    'Human Heart Basics',
    'Test your understanding of the basic structure and function of the human heart.',
    10,
    50.00
);

-- =========================================
-- QUESTIONS
-- =========================================

INSERT INTO questions
(quiz_id, question_text, marks)
VALUES
(
    (
        SELECT quiz_id
        FROM quizzes
        WHERE title = 'Human Heart Basics'
    ),
    'How many chambers does the human heart have?',
    1
);

INSERT INTO questions
(quiz_id, question_text, marks)
VALUES
(
    (
        SELECT quiz_id
        FROM quizzes
        WHERE title = 'Human Heart Basics'
    ),
    'Which chamber pumps oxygenated blood to the body?',
    1
);

-- =========================================
-- OPTIONS
-- =========================================

INSERT INTO options
(question_id, option_text, is_correct)
VALUES
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'How many chambers does the human heart have?'
    ),
    'Two',
    FALSE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'How many chambers does the human heart have?'
    ),
    'Three',
    FALSE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'How many chambers does the human heart have?'
    ),
    'Four',
    TRUE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'How many chambers does the human heart have?'
    ),
    'Five',
    FALSE
);

INSERT INTO options
(question_id, option_text, is_correct)
VALUES
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'Which chamber pumps oxygenated blood to the body?'
    ),
    'Right Atrium',
    FALSE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'Which chamber pumps oxygenated blood to the body?'
    ),
    'Right Ventricle',
    FALSE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'Which chamber pumps oxygenated blood to the body?'
    ),
    'Left Atrium',
    FALSE
),
(
    (
        SELECT question_id
        FROM questions
        WHERE question_text = 'Which chamber pumps oxygenated blood to the body?'
    ),
    'Left Ventricle',
    TRUE
);

-- =========================================
-- INITIAL STUDENT PROGRESS
-- =========================================

INSERT INTO student_progress
(
    student_id,
    lesson_id,
    completion_percentage,
    status,
    last_accessed
)
VALUES
(
    (
        SELECT user_id
        FROM users
        WHERE email = 'student@areducation.com'
    ),
    (
        SELECT lesson_id
        FROM lessons
        WHERE title = 'The Human Heart'
    ),
    0,
    'NOT_STARTED',
    NULL
);

INSERT INTO student_progress
(
    student_id,
    lesson_id,
    completion_percentage,
    status,
    last_accessed
)
VALUES
(
    (
        SELECT user_id
        FROM users
        WHERE email = 'student@areducation.com'
    ),
    (
        SELECT lesson_id
        FROM lessons
        WHERE title = 'The Circulatory System'
    ),
    0,
    'NOT_STARTED',
    NULL
);
