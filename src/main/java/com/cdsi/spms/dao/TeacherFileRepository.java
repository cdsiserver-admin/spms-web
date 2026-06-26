package com.cdsi.spms.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import com.cdsi.spms.model.TeacherFile;

@RepositoryRestResource(exported = false)
public interface TeacherFileRepository extends JpaRepository<TeacherFile, Long> {

	TeacherFile findByFilename(String filename);
	TeacherFile findByTeacherfileId(long teacherfileId);
    List<TeacherFile> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
    long countByTeacherId(long teacherId);
    
    @Query(nativeQuery =true,value = "SELECT * FROM teacherfile as e WHERE e.teacherfileId IN (:teacherfileIds)")   // 3. Spring JPA In cause using native query
    List<TeacherFile> findAllByTeacherFileIds(List<Long> teacherfileIds);
	
}
