package com.cdsi.spms.spmsweb.dao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.cdsi.spms.dao.StudentExamRepository;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.StudentExam;
import com.cdsi.spms.util.DateUtil;

@SpringBootTest
public class StudentExamTest {
	
	@Autowired
	StudentExamRepository repo;

//	@Test
//	void testFindAllByStudentId() {
//		// fail();
//		assertTrue(repo != null);
//		List<StudentExam> se = repo.findAllByStudentId(1);
//		se.forEach(System.out::println);
//		assertTrue(se.size() > 0);
//		List<Object[]> sed = repo.selectAllByStudentId(1);
//		assertTrue(sed.size() > 0);
//	}
	
	@Test
	void testGetStudentExamEventsByStudentId() {
		List<Long> studentIds = new ArrayList<>();
		studentIds.add(1L);
		List<EventDateProjection> events = repo.getStudentExamEventsForStudentParentRole(2L, studentIds,
				DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));
		
		assertTrue( events.size() > 0 );
	}
	
	@Test
	public void testGetStudentHomeworkEventsBySectionId() {
		List<Long> studentIds = new ArrayList<>();
		studentIds.add(1L);
		List<EventDateProjection> events = repo.getStudentExamEventsForTeacherRole(2L, studentIds,
				DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));
		
		assertTrue( events.size() > 0 );
	}
}
