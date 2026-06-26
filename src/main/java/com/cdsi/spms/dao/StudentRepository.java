package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.SimplifyStudentProjection;
import com.cdsi.spms.model.Student;

import javassist.NotFoundException;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

	Student findBySchoolIdAndUsername(long schoolId, String username) throws UsernameNotFoundException;
	List<Student> findBySchoolId(long schoolId);
	
	@Query("select s from Student s where s.schoolId = ?1 and s.studentId not in (select studentId from StudentSection)")
	List<Student> findAllBySchoolIdAndNotIn(long schoolId);
	
	Student findBySchoolIdAndLrnId(long schoolId, String lrnId) throws NotFoundException;
	
	Student findByStudentId(long studentId) throws NotFoundException;
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query(" UPDATE Student SET password = ?1 WHERE schoolId = ?2 AND studentId =?3 ")
	void setPasswordForChangePassword(String password, Long schoolId, Long studentId);
	
	Student findByEmail(String email) throws NotFoundException;
	Student findByStudentIdAndSchoolId( long studentId, long schoolId ) throws NotFoundException;
	
	FullNameProjection getFullNameByStudentId(long studentId);
	
	@Query( nativeQuery = true, value = "SELECT password FROM student WHERE studentId = :studentId" )
	String getPasswordByStudentId(long studentId);
	
	List<SimplifyStudentProjection> getStudentListBySchoolId(long schoolId);
	
}
