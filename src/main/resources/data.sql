INSERT IGNORE INTO users (id,name,email,password,role,department) VALUES
(1,'Aarav Sharma','student@mentornet.edu','mentor123','STUDENT','Computer Science'),
(2,'Dr. Meera Iyer','mentor@mentornet.edu','mentor123','MENTOR','Computer Science'),
(3,'System Administrator','admin@mentornet.edu','mentor123','ADMIN','Academic Affairs'),
(4,'Nisha Patel','nisha@mentornet.edu','mentor123','STUDENT','Computer Science'),
(5,'Prof. Priya Nair','p.nair@mentornet.edu','mentor123','MENTOR','Computer Science'),
(6,'Dr. Vikram Desai','v.desai@mentornet.edu','mentor123','MENTOR','Data Science'),
(7,'Dr. Sana Qureshi','s.qureshi@mentornet.edu','mentor123','MENTOR','AI / ML'),
(8,'Prof. Rohan Kulkarni','r.kulkarni@mentornet.edu','mentor123','MENTOR','Career Planning'),
(9,'Prof. Karthik Rao','k.rao@mentornet.edu','mentor123','MENTOR','Data Science'),
(10,'Dr. Ananya Bose','a.bose@mentornet.edu','mentor123','MENTOR','AI / ML'),
(11,'Prof. Arjun Menon','a.menon@mentornet.edu','mentor123','MENTOR','Career Planning');
INSERT IGNORE INTO mentorship_mappings (id,mentor_id,student_id) VALUES
(1,2,1),(2,2,4),(3,5,1),(4,6,1),(5,7,4),(6,8,4),(7,9,1),(8,10,4),(9,11,1);
INSERT IGNORE INTO sessions (id,mentor_id,student_id,session_date,agenda,status,feedback) VALUES
(1,2,1,DATE_ADD(UTC_TIMESTAMP(),INTERVAL 2 DAY),'Discuss Java collections assignment','PENDING',NULL),
(2,2,1,DATE_ADD(UTC_TIMESTAMP(),INTERVAL 5 DAY),'Review database normalization lab','APPROVED',NULL),
(3,2,4,DATE_SUB(UTC_TIMESTAMP(),INTERVAL 3 DAY),'Plan semester study schedule','COMPLETED','Good progress. Keep practicing ER modeling and bring your questions next time.');
INSERT IGNORE INTO goals (id,student_id,goal_title,target_date,status) VALUES
(1,1,'Complete Java NPTEL assignment',DATE_ADD(CURDATE(),INTERVAL 10 DAY),'IN_PROGRESS'),
(2,1,'Prepare DBMS normal form lab',DATE_ADD(CURDATE(),INTERVAL 14 DAY),'IN_PROGRESS'),
(3,1,'Finish data structures revision',DATE_SUB(CURDATE(),INTERVAL 1 DAY),'COMPLETED'),
(4,4,'Build a weekly study plan',DATE_ADD(CURDATE(),INTERVAL 7 DAY),'COMPLETED');
