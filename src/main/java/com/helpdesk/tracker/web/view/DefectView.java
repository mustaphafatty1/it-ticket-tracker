package com.helpdesk.tracker.web.view;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.DefectWorkflow;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.model.Defect;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public record DefectView(
        long id,
        String number,
        String title,
        String description,
        Long ticketId,
        String ticketNumber,
        String ticketTitle,
        Priority severity,
        RootCauseCategory rootCause,
        String why1,
        String why2,
        String why3,
        String why4,
        String why5,
        String correctiveAction,
        DefectStatus status,
        Instant detectedAt,
        Instant closedAt,
        List<DefectStatus> allowedTransitions
) {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    public static DefectView from(Defect defect) {
        Long ticketId = null;
        String ticketNumber = null;
        String ticketTitle = null;
        if (defect.getTicket() != null) {
            ticketId = defect.getTicket().getId();
            ticketNumber = defect.getTicket().getNumber();
            ticketTitle = defect.getTicket().getTitle();
        }
        return new DefectView(
                defect.getId(),
                defect.getNumber(),
                defect.getTitle(),
                defect.getDescription(),
                ticketId,
                ticketNumber,
                ticketTitle,
                defect.getSeverity(),
                defect.getRootCause(),
                blankToNull(defect.getWhy1()),
                blankToNull(defect.getWhy2()),
                blankToNull(defect.getWhy3()),
                blankToNull(defect.getWhy4()),
                blankToNull(defect.getWhy5()),
                blankToNull(defect.getCorrectiveAction()),
                defect.getStatus(),
                defect.getDetectedAt(),
                defect.getClosedAt(),
                DefectWorkflow.allowedTargets(defect.getStatus())
        );
    }

    @JsonProperty("whys")
    public List<String> whys() {
        List<String> chain = new ArrayList<>();
        add(chain, why1);
        add(chain, why2);
        add(chain, why3);
        add(chain, why4);
        add(chain, why5);
        return chain;
    }

    @JsonIgnore
    public String detectedLabel() {
        return FORMAT.format(detectedAt);
    }

    @JsonIgnore
    public String closedLabel() {
        return closedAt == null ? "—" : FORMAT.format(closedAt);
    }

    private static void add(List<String> chain, String why) {
        if (why != null && !why.isBlank()) {
            chain.add(why);
        }
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
