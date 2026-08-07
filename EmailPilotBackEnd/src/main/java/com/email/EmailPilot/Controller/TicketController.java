package com.email.EmailPilot.Controller;

import com.email.EmailPilot.model.SupportTicket;
import com.email.EmailPilot.Repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allows access across cross-origin contexts during local development
public class TicketController {

    private final TicketRepository ticketRepository;

    @GetMapping("/queue")
    public List<SupportTicket> fetchActivePriorityQueue() {
        return ticketRepository.getPriorityQueue();
    }

    @GetMapping("/stats")
    public Map<String, Object> fetchDashboardAggregations() {
        Map<String, Object> metricsMap = new HashMap<>();
        metricsMap.put("pending", ticketRepository.countByIsResolvedFalse());
        metricsMap.put("resolved", ticketRepository.countByIsResolvedTrue());
        metricsMap.put("totalReceived24h", ticketRepository.count());
        return metricsMap;
    }

    @PostMapping("/{id}/resolve")
    public SupportTicket commitTicketResolutionState(@PathVariable Long id, @RequestBody Map<String, String> bodyPayload) {
        SupportTicket targetRecord = ticketRepository.findById(id).orElseThrow();
        targetRecord.setAiGeneratedDraft(bodyPayload.get("finalReply"));
        targetRecord.setResolved(true);
        return ticketRepository.save(targetRecord);
    }
}