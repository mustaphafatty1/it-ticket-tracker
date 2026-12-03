# Deskline

Deskline is a small IT help desk, onboarding, and QC tracker. It is a local demo for help desk, onboarding, implementation, and QC interviews. A technician can open a ticket, see why it is P1 or P4, watch the SLA clock, finish a new-hire checklist, and log a defect with a root cause.

**Resume line:** Built Deskline, a Spring Boot help desk tracker with an impact/urgency priority matrix, SLA breach detection, new-hire onboarding checklists, and a QC root-cause log.

The people, tickets, and defects in the demo are fictional. Nothing here is a real employee, customer, or secret. The database is in-memory H2, so the demo data comes back every time the app starts and disappears when it stops.

## What it does

- **Tickets.** Category, requester, assignee, and a status workflow. Priority is not typed in. It comes from impact × urgency.
- **SLA.** Each priority has a resolution target in clock hours. Open tickets are on track, at risk (75% of the window), or breached. Resolved tickets are met or breached.
- **Onboarding.** A new hire gets the same accounts, hardware, and access checklist. The hire is complete when every task is done.
- **QC log.** Defects can be linked to the ticket that exposed them. Each defect has a root-cause category, a 5 Whys chain, and a corrective action. Closing is blocked until that action is written.
- **Dashboard.** Open tickets by priority, SLA compliance, mean time to resolve, and the top root causes.

The same rules are on the **Rules** page in the app, in `GET /api/rules`, and in the unit tests.

## Screenshots

The dashboard on a fresh start. HD-0001 is already breached. Two other tickets are inside the last quarter of their window.

![Desk overview with SLA compliance at 60 percent and one breached ticket](docs/images/dashboard.png)

HD-0001 shows the triage sentence, the breached SLA, the linked defect, and the only legal next moves.

![Warehouse Wi-Fi ticket triaged to P1 and marked breached](docs/images/ticket.png)

Taylor Kim's checklist is 6 of 9. Accounts and hardware are done. Access is still open.

![New-hire checklist grouped into accounts, hardware, and access](docs/images/onboarding.png)

QC-0001 is the payroll timeout: five whys, a process cause, and a corrective action.

![Defect log with a five-whys chain and a corrective action](docs/images/quality.png)

The Rules page is drawn from the Java classes, so the table cannot drift away from the code.

![Priority matrix and resolution targets](docs/images/rules.png)

## Sample API calls

Create a ticket. Priority and the due time are calculated.

```bash
curl -s -X POST http://localhost:8080/api/tickets \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Site cannot print labels",
    "description": "The receiving dock printer is offline and inbound freight is waiting.",
    "category": "HARDWARE",
    "impact": "MEDIUM",
    "urgency": "HIGH",
    "requester": "Riley Chen"
  }'
```

Medium impact and high urgency come back as P2, with a due time 8 hours after `createdAt`:

```json
{
  "number": "HD-0013",
  "priority": "P2",
  "status": "NEW",
  "slaStatus": "ON_TRACK",
  "triageReason": "Medium impact + high urgency = P2 High. Resolution target: 8 hours."
}
```

Other calls worth walking through:

```bash
curl -s http://localhost:8080/api/metrics
curl -s http://localhost:8080/api/rules
curl -s http://localhost:8080/api/tickets/1
curl -s -X POST http://localhost:8080/api/tickets/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"RESOLVED","note":"Replaced the power injector."}'
curl -s -X POST http://localhost:8080/api/onboarding/hires/1/tasks/7 \
  -H 'Content-Type: application/json' \
  -d '{"status":"DONE"}'
```

`POST /api/tickets/1/status` with `"status":"CLOSED"` while the ticket is still `IN_PROGRESS` returns **409**. A ticket has to be resolved before it can be closed.

`POST /api/defects/{id}/status` with `"status":"CLOSED"` returns **400** until `correctiveAction` is saved.

| Method | Path | What it does |
| --- | --- | --- |
| GET, POST | `/api/tickets` | List or open a ticket |
| GET | `/api/tickets/{id}` | One ticket, including SLA status |
| POST | `/api/tickets/{id}/triage` | Set impact and urgency again |
| POST | `/api/tickets/{id}/assignment` | Assign a technician |
| POST | `/api/tickets/{id}/status` | Move the workflow |
| GET, POST | `/api/onboarding/hires` | List or open a checklist |
| POST | `/api/onboarding/hires/{id}/tasks/{taskId}` | Mark a task done or pending |
| GET, POST | `/api/defects` | List or log a defect |
| PUT | `/api/defects/{id}` | Edit the chain and the corrective action |
| POST | `/api/defects/{id}/status` | Move the defect |
| GET | `/api/metrics` | The dashboard numbers |
| GET | `/api/rules` | The matrix, targets, and workflow |

## Tools

- Java 17 (the project compiles for 17; newer JDKs are fine)
- Spring Boot 3.5, Spring MVC, Thymeleaf, Spring Data JPA, Bean Validation
- H2, in memory
- JUnit 5 and MockMvc
- Maven Wrapper, so Maven does not have to be installed
- GitHub Actions, on Temurin 17

No account, API key, or external service is required.

## Run it

1. Install a JDK 17 or newer. Check with `java -version`.
2. Clone the repo and enter the directory.
3. Start the app. The first run downloads the Maven wrapper distribution and the dependencies.

```bash
./mvnw spring-boot:run
```

On Windows:

```bat
mvnw.cmd spring-boot:run
```

4. Wait for the log line `Open http://localhost:8080`.
5. Open [http://localhost:8080](http://localhost:8080).

Stop the app with Ctrl+C. The data is gone when the process stops. Start it again and the same demo is back.

Run the tests the same way CI does:

```bash
./mvnw test
```

Optional container build, still with no database to install:

```bash
docker build -t deskline .
docker run --rm -p 8080:8080 deskline
```

The H2 console is on [http://localhost:8080/h2-console](http://localhost:8080/h2-console). JDBC URL `jdbc:h2:mem:helpdesk`, user `sa`, blank password. That console is for the demo only.

## What you should see

A fresh start loads 12 tickets, 3 checklists, and 7 defects.

| Figure | Value | Why |
| --- | --- | --- |
| Open tickets | 8 | The other four are resolved or closed |
| Open by priority | P1: 1, P2: 2, P3: 2, P4: 3 | Counted from those eight |
| At risk | 2 | HD-0003 and HD-0010 are past 75% of the window |
| Breached, still open | 1 | HD-0001, the warehouse Wi-Fi ticket |
| SLA compliance | 60% | 3 met out of 5 tickets that already have an outcome |
| Mean time to resolve | 8.4 h | Average of the four tickets that have a resolve time |
| Onboarding in progress | 2 | Taylor Kim (6/9) and Quinn Adams (2/9). Reese Morgan is complete |
| Open defects | 5 | Two of the seven defects are closed |

The at-risk clocks keep moving while the app is running. A ticket that has about an hour left will say so, and that number gets smaller. The compliance percentage does not change until a ticket is resolved or an open ticket crosses its due time.

Pages to click, in an interview order:

1. **Dashboard.** Read the five numbers, then the "Needs attention" list.
2. **HD-0001.** The sentence under the title is the matrix. The SLA card says it is overdue. QC-0002 is linked.
3. **Rules.** The matrix, the hour targets, and the allowed moves.
4. **Taylor Kim.** Mark "Grant VPN access" done, then Undo. The bar and the hire status follow the tasks.
5. **QC-0001.** Read the five whys from the symptom down to the missing checklist step.
6. **New ticket.** Pick high impact and medium urgency and show that the app chooses P2 and an 8 hour target.

## How triage and SLA work

Agents record impact and urgency. They do not pick a priority.

| Impact \ Urgency | High | Medium | Low |
| --- | --- | --- | --- |
| High | P1 · 4h | P2 · 8h | P3 · 24h |
| Medium | P2 · 8h | P3 · 24h | P4 · 72h |
| Low | P3 · 24h | P4 · 72h | P4 · 72h |

Impact is how wide the damage is: a site or critical service, a department, or one person who has a workaround. Urgency is how fast it has to move: work is stopped, work is degraded, or it can wait.

The resolution target is clock hours from the moment the ticket is opened. It is not a business-hours calendar.

- Re-triage keeps that original open time and moves the due instant. A ticket opened at 12:00 and later raised to P1 is due at 16:00, not four hours after the re-triage.
- An open ticket at **75%** of the target is **at risk**. For P1 that is 3 hours.
- An open ticket **at the due instant** is **breached**.
- Resolved **on or before** the due instant is **met**. One second later is a breach.
- Closing does not change the result. The result uses the resolve time, not the close time.
- Reopening clears the resolve time and puts the ticket back on the original clock.

SLA compliance uses only tickets whose outcome is known: resolved, closed, or still open and already breached. Open tickets that can still make the window are left out, so the percentage is not punished for work that is still on time. Mean time to resolve is the average clock time from open to resolved.

Status moves are only the ones in `TicketWorkflow`:

- New → Triaged or In progress
- Triaged → In progress or Waiting
- In progress → Waiting or Resolved
- Waiting → In progress or Resolved
- Resolved → Closed or In progress
- Closed → In progress

Assigning a technician to a new ticket moves it to Triaged.

## Interview talking points

- Priority is derived so two agents with the same impact and urgency land on the same target. The sentence on the ticket is there so you can defend the number.
- The SLA is calculated when the page or the API is read. There is no overnight job. At a larger volume you would store the status and refresh it on a schedule.
- Compliance ignores tickets that are still inside the window. Counting those as failures would make a healthy queue look worse than it is.
- "Resolved" means the requester is unblocked. "Closed" means the desk has confirmed it. Reopen is allowed from both, and it puts the ticket back on the original due time.
- The 75% at-risk line is one constant, `SlaPolicy.AT_RISK_PERCENT`, covered by a test on either side of the boundary.
- Clock hours are a deliberate simplification. The next version would use a business calendar so a P3 opened on Friday is not breached on Saturday morning.
- The onboarding list is a template copied onto each hire. That makes two hires comparable, and the hire status is derived from the tasks instead of being typed in.
- A defect can be closed only with a corrective action. A category without an action is a label, not a fix. The 5 Whys are what make the category defensible.
- There is no login. A production desk would take assignees from the company directory and split roles for agents, QC, and hiring managers.
- H2 is for the demo. The JPA entities would move to Postgres without a change to the triage or SLA classes.
- The H2 console and the empty password are local demo settings. They would be off in any shared environment.

Start a code walk in this order: the Rules page, then `TriageMatrix`, `SlaPolicy`, and `TicketWorkflow`, then the tests with those names.

## Tests and CI

`./mvnw test` runs:

- the full 3×3 priority matrix and the published hour targets
- the SLA boundary just under 75%, at 75%, at the due instant, and a resolve that lands exactly on the due instant
- the compliance formula (3 of 5 is 60%) and which tickets count
- the allowed and blocked status moves, in desk order
- API tests for create, re-triage from the original open time, a 409 on an illegal move, reopen clearing the resolve time, a checklist that reaches complete, a defect that cannot close without an action, and the HTML pages

GitHub Actions runs that same command on Ubuntu with Temurin 17. The workflow file is `.github/workflows/ci.yml`.

## Project map

```
src/main/java/com/helpdesk/tracker
  domain/     TriageMatrix, SlaPolicy, SlaMetrics, TicketWorkflow
  service/    tickets, onboarding, defects, metrics
  web/ui/     Thymeleaf pages
  web/api/    JSON API
  config/     clock and the demo data
src/test/java  unit tests and one MockMvc integration test
```

## License

MIT. See [LICENSE](LICENSE).
