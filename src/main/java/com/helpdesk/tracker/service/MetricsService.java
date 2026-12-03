package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.HireStatus;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.domain.SlaMetrics;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.SlaStatus;
import com.helpdesk.tracker.model.Defect;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.repo.DefectRepository;
import com.helpdesk.tracker.repo.NewHireRepository;
import com.helpdesk.tracker.repo.TicketRepository;
import com.helpdesk.tracker.service.MetricsSnapshot.RootCauseTotal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MetricsService {

    private final TicketRepository tickets;
    private final DefectRepository defects;
    private final NewHireRepository hires;
    private final Clock clock;

    public MetricsService(TicketRepository tickets, DefectRepository defects, NewHireRepository hires, Clock clock) {
        this.tickets = tickets;
        this.defects = defects;
        this.hires = hires;
        this.clock = clock;
    }

    public MetricsSnapshot snapshot() {
        Instant now = clock.instant();
        Map<Priority, Long> openByPriority = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            openByPriority.put(priority, 0L);
        }

        long open = 0;
        long atRisk = 0;
        long breached = 0;
        long met = 0;
        long sample = 0;
        long resolveMillis = 0;
        long resolvedCount = 0;

        for (Ticket ticket : tickets.findAll()) {
            SlaStatus sla = SlaPolicy.evaluate(ticket.getCreatedAt(), ticket.getDueAt(), ticket.getResolvedAt(), now);
            if (ticket.getStatus().isOpen()) {
                open++;
                openByPriority.merge(ticket.getPriority(), 1L, Long::sum);
                if (sla == SlaStatus.AT_RISK) {
                    atRisk++;
                }
                if (sla == SlaStatus.BREACHED) {
                    breached++;
                }
            }
            if (SlaMetrics.inSample(ticket.getStatus(), sla)) {
                sample++;
                if (sla == SlaStatus.MET) {
                    met++;
                }
            }
            if (ticket.getResolvedAt() != null) {
                resolvedCount++;
                resolveMillis += Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()).toMillis();
            }
        }

        List<Defect> allDefects = defects.findAll();
        long openDefects = allDefects.stream().filter(defect -> defect.getStatus() != DefectStatus.CLOSED).count();
        List<RootCauseTotal> causes = allDefects.stream()
                .collect(Collectors.groupingBy(Defect::getRootCause, Collectors.counting()))
                .entrySet().stream()
                .sorted(Comparator.<Map.Entry<RootCauseCategory, Long>>comparingLong(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(entry -> entry.getKey().name()))
                .map(entry -> new RootCauseTotal(entry.getKey(), entry.getValue()))
                .toList();

        long hiresInProgress = hires.findAll().stream()
                .filter(hire -> hire.getStatus() == HireStatus.IN_PROGRESS)
                .count();

        return new MetricsSnapshot(
                openByPriority,
                open,
                atRisk,
                breached,
                SlaMetrics.compliancePercent(met, sample),
                sample,
                met,
                SlaMetrics.meanHours(resolveMillis, resolvedCount),
                resolvedCount,
                causes,
                openDefects,
                hiresInProgress
        );
    }
}
