package com.cdsi.spms.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.SchoolYearRepository;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.dto.SchoolYearDto;
import com.cdsi.spms.model.SchoolYear;

@Service
public class SchoolYearServiceImpl implements SchoolYearService {

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	SchoolYearRepository schoolYearRepository;

	@Override
	public List<SchoolYearDto> findAll(Pageable pageable) throws Exception {
		List<SchoolYear> schoolYearList = null;
		Page<SchoolYear> schoolYearPageable = schoolYearRepository.findAll(pageable);
		schoolYearList = schoolYearPageable.getContent();
		List<SchoolYearDto> schoolYearListDto = schoolYearList.stream().map(schoolYear -> modelMapper.map(schoolYear, SchoolYearDto.class))
				.collect(Collectors.toList());
		return schoolYearListDto;
	}

	@Override
	public SchoolYearDto save(SchoolYearDto schoolYearDto) throws Exception {
		SchoolYear schoolYear = modelMapper.map(schoolYearDto, SchoolYear.class);
		schoolYear = schoolYearRepository.save(schoolYear);
		SchoolYearDto resultDto = modelMapper.map(schoolYear, SchoolYearDto.class);
		return resultDto;
	}

	@Override
	public SchoolYearDto findById(long schoolYearId) throws Exception {
		SchoolYear schoolYear = null;
		schoolYear = schoolYearRepository.findBySchoolYearId(schoolYearId);
		SchoolYearDto schoolYearDto = schoolYear != null ? modelMapper.map(schoolYear, SchoolYearDto.class) : null;
		return schoolYearDto;
	}

	@Override
	public SchoolYearDto findByStatusAndSchoolId(String status, long schoolId) {
		Optional<SchoolYear> schoolYear = schoolYearRepository.findByStatusAndSchoolId(status, schoolId);
		SchoolYearDto schoolYearDto = schoolYear.isPresent() ? modelMapper.map(schoolYear.get(), SchoolYearDto.class) : null;
		return schoolYearDto;
	}

}
