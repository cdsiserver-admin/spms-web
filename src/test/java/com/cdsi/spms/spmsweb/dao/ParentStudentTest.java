package com.cdsi.spms.spmsweb.dao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;

import com.cdsi.spms.dao.ParentRepository;
import com.cdsi.spms.dao.ParentStudentRepository;
import com.cdsi.spms.dao.StudentRepository;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.model.Parent;
import com.cdsi.spms.model.Student;

@SpringBootTest
public class ParentStudentTest {

	@Autowired
	private ParentStudentRepository parentStudentRepository;
	
	@Autowired ParentRepository parentRepository;
	
	@Autowired StudentRepository studentRepository;
	
	@Test
	public void testGetChildrenStudentIdByParentId() {
		List<Long> studentIds = parentStudentRepository.getChildrenStudentIdByParentId(1L);
		
		assertTrue(studentIds.size() > 0);
	}
	
//	@Test
//	public void testPaginationStudent() {
//		Pageable pageable = PageRequest.of(0, 2);
//		
//		Page<Student> studentPage = studentRepository.findByName("stud", pageable);
//		
//		System.out.println("Total Pages: "+studentPage.getTotalPages());
//		System.out.println("Total No. of results: "+studentPage.getNumberOfElements());
//		System.out.println("Has prev? "+ studentPage.hasPrevious());
//		System.out.println("Has next? "+ studentPage.hasNext());
//		
//		System.out.println("Current page: "+ studentPage.getNumber());
//		
//		assertTrue(studentPage.getSize() > 0);
//	}
	
	
}
