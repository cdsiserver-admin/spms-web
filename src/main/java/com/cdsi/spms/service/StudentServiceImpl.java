package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.dto.SimplifyStudentDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.SimplifyStudentProjection;
import com.cdsi.spms.model.Student;

import javassist.NotFoundException;

@Service
public class StudentServiceImpl implements StudentService {

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private StudentRepository studentRepository;
	
	@Override
	public StudentDto save(StudentDto studentDto) throws DataAccessException {
		Student student = modelMapper.map(studentDto, Student.class);
		Student studentResult = studentRepository.save(student);
		StudentDto resultDto = modelMapper.map(studentResult, StudentDto.class);
		
		return resultDto;
	}

	@Override
	public List<StudentDto> findAllBySchoolId(long schoolId) {
		List<Student> students = studentRepository.findBySchoolId(schoolId);
		List<StudentDto> studentDtos = students.stream()
				.map(student -> modelMapper.map(student, StudentDto.class))
				.collect(Collectors.toList());
		return studentDtos;
	}
	
	@Override
	public List<StudentDto> findBySchoolIdAndNotIn(long schoolId) {
		List<Student> students = studentRepository.findAllBySchoolIdAndNotIn(schoolId);
		List<StudentDto> studentDtos = students.stream()
				.map(student -> modelMapper.map(student, StudentDto.class))
				.collect(Collectors.toList());
		return studentDtos;
	}
	
	@Override
	public StudentDto findByLrnId(long schoolId, String lrnId) throws NotFoundException {
		Student student = studentRepository.findBySchoolIdAndLrnId(schoolId, lrnId);
		StudentDto studentDto = student != null ? modelMapper.map(student, StudentDto.class) : null;
		return studentDto;
	}
	
	@Override
	public StudentDto findByUsername(long schoolId, String username) throws NotFoundException {
		Student student = studentRepository.findBySchoolIdAndUsername(schoolId, "S" + username);
		StudentDto studentDto = student != null ? modelMapper.map(student, StudentDto.class) : null;
		return studentDto;
	}

	@Override
	public StudentDto findByStudentId(long studentId) throws NotFoundException {
		Student student = studentRepository.findByStudentId(studentId);
		StudentDto studentDto = student != null ? modelMapper.map(student, StudentDto.class) : null;
		return studentDto;
	}

	@Override
	public FullNameDto getFullNameByStudentId(long studentId) {
		FullNameProjection fullName = studentRepository.getFullNameByStudentId(studentId);
		FullNameDto fullNameDto = fullName != null ? modelMapper.map(fullName, FullNameDto.class) : null;
		return fullNameDto;
	}

	@Override
	public List<SimplifyStudentDto> getStudentListBySchoolId(long schoolId) {
		
		List<SimplifyStudentProjection> studentList = studentRepository.getStudentListBySchoolId(schoolId);
		List<SimplifyStudentDto> studentListDto = studentList.stream()
				.map(student -> modelMapper.map(student, SimplifyStudentDto.class))
				.collect(Collectors.toList());
		
		return studentListDto;
	}
	
//	@PersistenceContext
//  EntityManager entityManager;
	
//	@SuppressWarnings("unchecked")
//	@Override
//	public Student findByLrnId(String lrnId) throws NotFoundException {
//		
//		String sqlString = "SELECT * FROM Student s WHERE s.lrnId = :lrnId";
//		Query query = entityManager.createNativeQuery(sqlString, Student.class);
//		query.setParameter("lrnId", lrnId);
//		List<Student> studentList = (List<Student>) query.getResultList();
//		
//		if (studentList.size() == 0) {
//			return null;
//		} else {
//			return studentList.get(0);
//		}
//	}

//	@SuppressWarnings("unchecked")
//	@Override
//	public Student findByUsername(String username) throws NotFoundException {
//
//		String sqlString = "SELECT * FROM student s WHERE s.username = :username";
//		Query query = entityManager.createNativeQuery(sqlString, Student.class);
//		query.setParameter("username", username);
//		List<Student> studentList = (List<Student>) query.getResultList();
//		
//		if (studentList.size() == 0) {
//			return null;
//		} else {
//			return studentList.get(0);
//		}
//	}
	
}
