package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.Message;

@RepositoryRestResource(exported = false)
public interface MessageRepository extends JpaRepository<Message, Long> {

	List<Message> findAllByMessageThreadMessageThreadIdOrderByMsgDateTimeDesc(long messageThreadId);
}
