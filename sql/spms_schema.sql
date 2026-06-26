-- MySQL Administrator dump 1.4
--
-- ------------------------------------------------------
-- Server version	5.6.27-log


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;


--
-- Create schema spms
--

CREATE DATABASE IF NOT EXISTS spms;
USE spms;

--
-- Definition of table `event`
--

DROP TABLE IF EXISTS `event`;
CREATE TABLE `event` (
  `eventId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,
  `schoolYearId` bigint(20) unsigned NOT NULL,
  `eventType` varchar(200) DEFAULT NULL,
  `classId` bigint(20) unsigned NOT NULL,
  `createdBy` bigint(20) unsigned NOT NULL,
  `eventName` varchar(200) NOT NULL,
  `eventDescription` varchar(500) DEFAULT NULL,
  `eventDateFrom` datetime NOT NULL,
  `eventDateTo` datetime NOT NULL,
  `withFee` varchar(100) DEFAULT NULL,
  `feeAmount` decimal(17,2) DEFAULT NULL,
  `paidStatus` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`eventId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `event`
--

/*!40000 ALTER TABLE `event` DISABLE KEYS */;
/*!40000 ALTER TABLE `event` ENABLE KEYS */;

--
-- Definition of table `meetingrequest`
--

DROP TABLE IF EXISTS `meetingrequest`;
CREATE TABLE `meetingrequest` (
  `requestId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,  
  `schoolYearId` bigint(20) unsigned NOT NULL,
  `parentId` bigint(20) unsigned NOT NULL,
  `proponentId` bigint(20) unsigned NOT NULL,
  `requestType` varchar(200) DEFAULT NULL,
  `dateOfMeeting` datetime DEFAULT NULL,
  `agendaMessage` varchar(500) DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`requestId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `meetingrequest`
--

/*!40000 ALTER TABLE `meetingrequest` DISABLE KEYS */;
/*!40000 ALTER TABLE `meetingrequest` ENABLE KEYS */;


--
-- Definition of table `parent`
--

DROP TABLE IF EXISTS `parent`;
CREATE TABLE `parent` (
  `parentId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,  
  `username` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `firstName` varchar(100) NOT NULL,
  `lastName` varchar(100) NOT NULL,
  `middleName` varchar(100) DEFAULT NULL,
  `address` varchar(100) DEFAULT NULL,
  `mobile` varchar(100) DEFAULT NULL,
  `landline` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `gender` varchar(100) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `status` VARCHAR(5) NULL DEFAULT 'A',
  PRIMARY KEY (`parentId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `parent`
--

/*!40000 ALTER TABLE `parent` DISABLE KEYS */;
/*!40000 ALTER TABLE `parent` ENABLE KEYS */;


--
-- Definition of table `parentstudent`
--

DROP TABLE IF EXISTS `parentstudent`;
CREATE TABLE `parentstudent` (
  `parentStudentId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,
  `parentId` bigint(20) unsigned NOT NULL,
  `studentId` bigint(20) unsigned NOT NULL,
  PRIMARY KEY (`parentStudentId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `parentstudent`
--

/*!40000 ALTER TABLE `parentstudent` DISABLE KEYS */;
/*!40000 ALTER TABLE `parentstudent` ENABLE KEYS */;


--
-- Definition of table `project`
--
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
  `projectId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) NOT NULL,    
  `teacherId` bigint(20) NOT NULL,
  `projectTitle` varchar(300) NOT NULL,
  `projectDescription` varchar(500) DEFAULT NULL,  
  `subjectId` bigint(20) NOT NULL,  
  PRIMARY KEY (`projectId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `project`
--

/*!40000 ALTER TABLE `project` DISABLE KEYS */;
/*!40000 ALTER TABLE `project` ENABLE KEYS */;


--
-- Definition of table `studentproject`
--
DROP TABLE IF EXISTS `studentproject`;
CREATE TABLE `studentproject` (
  `studentProjectId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `studentId` bigint(20) unsigned NOT NULL,
  `projectId` bigint(20) unsigned NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `sectionId` bigint(20) NOT NULL,
  `assignmentType` varchar(20) NOT NULL COMMENT 'S - Section; I - Individual',
  `status` varchar(20) NOT NULL DEFAULT 'N',
  `submissionDate` date DEFAULT NULL,
  `score` decimal(5,2) DEFAULT NULL,
  `passingScore` decimal(5,2) NOT NULL,
  `highestScore` decimal(5,2) NOT NULL,
  `scoreStatus` varchar(20) DEFAULT NULL,
  `messageThreadId` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`studentProjectId`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

--
-- Dumping data for table `studentproject`
--

/*!40000 ALTER TABLE `studentproject` DISABLE KEYS */;
/*!40000 ALTER TABLE `studentproject` ENABLE KEYS */;


--
-- Definition of table `school`
--

DROP TABLE IF EXISTS `school`;
CREATE TABLE `school` (
  `schoolId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolName` varchar(500) NOT NULL DEFAULT '',
  `address` varchar(500) NOT NULL DEFAULT '',
  `landline` varchar(100) DEFAULT NULL,
  `mobile` varchar(100) DEFAULT NULL,
  `contactPerson` varchar(200) DEFAULT NULL,
  `logo` blob,
  `schoolPrefix` varchar(5) DEFAULT NULL,
  `colorTheme` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`schoolId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `school`
--

/*!40000 ALTER TABLE `school` DISABLE KEYS */;
/*!40000 ALTER TABLE `school` ENABLE KEYS */;


--
-- Definition of table `teacher`
--

DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher` (
  `teacherId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `employeeIdNo` varchar(100) NOT NULL,
  `firstName` varchar(100) NOT NULL,
  `lastName` varchar(100) NOT NULL,
  `address` varchar(500) DEFAULT NULL,
  `mobile` varchar(100) DEFAULT NULL,
  `landline` varchar(100) DEFAULT NULL,
  `email` varchar(200) DEFAULT NULL,
  `gender` varchar(5) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `userType` varchar(100) DEFAULT NULL,
  `hireDate` date DEFAULT NULL,
  `status` varchar(5) NOT NULL DEFAULT 'A',
  PRIMARY KEY (`teacherId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `teacher`
--

/*!40000 ALTER TABLE `teacher` DISABLE KEYS */;
/*!40000 ALTER TABLE `teacher` ENABLE KEYS */;


--
-- Definition of table `schoolyear`
--

DROP TABLE IF EXISTS `schoolyear`;
CREATE TABLE `schoolyear` (
  `schoolYearId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolYearDesc` varchar(500) DEFAULT NULL,
  `isActive` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`schoolYearId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `schoolyear`
--

/*!40000 ALTER TABLE `schoolyear` DISABLE KEYS */;
/*!40000 ALTER TABLE `schoolyear` ENABLE KEYS */;


--
-- Definition of table `section`
--

DROP TABLE IF EXISTS `section`;
CREATE TABLE `section` (
  `sectionId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) NOT NULL,
  `sectionName` varchar(500) DEFAULT NULL,
  `adviser` bigint(20) unsigned NOT NULL,
  `sectionClassUrl` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`sectionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `section`
--

/*!40000 ALTER TABLE `section` DISABLE KEYS */;
/*!40000 ALTER TABLE `section` ENABLE KEYS */;


--
-- Definition of table `student`
--

DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
  `studentId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) unsigned NOT NULL,
  `studentNo` varchar(100) NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `firstName` varchar(100) NOT NULL,
  `lastName` varchar(100) NOT NULL,
  `middleName` varchar(100) DEFAULT NULL,
  `address` varchar(100) DEFAULT NULL,
  `mobile` varchar(100) DEFAULT NULL,
  `landline` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `gender` varchar(100) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `lrnId` varchar(100) DEFAULT NULL,
  `status` varchar(5) NOT NULL DEFAULT 'A',
  PRIMARY KEY (`studentId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `student`
--

/*!40000 ALTER TABLE `student` DISABLE KEYS */;
/*!40000 ALTER TABLE `student` ENABLE KEYS */;

--
-- Definition of table `homework`
--
DROP TABLE IF EXISTS `homework`;
CREATE TABLE `homework` (
  `homeworkId` bigint(20) NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) NOT NULL,
  `teacherId` bigint(20) NOT NULL,
  `subjectId` bigint(20) NOT NULL,
  `homeworkTitle` varchar(500) NOT NULL,
  `homeworkDescription` varchar(500) NOT NULL,
  
  PRIMARY KEY (`homeworkId`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

--
-- Dumping data for table `homework`
--

/*!40000 ALTER TABLE `homework` DISABLE KEYS */;
/*!40000 ALTER TABLE `homework` ENABLE KEYS */;

--
-- Definition of table `studenthomework`
--
DROP TABLE IF EXISTS `studenthomework`;
CREATE TABLE `studenthomework` (
  `studentHomeworkId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `studentId` bigint(20) unsigned NOT NULL,
  `homeworkId` bigint(20) unsigned NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `sectionId` bigint(20) NOT NULL,
  `assignmentType` varchar(20) NOT NULL COMMENT 'S - Section; I - Individual',
  `status` varchar(20) NOT NULL DEFAULT 'N',
  `submissionDate` date DEFAULT NULL,
  `score` decimal(5,2) DEFAULT NULL,
  `passingScore` decimal(5,2) NOT NULL,
  `highestScore` decimal(5,2) NOT NULL,
  `scoreStatus` varchar(20) DEFAULT NULL,
  `messageThreadId` bigint(20) NOT NULL,
  PRIMARY KEY (`studentHomeworkId`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

--
-- Dumping data for table `studenthomework`
--

/*!40000 ALTER TABLE `studenthomework` DISABLE KEYS */;
/*!40000 ALTER TABLE `studenthomework` ENABLE KEYS */;


--
-- Definition of table `studentsection`
--
DROP TABLE IF EXISTS `studentsection`;
CREATE TABLE `studentsection` (
  `studentSectionId` bigint(20) unsigned NOT NULL,
  `studentId` bigint(20) NOT NULL,
  `sectionId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  PRIMARY KEY (`studentSectionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `studentsection`
--

/*!40000 ALTER TABLE `studentsection` DISABLE KEYS */;
/*!40000 ALTER TABLE `studentsection` ENABLE KEYS */;

--
-- Definition of table `subject`
--

DROP TABLE IF EXISTS `subject`;
CREATE TABLE `subject` (
  `subjectId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `subjectName` varchar(500) NOT NULL,
  `schoolId` bigint(20) NOT NULL,
  PRIMARY KEY (`subjectId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `subject`
--

/*!40000 ALTER TABLE `subject` DISABLE KEYS */;
/*!40000 ALTER TABLE `subject` ENABLE KEYS */;


--
-- Definition of table `teachersubject`
--
DROP TABLE IF EXISTS `teachersubject`;
CREATE TABLE `teachersubject` (
  `teacherSubjectId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `teacherId` bigint(20) unsigned NOT NULL,
  `subjectId` bigint(20) unsigned NOT NULL,
  `sectionId` bigint(20) unsigned NOT NULL,
  `status` varchar(50) NOT NULL,
  PRIMARY KEY (`teacherSubjectId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `teachersubject`
--

/*!40000 ALTER TABLE `teachersubject` DISABLE KEYS */;
/*!40000 ALTER TABLE `teachersubject` ENABLE KEYS */;

--
-- Definition of table `sectionsubject`
--
DROP TABLE IF EXISTS `sectionsubject`;
CREATE TABLE `sectionsubject` (
  `sectionSubjectId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `sectionId` bigint(20) NOT NULL,
  `subjectId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  PRIMARY KEY (`sectionSubjectId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `sectionsubject`
--

/*!40000 ALTER TABLE `sectionsubject` DISABLE KEYS */;
/*!40000 ALTER TABLE `sectionsubject` ENABLE KEYS */;

--
-- Definition of `exam`
--
DROP TABLE IF EXISTS `exam`;
CREATE TABLE `exam` (
  `examId` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `schoolId` bigint(20) NOT NULL,
  `teacherId` bigint(20) NOT NULL,
  `subjectId` bigint(20) NOT NULL,
  `examType` varchar(50) NOT NULL,
  `examTitle` varchar(200) NOT NULL,
  `examDescription` varchar(200) DEFAULT NULL,  
  PRIMARY KEY (`examId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `exam` DISABLE KEYS */;
/*!40000 ALTER TABLE `exam` ENABLE KEYS */;

--
-- Definition of `studentexam`
--
DROP TABLE IF EXISTS `studentexam`;
CREATE TABLE `studentexam` (
  `studentExamId` bigint(20) NOT NULL AUTO_INCREMENT,
  `studentId` bigint(20) NOT NULL,
  `examId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `sectionId` bigint(20) NOT NULL,
  `assignmentType` varchar(20) NOT NULL COMMENT 'S - Section; I - Individual',
  `status` varchar(20) NOT NULL DEFAULT 'N',
  `examDate` date DEFAULT NULL,
  `score` decimal(5,2) DEFAULT NULL,
  `passingScore` decimal(5,2) NOT NULL,
  `highestScore` decimal(5,2) NOT NULL,
  `scoreStatus` varchar(20) DEFAULT NULL,
  `messageThreadId` bigint(20) NOT NULL,
  PRIMARY KEY (`studentExamId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `studentexam` DISABLE KEYS */;
/*!40000 ALTER TABLE `studentexam` ENABLE KEYS */;

--
-- Definition of `message`
--
DROP TABLE IF EXISTS `message`;
CREATE TABLE  `message` (
  `messageId` bigint(20) NOT NULL AUTO_INCREMENT,
  `content` varchar(255) DEFAULT NULL,
  `dateTime` varchar(255) DEFAULT NULL,
  `messageThreadId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `schoolId` bigint(20) NOT NULL,
  `receiverId` bigint(20) NOT NULL,
  `receiverType` varchar(255) DEFAULT NULL,
  `senderId` bigint(20) NOT NULL,
  `senderType` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`messageId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `message` DISABLE KEYS */;
/*!40000 ALTER TABLE `message` ENABLE KEYS */;


--
-- Definition of `messagethread`
--
DROP TABLE IF EXISTS `messagethread`;
CREATE TABLE `messagethread` (
  `messageThreadId` bigint(20) NOT NULL AUTO_INCREMENT,
  `category` varchar(255) DEFAULT NULL,
  `schoolId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `status` varchar(255) DEFAULT NULL,
  `subject` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`messageThreadId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `messagethread` DISABLE KEYS */;
/*!40000 ALTER TABLE `messagethread` ENABLE KEYS */;


--
-- Definition of `forgotpasswordtoken`
--
DROP TABLE IF EXISTS `forgotpasswordtoken`;
CREATE TABLE `forgotpasswordtoken` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT ,
  `email` VARCHAR(100) NOT NULL,
  `schoolId` BIGINT(20) UNSIGNED NOT NULL,
  `actorId` BIGINT(20) UNSIGNED NOT NULL,
  `actorRole` VARCHAR(10) NOT NULL,
  `forgotPasswordToken` VARCHAR(1000) NOT NULL,
  `tokenStatus` VARCHAR(5) NOT NULL DEFAULT 'A',
  `dateCreation` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Definition of `questionnaire`
--
CREATE TABLE `questionnaire` (
  `questionnaireId` bigint(20) NOT NULL AUTO_INCREMENT,
  `examId` bigint(20) NOT NULL,
  `question` varchar(1000) NOT NULL,
  `answer` varchar(50) NOT NULL,
  PRIMARY KEY (`questionnaireId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `questionnaire` DISABLE KEYS */;
/*!40000 ALTER TABLE `questionnaire` ENABLE KEYS */;

--
-- Definition of `choice`
--
CREATE TABLE `choice` (
  `choiceId` bigint(20) NOT NULL AUTO_INCREMENT,
  `questionnaireId` bigint(20) NOT NULL,
  `choiceText` varchar(1000) NOT NULL,
  `choiceValue` varchar(50) NOT NULL,
  PRIMARY KEY (`choiceId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `choice` DISABLE KEYS */;
/*!40000 ALTER TABLE `choice` ENABLE KEYS */;

--
-- Definition of `studentanswer`
--
CREATE TABLE `studentanswer` (
  `studentAnswerId` bigint(20) NOT NULL,
  `questionnaireId` bigint(20) NOT NULL,
  `examId` bigint(20) NOT NULL,
  `question` varchar(1000) NOT NULL,
  `answerValue` varchar(50) NOT NULL,
  `answerText` varchar(1000) NOT NULL,
  `correctValue` varchar(50) NOT NULL,
  `correctText` varchar(1000) NOT NULL,
  `status` varchar(50) NOT NULL DEFAULT 'Created',
  `studentId` bigint(20) NOT NULL,
  `schoolId` bigint(20) NOT NULL,
  `schoolYearId` bigint(20) NOT NULL,
  `sectionId` bigint(20) NOT NULL,
  `correct` tinyint(4) NOT NULL,
  PRIMARY KEY (`studentAnswerId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*!40000 ALTER TABLE `studentanswer` DISABLE KEYS */;
/*!40000 ALTER TABLE `studentanswer` ENABLE KEYS */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;