package com.cdsi.spms.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ExamRepository;
import com.cdsi.spms.dao.SectionRepository;
import com.cdsi.spms.dao.StudentExamRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.model.StudentExam;
import com.cdsi.spms.model.StudentProject;
import com.cdsi.spms.util.DateUtil;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;

@Service
public class StudentExamServiceImpl implements StudentExamService {

	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}
	
	private StudentExamRepository studentExamRepository;
	@Autowired
	public void setExamRepository(StudentExamRepository studentExamRepository) {
		this.studentExamRepository = studentExamRepository;
	}
	
	@Autowired
	private ExamRepository examRepository;
	
	@Autowired
	private StudentRepository studentRepository;
	
	@Autowired
	private SectionRepository sectionRepository;
	
	@Override
	public StudentExamDto save(StudentExamDto studentExamDto) {
		StudentExam exam = modelMapper.map(studentExamDto, StudentExam.class);
		StudentExam result = studentExamRepository.save(exam);
		StudentExamDto resultDto = modelMapper.map(result, StudentExamDto.class);
		return resultDto;
	}
	
	@Override
	public List<StudentExamDto> saveAll(List<StudentExamDto> studentExamList) {
		List<StudentExam> exams = new ArrayList<StudentExam>();
		
		for (StudentExamDto shw : studentExamList) {
			StudentExam exam = modelMapper.map(shw, StudentExam.class);
			exams.add(exam);
		}
		
		List<StudentExam> resultList = studentExamRepository.saveAll(exams);
		List<StudentExamDto> resultDtoList = new ArrayList<StudentExamDto>();
		
		for (StudentExam result : resultList) {
			StudentExamDto resultDto = modelMapper.map(result, StudentExamDto.class);
			resultDtoList.add(resultDto);
		}
		
		return resultDtoList;
	}
	
	@Override
	public StudentExamDto findByStudentExamId(long studentExamId) {
		StudentExam entity = studentExamRepository.findByStudentExamId(studentExamId);
		StudentExamDto dto = modelMapper.map(entity, StudentExamDto.class);
		return dto;
	}

	@Override
	public List<StudentExamDto> findAllByStudentId(long studentId) {
		List<StudentExam> exams = studentExamRepository.findAllByStudentId(studentId);
		List<StudentExamDto> result = exams.stream()
				.map(item -> modelMapper.map(item, StudentExamDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentExamDto> findByExamIdAndSchoolYearId(long projectId, long schoolYearId) {
		List<StudentExam> exams = studentExamRepository.findByExamIdAndSchoolYearId(projectId, schoolYearId);
		List<StudentExamDto> result = exams.stream()
				.map(item -> modelMapper.map(item, StudentExamDto.class))
				.collect(Collectors.toList());
		return result;
	}
	

	@Override
	public List<StudentExamDto> findByExamIdAndSectionIdAndSchoolYearId(long examId, long sectionId,
			long schoolYearId) {
		List<StudentExam> exams = studentExamRepository.findByExamIdAndSectionIdAndSchoolYearId(examId, sectionId, schoolYearId);
		List<StudentExamDto> result = exams.stream().map(item -> modelMapper.map(item, StudentExamDto.class)).collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentExamDto> findByExamIdAndStudentIdAndSchoolYearId(long examId, long studentId,
			long schoolYearId) {
		List<StudentExam> exams = studentExamRepository.findByExamIdAndStudentIdAndSchoolYearId(examId, studentId, schoolYearId);
		List<StudentExamDto> result = exams.stream()
				.map(item -> modelMapper.map(item, StudentExamDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<StudentEHPSummaryDto> getStudentExamSummary(long schoolYearId, List<Long> studentIds) {
		
		List<StudentEHPSummaryProjection> examSummaryProjection = studentExamRepository.getStudentExamSummary(schoolYearId, studentIds);
		
		List<StudentEHPSummaryDto> studentExamSummaryList = examSummaryProjection.stream()
				.map(item -> modelMapper.map(item, StudentEHPSummaryDto.class))
				.collect(Collectors.toList());
		
		return studentExamSummaryList;
	}
	
	@Override
	public StudentEHPSummaryDto getStudentExamSummaryBySubject(long schoolYearId, long studentId, long subjectId) {
		StudentEHPSummaryProjection entity = studentExamRepository.getStudentExamSummaryBySubject(schoolYearId, studentId, subjectId);
		StudentEHPSummaryDto dto = modelMapper.map(entity, StudentEHPSummaryDto.class);
		return dto;
	}

	@Override
	public List<EventDateDto> getStudentExamEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList) {
		List<EventDateProjection> studentExamEvents = null;
		studentExamEvents = studentExamRepository.getStudentExamEventsForStudentParentRole(schoolYearId, studentIdList,
				DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> studentExamEventList = studentExamEvents.stream()
				.map( item -> modelMapper.map(item, EventDateDto.class))
				.collect(Collectors.toList());
		return studentExamEventList;
	}

	@Override
	public List<EventDateDto> getStudentExamEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList) {
		List<EventDateProjection> studentExamEvents = null;
		studentExamEvents = studentExamRepository.getStudentExamEventsForTeacherRole(schoolYearId, sectionIdList,
				DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> studentExamEventList = studentExamEvents.stream()
				.map( item -> modelMapper.map(item, EventDateDto.class))
				.collect(Collectors.toList());
		return studentExamEventList;
	}

	@Override	
	public void deleteStudentExamAssignment(long sectionId, long examId, String assignmentType, long schoolYearId) {
		studentExamRepository.deleteStudentExamAssignment(sectionId, examId, assignmentType, schoolYearId);
	}
	
	@Override	
	public void deleteStudentExamAssignmentByStudent(long sectionId, long examId, String assignmentType, long schoolYearId, long studentId) {
		studentExamRepository.deleteStudentExamAssignmentByStudent(sectionId, examId, assignmentType, schoolYearId, studentId);
	}

}
