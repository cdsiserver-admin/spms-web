package com.cdsi.spms.config;

import java.security.NoSuchAlgorithmException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.cdsi.spms.ParameterException;
import com.cdsi.spms.dao.SchoolRepository;
import com.cdsi.spms.model.School;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
	private static final String[] ASSETS = new String[] 
	        {"/images/**", "/assets/**", "/global_assets/**", "/favicon.ico"};
	private static final String[] PUBLIC = new String[] 
	        {"/","/school/**", "/login", "/logout", "/error","/expiredSession.html", "/files/**"};
	
	@Autowired
	private AuthenticationProvider authenticationProvider;
	@Autowired
	private SchoolRepository schoolRepository;
	
	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.authenticationProvider(authenticationProvider);
	}

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http
			.addFilter(authenticationFilter())
			.authorizeRequests()
				.antMatchers("/admin/**").hasRole("ADMIN") //  Spring Security appends a prefix of ROLE_ by default to this hasRole method
				.antMatchers("/teachers/**").hasAnyRole("TEACHER")
				.antMatchers("/students/**").hasRole("STUDENT")
				.antMatchers("/parents/**").hasRole("PARENT")
				.antMatchers(PUBLIC).permitAll()
				.anyRequest().authenticated()
				.and()
			.formLogin()
				.loginPage("/") // temporarily redirect to school 1 login page
				.and()
			.logout()
			    .logoutSuccessHandler(logoutSuccessHandler())
			    .clearAuthentication(false)
				.and()
			.csrf().disable();
		http.sessionManagement()
		    //.invalidSessionUrl("/expiredSession.html")
		    .sessionFixation().migrateSession();
		http.headers().frameOptions().sameOrigin();
				
	}

	@Override
	public void configure(WebSecurity web) {
		web.ignoring().antMatchers(ASSETS);
	}

	@Bean
	public PasswordEncoder passwordEncoder() throws NoSuchAlgorithmException {
		/*
		 * int strength = 11; byte[] salt = new byte[16]; SecureRandom random =
		 * SecureRandom.getInstance("SHA1PRNG"); random.nextBytes(salt); return new
		 * BCryptPasswordEncoder(strength, random);
		 */
		int strength = 11;
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(strength); 
		return encoder;
		// return NoOpPasswordEncoder.getInstance();
	}
	
	@Bean
	public SpmsAuthenticationFilter authenticationFilter() throws Exception {
		SpmsAuthenticationFilter filter = new SpmsAuthenticationFilter();
		filter.setAuthenticationManager(authenticationManagerBean());
		filter.setAuthenticationSuccessHandler(spmsSuccessHandler());
		filter.setAuthenticationFailureHandler(failureHandler());
		return filter;
	}
	
	@Bean
	public SpmsAuthenticationSuccessHandler spmsSuccessHandler() {
		return new SpmsAuthenticationSuccessHandler();
	}

	@Bean
	public AuthenticationFailureHandler failureHandler() {
	    return new SpmsAuthenticationFailureHandler();
	}
	
	@Bean
	public LogoutSuccessHandler logoutSuccessHandler() {
	    return (request, response, authentication) -> {
	        if (authentication != null) {
	            long schoolId = ((SchoolUsernamePasswordAuthenticationToken) authentication).getSchoolId();
	            
	            // insert code here to clear Authentication object, aside from setting it to null
                SecurityContext context = SecurityContextHolder.getContext();
                context.setAuthentication(null);
                authentication = null;
	            
                if (schoolId != 0) {
	                // redirect to school login page
                	School school = schoolRepository.findById(schoolId)
            				.orElseThrow(() -> new ParameterException("School not found","404"));
	                log.debug("Logged out: User from schoolId: " + schoolId);
	                response.sendRedirect(request.getContextPath() + "/school/" + school.getSchoolPrefix());
	            }
	        } else {
	            // redirect to /start
	            log.debug("No actor found in session. Redirecting to login start URL");
	            response.sendRedirect(request.getContextPath() + "/"); // redirect to landing page to enter school code.
	        }
	    };
	}
}
