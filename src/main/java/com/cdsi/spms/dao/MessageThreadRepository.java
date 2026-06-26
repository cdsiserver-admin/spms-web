package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.MessageThread;

@RepositoryRestResource(exported = false)
public interface MessageThreadRepository extends JpaRepository<MessageThread, Long> {

	List<MessageThread> findAllByMessageThreadIdInOrderByLastUpdatedDesc(List<Long> messageThreadIdList);
	MessageThread findByMessageThreadId(long messageThreadId);
}
