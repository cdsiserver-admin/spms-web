package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ParentStudentRepository;
import com.cdsi.spms.dto.ParentStudentDto;
import com.cdsi.spms.model.ParentStudent;

@Service
public class ParentStudentServiceImpl implements ParentStudentService {

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private ParentStudentRepository parentStudentRepo;

	@Override
	public List<ParentStudentDto> findAll(Pageable pageable) throws Exception {
		Page<ParentStudent> parentStudentPageable = parentStudentRepo.findAll(pageable);
		List<ParentStudent> parentStudentList = parentStudentPageable.getContent();
		List<ParentStudentDto> parentStudentListDto = parentStudentList.stream()
				.map(parentStudent -> modelMapper.map(parentStudent, ParentStudentDto.class))
				.collect(Collectors.toList());
		return parentStudentListDto;
	}

	@Override
	public ParentStudentDto save(ParentStudentDto parentStudentDto) throws Exception {
		ParentStudent parentStudent = modelMapper.map(parentStudentDto, ParentStudent.class);
		parentStudent = parentStudentRepo.save(parentStudent);
		
		ParentStudentDto resultDto = modelMapper.map(parentStudent, ParentStudentDto.class);
		return resultDto;
	}

	@Override
	public List<ParentStudentDto> findByParentId(long parentId) throws Exception {
		List<ParentStudent> parentStudentList = parentStudentRepo.findByParentId(parentId);
		List<ParentStudentDto> parentStudentListDto = parentStudentList.stream()
				.map(parentStudent -> modelMapper.map(parentStudent, ParentStudentDto.class))
				.collect(Collectors.toList());
		return parentStudentListDto;
	}
	
	@Override
	public List<Long> getChildrenStudentIdByParentId(long parentId){
		return parentStudentRepo.getChildrenStudentIdByParentId(parentId);
	}

	@Override
	public List<ParentStudentDto> findAllBySchoolIdAndStudentId(long schoolId, long studentId) {
	    List<ParentStudent> parentStudentList = parentStudentRepo.findAllBySchoolIdAndStudentId(schoolId, studentId);
	    List<ParentStudentDto> parentStudentDtoList = parentStudentList.stream()
	            .map(parentStudent -> modelMapper.map(parentStudent, ParentStudentDto.class))
                .collect(Collectors.toList());
        return parentStudentDtoList;
	}
}
