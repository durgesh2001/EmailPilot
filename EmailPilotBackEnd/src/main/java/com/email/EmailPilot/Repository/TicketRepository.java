package com.email.EmailPilot.Repository;

import com.email.EmailPilot.model.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TicketRepository extends JpaRepository<SupportTicket, Long> {

    @Query("SELECT t FROM SupportTicket t WHERE t.isResolved = false ORDER BY CASE WHEN t.priorityTier = 'URGENT' THEN 0 ELSE 1 END ASC, t.receivedAt ASC")
    List<SupportTicket> getPriorityQueue();

    long countByIsResolvedFalse();
    long countByIsResolvedTrue();
}
