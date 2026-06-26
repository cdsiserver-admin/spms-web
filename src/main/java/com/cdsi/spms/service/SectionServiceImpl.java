package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.SectionRepository;
import com.cdsi.spms.dao.TeacherRepository;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.model.Section;
import com.cdsi.spms.model.Teacher;

@Service
public class SectionServiceImpl implements SectionService {

	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
		modelMapper.typeMap(Section.class, SectionDto.class)
			.addMapping(src -> src.getAdviser().getTeacherId(), SectionDto::setTeacherId);
	}
	
	private SectionRepository sectionRepository;
	private TeacherRepository teacherRepository;
	
	@Autowired
	public void setSectionRepository(SectionRepository sectionRepository,
			TeacherRepository teacherRepository) {
		this.sectionRepository = sectionRepository;
		this.teacherRepository = teacherRepository;
	}
	
	@Override
	public SectionDto save(SectionDto sectionDto) {
		Section section = modelMapper.map(sectionDto, Section.class);
		Teacher adviser = teacherRepository.findById(sectionDto.getTeacherId()).get();
		section.setAdviser(adviser);
		Section result = sectionRepository.save(section);
		SectionDto resultDto = modelMapper.map(result, SectionDto.class);
		return resultDto;
	}

	@Override
	public List<SectionDto> findAllBySchoolId(Long schoolId) {
		List<Section> exams = sectionRepository.findAllBySchoolId(schoolId);
		List<SectionDto> result = exams.stream()
				.map(item -> modelMapper.map(item, SectionDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public SectionDto findBySectionId(Long sectionId) {
		Section section = null;
		section = sectionRepository.findBySectionId(sectionId);
		SectionDto sectionDto = section != null ? modelMapper.map(section, SectionDto.class) : null;
		return sectionDto;
	}

	@Override
	public String getSectionNameBySectionId(long sectionId) {
		return sectionRepository.getSectionNameBySectionId(sectionId);
	}

	@Override
	public List<SectionDto> findBySectionIdIn(List<Long> sectionIdList) {
		List<Section> sections = sectionRepository.findBySectionIdIn(sectionIdList);
		List<SectionDto> result = sections.stream()
				.map(item -> modelMapper.map(item, SectionDto.class))
				.collect(Collectors.toList());
		return result;
	}
}
