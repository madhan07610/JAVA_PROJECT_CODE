CREATE TABLE admin_users (
    admin_id VARCHAR2(50) PRIMARY KEY,
    password VARCHAR2(100) NOT NULL,
    email VARCHAR2(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
COMMIT;
select * from ADMIN_USERS;

