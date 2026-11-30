CREATE TABLE `doctors` (
`did` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `email` varchar(50) NOT NULL,
  `doctorname` varchar(50) NOT NULL,
  `dept` varchar(100) NOT NULL
);

CREATE TABLE `patients` (
`pid` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `email` varchar(50) NOT NULL,
  `name` varchar(50) NOT NULL,
  `gender` varchar(50) NOT NULL,
  `slot` varchar(50) NOT NULL,
  `disease` varchar(50) NOT NULL,
  `time` time NOT NULL,
  `date` date NOT NULL,
  `dept` varchar(50) NOT NULL,
  `number` varchar(12) NOT NULL
);

CREATE TABLE `test` (
`id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` varchar(20) NOT NULL,
  `email` varchar(20) NOT NULL
);

CREATE TABLE `trigr` (
`tid` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `pid` int(11) NOT NULL,
  `email` varchar(50) NOT NULL,
  `name` varchar(50) NOT NULL,
  `action` varchar(50) NOT NULL,
  `timestamp` datetime NOT NULL
);

CREATE TABLE `user` (
`id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `username` varchar(50) NOT NULL,
  `usertype` varchar(50) NOT NULL,
  `email` varchar(50) NOT NULL,
  `password` varchar(1000) NOT NULL
);

CREATE TABLE `bed` (
`bed_id` int(11) NOT NULL AUTO_INCREMENT,
  `ward_name` varchar(100) NOT NULL,
  `room_no` varchar(20) NOT NULL,
  `bed_type` varchar(50) NOT NULL,
  `is_occupied` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`bed_id`)
);

CREATE TABLE `admission` (
`admission_id` int(11) NOT NULL AUTO_INCREMENT,
  `patient_id` int(11) NOT NULL,
  `bed_id` int(11) NOT NULL,
  `admit_date` date NOT NULL,
  `discharge_date` date DEFAULT NULL,
  PRIMARY KEY (`admission_id`),
  CONSTRAINT `fk_admission_patient` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`pid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_admission_bed` FOREIGN KEY (`bed_id`) REFERENCES `bed` (`bed_id`) ON UPDATE CASCADE
);

CREATE TABLE `medicine` (
`med_id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `category` varchar(100) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `unit_price` decimal(10,2) NOT NULL,
  `reorder_level` int(11) NOT NULL DEFAULT 10,
  PRIMARY KEY (`med_id`)
);

CREATE TABLE `prescription` (
`pres_id` int(11) NOT NULL AUTO_INCREMENT,
  `patient_id` int(11) NOT NULL,
  `doctor_id` int(11) NOT NULL,
  `med_id` int(11) NOT NULL,
  `dosage` varchar(100) NOT NULL,
  `duration` varchar(50) NOT NULL,
  PRIMARY KEY (`pres_id`),
  CONSTRAINT `fk_pres_patient` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`pid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_pres_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `doctors` (`did`) ON UPDATE CASCADE,
  CONSTRAINT `fk_pres_medicine` FOREIGN KEY (`med_id`) REFERENCES `medicine` (`med_id`) ON UPDATE CASCADE
);

CREATE TABLE `lab_test` (
`test_id` int(11) NOT NULL AUTO_INCREMENT,
  `test_name` varchar(100) NOT NULL,
  `normal_range` varchar(100) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`test_id`)
);

CREATE TABLE `lab_report` (
`report_id` int(11) NOT NULL AUTO_INCREMENT,
  `patient_id` int(11) NOT NULL,
  `test_id` int(11) NOT NULL,
  `result` text NOT NULL,
  `report_date` date NOT NULL,
  PRIMARY KEY (`report_id`),
  CONSTRAINT `fk_report_patient` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`pid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_report_test` FOREIGN KEY (`test_id`) REFERENCES `lab_test` (`test_id`) ON UPDATE CASCADE
);

CREATE TABLE `bill` (
`bill_id` int(11) NOT NULL AUTO_INCREMENT,
  `patient_id` int(11) NOT NULL,
  `consult_fee` decimal(10,2) NOT NULL DEFAULT 0.00,
  `bed_charge` decimal(10,2) NOT NULL DEFAULT 0.00,
  `med_charge` decimal(10,2) NOT NULL DEFAULT 0.00,
  `lab_charge` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total` decimal(10,2) GENERATED ALWAYS AS (`consult_fee` + `bed_charge` + `med_charge` + `lab_charge`) STORED,
  PRIMARY KEY (`bill_id`),
  CONSTRAINT `fk_bill_patient` FOREIGN KEY (`patient_id`) REFERENCES `patients` (`pid`) ON DELETE CASCADE ON UPDATE CASCADE
);
ALTER TABLE `user` ADD CONSTRAINT `unique_user_email` UNIQUE (`email`);

CREATE TRIGGER `PatientDelete` BEFORE DELETE ON `patients` FOR EACH ROW INSERT INTO trigr VALUES(null,OLD.pid,OLD.email,OLD.name,'PATIENT DELETED',NOW());

CREATE TRIGGER `PatientUpdate` AFTER UPDATE ON `patients` FOR EACH ROW INSERT INTO trigr VALUES(null,NEW.pid,NEW.email,NEW.name,'PATIENT UPDATED',NOW());

CREATE TRIGGER `patientinsertion` AFTER INSERT ON `patients` FOR EACH ROW INSERT INTO trigr VALUES(null,NEW.pid,NEW.email,NEW.name,'PATIENT INSERTED',NOW());
