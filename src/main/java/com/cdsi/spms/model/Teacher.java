package com.cdsi.spms.model;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Past;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Entity
@Table(uniqueConstraints = {
	    @UniqueConstraint(name = "teacher_unique_username_idx", columnNames = "username"),
	    @UniqueConstraint(name = "teacher_unique_employeeId_idx", columnNames = "employeeIdNo")
	})
@Data
public class Teacher implements UserDetails {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long teacherId;
	private Long schoolId;
	@NotBlank(message = "Employee ID is required.")
	//@Column(unique = true)
	private String employeeIdNo;
	@NotBlank(message = "Username is required.")
	private String username;
	@NotBlank(message = "Please input password.")
	@JsonIgnore
	private String password;
	@NotBlank(message = "First name is required.")
	private String firstName;
	@NotBlank(message = "Last name is required.")
	private String lastName;
	private String address;
	@Size(max = 17, message = "Mobile max value is 17 characters")
	private String mobile;
	@Size(max = 34, message = "Landline max value is 34 characters")
	private String landline;
	//@Email(message = "Please enter a valid email.")
	private String email;
	@Size(max = 1, message = "Please select a gender.")
	private String gender;
	//@Past
	private LocalDate birthDate;
	@PastOrPresent
	private LocalDate hireDate;
	private String status;
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<GrantedAuthority> authorities = new HashSet<GrantedAuthority>();
		authorities.add(new SimpleGrantedAuthority("ROLE_TEACHER"));
		return authorities;
	}
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
	@Override
	public boolean isEnabled() {
		return true;
	}
	
	public String getFullName() {
		return getFirstName() + " " + getLastName();
	}
}
