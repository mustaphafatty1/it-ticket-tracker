package com.helpdesk.tracker.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class HelpdeskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void createAppliesThePriorityMatrixAndStartsTheClock() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Site cannot print labels",
                                  "description": "The receiving dock printer is offline and inbound freight is waiting.",
                                  "category": "HARDWARE",
                                  "impact": "MEDIUM",
                                  "urgency": "HIGH",
                                  "requester": "Riley Chen"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.priority").value("P2"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.slaStatus").value("ON_TRACK"))
                .andExpect(jsonPath("$.number").value(org.hamcrest.Matchers.matchesPattern("HD-\\d{4}")))
                .andExpect(jsonPath("$.triageReason").value("Medium impact + high urgency = P2 High. Resolution target: 8 hours."))
                .andReturn();

        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        Instant created = Instant.parse(body.get("createdAt").asText());
        Instant due = Instant.parse(body.get("dueAt").asText());
        assertThat(due).isEqualTo(created.plus(Duration.ofHours(8)));
    }

    @Test
    void assigningANewTicketTriagesIt() throws Exception {
        long id = createTicket("HIGH", "LOW");
        mockMvc.perform(post("/api/tickets/" + id + "/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignee\":\"Alex Rivera\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TRIAGED"))
                .andExpect(jsonPath("$.assignee").value("Alex Rivera"));
    }

    @Test
    void retriageKeepsTheOriginalOpenTime() throws Exception {
        long id = createTicket("MEDIUM", "MEDIUM");
        MvcResult result = mockMvc.perform(post("/api/tickets/" + id + "/triage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"impact\":\"HIGH\",\"urgency\":\"HIGH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("P1"))
                .andReturn();

        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        Instant created = Instant.parse(body.get("createdAt").asText());
        Instant due = Instant.parse(body.get("dueAt").asText());
        assertThat(due).isEqualTo(created.plus(Duration.ofHours(4)));
    }

    @Test
    void illegalStatusChangeIsAConflict() throws Exception {
        long id = createTicket("LOW", "LOW");
        mockMvc.perform(post("/api/tickets/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Cannot move from New to Closed."));
    }

    @Test
    void resolvingAndReopeningClearsTheResolutionTime() throws Exception {
        long id = createTicket("LOW", "MEDIUM");
        mockMvc.perform(post("/api/tickets/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/tickets/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"note\":\"Printed a test page.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty())
                .andExpect(jsonPath("$.slaStatus").value("MET"));
        mockMvc.perform(post("/api/tickets/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.resolvedAt").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void blankTitleIsRejected() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","description":"x","category":"OTHER","impact":"LOW","urgency":"LOW","requester":"Riley Chen"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.title").exists());
    }

    @Test
    void onboardingChecklistReachesCompleteAndCanReopen() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/onboarding/hires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jamie Cole",
                                  "roleTitle": "Implementation Specialist",
                                  "department": "Customer Delivery",
                                  "startDate": "2026-06-15",
                                  "manager": "Morgan Blake"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NOT_STARTED"))
                .andExpect(jsonPath("$.tasks", hasSize(9)))
                .andReturn();
        JsonNode hire = json.readTree(created.getResponse().getContentAsString());
        long hireId = hire.get("id").asLong();
        JsonNode tasks = hire.get("tasks");
        for (JsonNode task : tasks) {
            mockMvc.perform(post("/api/onboarding/hires/" + hireId + "/tasks/" + task.get("id").asLong())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"DONE\"}"))
                    .andExpect(status().isOk());
        }
        mockMvc.perform(get("/api/onboarding/hires/" + hireId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETE"))
                .andExpect(jsonPath("$.percent").value(100));

        long firstTask = tasks.get(0).get("id").asLong();
        mockMvc.perform(post("/api/onboarding/hires/" + hireId + "/tasks/" + firstTask)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void defectCannotCloseWithoutACorrectiveAction() throws Exception {
        long ticketId = createTicket("HIGH", "HIGH");
        MvcResult created = mockMvc.perform(post("/api/defects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Label printer driver rolled back",
                                  "description": "The dock image installed an older driver and printing stopped.",
                                  "ticketId": %d,
                                  "severity": "P2",
                                  "rootCause": "CONFIGURATION",
                                  "why1": "Why did printing stop? The driver was replaced.",
                                  "why2": "Why was it replaced? The image build pinned the old version."
                                }
                                """.formatted(ticketId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketId").value(ticketId))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();
        long defectId = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/defects/" + defectId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Add a corrective action before closing a defect."));

        mockMvc.perform(put("/api/defects/" + defectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Label printer driver rolled back",
                                  "description": "The dock image installed an older driver and printing stopped.",
                                  "ticketId": %d,
                                  "severity": "P2",
                                  "rootCause": "CONFIGURATION",
                                  "why1": "Why did printing stop? The driver was replaced.",
                                  "why2": "Why was it replaced? The image build pinned the old version.",
                                  "correctiveAction": "Pin the current driver in the image and check it on the pilot laptop."
                                }
                                """.formatted(ticketId)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/defects/" + defectId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.closedAt").isNotEmpty());
    }

    @Test
    void metricsAndRulesAreExposed() throws Exception {
        mockMvc.perform(get("/api/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openByPriority.P1").isNumber())
                .andExpect(jsonPath("$.openByPriority.P4").isNumber())
                .andExpect(jsonPath("$.slaCompliancePercent").isNumber())
                .andExpect(jsonPath("$.slaSampleSize", greaterThan(0)))
                .andExpect(jsonPath("$.meanTimeToResolveHours").isNumber())
                .andExpect(jsonPath("$.topRootCauses").isArray())
                .andExpect(jsonPath("$.topRootCauses[0].rootCause").exists());

        mockMvc.perform(get("/api/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priorityMatrix", hasSize(9)))
                .andExpect(jsonPath("$.resolutionTargetsHours.P1").value(4))
                .andExpect(jsonPath("$.atRiskPercent").value(75));
    }

    @Test
    void demoPagesRender() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("SLA compliance")));
        mockMvc.perform(get("/tickets")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("HD-")));
        mockMvc.perform(get("/tickets/new")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Impact")));
        mockMvc.perform(get("/tickets/1")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Warehouse Wi-Fi")));
        mockMvc.perform(get("/onboarding")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Taylor Kim")));
        mockMvc.perform(get("/onboarding/1")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Create the directory account")));
        mockMvc.perform(get("/onboarding/new")).andExpect(status().isOk());
        mockMvc.perform(get("/quality")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("QC-")));
        mockMvc.perform(get("/quality/1")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Why did payroll time out")));
        mockMvc.perform(get("/quality/new")).andExpect(status().isOk());
        mockMvc.perform(get("/rules")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("75")));
        mockMvc.perform(get("/tickets/99999")).andExpect(status().isNotFound());
    }

    private long createTicket(String impact, String urgency) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Demo ticket",
                                  "description": "Created by the API test to exercise workflow.",
                                  "category": "OTHER",
                                  "impact": "%s",
                                  "urgency": "%s",
                                  "requester": "Riley Chen"
                                }
                                """.formatted(impact, urgency)))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
