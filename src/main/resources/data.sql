-- This hash is guaranteed to work with "password"
INSERT INTO users (employee_id, name, email, personal_email, phone, dob, doj, password, role, designation, is_active, is_team_lead) 
VALUES 
(1001, 'John Manager', 'rottakrishna111@gmail.com', 'john.personal@email.com', '+1234567890', '1985-03-15', '2020-01-15', '$2a$10$IOhPqgcHUIH9rClOaVJavu2Gh0/10c4uRWZg89zKBujEVZ9SUrHha', 'Manager', 'Project_Manager', true, true),
(1002, 'Alice Developer', 'alice.dev@company.com', 'alice.personal@email.com', '+1234567891', '1990-07-22', '2021-03-10', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1JKyQrM0yCrG', 'Employee', 'Backend_Developer', true, false),
(1003, 'Bob HR', 'bob.hr@company.com', 'bob.personal@email.com', '+1234567892', '1988-11-08', '2019-06-01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1JKyQrM0yCrG', 'HR', 'Human_Resources', true, false);