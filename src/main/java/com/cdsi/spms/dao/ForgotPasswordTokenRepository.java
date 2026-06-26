package com.cdsi.spms.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.ForgotPasswordToken;

import javassist.NotFoundException;

@RepositoryRestResource(exported = false)
public interface ForgotPasswordTokenRepository extends JpaRepository<ForgotPasswordToken, Long> {

	public ForgotPasswordToken findBySchoolIdAndEmail(long schoolId, String email) throws NotFoundException;

	public ForgotPasswordToken findByForgotPasswordToken(String token) throws NotFoundException;
}
