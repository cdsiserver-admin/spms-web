package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.Parent;

import javassist.NotFoundException;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {

	Parent findBySchoolIdAndUsername(long schoolId, String username) throws UsernameNotFoundException;
	Page<Parent> findAll(Pageable pageable);
	List<Parent> findBySchoolId(long schoolId);
	Parent findByParentId(long parentId) throws NotFoundException;
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query(" UPDATE Parent SET password = :newPassword WHERE schoolId = :schoolId AND parentId = :parentId ")
	int setPasswordForChangePassword(String newPassword, Long schoolId, Long parentId);
	
	Parent findByEmail(String email) throws NotFoundException;
	Parent findByParentIdAndSchoolId( long parentId, long schoolId ) throws NotFoundException;
	
	@Query( nativeQuery = true, value = "SELECT password FROM parent WHERE parentId = :parentId" )
	String getPasswordByParentId(long parentId);
	
	FullNameProjection getFullNameByParentId(long parentId);
}
