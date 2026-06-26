package com.cdsi.spms.util;

import java.util.List;

import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.TeacherDto;

public class SchoolUtil {

	/**
	 * Checks if the fetched student via user name or LRN Id is the same as the student input.
	 * @param studentMatched - the fetched student via user name or LRN id
	 * @param studentInput - the student input data
	 * @return boolean
	 */
	public static boolean isFetchedStudentForUpdate (StudentDto studentMatched, StudentDto studentInput) {
		return studentInput.getStudentId() != 0 
				&& studentInput.getStudentId() == studentMatched.getStudentId();
	}
	
	/**
	 * Checks if the fetched teacher via user name is the same as the teacher input.
	 * @param teacherMatched - the fetched teacher via user name
	 * @param teacherInput - the teacher input data
	 * @return boolean
	 */
	public static boolean isFetchedTeacherForUpdate (TeacherDto teacherMatched, TeacherDto teacherInput) {
		return teacherInput.getTeacherId() != 0 
				&& teacherInput.getTeacherId() == teacherMatched.getTeacherId();
	}
	
	/**
	 * Returns the icon label for a given subject or section.
	 * @param iconType
	 * @param nameValue
	 * @return String - the iconLabel
	 */
	public static String getIconLabel(String iconType, String nameValue) {
		
		String iconLabel = "";
		
		if (iconType.equalsIgnoreCase("section")) {
			return (iconLabel + "G" + nameValue);
		} 
		
		if (iconType.equalsIgnoreCase("subject") || iconType.equalsIgnoreCase("student") || iconType.equalsIgnoreCase("teacher")) {
			return (iconLabel + nameValue.charAt(0));
		}
		
		return iconLabel;
	}
	
	/**
	 * Returns the path of the profile image.
	 * @param schoolId
	 * @param actorType
	 * @param actorId
	 * @return String - the imagePath
	 */
	public static String getProfileImage(String rootLocation, Long schoolId, String actorType, Long actorId) {
		
		String imagePath = rootLocation + "/" + schoolId + "/" + actorType + "/" + actorId + ".jpg";
		
		return imagePath;
		
	}
	
}
