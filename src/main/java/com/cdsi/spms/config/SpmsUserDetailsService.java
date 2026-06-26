package com.cdsi.spms.config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface SpmsUserDetailsService {

	UserDetails loadUserByUsernameAndSchoolId(String username, long schoolId) throws UsernameNotFoundException;
}
