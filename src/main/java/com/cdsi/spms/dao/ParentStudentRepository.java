package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import com.cdsi.spms.model.ParentStudent;

import javassist.NotFoundException;

@RepositoryRestResource(exported = false)
@Repository
public interface ParentStudentRepository extends JpaRepository<ParentStudent, Long> {
	
	Page<ParentStudent> findAll(Pageable pageable);
	List<ParentStudent> findByParentId(long parentId) throws NotFoundException;
	
	@Query(nativeQuery = true, value = "SELECT studentId FROM parentstudent WHERE parentId = :parentId")
	List<Long> getChildrenStudentIdByParentId(long parentId);
	
	List<ParentStudent> findAllBySchoolIdAndStudentId(long schoolId, long studentId);
}
