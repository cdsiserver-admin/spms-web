package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ProjectRepository;
import com.cdsi.spms.dao.SectionRepository;
import com.cdsi.spms.dao.StudentProjectRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentProject;
import com.cdsi.spms.util.DateUtil;

@Service
public class StudentProjectServiceImpl implements StudentProjectService {

    private ModelMapper modelMapper;

    @Autowired
    public void setModelMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @Autowired
    private StudentProjectRepository studentProjectRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Override
    public StudentProjectDto save(StudentProjectDto studentProjectDto) {
        StudentProject project = modelMapper.map(studentProjectDto, StudentProject.class);
        StudentProject result = studentProjectRepository.save(project);
        StudentProjectDto resultDto = modelMapper.map(result, StudentProjectDto.class);
        return resultDto;
    }

    @Override
    public StudentProjectDto findByStudentProjectId(long studentProjectId) {
        StudentProject entity = studentProjectRepository.findByStudentProjectId(studentProjectId);
        StudentProjectDto dto = modelMapper.map(entity, StudentProjectDto.class);
        return dto;
    }

    @Override
    public List<StudentProjectDto> saveAll(List<StudentProjectDto> studentProjectList) {
        List<StudentProject> projects = new ArrayList<StudentProject>();

        for (StudentProjectDto shw : studentProjectList) {
            StudentProject project = modelMapper.map(shw, StudentProject.class);
            projects.add(project);
        }

        List<StudentProject> resultList = studentProjectRepository.saveAll(projects);
        List<StudentProjectDto> resultDtoList = new ArrayList<StudentProjectDto>();

        for (StudentProject result : resultList) {
            StudentProjectDto resultDto = modelMapper.map(result, StudentProjectDto.class);
            resultDtoList.add(resultDto);
        }

        return resultDtoList;
    }

    @Override
    public List<StudentProjectDto> findByStudentId(long studentId) {
        List<StudentProject> projects = studentProjectRepository.findByStudentId(studentId);
        List<StudentProjectDto> result = projects.stream()
                .map(item -> modelMapper.map(item, StudentProjectDto.class))
                .collect(Collectors.toList());
        return result;
    }

    @Override
    public List<StudentProjectDto> findByProjectIdAndSchoolYearId(long projectId, long schoolYearId) {
        List<StudentProject> projects = studentProjectRepository.findByProjectIdAndSchoolYearId(projectId, schoolYearId);
        List<StudentProjectDto> result = projects.stream()
                .map(item -> modelMapper.map(item, StudentProjectDto.class))
                .collect(Collectors.toList());
        return result;
    }

    @Override
    public List<Object[]> selectProjectsByStudentId(long studentId) {
        List<Object[]> projects = studentProjectRepository.selectProjectsByStudentId(studentId);
        return projects;
    }

    @Override
    public List<StudentEHPSummaryDto> getStudentProjectSummary(long schoolYearId, List<Long> studentIds) {

        List<StudentEHPSummaryProjection> projectSummaryProjection = studentProjectRepository.getStudentProjectSummary(schoolYearId, studentIds);

        List<StudentEHPSummaryDto> studentProjectSummaryList = projectSummaryProjection.stream()
                .map(item -> modelMapper.map(item, StudentEHPSummaryDto.class))
                .collect(Collectors.toList());

        return studentProjectSummaryList;
    }

    @Override
    public StudentEHPSummaryDto getStudentProjectSummaryBySubject(long schoolYearId, long studentId, long subjectId) {
        StudentEHPSummaryProjection entity = studentProjectRepository.getStudentProjectSummaryBySubject(schoolYearId, studentId, subjectId);
        StudentEHPSummaryDto dto = modelMapper.map(entity, StudentEHPSummaryDto.class);
        return dto;
    }

    @Override
    public List<EventDateDto> getStudentProjectEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList) {
        List<EventDateProjection> studentProjectEvents = null;
        studentProjectEvents = studentProjectRepository.getStudentProjectEventsForStudentParentRole(schoolYearId, studentIdList,
                DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));
        List<EventDateDto> studentProjectEventList = studentProjectEvents.stream()
                .map(item -> modelMapper.map(item, EventDateDto.class))
                .collect(Collectors.toList());
        return studentProjectEventList;
    }

    @Override
    public List<EventDateDto> getStudentProjectEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList) {
        List<EventDateProjection> studentProjectEvents = null;
        studentProjectEvents = studentProjectRepository.getStudentProjectEventsForStudentParentRole(schoolYearId, sectionIdList,
                DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));
        List<EventDateDto> studentProjectEventList = studentProjectEvents.stream()
                .map(item -> modelMapper.map(item, EventDateDto.class))
                .collect(Collectors.toList());
        return studentProjectEventList;
    }

    @Override
    public List<StudentProjectDto> findByProjectIdAndSectionIdAndSchoolYearId(long projectId, long sectionId,
                                                                              long schoolYearId) {
        List<StudentProject> projects = studentProjectRepository.findByProjectIdAndSectionIdAndSchoolYearId(projectId, sectionId, schoolYearId);
        List<StudentProjectDto> result = projects.stream()
                .map(item -> modelMapper.map(item, StudentProjectDto.class))
                .collect(Collectors.toList());
        return result;
    }

    @Override
    public List<StudentProjectDto> findByProjectIdAndStudentIdAndSchoolYearId(long projectId, long studentId,
                                                                              long schoolYearId) {
        List<StudentProject> projects = studentProjectRepository.findByProjectIdAndStudentIdAndSchoolYearId(projectId, studentId, schoolYearId);
        List<StudentProjectDto> result = projects.stream()
                .map(item -> modelMapper.map(item, StudentProjectDto.class))
                .collect(Collectors.toList());
        return result;
    }

	@Override
	public void deleteStudentProjectAssignment(long sectionId, long homeworkId, String assignmentType,
			long schoolYearId) {
		this.studentProjectRepository.deleteStudentProjectAssignment(sectionId, homeworkId, assignmentType, schoolYearId);
	}

	@Override
	public void deleteStudentProjectAssignmentByStudent(long sectionId, long homeworkId, String assignmentType,	long schoolYearId, long studentId) {
		this.studentProjectRepository.deleteStudentProjectAssignmentByStudent(sectionId, homeworkId, assignmentType, schoolYearId, studentId);
	}
}
