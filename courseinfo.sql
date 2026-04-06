CREATE TABLE courses (
    course_code VARCHAR2(20) PRIMARY KEY, -- Maps to codeField
    course_name VARCHAR2(150),           -- Maps to nameField
    duration VARCHAR2(50),               -- Maps to durationField
    course_cost DECIMAL(10, 2),        -- Maps to Double.parseDouble(costField.getText())
    course_content VARCHAR2(500)             -- Maps to contentArea.getText()
);
-- drop table courses;
SELECT * from courses;

