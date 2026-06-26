package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ExamRepository;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.model.Exam;
import com.cdsi.spms.model.StudentProject;
import com.cdsi.spms.model.Teacher;

import javassist.NotFoundException;

@Service
public class ExamServiceImpl implements ExamService {
	
	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}
	
	private ExamRepository examRepository;
	@Autowired
	public void setExamRepository(ExamRepository examRepository) {
		this.examRepository = examRepository;
	}
	
	@Override
	public ExamDto save(ExamDto examDto) {
		Exam exam = modelMapper.map(examDto, Exam.class);
		Exam result = examRepository.save(exam);
		ExamDto resultDto = modelMapper.map(result, ExamDto.class);
		return resultDto;
	}

	@Override
	public List<ExamDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId) {
		List<Exam> exams = examRepository.findAllBySchoolIdAndTeacherId(schoolId, teacherId);
		List<ExamDto> result = exams.stream()
				.map(item -> modelMapper.map(item, ExamDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public ExamDto findByExamId(long examId) throws NotFoundException {
		Exam entity = examRepository.findById(examId).orElseThrow(() -> {return new NotFoundException(null);});
		ExamDto dto = modelMapper.map(entity, ExamDto.class);
		return dto;
	}

	@Override
	public String getExamTitle(long examId) {
		return examRepository.getExamTitle(examId);
	}
}
