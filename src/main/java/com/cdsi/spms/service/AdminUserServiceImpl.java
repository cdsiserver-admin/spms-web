package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.thymeleaf.util.StringUtils;

import com.cdsi.spms.dao.AdminUserRepository;
import com.cdsi.spms.dto.AdminUserDto;
import com.cdsi.spms.model.AdminUser;

import javassist.NotFoundException;

@Service
public class AdminUserServiceImpl implements AdminUserService {

	@Autowired
	private ModelMapper modelMapper;
	@Autowired
    private PasswordEncoder passwordEncoder;
	@Autowired
	private AdminUserRepository adminUserRepository;
	
	@Override
	public AdminUserDto save(AdminUserDto adminUserDto) {
	    AdminUser adminUser = modelMapper.map(adminUserDto, AdminUser.class);
		AdminUser admin = adminUserRepository.save(adminUser);
		AdminUserDto resultDto = modelMapper.map(admin, AdminUserDto.class);
		return resultDto;
	}

	@Override
	public AdminUserDto findById(long adminUserId) {
		AdminUser user = adminUserRepository.findById(adminUserId).orElseGet(AdminUser::new);
		return modelMapper.map(user, AdminUserDto.class);
	}

	@Override
	public List<AdminUserDto> findAllBySchoolId(long schoolId) {
		List<AdminUser> users = adminUserRepository.findAllBySchoolId(schoolId);
		List<AdminUserDto> userDtos = users.stream()
				.map(user -> modelMapper.map(user, AdminUserDto.class))
				.collect(Collectors.toList());
		return userDtos;
	}

	@Override
	public AdminUserDto findByUsername(long schooldId, String username) {
		AdminUser user = adminUserRepository.findBySchoolIdAndUsername(schooldId, "A" + username);
		AdminUserDto userDto = user != null ? modelMapper.map(user, AdminUserDto.class)
				: null;
		return userDto;
	}
	
	
}
