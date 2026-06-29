-- =====================================================
-- 1. Create Database
-- =====================================================
CREATE DATABASE IF NOT EXISTS zhyl_doc_service
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE zhyl_doc_service;

-- =====================================================
-- 2. User Table
-- =====================================================
CREATE TABLE IF NOT EXISTS user (
                      user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      username VARCHAR(50) NOT NULL UNIQUE,
                      password_hash VARCHAR(255) NOT NULL,
                      role ENUM('DOCTOR','ELDER','ADMIN') NOT NULL,
                      phone VARCHAR(20),
                      avatar VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
                      status TINYINT DEFAULT 1,
                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- 3. Doctor Table
-- =====================================================
CREATE TABLE IF NOT EXISTS doctor (
                        doctor_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        user_id BIGINT UNIQUE,
                        name VARCHAR(50),
                        title VARCHAR(50),
                        department VARCHAR(100),
                        institution VARCHAR(100),
                        avatar VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
                        FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB;

-- =====================================================
-- 4. Elder Table
-- =====================================================
CREATE TABLE IF NOT EXISTS elder (
                       elder_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       user_id BIGINT UNIQUE,
                       name VARCHAR(50),
                       gender TINYINT,
                       birth_date DATE,
                       address VARCHAR(255),
                       emergency_contact VARCHAR(50),
                       risk_level ENUM('LOW','MEDIUM','HIGH') DEFAULT 'LOW',
                       FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB;

-- =====================================================
-- 5. Account Table (1:1 User)
-- =====================================================
CREATE TABLE IF NOT EXISTS account (
                         account_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         user_id BIGINT UNIQUE,
                         balance DECIMAL(10,2) DEFAULT 0,
                         type ENUM('ELDER','DOCTOR','PERSONAL') NOT NULL,
                         status TINYINT DEFAULT 1,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB;

-- =====================================================
-- 6. Account Transaction
-- =====================================================
CREATE TABLE IF NOT EXISTS account_transaction (
                                     tx_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     account_id BIGINT,
                                     amount DECIMAL(10,2) NOT NULL,
                                     tx_type ENUM('RECHARGE','CONSUME','REFUND') NOT NULL,
                                     description VARCHAR(255),
                                     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (account_id) REFERENCES account(account_id)
) ENGINE=InnoDB;

-- =====================================================
-- 7. Health Record
-- =====================================================
CREATE TABLE IF NOT EXISTS health_record (
                               record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               elder_id BIGINT,
                               height DECIMAL(5,2),
                               weight DECIMAL(5,2),
                               systolic_pressure INT,
                               diastolic_pressure INT,
                               heart_rate INT,
                               blood_sugar DECIMAL(5,2),
                               chronic_disease TEXT,
                               record_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (elder_id) REFERENCES elder(elder_id)
) ENGINE=InnoDB;

-- =====================================================
-- 8. Health Assessment
-- =====================================================
CREATE TABLE IF NOT EXISTS health_assessment (
                                   assessment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   elder_id BIGINT,
                                   doctor_id BIGINT,
                                   assessment_type VARCHAR(50),
                                   raw_score INT,
                                   risk_score INT,
                                   risk_level ENUM('LOW','MEDIUM','HIGH') DEFAULT 'LOW',
                                   result TEXT,
                                   advice TEXT,
                                   created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   FOREIGN KEY (elder_id) REFERENCES elder(elder_id),
                                   FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id)
) ENGINE=InnoDB;

-- =====================================================
-- 9. Health Alert
-- =====================================================
CREATE TABLE IF NOT EXISTS health_alert (
                              alert_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              elder_id BIGINT,
                              alert_type VARCHAR(50),
                              alert_level ENUM('INFO','WARNING','DANGER') DEFAULT 'INFO',
                              message TEXT,
                              handled TINYINT DEFAULT 0,
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (elder_id) REFERENCES elder(elder_id)
) ENGINE=InnoDB;

-- =====================================================
-- 10. Followup Plan
-- =====================================================
CREATE TABLE IF NOT EXISTS followup_plan (
                               plan_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               elder_id BIGINT,
                               doctor_id BIGINT,
                               plan_type VARCHAR(50),
                               start_date DATE,
                               end_date DATE,
                               frequency VARCHAR(50),
                               status ENUM('ACTIVE','FINISHED','CANCELLED') DEFAULT 'ACTIVE',
                               FOREIGN KEY (elder_id) REFERENCES elder(elder_id),
                               FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id)
) ENGINE=InnoDB;

-- =====================================================
-- 11. Followup Record
-- =====================================================
CREATE TABLE IF NOT EXISTS followup_record (
                                 record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 plan_id BIGINT,
                                 elder_id BIGINT,
                                 doctor_id BIGINT,
                                 content TEXT,
                                 result TEXT,
                                 followup_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 FOREIGN KEY (plan_id) REFERENCES followup_plan(plan_id),
                                 FOREIGN KEY (elder_id) REFERENCES elder(elder_id),
                                 FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id)
) ENGINE=InnoDB;

-- =====================================================
-- 12. Intervention Record
-- =====================================================
CREATE TABLE IF NOT EXISTS intervention_record (
                                     intervention_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     record_id BIGINT,
                                     elder_id BIGINT,
                                     doctor_id BIGINT,
                                     intervention_type VARCHAR(50),
                                     description TEXT,
                                     effect TEXT,
                                     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     FOREIGN KEY (record_id) REFERENCES followup_record(record_id),
                                     FOREIGN KEY (elder_id) REFERENCES elder(elder_id),
                                     FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id)
) ENGINE=InnoDB;

-- =====================================================
-- 13. Doctor-Elder Relation
-- =====================================================
CREATE TABLE IF NOT EXISTS doctor_elder (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            doctor_id BIGINT NOT NULL,
                            elder_id BIGINT NOT NULL,
                            status TINYINT DEFAULT 1,
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id),
                            FOREIGN KEY (elder_id) REFERENCES elder(elder_id),
                            UNIQUE KEY uk_doctor_elder (doctor_id, elder_id)
) ENGINE=InnoDB;

-- =====================================================
-- Index Optimization
-- =====================================================
-- Health Record Indexes
CREATE INDEX idx_health_record_elder_time
    ON health_record(elder_id, record_time DESC);

-- Health Alert Indexes
CREATE INDEX idx_alert_elder_handled
    ON health_alert(elder_id, handled);
CREATE INDEX idx_alert_type_level
    ON health_alert(alert_type, alert_level);
CREATE INDEX idx_alert_created_at
    ON health_alert(created_at);

-- Followup Plan Indexes
CREATE INDEX idx_followup_plan_elder
    ON followup_plan(elder_id);
CREATE INDEX idx_followup_plan_doctor
    ON followup_plan(doctor_id);
CREATE INDEX idx_followup_plan_status
    ON followup_plan(status);
CREATE INDEX idx_followup_plan_date_range
    ON followup_plan(start_date, end_date);

-- Followup Record Indexes
CREATE INDEX idx_followup_record_plan
    ON followup_record(plan_id);
CREATE INDEX idx_followup_record_elder
    ON followup_record(elder_id);
CREATE INDEX idx_followup_record_doctor
    ON followup_record(doctor_id);
CREATE INDEX idx_followup_record_time
    ON followup_record(followup_time);

-- Health Assessment Indexes
CREATE INDEX idx_health_assessment_elder
    ON health_assessment(elder_id);
CREATE INDEX idx_health_assessment_doctor
    ON health_assessment(doctor_id);
CREATE INDEX idx_health_assessment_type
    ON health_assessment(assessment_type);
CREATE INDEX idx_health_assessment_risk_level
    ON health_assessment(risk_level);
CREATE INDEX idx_health_assessment_created_at
    ON health_assessment(created_at);

-- Intervention Record Indexes
CREATE INDEX idx_intervention_record_elder
    ON intervention_record(elder_id);
CREATE INDEX idx_intervention_record_doctor
    ON intervention_record(doctor_id);
CREATE INDEX idx_intervention_record_type
    ON intervention_record(intervention_type);
CREATE INDEX idx_intervention_record_created_at
    ON intervention_record(created_at);

-- Account Transaction Indexes
CREATE INDEX idx_account_transaction_account
    ON account_transaction(account_id);
CREATE INDEX idx_account_transaction_type
    ON account_transaction(tx_type);
CREATE INDEX idx_account_transaction_created_at
    ON account_transaction(created_at);

-- User Indexes
CREATE INDEX idx_user_role
    ON user(role);
CREATE INDEX idx_user_status
    ON user(status);

-- Doctor-Elder Relation Indexes
CREATE INDEX idx_doctor_elder_doctor
    ON doctor_elder(doctor_id);
CREATE INDEX idx_doctor_elder_elder
    ON doctor_elder(elder_id);
CREATE INDEX idx_doctor_elder_status
    ON doctor_elder(status);
