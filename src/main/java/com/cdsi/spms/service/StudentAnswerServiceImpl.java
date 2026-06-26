package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.StudentAnswerRepository;
import com.cdsi.spms.dto.StudentAnswerDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.model.StudentAnswer;
import com.cdsi.spms.model.StudentExam;

@Service
public class StudentAnswerServiceImpl implements StudentAnswerService {

	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}
	
	private StudentAnswerRepository studentAnswerRepository;
	@Autowired
	public void setStudentAnswerRepository(StudentAnswerRepository studentAnswerRepository) {
		this.studentAnswerRepository = studentAnswerRepository;
	}
	
	@Override
	public List<StudentAnswerDto> saveAll(List<StudentAnswerDto> studentAnswerList) {
		List<StudentAnswer> answers = new ArrayList<StudentAnswer>();
		
		for (StudentAnswerDto sa : studentAnswerList) {
			StudentAnswer answer = modelMapper.map(sa, StudentAnswer.class);
			answers.add(answer);
		}
		
		List<StudentAnswer> resultList = studentAnswerRepository.saveAll(answers);
		List<StudentAnswerDto> resultDtoList = new ArrayList<StudentAnswerDto>();
		
		for (StudentAnswer result : resultList) {
			StudentAnswerDto resultDto = modelMapper.map(result, StudentAnswerDto.class);
			resultDtoList.add(resultDto);
		}
		
		return resultDtoList;
	}

	@Override
	public StudentAnswerDto findByQuestionnaireIdAndStudentId(long questionId, long studentId) {
		StudentAnswer entity = studentAnswerRepository.findByQuestionnaireIdAndStudentId(questionId, studentId);
		StudentAnswerDto dto = modelMapper.map(entity, StudentAnswerDto.class);
		return dto;
	}

	@Override	
	public void deleteStudentAnswerByStudent(long sectionId, long examId, long schoolYearId, long studentId) {
		studentAnswerRepository.deleteStudentAnswerByStudent(sectionId, examId, schoolYearId, studentId);
	}
	
	@Override	
	public void deleteStudentAnswerBySection(long sectionId, long examId, long schoolYearId) {
		studentAnswerRepository.deleteStudentAnswerBySection(sectionId, examId, schoolYearId);
	}
}
