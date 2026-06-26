package com.cdsi.spms.spmsweb.dao;

import com.cdsi.spms.dao.EventRepository;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.util.DateUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class EventTest {

    @Autowired private EventRepository eventRepository;

    @Test
    public void testGetSectionWideEvents(){
        List<Long> sectionIds = new ArrayList<>();
        sectionIds.add(1L);
        sectionIds.add(2L);
        List<EventDateProjection> eventDates = eventRepository.getSectionWideEvents(1L, 2L,
                sectionIds, DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));

        assertTrue( eventDates.size() > 0);
    }

    @Test
    public void testGetSchoolWideEvents(){
        List<EventDateProjection> eventDates = eventRepository.getSchoolWideEvents(1L, 2L,
                DateUtil.getCurrentDateMinusMonths(6), DateUtil.getCurrentDatePlusMonths(6));

        assertTrue( eventDates.size() > 0);
    }
}
