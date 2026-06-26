package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.TeacherRepository;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.model.Teacher;

import javassist.NotFoundException;

@Service
public class TeacherServiceImpl implements TeacherService {

	@Autowired
	private ModelMapper modelMapper;
	@Autowired
	private TeacherRepository teacherRepository;
	
	@Override
	public TeacherDto save(TeacherDto teacherDto) throws DataAccessException {
		Teacher teacher = modelMapper.map(teacherDto, Teacher.class);
		Teacher teacherResult = teacherRepository.save(teacher);
		TeacherDto resultDto = modelMapper.map(teacherResult, TeacherDto.class);
		return resultDto;
	}

	@Override
	public List<TeacherDto> findAllBySchoolId(long schoolId) {
		
		List<Teacher> teachers = teacherRepository.findBySchoolId(schoolId);
		List<TeacherDto> teacherDtos = teachers.stream().map(teacher -> modelMapper.map(teacher, TeacherDto.class))
				.collect(Collectors.toList());
		
		return teacherDtos;
	}
	
	@Override
	public List<TeacherDto> findBySchoolIdAndTeacherIdNotInTeacherSubject(long schoolId, long sectionId) {
		
		List<Teacher> teachers = teacherRepository.findBySchoolIdAndTeacherIdNotInTeacherSubject(schoolId, sectionId);
		List<TeacherDto> teacherDtos = teachers.stream().map(teacher -> modelMapper.map(teacher, TeacherDto.class))
				.collect(Collectors.toList());
		
		return teacherDtos;
	}
	
	@Override
	public List<TeacherDto> findBySchoolIdAndTeacherIdNotInSection(long schoolId) {
		
		List<Teacher> teachers = teacherRepository.findAllBySchoolIdAndTeacherIdNotInSection(schoolId);
		List<TeacherDto> teacherDtos = teachers.stream().map(teacher -> modelMapper.map(teacher, TeacherDto.class))
				.collect(Collectors.toList());
		
		return teacherDtos;
	}
	
	@Override
	public TeacherDto findByUsername(long schoolId, String username) throws NotFoundException {
		
		Teacher teacher = teacherRepository.findBySchoolIdAndUsername(schoolId, "T" + username);
		TeacherDto teacherDto = teacher != null ? modelMapper.map(teacher, TeacherDto.class) : null;
		return teacherDto;
	}
	
	@Override
	public TeacherDto findByTeacherId(long teacherId) throws NotFoundException {
		Teacher entity = teacherRepository.findById(teacherId).orElseThrow(() -> {return new NotFoundException(null);});
		TeacherDto dto = modelMapper.map(entity, TeacherDto.class);
		return dto;
	}

}
