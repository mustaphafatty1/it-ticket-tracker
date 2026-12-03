package com.helpdesk.tracker.config;

import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.DemoDirectory;
import com.helpdesk.tracker.domain.HireStatus;
import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.OnboardingTemplate;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RecordNumbers;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.TaskStatus;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.TriageMatrix;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.model.Defect;
import com.helpdesk.tracker.model.NewHire;
import com.helpdesk.tracker.model.OnboardingTask;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.repo.DefectRepository;
import com.helpdesk.tracker.repo.NewHireRepository;
import com.helpdesk.tracker.repo.TicketRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads a fictional Northwind Field Services desk so the app is useful the moment it starts.
 * Times are relative to startup, so breach and at-risk examples stay meaningful on every run.
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final TicketRepository tickets;
    private final NewHireRepository hires;
    private final DefectRepository defects;
    private final Clock clock;

    public DemoDataSeeder(TicketRepository tickets, NewHireRepository hires, DefectRepository defects, Clock clock) {
        this.tickets = tickets;
        this.hires = hires;
        this.defects = defects;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (tickets.count() > 0) {
            return;
        }
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);

        Ticket wifi = ticket(now, "Warehouse Wi-Fi is down",
                "The handheld scanners in aisle 4 cannot reach the network. Receiving has stopped scanning inbound freight.",
                TicketCategory.NETWORK, Impact.HIGH, Urgency.HIGH,
                "Riley Chen", "Alex Rivera", TicketStatus.IN_PROGRESS,
                Duration.ofHours(5), null, null,
                "Replacing the aisle 4 power injector.");
        Ticket vpn = ticket(now, "VPN gateway failed over",
                "Remote staff lost the VPN for twenty minutes during the morning failover. Access is back, and the ticket records the outage.",
                TicketCategory.NETWORK, Impact.HIGH, Urgency.HIGH,
                "Avery Brooks", "Jordan Lee", TicketStatus.RESOLVED,
                Duration.ofHours(3), Duration.ofMinutes(90), null, null);
        Ticket mailbox = ticket(now, "Shared mailbox is not updating",
                "The billing shared mailbox stopped receiving new mail after last night's client update. The team is working from a personal folder as a workaround.",
                TicketCategory.SOFTWARE, Impact.HIGH, Urgency.MEDIUM,
                "Morgan Blake", "Sam Patel", TicketStatus.IN_PROGRESS,
                Duration.ofMinutes(390), null, null, null);
        ticket(now, "Request a monitor for finance",
                "One finance analyst needs a second monitor before month-end close. The current laptop screen is the only display.",
                TicketCategory.HARDWARE, Impact.LOW, Urgency.LOW,
                "Casey Walsh", null, TicketStatus.NEW,
                Duration.ofHours(5), null, null, null);
        Ticket password = ticket(now, "Account locked after a password change",
                "The requester changed a password and is now locked out of the service desk tool. Other systems still work.",
                TicketCategory.ACCOUNT, Impact.MEDIUM, Urgency.HIGH,
                "Drew Patel", "Jordan Lee", TicketStatus.TRIAGED,
                Duration.ofHours(2), null, null, null);
        Ticket dock = ticket(now, "Laptop dock is not charging",
                "A field laptop docks but does not charge. The analyst can work on battery for about two hours.",
                TicketCategory.HARDWARE, Impact.MEDIUM, Urgency.MEDIUM,
                "Quinn Harper", "Alex Rivera", TicketStatus.RESOLVED,
                Duration.ofHours(30), Duration.ofHours(20), null, null);
        Ticket badge = ticket(now, "Side-door badge reader rejects valid badges",
                "Badges that work at the main entrance fail at the side door. Staff are using the main door until facilities confirms the reader model.",
                TicketCategory.ACCESS, Impact.HIGH, Urgency.LOW,
                "Skyler Nguyen", "Sam Patel", TicketStatus.WAITING,
                Duration.ofHours(10), null, null,
                "Waiting on facilities to confirm the reader model.");
        Ticket payroll = ticket(now, "Payroll run timed out",
                "The morning payroll calculation stopped responding. Payroll reran it after the timeout and finished late.",
                TicketCategory.SOFTWARE, Impact.HIGH, Urgency.HIGH,
                "Morgan Blake", "Jordan Lee", TicketStatus.RESOLVED,
                Duration.ofHours(10), Duration.ofHours(6), null, null);
        ticket(now, "Adobe license for a new designer",
                "A contractor starting this week needs the standard design-tool license. There is a spare seat, but it has not been assigned.",
                TicketCategory.SOFTWARE, Impact.LOW, Urgency.MEDIUM,
                "Parker Ellis", "Alex Rivera", TicketStatus.IN_PROGRESS,
                Duration.ofDays(2), null, null, null);
        Ticket quarantine = ticket(now, "Release a message from quarantine",
                "A vendor invoice was quarantined. Accounts payable can see the notice but cannot release the message.",
                TicketCategory.ACCOUNT, Impact.LOW, Urgency.HIGH,
                "Avery Brooks", "Sam Patel", TicketStatus.IN_PROGRESS,
                Duration.ofHours(20), null, null, null);
        ticket(now, "Printer jam on floor 2",
                "The floor 2 printer jammed during a badge print. It was cleared, a roller was replaced, and the requester confirmed a test page.",
                TicketCategory.HARDWARE, Impact.LOW, Urgency.LOW,
                "Casey Walsh", "Alex Rivera", TicketStatus.CLOSED,
                Duration.ofDays(4), Duration.ofHours(6), Duration.ofHours(7), null);
        ticket(now, "Guest Wi-Fi password for a visitor",
                "A visitor this afternoon needs the guest network password for a conference room laptop.",
                TicketCategory.NETWORK, Impact.LOW, Urgency.MEDIUM,
                "Drew Patel", null, TicketStatus.NEW,
                Duration.ofHours(1), null, null, null);

        hire(today.plusDays(5), "Taylor Kim", "Implementation Specialist", "Customer Delivery", "Morgan Blake", 6);
        hire(today.minusDays(1), "Quinn Adams", "Support Analyst", "IT Help Desk", "Alex Rivera", 2);
        hire(today.minusDays(14), "Reese Morgan", "QC Analyst", "Quality", "Jordan Lee", OnboardingTemplate.ITEMS.size());

        defect(now, "Payroll timeout during the morning run",
                "The payroll calculation stopped answering and had to be rerun.",
                payroll, Priority.P1, RootCauseCategory.PROCESS, DefectStatus.CLOSED,
                "Why did payroll time out? The application stopped answering during the morning run.",
                "Why did it stop answering? The database connection pool was exhausted.",
                "Why was the pool exhausted? One report held connections for the whole run.",
                "Why did the report hold them? The query scanned the full table.",
                "Why was that query still in the release? The checklist has no explain-plan step.",
                "Add the pay-period index and add an explain-plan step to the release checklist.",
                Duration.ofHours(9), Duration.ofHours(1));
        defect(now, "Warehouse access point stayed down",
                "Scanners lost the network because one access point did not reconnect.",
                wifi, Priority.P1, RootCauseCategory.HARDWARE, DefectStatus.OPEN,
                "Why is the warehouse offline? The access point on aisle 4 is down.",
                "Why is it down? It rebooted and did not reconnect.",
                "Why did it not reconnect? Its power injector failed.",
                "Why did the injector fail? It is past the replacement date.",
                "Why was it still in service? The hardware lifecycle list is not reviewed.",
                "Replace the injector and review the lifecycle list every month.",
                Duration.ofHours(4), null);
        defect(now, "Mailbox client stopped syncing",
                "The billing mailbox client update left the shared mailbox idle.",
                mailbox, Priority.P2, RootCauseCategory.SOFTWARE, DefectStatus.IN_REVIEW,
                "Why did the mailbox stop? The desktop client stopped syncing after the update.",
                "Why did the update stop sync? The new client rejected the stored profile.",
                "Why was the profile rejected? The update changed the profile format.",
                "Why did we not catch it? The pilot group did not include a shared mailbox.",
                null,
                null,
                Duration.ofHours(6), null);
        defect(now, "Repeat lockouts after password changes",
                "Several people locked the service-desk tool on the same morning they rotated passwords.",
                password, Priority.P2, RootCauseCategory.TRAINING, DefectStatus.OPEN,
                "Why are accounts locking? People retry the old password.",
                "Why do they retry it? The tool does not say which password it expects.",
                "Why is that unclear? The new-password note is easy to miss.",
                null, null,
                "Add a one-screen password-change guide to the account checklist.",
                Duration.ofHours(2), null);
        defect(now, "Badge requests wait in a shared inbox",
                "Valid badges failed at one door, and the access request sat unread.",
                badge, Priority.P3, RootCauseCategory.PROCESS, DefectStatus.OPEN,
                "Why did the door stay broken? The reader request was not picked up.",
                "Why was it not picked up? Access requests sit in one shared inbox.",
                "Why is that the path? There is no queue or owner for badge work.",
                null, null,
                "Route badge requests into the help desk queue with an owner.",
                Duration.ofHours(8), null);
        defect(now, "Dock firmware left laptops uncharged",
                "A dock firmware build stopped charging two laptop models.",
                dock, Priority.P3, RootCauseCategory.HARDWARE, DefectStatus.CLOSED,
                "Why did the dock not charge? The firmware build rejected the laptop model.",
                "Why was that build installed? It was pushed to every dock.",
                "Why was it pushed widely? The pilot covered only one laptop model.",
                null, null,
                "Limit dock firmware pilots to every laptop model in the standard catalog.",
                Duration.ofHours(28), Duration.ofHours(8));
        defect(now, "Quarantine release was not handed off",
                "The invoice stayed in quarantine because the mailbox owner and the desk each thought the other would release it.",
                quarantine, Priority.P3, RootCauseCategory.COMMUNICATION, DefectStatus.OPEN,
                "Why is the invoice still stuck? Nobody released it.",
                "Why did nobody release it? The mailbox owner and the desk each waited.",
                "Why did they wait? The handoff is not written on the ticket.",
                null, null,
                "Record the owner of the next action before leaving a ticket in progress.",
                Duration.ofHours(18), null);

        log.info("Deskline demo data is ready: {} tickets, {} checklists, {} defects.",
                tickets.count(), hires.count(), defects.count());
        log.info("Open http://localhost:8080");
    }

    private Ticket ticket(Instant now, String title, String description, TicketCategory category,
                          Impact impact, Urgency urgency, String requester, String assignee,
                          TicketStatus status, Duration age, Duration resolvedAfter, Duration closedAfter,
                          String note) {
        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setImpact(impact);
        ticket.setUrgency(urgency);
        Priority priority = TriageMatrix.priorityFor(impact, urgency);
        ticket.setPriority(priority);
        ticket.setStatus(status);
        ticket.setRequester(requester);
        ticket.setAssignee(assignee);
        ticket.setStatusNote(note);
        Instant created = now.minus(age);
        ticket.setCreatedAt(created);
        ticket.setUpdatedAt(resolvedAfter == null ? created : created.plus(resolvedAfter));
        ticket.setDueAt(SlaPolicy.dueAt(created, priority));
        if (resolvedAfter != null) {
            ticket.setResolvedAt(created.plus(resolvedAfter));
        }
        if (closedAfter != null) {
            ticket.setClosedAt(created.plus(closedAfter));
        }
        ticket.setNumber("TMP-" + UUID.randomUUID());
        tickets.saveAndFlush(ticket);
        ticket.setNumber(RecordNumbers.ticket(ticket.getId()));
        return ticket;
    }

    private void hire(LocalDate startDate, String name, String role, String department, String manager, int doneCount) {
        NewHire hire = new NewHire();
        hire.setName(name);
        hire.setRoleTitle(role);
        hire.setDepartment(department);
        hire.setStartDate(startDate);
        hire.setManager(manager);
        hire.setCreatedAt(clock.instant());
        int index = 0;
        for (OnboardingTemplate.Item item : OnboardingTemplate.ITEMS) {
            OnboardingTask task = new OnboardingTask();
            task.setArea(item.area());
            task.setTitle(item.title());
            task.setDetails(item.details());
            task.setOwner(DemoDirectory.DEFAULT_TASK_OWNER);
            if (index < doneCount) {
                task.setStatus(TaskStatus.DONE);
                task.setCompletedAt(clock.instant().minus(Duration.ofHours(doneCount - index)));
            } else {
                task.setStatus(TaskStatus.PENDING);
            }
            hire.addTask(task);
            index++;
        }
        if (doneCount <= 0) {
            hire.setStatus(HireStatus.NOT_STARTED);
        } else if (doneCount >= OnboardingTemplate.ITEMS.size()) {
            hire.setStatus(HireStatus.COMPLETE);
        } else {
            hire.setStatus(HireStatus.IN_PROGRESS);
        }
        hires.save(hire);
    }

    private void defect(Instant now, String title, String description, Ticket ticket, Priority severity,
                        RootCauseCategory cause, DefectStatus status,
                        String why1, String why2, String why3, String why4, String why5,
                        String action, Duration age, Duration closedAfter) {
        Defect defect = new Defect();
        defect.setTitle(title);
        defect.setDescription(description);
        defect.setTicket(ticket);
        defect.setSeverity(severity);
        defect.setRootCause(cause);
        defect.setStatus(status);
        defect.setWhy1(why1);
        defect.setWhy2(why2);
        defect.setWhy3(why3);
        defect.setWhy4(why4);
        defect.setWhy5(why5);
        defect.setCorrectiveAction(action);
        Instant detected = now.minus(age);
        defect.setDetectedAt(detected);
        defect.setUpdatedAt(closedAfter == null ? detected : detected.plus(closedAfter));
        if (closedAfter != null) {
            defect.setClosedAt(detected.plus(closedAfter));
        }
        defect.setNumber("TMP-" + UUID.randomUUID());
        defects.saveAndFlush(defect);
        defect.setNumber(RecordNumbers.defect(defect.getId()));
    }
}
