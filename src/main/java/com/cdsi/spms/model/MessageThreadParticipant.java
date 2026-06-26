package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class MessageThreadParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long participantId;
    private String actorId;
    private String actorType;
    private boolean readStatus;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "messageThreadId")
    private MessageThread messageThread;

}
