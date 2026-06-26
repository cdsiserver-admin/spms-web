package com.cdsi.spms.dto;

import java.time.LocalDate;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class StudentDto {

	private long studentId;
	private long schoolId;
	@NotBlank(message = "Student Number is required.")
	private String studentNo;
	@NotBlank(message = "Username is required.")
	private String username;
	@NotBlank(message = "Password is required.")
	@JsonIgnore private String password;
	@NotBlank(message = "First name is required.")
	private String firstName;
	@NotBlank(message = "Last name is required.")
	private String lastName;
	private String middleName;
	private String address;
	@Size(max = 17, message = "Mobile max value is 17 characters")
	private String mobile;
	@Size(max = 34, message = "Landline max value is 34 characters")
	private String landline;
	@Email(message = "Please enter a valid email.")
	private String email;
	@Size(max = 1, message = "Please select a gender.")
	private String gender;
	@Past(message = "Birthdate must be a past date.")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate birthDate;
	@NotBlank(message = "LRN ID is required.")
	private String lrnId;
	private String status = "A";
	private String photoUrl;
	//private CommonsMultipartFile photo;
	private boolean checked;
	
	public String getFullName() {
        return getFirstName() + " " + getLastName();
    }
}
