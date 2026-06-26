package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.StudentAnswerDto;
import com.cdsi.spms.model.StudentAnswer;

import javassist.NotFoundException;

public interface StudentAnswerService {

	List<StudentAnswerDto> saveAll(List<StudentAnswerDto> studentAnswerList);
	StudentAnswerDto findByQuestionnaireIdAndStudentId(long questionId, long studentId);
	public void deleteStudentAnswerByStudent(long sectionId, long examId, long schoolYearId, long studentId);
	public void deleteStudentAnswerBySection(long sectionId, long examId, long schoolYearId);
}
