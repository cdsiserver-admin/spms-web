create database if not exists spms;
use spms;

CREATE TABLE IF NOT EXISTS `adminuser` (
  `adminUserId` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `employeeIdNo` varchar(255) DEFAULT NULL,
  `firstName` varchar(255) DEFAULT NULL,
  `gender` varchar(1) DEFAULT NULL,
  `hireDate` date DEFAULT NULL,
  `landline` varchar(34) DEFAULT NULL,
  `lastName` varchar(255) DEFAULT NULL,
  `middleName` varchar(255) DEFAULT NULL,
  `mobile` varchar(17) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `schoolId` bigint(20) NOT NULL,
  `status` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`adminUserId`),
  UNIQUE KEY `UK_4awi6obkkh9awhurdfftidob1` (`employeeIdNo`),
  UNIQUE KEY `UK_se1grcfbuoj9jhn4ycih7wl0c` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `teacher` (
  `teacherId` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `employeeIdNo` varchar(255) DEFAULT NULL,
  `firstName` varchar(255) DEFAULT NULL,
  `gender` varchar(1) DEFAULT NULL,
  `hireDate` date DEFAULT NULL,
  `landline` varchar(34) DEFAULT NULL,
  `lastName` varchar(255) DEFAULT NULL,
  `mobile` varchar(17) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `schoolId` bigint(20) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`teacherId`),
  UNIQUE KEY `UK_7wae1eqfr1aeh0m05s1mw7mjy` (`employeeIdNo`),
  UNIQUE KEY `UK_hp4gmtdgs01q3492omcdwtkpa` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `student` (
  `studentId` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `firstName` varchar(255) DEFAULT NULL,
  `gender` varchar(1) DEFAULT NULL,
  `landline` varchar(34) DEFAULT NULL,
  `lastName` varchar(255) DEFAULT NULL,
  `lrnId` varchar(255) DEFAULT NULL,
  `middleName` varchar(255) DEFAULT NULL,
  `mobile` varchar(17) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `schoolId` bigint(20) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `studentNo` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`studentId`),
  UNIQUE KEY `UK_j4upg7pf7rs7oj7irfnn8xerq` (`lrnId`),
  UNIQUE KEY `UK_f2q2auo67g1k1249nkukncc` (`studentNo`),
  UNIQUE KEY `UK_bx5vwmhlct693d8ihgpsc1c5` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `parent` (
  `parentId` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `birthDate` date DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `firstName` varchar(255) DEFAULT NULL,
  `gender` varchar(1) DEFAULT NULL,
  `landline` varchar(34) DEFAULT NULL,
  `lastName` varchar(255) DEFAULT NULL,
  `middleName` varchar(255) DEFAULT NULL,
  `mobile` varchar(17) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `schoolId` bigint(20) NOT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`parentId`),
  UNIQUE KEY `UK_kaps8a3e36u3pk4l8fylk7vsj` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;