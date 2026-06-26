package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.HomeworkRepository;
import com.cdsi.spms.dao.SectionRepository;
import com.cdsi.spms.dao.StudentHomeworkRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentHomework;
import com.cdsi.spms.model.StudentProject;
import com.cdsi.spms.model.Teacher;
import com.cdsi.spms.util.DateUtil;

import javassist.NotFoundException;

@Service
public class StudentHomeworkServiceImpl implements StudentHomeworkService {

	private ModelMapper modelMapper;
	
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}
	
	@Autowired
	private StudentHomeworkRepository studentHomeworkRepository;
	
	@Autowired
	private HomeworkRepository homeworkRepository;
	
	@Autowired
	private StudentRepository studentRepository;
	
	@Autowired
	private SectionRepository sectionRepository;
	
	@Override
	public StudentHomeworkDto findByStudentHomeworkId(long studentHomeworkId) {
		StudentHomework entity = studentHomeworkRepository.findByStudentHomeworkId(studentHomeworkId);
		StudentHomeworkDto dto = modelMapper.map(entity, StudentHomeworkDto.class);
		return dto;
	}
	
	@Override
	public StudentHomeworkDto save(StudentHomeworkDto studentHomeworkDto) {
		StudentHomework homework = modelMapper.map(studentHomeworkDto, StudentHomework.class);
		StudentHomework result = studentHomeworkRepository.save(homework);
		StudentHomeworkDto resultDto = modelMapper.map(result, StudentHomeworkDto.class);
		return resultDto;
	}
	
	@Override
	public List<StudentHomeworkDto> saveAll(List<StudentHomeworkDto> studentHomeworkList) {
		List<StudentHomework> homeworks = new ArrayList<StudentHomework>();
		
		for (StudentHomeworkDto shw : studentHomeworkList) {
			StudentHomework homework = modelMapper.map(shw, StudentHomework.class);
			homeworks.add(homework);
		}
		
		List<StudentHomework> resultList = studentHomeworkRepository.saveAll(homeworks);
		List<StudentHomeworkDto> resultDtoList = new ArrayList<StudentHomeworkDto>();
		
		for (StudentHomework result : resultList) {
			StudentHomeworkDto resultDto = modelMapper.map(result, StudentHomeworkDto.class);
			resultDtoList.add(resultDto);
		}
		
		return resultDtoList;
	}

	@Override
	public List<StudentHomeworkDto> findByStudentId(long studentId) {
		List<StudentHomework> projects = studentHomeworkRepository.findByStudentId(studentId);
		List<StudentHomeworkDto> result = projects.stream()
				.map(item -> modelMapper.map(item, StudentHomeworkDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentHomeworkDto> findByHomeworkIdAndSchoolYearId(long homeworkId, long schoolYearId) {
		List<StudentHomework> projects = studentHomeworkRepository.findByHomeworkIdAndSchoolYearId(homeworkId, schoolYearId);
		List<StudentHomeworkDto> result = projects.stream()
				.map(item -> modelMapper.map(item, StudentHomeworkDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentHomeworkDto> findByHomeworkIdAndSectionIdAndSchoolYearId(long homeworkId, long sectionId,
			long schoolYearId) {
		List<StudentHomework> projects = studentHomeworkRepository.findByHomeworkIdAndSectionIdAndSchoolYearId(homeworkId, sectionId, schoolYearId);
		List<StudentHomeworkDto> result = projects.stream()
				.map(item -> modelMapper.map(item, StudentHomeworkDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentHomeworkDto> findByHomeworkIdAndStudentIdAndSchoolYearId(long homeworkId, long studentId,
			long schoolYearId) {
		List<StudentHomework> projects = studentHomeworkRepository.findByHomeworkIdAndStudentIdAndSchoolYearId(homeworkId, studentId, schoolYearId);
		List<StudentHomeworkDto> result = projects.stream()
				.map(item -> modelMapper.map(item, StudentHomeworkDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<Object[]> selectHomeworksByStudentId(long studentId) {
		List<Object[]> homeworks = studentHomeworkRepository.selectHomeworksByStudentId(studentId);
		return homeworks;
	}

	@Override
	public List<StudentEHPSummaryDto> getStudentHomeworkSummary(long schoolYearId, List<Long> studentIds) {
		
		List<StudentEHPSummaryProjection> homeworkSummaryProjection = studentHomeworkRepository.getStudentHomeworkSummary(schoolYearId, studentIds);
		
		List<StudentEHPSummaryDto> studentHomeworkSummaryList = homeworkSummaryProjection.stream()
				.map(item -> modelMapper.map(item, StudentEHPSummaryDto.class))
				.collect(Collectors.toList());
		
		return studentHomeworkSummaryList;
	}
	
	@Override
	public StudentEHPSummaryDto getStudentHomeworkSummaryBySubject(long schoolYearId, long studentId, long subjectId) {
		StudentEHPSummaryProjection entity = studentHomeworkRepository.getStudentHomeworkSummaryBySubject(schoolYearId, studentId, subjectId);
		StudentEHPSummaryDto dto = modelMapper.map(entity, StudentEHPSummaryDto.class);
		return dto;
	}

	@Override
	public List<EventDateDto> getStudentHomeworkEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList) {
		List<EventDateProjection> studentHomeworkEvents = null;
		studentHomeworkEvents = studentHomeworkRepository.getStudentHomeworkEventsForStudentParentRole(schoolYearId, studentIdList,
				DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> studentHomeworkEventList = studentHomeworkEvents.stream()
				.map( item -> modelMapper.map(item, EventDateDto.class))
				.collect(Collectors.toList());
		return studentHomeworkEventList;
	}

	@Override
	public List<EventDateDto> getStudentHomeworkEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList) {
		List<EventDateProjection> studentHomeworkEvents = null;
		studentHomeworkEvents = studentHomeworkRepository.getStudentHomeworkEventsForTeacherRole(schoolYearId, sectionIdList,
				DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> studentHomeworkEventList = studentHomeworkEvents.stream()
				.map( item -> modelMapper.map(item, EventDateDto.class))
				.collect(Collectors.toList());
		return studentHomeworkEventList;
	}
	
	@Override	
	public void deleteStudentHomeWorkAssignment(long sectionId, long homeworkId, String assignmentType, long schoolYearId) {
		studentHomeworkRepository.deleteStudentHomeWorkAssignment(sectionId, homeworkId, assignmentType, schoolYearId);
	}
	
	@Override	
	public void deleteStudentHomeWorkAssignmentByStudent(long sectionId, long homeworkId, String assignmentType, long schoolYearId, long studentId) {
		studentHomeworkRepository.deleteStudentHomeWorkAssignmentByStudent(sectionId, homeworkId, assignmentType, schoolYearId, studentId);
	}


}
