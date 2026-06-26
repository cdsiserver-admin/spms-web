package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.HomeworkRepository;
import com.cdsi.spms.dao.SubjectRepository;
import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.model.Homework;
import com.cdsi.spms.model.Student;
import com.cdsi.spms.model.Subject;

import javassist.NotFoundException;

@Service
public class HomeworkServiceImpl implements HomeworkService {

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private HomeworkRepository homeworkRepository;
	
	@Override
	public HomeworkDto save(HomeworkDto homeworkDto) throws Exception {
		Homework homework = modelMapper.map(homeworkDto, Homework.class);
		Homework homeworkResult = homeworkRepository.save(homework);
		HomeworkDto resultDto = modelMapper.map(homeworkResult, HomeworkDto.class);
		
		return resultDto;
	}
	
	@Override
	public List<HomeworkDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId) {
		List<Homework> homeworks = homeworkRepository.findBySchoolIdAndTeacherId(schoolId, teacherId);
		List<HomeworkDto> homeworkDtos = homeworks.stream()
				.map(homework -> modelMapper.map(homework, HomeworkDto.class))
				.collect(Collectors.toList());
		return homeworkDtos;
	}

	@Override
	public HomeworkDto findByHomeworkId(long homeworkId) throws NotFoundException {
		Homework homework = homeworkRepository.findById(homeworkId).orElseThrow(() -> {return new NotFoundException(null);}); 
		HomeworkDto homeworkDto = homework != null ? modelMapper.map(homework, HomeworkDto.class) : null;
		return homeworkDto;
	}

	@Override
	public List<HomeworkDto> findBySchoolId(long schoolId) {
		List<Homework> homeworks = homeworkRepository.findBySchoolId(schoolId);
		List<HomeworkDto> homeworkDtos = homeworks.stream()
				.map(homework -> modelMapper.map(homework, HomeworkDto.class))
				.collect(Collectors.toList());
		return homeworkDtos;
	}

	@Override
	public String getHomewokTitle(long homeworkId) {
		return homeworkRepository.getHomeworkTitle(homeworkId);
	}
}
