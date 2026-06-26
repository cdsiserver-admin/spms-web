package com.cdsi.spms.dto;

import java.time.LocalDate;

import javax.validation.constraints.Email;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class TeacherProfileDto {

    private long teacherId;
    private long schoolId;
    private String firstName;
    private String lastName;
    private String employeeIdNo;
    private String username;
    private String address;
    @Size(min = 10, max = 17)
    private String mobile;
    @Size(min = 9, max = 34)
    private String landline;
    @Email(message = "Invalid email.")
    private String email;
    @Size(min = 1, max = 1)
    private String gender;
    @Past(message = "Birthdate must be a past date.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
    
}
