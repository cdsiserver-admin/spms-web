package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.SectionSubjectRepository;
import com.cdsi.spms.dto.SectionSubjectDto;
import com.cdsi.spms.model.SectionSubject;

@Service
public class SectionSubjectServiceImpl implements SectionSubjectService {

	private ModelMapper modelMapper;
	@Autowired
	public void setModelMapper(ModelMapper modelMapper) {
		this.modelMapper = modelMapper;
	}

	private SectionSubjectRepository sectionSubjectRepository;
	@Autowired
	public void setSectionServiceRepository(SectionSubjectRepository repo) {
		this.sectionSubjectRepository = repo;
	}
	
	@Override
	public SectionSubjectDto save(SectionSubjectDto sectionSubjectDto) {
		SectionSubject entity = modelMapper.map(sectionSubjectDto, SectionSubject.class);
		SectionSubject result = this.sectionSubjectRepository.save(entity);
		SectionSubjectDto dto = modelMapper.map(result, SectionSubjectDto.class);
		return dto;
	}

	@Override
	public List<SectionSubjectDto> findBySectionId(long sectionId) {
		List<SectionSubject> entities = this.sectionSubjectRepository.findAllBySectionId(sectionId);
		List<SectionSubjectDto> result = entities.stream()
				.map(item -> modelMapper.map(item, SectionSubjectDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<SectionSubjectDto> findBySubjectId(long subjectId) {
		List<SectionSubject> entities = this.sectionSubjectRepository.findAllBySubjectId(subjectId);
		List<SectionSubjectDto> result = entities.stream()
				.map(item -> modelMapper.map(item, SectionSubjectDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<SectionSubjectDto> findBySectionIdAndSubjectId(long sectionId, long subjectId) {
		List<SectionSubject> entities = this.sectionSubjectRepository.findBySectionIdAndSubjectId(sectionId, subjectId);
		List<SectionSubjectDto> result = entities.stream()
				.map(item -> modelMapper.map(item, SectionSubjectDto.class))
				.collect(Collectors.toList());
		return result;
	}

}
