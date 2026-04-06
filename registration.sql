CREATE TABLE registrations (
    registration_id VARCHAR2(20) PRIMARY KEY,
    student_name VARCHAR2(150) NOT NULL,
    student_id VARCHAR2(20) NOT NULL,
    course_id VARCHAR2(20) NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- Optional Foreign Keys if you have created the other tables
    CONSTRAINT fk_student FOREIGN KEY (student_id) REFERENCES students(student_id),
    CONSTRAINT fk_course FOREIGN KEY (course_id) REFERENCES courses(course_code)
);

SELECT * from registrations;