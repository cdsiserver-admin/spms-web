package com.cdsi.spms.service;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.cdsi.spms.dto.AdminUserDto;

public interface AdminUserService {

	AdminUserDto save(AdminUserDto adminUserDto) throws DataAccessException;
	AdminUserDto findById(long adminUserId);
	List<AdminUserDto> findAllBySchoolId(long schoolId);
	AdminUserDto findByUsername(long schoolId, String username);
}
