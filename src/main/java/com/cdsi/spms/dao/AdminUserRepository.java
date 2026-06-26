package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.AdminUser;

import javassist.NotFoundException;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

	public AdminUser findBySchoolIdAndUsername(long schoolId, String username) throws UsernameNotFoundException;

	public List<AdminUser> findAllBySchoolId(long schoolId);
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query(" UPDATE AdminUser SET password = ?1 WHERE schoolId = ?2 AND adminUserId =?3 ")
	public void setPasswordForChangePassword(String password, Long schoolId, Long adminUserId);

	public AdminUser findByEmail(String email) throws NotFoundException;
	public AdminUser findByAdminUserIdAndSchoolId( long adminUserId, long schoolId ) throws NotFoundException;
	
	@Query( nativeQuery = true, value = "SELECT password FROM adminuser WHERE adminUserId = :adminUserId" )
	public String getPasswordByAdminUserId(long adminUserId);
}
