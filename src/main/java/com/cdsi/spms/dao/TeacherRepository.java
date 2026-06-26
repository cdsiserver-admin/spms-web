package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.Teacher;

import javassist.NotFoundException;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long>{

	Teacher findBySchoolIdAndUsername(long schoolId, String username) throws UsernameNotFoundException;
	List<Teacher> findBySchoolId(long schoolId);
	
	@Query("select t from Teacher t where t.schoolId =?1 and t.teacherId not in (select teacherId from TeacherSubject where sectionId = ?2)")
	List<Teacher> findBySchoolIdAndTeacherIdNotInTeacherSubject(long schoolId, long sectionId);
	
	@Query("select t from Teacher t where t.schoolId = ?1 and t.teacherId not in (select s.adviser.teacherId from Section s)")
	List<Teacher> findAllBySchoolIdAndTeacherIdNotInSection(long schoolId);
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query(" UPDATE Teacher SET password = ?1 WHERE schoolId = ?2 AND teacherId =?3 ")
	void setPasswordForChangePassword(String password, Long schoolId, Long teacherId);
	
	Teacher findByEmail(String email) throws NotFoundException;
	Teacher findByTeacherIdAndSchoolId( long teacherId, long schoolId ) throws NotFoundException;
	
	@Query( nativeQuery = true, value = "SELECT password FROM teacher WHERE teacherId = :teacherId" )
	String getPasswordByTeacherId(long teacherId);
}
