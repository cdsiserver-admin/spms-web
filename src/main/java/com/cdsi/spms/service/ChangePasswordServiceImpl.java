package com.cdsi.spms.service;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cdsi.spms.ParameterException;
import com.cdsi.spms.dao.AdminUserRepository;
import com.cdsi.spms.dao.ForgotPasswordTokenRepository;
import com.cdsi.spms.dao.ParentRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dao.TeacherRepository;
import com.cdsi.spms.dto.changepassword.ChangePasswordDto;
import com.cdsi.spms.model.ForgotPasswordToken;
import com.cdsi.spms.util.CoreUtil;
import com.cdsi.spms.util.ResponseConstants;

@Service
public class ChangePasswordServiceImpl implements ChangePasswordService {

	@Autowired
	private ForgotPasswordTokenRepository forgotPasswordTokenRepository;

	@Autowired
	private AdminUserRepository adminUserRepository;
	@Autowired
	private ParentRepository parentRepository;
	@Autowired
	private TeacherRepository teacherRepository;
	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private JavaMailSender emailSender;

	@Override
	public ChangePasswordDto requestForgotPassword(ChangePasswordDto forgotPasswordDto) throws Exception {

		Long actorId = null;

		try {

			if ("ADMIN".equalsIgnoreCase(forgotPasswordDto.getActorRole())) {
				actorId = adminUserRepository.findByEmail(forgotPasswordDto.getEmail()).getAdminUserId();

			} else if ("PARENT".equalsIgnoreCase(forgotPasswordDto.getActorRole())) {
				actorId = parentRepository.findByEmail(forgotPasswordDto.getEmail()).getParentId();

			} else if ("TEACHER".equalsIgnoreCase(forgotPasswordDto.getActorRole())) {
				actorId = teacherRepository.findByEmail(forgotPasswordDto.getEmail()).getTeacherId();

			} else if ("STUDENT".equalsIgnoreCase(forgotPasswordDto.getActorRole())) {
				actorId = studentRepository.findByEmail(forgotPasswordDto.getEmail()).getStudentId();

			}

			// Throw exception if email is null or an empty string
			if ( actorId == null ) {
				throw new Exception();
			}

		} catch (Exception e) {
			throw new ParameterException(ResponseConstants.ERROR_EMAIL_NOT_EXIST,
					ResponseConstants.ERROR_EMAIL_NOT_EXIST_CODE);
		}

		ForgotPasswordToken forgotPassword = modelMapper.map(forgotPasswordDto, ForgotPasswordToken.class);

		// Generate token then save to db
		String salt = "text_salt2020";
		String forgotPasswordToken = passwordEncoder
				.encode(forgotPasswordDto.getSchoolId() + forgotPasswordDto.getEmail() + actorId + salt);

		forgotPassword.setForgotPasswordToken(forgotPasswordToken);
		forgotPassword.setActorId(actorId);
		forgotPasswordTokenRepository.save(forgotPassword);

		// Compose email then send
		SimpleMailMessage mailMessage = new SimpleMailMessage();
		mailMessage.setTo(forgotPassword.getEmail());
		mailMessage.setSubject("Complete Password Reset");
		mailMessage.setFrom("dummieyanne@gmail.com");
		mailMessage.setText("To complete the password reset process, please click here: "
				+ "http://localhost:8080///forgotPassword/tokenProcessing?token=" + forgotPasswordToken
				+ "&school");

		emailSender.send(mailMessage);

		return forgotPasswordDto;
	}

	@Override
	public ChangePasswordDto findRequestByToken(String token) throws Exception {

		ChangePasswordDto forgotPasswordDto = null;
		
		try {
			ForgotPasswordToken forgotPassword = forgotPasswordTokenRepository
					.findByForgotPasswordToken(token);

			forgotPasswordDto = modelMapper.map(forgotPassword, ChangePasswordDto.class);

			if (forgotPasswordDto.getActorId() == null) {
				throw new Exception();
			}

		} catch (Exception e) {
			throw new ParameterException(ResponseConstants.ERROR_FORGOT_PASSWORD_TOKEN_NOT_FOUND,
					ResponseConstants.ERROR_FORGOT_PASSWORD_TOKEN_NOT_FOUND);
		}

		return forgotPasswordDto;
	}

	@Override
	public void changePassword(ChangePasswordDto changePasswordDto) throws Exception {
		
		if( passwordEncoder.matches(changePasswordDto.getNewPassword(), changePasswordDto.getOldPassword()) ) {
			throw new ParameterException(ResponseConstants.ERROR_INVALID_PASSWORD_CODE,
					ResponseConstants.ERROR_SAME_OLD_PASSWORD_AND_NEW_PASSWORD);
		}
		
		String newEncodedPassword = passwordEncoder.encode(changePasswordDto.getNewPassword());

		if ("ADMIN".equalsIgnoreCase(changePasswordDto.getActorRole())) {
			adminUserRepository.setPasswordForChangePassword(newEncodedPassword,
					changePasswordDto.getSchoolId(), changePasswordDto.getActorId());

		} else if ("PARENT".equalsIgnoreCase(changePasswordDto.getActorRole())) {
			parentRepository.setPasswordForChangePassword(newEncodedPassword,
					changePasswordDto.getSchoolId(), changePasswordDto.getActorId());

		} else if ("TEACHER".equalsIgnoreCase(changePasswordDto.getActorRole())) {
			teacherRepository.setPasswordForChangePassword(newEncodedPassword,
					changePasswordDto.getSchoolId(), changePasswordDto.getActorId());

		} else if ("STUDENT".equalsIgnoreCase(changePasswordDto.getActorRole())) {
			studentRepository.setPasswordForChangePassword(newEncodedPassword,
					changePasswordDto.getSchoolId(), changePasswordDto.getActorId());
		}

	}

	@Override
	public boolean oldPasswordChecker(ChangePasswordDto changePasswordDto) throws Exception {
		boolean isOldPasswordMatch = true;
		String retrievedOldPassword = null;

		try {

			if ("ADMIN".equalsIgnoreCase(changePasswordDto.getActorRole())) {
				retrievedOldPassword = adminUserRepository.getPasswordByAdminUserId(changePasswordDto.getActorId());

			} else if ("PARENT".equalsIgnoreCase(changePasswordDto.getActorRole())) {
				retrievedOldPassword = parentRepository.getPasswordByParentId(changePasswordDto.getActorId());
				

			} else if ("TEACHER".equalsIgnoreCase(changePasswordDto.getActorRole())) {
				retrievedOldPassword = teacherRepository.getPasswordByTeacherId(changePasswordDto.getActorId());

			} else if ("STUDENT".equalsIgnoreCase(changePasswordDto.getActorRole())) {
				retrievedOldPassword = studentRepository.getPasswordByStudentId(changePasswordDto.getActorId());

			}

			if (CoreUtil.isEmpty(retrievedOldPassword)
					|| !passwordEncoder.matches(changePasswordDto.getOldPassword(), retrievedOldPassword) ) {
				isOldPasswordMatch = false;
			}
			

		} catch (Exception e) {
			throw new ParameterException(ResponseConstants.ERROR_OLD_PASSWORD_NOT_MATCH,
					ResponseConstants.ERROR_OLD_PASSWORD_NOT_MATCH_CODE);
		}

		return isOldPasswordMatch;
	}

}
