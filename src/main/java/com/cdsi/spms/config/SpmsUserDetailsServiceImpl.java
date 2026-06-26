package com.cdsi.spms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.AdminUserRepository;
import com.cdsi.spms.dao.ParentRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dao.TeacherRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SpmsUserDetailsServiceImpl implements SpmsUserDetailsService {

	private ParentRepository parentRepository;
	private StudentRepository studentRepository;
	private TeacherRepository teacherRepository;
	private AdminUserRepository adminRepository;
	
	@Autowired
	public SpmsUserDetailsServiceImpl(AdminUserRepository adminRepository,
			TeacherRepository teacherRepository, 
			StudentRepository studentRepository,
			ParentRepository parentRepository) {
		this.adminRepository = adminRepository;
		this.teacherRepository = teacherRepository;
		this.studentRepository = studentRepository;
		this.parentRepository = parentRepository;
	}
	
	@Override
	public UserDetails loadUserByUsernameAndSchoolId(String username, long schoolId) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		switch (username.charAt(0)) {
		case 's':
		case 'S': return this.studentRepository.findBySchoolIdAndUsername(schoolId, username.substring(1));
		case 't':
		case 'T': return this.teacherRepository.findBySchoolIdAndUsername(schoolId, username.substring(1));
		case 'p':
		case 'P': return this.parentRepository.findBySchoolIdAndUsername(schoolId, username.substring(1));
		case 'a':
		case 'A': return this.adminRepository.findBySchoolIdAndUsername(schoolId, username.substring(1));
		}
		log.debug(String.format("Username (%s) with School-ID (%s) not found.", username.substring(1), schoolId));
		throw new UsernameNotFoundException("Username not found.");
	}

}
