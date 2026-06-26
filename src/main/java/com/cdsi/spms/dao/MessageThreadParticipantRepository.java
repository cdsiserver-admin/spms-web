package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.MessageThreadParticipant;

@RepositoryRestResource(exported = false)
public interface MessageThreadParticipantRepository extends JpaRepository<MessageThreadParticipant, Long> {

	List<MessageThreadParticipant> findAllByMessageThreadMessageThreadId(long messagThreadId);
    List<MessageThreadParticipant> findAllByActorId(String actorId);
    MessageThreadParticipant findByMessageThreadMessageThreadIdAndActorId(long messageThreadId, String actorId);
    List<MessageThreadParticipant> findAllByMessageThreadMessageThreadIdAndActorIdNot(long messageThreadId, String actorId);
}
