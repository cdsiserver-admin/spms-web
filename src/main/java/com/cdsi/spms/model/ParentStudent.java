package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ParentStudent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long parentStudentId;
	private Long schoolId;
	private Long parentId;
	private Long studentId;
	
	public Long getParentStudentId() {
		return parentStudentId;
	}
	public void setParentStudentId(Long parentStudentId) {
		this.parentStudentId = parentStudentId;
	}
	public Long getSchoolId() {
		return schoolId;
	}
	public void setSchoolId(Long schoolId) {
		this.schoolId = schoolId;
	}
	public Long getParentId() {
		return parentId;
	}
	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}
	public Long getStudentId() {
		return studentId;
	}
	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}
	
}
