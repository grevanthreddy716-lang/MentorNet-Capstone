CREATE TABLE IF NOT EXISTS users (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(100) NOT NULL,
 email VARCHAR(160) NOT NULL,
 password VARCHAR(255) NOT NULL,
 role VARCHAR(20) NOT NULL,
 department VARCHAR(100) NOT NULL,
 CONSTRAINT uk_users_email UNIQUE (email),
 CONSTRAINT chk_users_role CHECK (role IN ('STUDENT','MENTOR','ADMIN'))
);
CREATE TABLE IF NOT EXISTS mentorship_mappings (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 mentor_id BIGINT NOT NULL,
 student_id BIGINT NOT NULL,
 CONSTRAINT uk_mentor_student UNIQUE (mentor_id,student_id),
 CONSTRAINT fk_mapping_mentor FOREIGN KEY (mentor_id) REFERENCES users(id),
 CONSTRAINT fk_mapping_student FOREIGN KEY (student_id) REFERENCES users(id),
 INDEX idx_mapping_student (student_id)
);
CREATE TABLE IF NOT EXISTS sessions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 mentor_id BIGINT NOT NULL,
 student_id BIGINT NOT NULL,
 session_date DATETIME NOT NULL,
 agenda VARCHAR(1000) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
 feedback VARCHAR(2000),
 CONSTRAINT fk_session_mentor FOREIGN KEY (mentor_id) REFERENCES users(id),
 CONSTRAINT fk_session_student FOREIGN KEY (student_id) REFERENCES users(id),
 CONSTRAINT chk_session_status CHECK (status IN ('PENDING','APPROVED','COMPLETED')),
 INDEX idx_sessions_mentor_status (mentor_id,status),
 INDEX idx_sessions_student_date (student_id,session_date)
);
CREATE TABLE IF NOT EXISTS goals (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 student_id BIGINT NOT NULL,
 goal_title VARCHAR(180) NOT NULL,
 target_date DATE NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
 CONSTRAINT fk_goal_student FOREIGN KEY (student_id) REFERENCES users(id),
 CONSTRAINT chk_goal_status CHECK (status IN ('IN_PROGRESS','COMPLETED')),
 INDEX idx_goals_student_status (student_id,status)
);
