package com.cdsi.spms.spmsweb.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.assertj.core.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.service.StudentExamService;
import com.cdsi.spms.service.StudentService;

@SpringBootTest
public class StudentExamTest {

	@Autowired
	private StudentExamService studentExamService;
	
	@Autowired private StudentService studentService;
	
	@Test
	public void testGetStudentExamSummary() {
		List<Long> studentIds = new ArrayList<Long>();
		studentIds.add(1L);
		studentIds.add(2L);
		
		List<StudentEHPSummaryDto> summaryProjection = 
				studentExamService.getStudentExamSummary(1L, studentIds);
		
		assertTrue( summaryProjection.size() > 0 );
	}
	

//	@Test
//	public void testStudentPagination() {
//		Pageable pageable = PageRequest.of(0,5);
//		Page<StudentDto> studentDtoPage = studentService.findByName("", pageable);
//		List<StudentDto> studentDtoList = studentDtoPage.getContent();
//		assertTrue( studentDtoList.size() > 0 );
//	}
	
}
