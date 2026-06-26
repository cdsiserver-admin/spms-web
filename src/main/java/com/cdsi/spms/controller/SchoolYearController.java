package com.cdsi.spms.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.cdsi.spms.dao.SchoolYearRepository;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.SchoolYear;

import javassist.NotFoundException;

@Controller
public class SchoolYearController {

	@Autowired private SchoolYearRepository schoolYearRepository;

	@PostMapping("/admin/schoolyear/activate/{schoolYearId}")
	public ResponseEntity<SchoolYear> findAllSchoolYearList(@PathVariable long schoolYearId,
	        HttpSession session){
	    Actor admin = (Actor) session.getAttribute("actorObj");
	    long schoolId = admin.getSchoolId();
		SchoolYear schoolYear;
        try {
            schoolYear = schoolYearRepository.findBySchoolYearId(schoolYearId);
            if (schoolYear != null) {
                schoolYearRepository.deactivateAllBySchoolId(schoolId);
                schoolYear.setStatus("ACTIVE");
                schoolYearRepository.save(schoolYear);
                admin.setActiveSchoolYearId(schoolYearId);
                return ResponseEntity.ok(schoolYear);
            }
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
		return ResponseEntity.notFound().build();
	}

}
