package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.SubjectRepository;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.model.Subject;

import javassist.NotFoundException;

@Service
public class SubjectServiceImpl implements SubjectService {

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private SubjectRepository subjectRepository;
	
	@Override
	public SubjectDto save(SubjectDto subjectDto) throws Exception {
		Subject subject = modelMapper.map(subjectDto, Subject.class);
		Subject subjectResult = subjectRepository.save(subject);
		SubjectDto resultDto = modelMapper.map(subjectResult, SubjectDto.class);
		
		return resultDto;
	}

	@Override
	public List<SubjectDto> findAllBySchoolId(long schoolId) {
		List<Subject> subjects = subjectRepository.findAllBySchoolId(schoolId);
		List<SubjectDto> subjectDtos = subjects.stream().map(subject -> modelMapper.map(subject, SubjectDto.class))
				.collect(Collectors.toList());
		return subjectDtos;
	}
	
	@Override
	public List<SubjectDto> findAllBySchoolIdAndSubjectIdNotInTeacherSubject(long schoolId, long sectionId) {
		List<Subject> subjects = subjectRepository.findAllBySchoolIdAndSubjectIdNotInTeacherSubject(schoolId, sectionId);
		List<SubjectDto> subjectDtos = subjects.stream().map(subject -> modelMapper.map(subject, SubjectDto.class))
				.collect(Collectors.toList());
		return subjectDtos;
	}
	
	@Override
	public SubjectDto findBySubjectName(String subjectName) throws NotFoundException {
		Subject subject = subjectRepository.findBySubjectName(subjectName);
		SubjectDto subjectDto = subject != null ? modelMapper.map(subject, SubjectDto.class) : null;
		return subjectDto;
	}
	
	@Override
	public SubjectDto findBySubjectId(Long subjectId) throws NotFoundException {
		Subject subject = subjectRepository.findBySubjectId(subjectId);
		SubjectDto subjectDto = subject != null ? modelMapper.map(subject, SubjectDto.class) : null;
		return subjectDto;
	}
	
}
