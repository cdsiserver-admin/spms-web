package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import com.cdsi.spms.model.Homework;

@RepositoryRestResource(exported = false)
@Repository
public interface HomeworkRepository extends JpaRepository<Homework, Long>{
	
	public List<Homework> findBySchoolId(long schoolId);
	public List<Homework> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
	public Homework findBySchoolIdAndHomeworkId(long schoolId, long homeworkId);
	
	@Query( nativeQuery = true, value = "SELECT homeworkTitle FROM homework WHERE homeworkId = :homeworkId" )
	public String getHomeworkTitle(long homeworkId);
	
}
