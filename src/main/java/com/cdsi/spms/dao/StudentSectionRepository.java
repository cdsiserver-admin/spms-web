package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.StudentSection;

@RepositoryRestResource(exported = false)
public interface StudentSectionRepository extends JpaRepository<StudentSection, Long> {

	StudentSection findByStudentIdAndSchoolYearId(long studentId, long schoolYearId);
	List<StudentSection> findAllByStudentId(long studentId);
	List<StudentSection> findAllBySectionId(long sectionId);
	List<StudentSection> findAllBySchoolYearIdAndSectionId(long schoolYearId, long sectionId);

	@Query(nativeQuery = true, value = "SELECT sectionId FROM studentsection WHERE schoolYearId = :schoolYearId AND studentId IN ( :studentIds );")
	public List<Long> getSectionIdsByStudentIds(long schoolYearId, List<Long> studentIds);
}
