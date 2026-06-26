package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ParentRepository;
import com.cdsi.spms.dao.ParentStudentRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.Parent;

@Service
public class ParentServiceImpl implements ParentService {

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private ParentRepository parentRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private ParentStudentRepository parentStudentRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public List<ParentDto> findAll(Pageable pageable) throws Exception {
		List<Parent> parentList = null;
		Page<Parent> parentPageable = parentRepository.findAll(pageable);
		parentList = parentPageable.getContent();
		List<ParentDto> parentListDto = parentList.stream().map(parent -> modelMapper.map(parent, ParentDto.class))
				.collect(Collectors.toList());
		return parentListDto;

	}

	@Override
	public ParentDto findByUsername(long schoolId, String username) throws Exception {
		Parent parent = null;
		parent = parentRepository.findBySchoolIdAndUsername(schoolId, "P" + username);
		ParentDto parentDto = parent != null ? modelMapper.map(parent, ParentDto.class) : null;
		return parentDto;
	}

	@Override
	public ParentDto findByParentId(long parentId) throws Exception {
		Parent parent = null;
		parent = parentRepository.findByParentId(parentId);
		ParentDto parentDto = parent != null ? modelMapper.map(parent, ParentDto.class) : null;
		return parentDto;
	}

	@Override
	public ParentDto save(ParentDto parentDto) throws DataAccessException {
		Parent parent = modelMapper.map(parentDto, Parent.class);
		parent = parentRepository.save(parent);
		ParentDto resultDto = modelMapper.map(parent, ParentDto.class);

		return resultDto;
	}

	@Override
	public FullNameDto getFullNameByParentId(long parentId) {
		FullNameProjection fullName = parentRepository.getFullNameByParentId(parentId);
		FullNameDto fullNameDto = fullName != null ? modelMapper.map(fullName, FullNameDto.class) : null;
		return fullNameDto;
	}

	@Override
	public List<ParentDto> findAllBySchoolId(long schoolId) {
		List<Parent> parents = parentRepository.findBySchoolId(schoolId);
		List<ParentDto> parentDtoList = parents.stream()
				.map(parent -> modelMapper.map(parent, ParentDto.class))
				.collect(Collectors.toList());
		return parentDtoList;
	}



	// Functionality for Parent-Student Relationship
	/*
	 * @Override public ParentStudent assignStudent(long parentId, ) throws
	 * Exception { ParentStudent newParentStudent = null;
	 *
	 * //Student student = studentRepository.findBySchoolIdAndUsername(schoolId,
	 * studentUsername);
	 *
	 * //if (student != null) { newParentStudent = new ParentStudent();
	 * newParentStudent.setSchoolId(student.getSchoolId());
	 * newParentStudent.setStudentId(student.getStudentId());
	 * newParentStudent.setParentId(parentId);
	 *
	 * newParentStudent = parentStudentRepository.save(newParentStudent);
	 *
	 * } else { throw new NotFoundException(null); }
	 *
	 * return newParentStudent; }
	 */

	/*
	 * @Override public List<ParentStudent> findAllParentStudent() {
	 * List<ParentStudent> parentStudentListResponse = null;
	 *
	 * parentStudentListResponse = parentStudentRepository.findAll();
	 *
	 * return parentStudentListResponse; }
	 */

}
