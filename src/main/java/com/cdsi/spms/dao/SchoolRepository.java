package com.cdsi.spms.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.School;

@RepositoryRestResource(exported = false)
public interface SchoolRepository extends JpaRepository<School, Long>{
	Optional<School> findBySchoolPrefix(String schoolPrefix);
}
