package com.cdsi.spms.dao;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.cdsi.spms.model.SchoolYear;

import javassist.NotFoundException;

public interface SchoolYearRepository extends JpaRepository<SchoolYear, Long> {

    List<SchoolYear> findAllBySchoolId(long schoolId);
	SchoolYear findBySchoolYearId(long schoolYearId) throws NotFoundException;
	
	@Modifying @Query("update SchoolYear set status = 'INACTIVE' where schoolId = :schoolId")
	@Transactional void deactivateAllBySchoolId(long schoolId);
	
	Optional<SchoolYear> findByStatusAndSchoolId(String status, long schoolId);
	
	@Query(value = "select schoolYearId from SchoolYear where schoolId = :schoolId and status = 'ACTIVE' order by schoolYearId")
	long getActiveSchoolYear(long schoolId);
}
