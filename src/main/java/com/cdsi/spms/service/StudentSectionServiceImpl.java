package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.StudentSectionRepository;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.model.StudentSection;

@Service
public class StudentSectionServiceImpl implements StudentSectionService {

	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}

	private StudentSectionRepository studentSectionRepository;
	
	@Autowired
	public void setSectionRepository(StudentSectionRepository studentSectionRepository) {
		this.studentSectionRepository = studentSectionRepository;
	}
	
	@Override
	public StudentSectionDto save(StudentSectionDto studentSectionDto) {
		StudentSection section = modelMapper.map(studentSectionDto, StudentSection.class);
		StudentSection result = studentSectionRepository.save(section);
		StudentSectionDto resultDto = modelMapper.map(result, StudentSectionDto.class);
		return resultDto;
	}
	
	@Override
	public StudentSectionDto findByStudentIdAndSchoolYearId(long studentId, long schoolYearId) {

		StudentSection studentSection = studentSectionRepository.findByStudentIdAndSchoolYearId(studentId, schoolYearId);
		StudentSectionDto studentSectionDto = studentSection != null ? modelMapper.map(studentSection, StudentSectionDto.class) : null;
		return studentSectionDto;
	}

	@Override
	public List<StudentSectionDto> findByStudentId(Long studentId) {
		List<StudentSection> studentSections = studentSectionRepository.findAllByStudentId(studentId);
		List<StudentSectionDto> result = studentSections.stream()
				.map(item -> modelMapper.map(item, StudentSectionDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<StudentSectionDto> findBySectionId(Long sectionId) {
		List<StudentSection> studentSections = studentSectionRepository.findAllBySectionId(sectionId);
		List<StudentSectionDto> result = studentSections.stream()
				.map(item -> modelMapper.map(item, StudentSectionDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<StudentSectionDto> findAllBySchoolYearIdAndSectionId(long schoolYearId, long sectionId) {
	    List<StudentSection> studentSections = studentSectionRepository.findAllBySchoolYearIdAndSectionId(schoolYearId, sectionId);
	    List<StudentSectionDto> result = studentSections.stream()
                .map(item -> modelMapper.map(item, StudentSectionDto.class))
                .collect(Collectors.toList());
        return result;
	}

	@Override
	public List<Long> getSectionIdsByStudentIds(long schoolYearId, List<Long> studentIds) {
		return studentSectionRepository.getSectionIdsByStudentIds(schoolYearId, studentIds);
	}

	@Override
	public void delete(long studentSectionId) {
		studentSectionRepository.deleteById(studentSectionId);;
	}
	
}
