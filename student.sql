CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    date_of_birth VARCHAR(10), -- Stored as string to match dobField
    age INT,
    gmail VARCHAR(100),
    father_name VARCHAR(100),
    department VARCHAR(50),
    gender VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SELECT * from students;