package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import com.cdsi.spms.model.Project;

@RepositoryRestResource(exported = false)
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>{
	
	public List<Project> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
	
	@Query( nativeQuery = true, value = "SELECT projectTitle FROM project WHERE projectId = :projectId" )
	public String getProjectTitle(long projectId);
	
}
