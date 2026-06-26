package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.SectionRepository;
import com.cdsi.spms.dao.SubjectRepository;
import com.cdsi.spms.dao.TeacherRepository;
import com.cdsi.spms.dao.TeacherSubjectRepository;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.dto.TeacherSubjectDto;
import com.cdsi.spms.model.TeacherSubject;

import javassist.NotFoundException;

@Service
public class TeacherSubjectServiceImpl implements TeacherSubjectService {

	private ModelMapper modelMapper;
	
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}
	
	@Autowired private TeacherSubjectRepository teacherSubjectRepository;
	@Autowired private TeacherRepository teacherRepository;
	@Autowired private SubjectRepository subjectRepository;
	@Autowired private SectionRepository sectionRepository;
	
	@Override
	public TeacherSubjectDto save(TeacherSubjectDto teacherSubjectDto) {
		TeacherSubject teacherSubject = modelMapper.map(teacherSubjectDto, TeacherSubject.class);
		TeacherSubject result = teacherSubjectRepository.save(teacherSubject);
		TeacherSubjectDto resultDto = modelMapper.map(result, TeacherSubjectDto.class);
		return resultDto;
	}
	
	@Override
	public TeacherSubjectDto findBySectionIdAndTeacherSubjectId(long sectionId, long teacherSubjectId) {
		TeacherSubject teacherSubject = this.teacherSubjectRepository.findBySectionIdAndTeacherSubjectId(sectionId, teacherSubjectId);
		TeacherSubjectDto resultDto = modelMapper.map(teacherSubject, TeacherSubjectDto.class);
		return resultDto;
	}

	@Override
	public List<TeacherSubjectDto> findBySectionId(long sectionId) throws NotFoundException {
		List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findBySectionId(sectionId);
		List<TeacherSubjectDto> result = teacherSubjects.stream()
				.map(item -> modelMapper.map(item, TeacherSubjectDto.class))
				.collect(Collectors.toList());
		for (TeacherSubjectDto dto : result) {
			dto.setSectionDto(sectionRepository.findById(dto.getSectionId())
					.map(ent -> modelMapper.map(ent, SectionDto.class))
					.orElseGet(SectionDto::new)
					);
			dto.setTeacherDto(teacherRepository.findById(dto.getTeacherId())
					.map(ent -> modelMapper.map(ent, TeacherDto.class))
					.orElseGet(TeacherDto::new)
					);
			dto.setSubjectDto(subjectRepository.findById(dto.getSubjectId())
					.map(ent -> modelMapper.map(ent, SubjectDto.class))
					.orElseGet(SubjectDto::new)
					);
		}
		return result;
	}

	@Override
	public List<TeacherSubjectDto> findByTeacherId(long teacherId) throws NotFoundException {
		List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findByTeacherId(teacherId);
		List<TeacherSubjectDto> result = teacherSubjects.stream()
				.map(item -> modelMapper.map(item, TeacherSubjectDto.class))
				.collect(Collectors.toList());
		return result;
	}
	
	@Override
	public List<TeacherSubjectDto> findBySubjectId(long subjectId) throws NotFoundException {
		List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findBySubjectId(subjectId);
		List<TeacherSubjectDto> result = teacherSubjects.stream()
				.map(item -> modelMapper.map(item, TeacherSubjectDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public TeacherSubjectDto findBySubjectIdAndSectionId(long subjectId, long sectionId) throws NotFoundException {
		TeacherSubject teacherSubject = teacherSubjectRepository.findBySubjectIdAndSectionId(subjectId, sectionId);
		TeacherSubjectDto teacherSubjectDto = teacherSubject != null ? modelMapper.map(teacherSubject, TeacherSubjectDto.class) : null;
		return teacherSubjectDto;
	}

	@Override
	public List<TeacherSubjectDto> saveAll(List<TeacherSubjectDto> teacherSubjects) {
	    List<TeacherSubject> ts = teacherSubjectRepository.saveAll(mapDtoToEntity(teacherSubjects));
	    return mapEntityToDto(ts);
	}

	@Override
	public List<Long> getSectionIdsByTeacherId(long teacherId) {
		return teacherSubjectRepository.getSectionIdsByTeacherId(teacherId);
	}

	private List<TeacherSubjectDto> mapEntityToDto(List<TeacherSubject> ts) {
        return ts.stream()
                .map(ent -> modelMapper.map(ent, TeacherSubjectDto.class))
                .collect(Collectors.toList());
    }

    private List<TeacherSubject> mapDtoToEntity(List<TeacherSubjectDto> teacherSubjects) {
        return teacherSubjects.stream()
                .map(dto -> modelMapper.map(dto, TeacherSubject.class))
                .collect(Collectors.toList());
    }


}
