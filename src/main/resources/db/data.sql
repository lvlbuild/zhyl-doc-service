-- =====================================================
-- Initial Data
-- =====================================================

-- Users
INSERT IGNORE INTO user (username, password_hash, role, phone) VALUES
                                                            ('admin01', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mr/.Z8k0QnTQh1jE2aA1bQwQ0Q.', 'ADMIN', '13800000000'),
                                                            ('doctor01', 'hash_doc1', 'DOCTOR', '13800000001'),
                                                            ('doctor02', 'hash_doc2', 'DOCTOR', '13800000002'),
                                                            ('elder01', 'hash_elder1', 'ELDER', '13800000003'),
                                                            ('elder02', 'hash_elder2', 'ELDER', '13800000004'),
                                                            ('elder03', 'hash_elder3', 'ELDER', '13800000005'),
                                                            ('elder04', 'hash_elder4', 'ELDER', '13800000006'),
                                                            ('doctor03', 'hash_doc3', 'DOCTOR', '13800000007');

-- Doctors
INSERT IGNORE INTO doctor (user_id, name, title, department, institution) VALUES
                                                                       (2, 'Dr. Zhang', 'Chief Physician', 'Internal Medicine', 'City First Hospital'),
                                                                       (3, 'Dr. Li', 'Associate Chief Physician', 'General Practice', 'Community Health Center'),
                                                                       (8, 'Dr. Wang', 'Attending Physician', 'Geriatrics', 'City Central Hospital');

-- Elders
INSERT IGNORE INTO elder (user_id, name, gender, birth_date, address, emergency_contact, risk_level) VALUES
                                                                                                  (4, 'Wang', 1, '1945-03-12', 'Pudong New Area, Shanghai', 'Wang Xiao Ming 13811112222', 'HIGH'),
                                                                                                  (5, 'Li', 0, '1950-07-20', 'Xuhui District, Shanghai', 'Li Xiao Hong 13833334444', 'MEDIUM'),
                                                                                                  (6, 'Zhang', 1, '1948-11-05', 'Huangpu District, Shanghai', 'Zhang Xiao Hua 13855556666', 'LOW'),
                                                                                                  (7, 'Liu', 0, '1952-06-18', 'Jing\'an District, Shanghai', 'Liu Xiao Qiang 13877778888', 'MEDIUM');

-- Accounts
INSERT IGNORE INTO account (user_id, balance, type) VALUES
                                                 (4, 500.00, 'ELDER'),
                                                 (5, 300.00, 'ELDER'),
                                                 (2, 2000.00, 'DOCTOR'),
                                                 (3, 1800.00, 'DOCTOR');

-- Health Records
INSERT IGNORE INTO health_record (elder_id, height, weight, systolic_pressure, diastolic_pressure, heart_rate, blood_sugar, chronic_disease) VALUES
                                                                                                                                          (1, 168, 70, 150, 95, 88, 7.2, 'Hypertension,Diabetes'),
                                                                                                                                          (2, 155, 60, 130, 85, 80, 6.1, 'Hyperlipidemia'),
                                                                                                                                          (3, 172, 75, 125, 80, 75, 5.8, 'None'),
                                                                                                                                          (4, 160, 65, 160, 100, 92, 8.5, 'Hypertension,Coronary Heart Disease');

-- Health Assessments
INSERT IGNORE INTO health_assessment (elder_id, doctor_id, assessment_type, raw_score, risk_score, risk_level, result, advice) VALUES
                                                                                    (1, 1, 'ADL', 75, 85, 'HIGH', 'High Risk', 'Recommend medication management and regular BP monitoring'),
                                                                                    (2, 2, 'MMSE', 80, 60, 'MEDIUM', 'Medium Risk', 'Diet control and moderate exercise'),
                                                                                    (3, 3, 'FALL_RISK', 90, 45, 'LOW', 'Low Risk', 'Maintain healthy lifestyle and regular checkups'),
                                                                                    (4, 1, 'NUTRITION', 65, 90, 'HIGH', 'High Risk', 'Immediate hospitalization and close monitoring');

-- Health Alerts
INSERT IGNORE INTO health_alert (elder_id, alert_type, alert_level, message, handled) VALUES
                                                                                   (1, 'BLOOD_PRESSURE', 'DANGER', 'Blood pressure continues to rise', 0),
                                                                                   (2, 'BLOOD_SUGAR', 'WARNING', 'Blood sugar elevated', 0),
                                                                                   (3, 'HEART_RATE', 'INFO', 'Heart rate normal', 1),
                                                                                   (4, 'HEART_RATE', 'DANGER', 'Abnormal heart rate, seek medical attention', 0),
                                                                                   (1, 'BLOOD_SUGAR', 'WARNING', 'Poor blood sugar control', 1),
                                                                                   (4, 'BLOOD_PRESSURE', 'WARNING', 'Blood pressure elevated', 0);

-- Followup Plans
INSERT IGNORE INTO followup_plan (elder_id, doctor_id, plan_type, start_date, end_date, frequency, status) VALUES
                                                                                                        (1, 1, 'Chronic Disease Followup', '2026-01-01', '2026-12-31', 'Monthly', 'ACTIVE'),
                                                                                                        (2, 2, 'Routine Followup', '2026-02-01', '2026-08-01', 'Every 2 months', 'ACTIVE'),
                                                                                                        (3, 3, 'Health Monitoring', '2026-03-01', '2026-09-01', 'Quarterly', 'ACTIVE'),
                                                                                                        (4, 1, 'Intensive Monitoring', '2026-01-15', '2026-06-30', 'Weekly', 'ACTIVE'),
                                                                                                        (1, 2, 'BP Monitoring', '2026-04-01', '2026-10-01', 'Twice weekly', 'ACTIVE'),
                                                                                                        (2, 1, 'Blood Sugar Monitoring', '2026-03-15', '2026-09-15', 'Weekly', 'FINISHED');

-- Followup Records
INSERT IGNORE INTO followup_record (plan_id, elder_id, doctor_id, content, result) VALUES
                                                                                (1, 1, 1, 'Phone followup: BP fluctuation', 'Need medication adjustment'),
                                                                                (2, 2, 2, 'Home visit: Stable condition', 'Continue observation'),
                                                                                (3, 3, 3, 'Clinic visit: Normal checkup', 'Continue current lifestyle'),
                                                                                (4, 4, 1, 'Home visit: Condition worsening', 'Recommend hospitalization'),
                                                                                (5, 1, 2, 'BP monitoring: BP stable', 'Continue medication'),
                                                                                (6, 2, 1, 'Blood sugar monitoring: Normal', 'Maintain good condition');

-- Intervention Records
INSERT IGNORE INTO intervention_record (record_id, elder_id, doctor_id, intervention_type, description, effect) VALUES
                                                                                                             (1, 1, 1, 'Medication Adjustment', 'Increase antihypertensive dosage', 'BP decreased'),
                                                                                                             (2, 2, 2, 'Dietary Guidance', 'Reduce salt intake', 'Blood sugar stable'),
                                                                                                             (3, 3, 3, 'Exercise Guidance', 'Increase outdoor activity', 'Physical fitness improved'),
                                                                                                             (4, 4, 1, 'Emergency Intervention', 'Immediate hospitalization', 'Condition stabilized'),
                                                                                                             (5, 1, 2, 'Medication Adjustment', 'Adjust antihypertensive timing', 'BP more stable'),
                                                                                                             (6, 2, 1, 'Dietary Guidance', 'Increase dietary fiber', 'Blood sugar well controlled');

-- Account Transactions
INSERT IGNORE INTO account_transaction (account_id, amount, tx_type, description) VALUES
                                                                               (1, 200.00, 'RECHARGE', 'Family recharge'),
                                                                               (1, 50.00, 'CONSUME', 'Health checkup fee'),
                                                                               (2, 100.00, 'RECHARGE', 'Family recharge'),
                                                                               (3, 300.00, 'RECHARGE', 'Doctor performance settlement'),
                                                                               (4, 150.00, 'RECHARGE', 'Family recharge'),
                                                                               (4, 80.00, 'CONSUME', 'Medication fee'),
                                                                               (5, 200.00, 'RECHARGE', 'Medical insurance reimbursement'),
                                                                               (6, 500.00, 'RECHARGE', 'Family recharge'),
                                                                               (7, 100.00, 'RECHARGE', 'Family recharge'),
                                                                               (8, 150.00, 'RECHARGE', 'Family recharge');

-- Doctor-Elder Relations
INSERT IGNORE INTO doctor_elder (doctor_id, elder_id, status) VALUES
                                                            (1, 1, 1),
                                                            (1, 4, 1),
                                                            (2, 1, 1),
                                                            (2, 2, 1),
                                                            (3, 3, 1);
