# Answers

Write each answer under the block with the same id. Decision first, then reasoning. Do not copy the scenario back; use its figures and constraints.

---

## Q01
### Decision ###
Treat this as a query plan regression until proven otherwise. Restore a good plan, then add an index on (customer_id, created_at DESC) including status before Thursday's demo.
In Query Store, validate if the plan or logical reads changed last Monday. Then inspect the actual execution plan for a customer with over 200,000 orders (key lookups, large sorts, tempdb spills) and look for statistics updates, bulk loads, maintenance or blocking.

### Reasoning ###
Only large customers are slow, suggesting SQL Server fetches and sorts all their orders, possibly using a plan compiled for a small customer. The missing index is a weakness but doesn't explain the sudden onset. So I would first force a known good plan, or update statistics, then test the index on a restored copy. The screen should also paginate, so the query can stop early.
I'd delegate one dev for diagnoses, one for tests the index, one prepares the demo and a fallback. and tasks related to partitioning, archiving and removing the old index would be postpone.
I'll discard for now, caching, a search engine and bigger hardware, which don't address the likely cause.
Finally, I'll change the plan if the execution plan is unchanged and waits indicate blocking, I/O or memory pressure, another query is consuming CPU, or the index doesn't substantially reduce reads in testing.

---

## Q02
Subject: Document uploads partly failing, fix in progress

Hello,

Since 14:10 today, about 35% of document uploads have been failing. This affects a service used by about 900 field employees, and could put Friday's 17:00 payroll run at risk if required documents do not arrive in time.

We suspect the service has run short of storage space, but we have not confirmed it yet. My next step is to check this and, if confirmed, make a settings change that takes about one hour. I am also asking the infrastructure team now for more space as a backup. That normally takes one business day.

My best estimate is that uploads could be working again in about two hours. This is not guaranteed: if storage is not the cause, I do not yet have a reliable repair time.

I will update you within one hour with what we have found. For now, please ask field employees to keep their original documents and be ready to resend any that failed.

Thank you,
Sebastian Polania

---

## Q03
### Decision ###
Build a modular monolith with one relational database, plus a separate background worker for document generation, fed by a queue. Run at least two API instances across availability zones, behind an API gateway, with a highly available managed database.

### Reasoning ###
Four backend developers, one QA engineer and five months favor one codebase and one main pipeline. Modules such as partners, orders, pricing and documents get explicit interfaces and own their tables, with boundaries enforced by automated tests. The 15 APIs do not require 15 services.

For weekly changes, pricing rules sit behind one interface with versioned rules and regression tests; document templates are versioned separately from code where possible. Partner APIs get versioning and contract tests so weekly releases do not break integrations. 

What I give up: Independent deployment and scaling of most modules. A serious defect or memory leak could affect the whole API. I'd discard the microservices, because distributed data, monitoring and failures would strain this team and a fully serverless design, because it would add many deployable parts without a clear need.

Finally, I'd change the decision if separate teams needed independent release cycles, pricing needed very different scaling or availability, or shared deployments repeatedly threatened the 99.9% target. I'd extract that module first.

---

## Q04
### Decision ###
Fix the duplicated discount logic first and make the Spring Boot API its only owner. Leave the rest of the large classes alone until a change gives us a reason to touch them.

### Reasoning ###
Since the discounts live in both OrderService and OrderPageComponent and change twice a month, so every change must be made twice and can drift. This is a likely source of last quarter's three defects, which I would confirm from their history.
I'd apply the follow strategy:
1. Write characterization tests for current discount results, including the three defect cases.
2. Extract a plain Java DiscountPolicy, with no JPA, HTTP or email dependencies.
3. Expose a quote endpoint. Angular displays its result and stops calculating discounts; order submission recalculates them with the same policy.
4. Move emails to an after-commit event listener, and keep external HTTP calls outside database transactions.

In Angular, the client-side form validation stays for usability, while the API remains authoritative.
The OrderService can keep orchestrating several steps, and JPA entities can remain the domain model. Splitting 900 lines or adding hexagonal layers now would cost a four-person team more than it returns. An after-commit email can still be lost, which I accept only if it is not business-critical.

I'd change the decision if lost emails were unacceptable (use an outbox), quote latency hurt usability (debounce and measure first), or defects traced mainly to external integrations (address those first).

---

## Q05
### Decision ###
I would split the 34-point story and commit only to a first slice, tentatively 13 points once the team re-estimates it: a signed-in supplier uploads one document and sees it as "Received, pending review". My first question to the product owner is: "Which document and rules are essential to show a real upload, and can it be opened before malware scanning and approval exist?" The proposed acceptance criteria are: a PDF up to 10 MB is stored privately and linked only to that supplier; other types or larger files are rejected with a clear message; a failed upload creates no completed record and can be retried; the status survives a page refresh; and nobody can download the file until it passes scanning. I'd postpone multiple file types, the approval workflow, automated scanning, notifications and registration completion, and discard showing an unsafe or simulated upload as finished.

### Reasoning ###
Eight working days of a 30-points-per-sprint pace suggests about 24 points, assuming a ten-day sprint, and less if other work is already committed, so 34 is unrealistic. This slice gives the sponsor a working upload at the review while being clear that registration is not yet complete. The PDF and 10 MB limits are assumptions for the product owner to confirm. I would change the plan if scanning were required before accepting any file (include it and reduce other scope), approval had to be demonstrated, or the re-estimate exceeded the remaining capacity.

---

## Q06
### Decision ###
I'd first investigate if slow partner calls are exhausting request threads or HTTP connections, using thread dumps and connection-pool and partner latency metrics captured during a peak. I'd immediately contain the risk, without rolling back the release, by setting strict connection, pool-wait and response timeouts, capping concurrent partner calls with a bulkhead, adding a circuit breaker, and disabling automatic retries. If the business allows it, a feature flag would degrade the integration during incidents while the regulatory change stays live.

### Reasoning ###
Low CPU, flat memory, rising threads and socket errors suggest requests are waiting rather than computing. I would also check if calls happen inside database transactions, which could exhaust that connection pool too. Two developers would diagnose, two would implement and load-test containment with a simulated slow partner, and one would protect the regulatory change. I would postpone mapping optimization and asynchronous redesign, and discard a reactive rewrite or simply adding threads or instances, which could hide the problem or increase pressure on the partner. I would change the plan if thread dumps pointed to mapping, locks or the database, or if incidents occurred while partner latency stayed normal.

---

## Q07
### Decision ###
Team, thank you for raising this; you are right that the upgrade is overdue and the current code is painful. However, this change is too risky for next sprint, since our major client release is in three weeks, so we will not replace the state library or upgrade the two major versions yet. We can, however, list our worst pain points, check library compatibility and try the upgrade on a throwaway branch, as long as release work comes first. In the first sprint after the release, we will upgrade one major version at a time, with its own testing, and then pilot the new state library on one feature before deciding on wider migration.

### Reasoning ###
Changing state management and the framework together would touch much of the application at once, leaving little time to find and fix regressions. It would also be hard to tell which change caused a problem. The trial will give us real effort estimates, and I will ask for protected time in the post-release plan. I would revisit this if the current version had an urgent security flaw or blocked the release, in which case we would do only the minimum necessary. Please send me your top three pain points by Friday.

---

## Q08
### Decision ###
I would adopt NgRx SignalStore, with a few small stores by domain (orders, filters and notifications), and migrate incrementally, starting with the orders shared by the three screens. Each piece of data would have one owner: orders are stored once by ID, the selected order and filters live in the URL, and server push updates the notification counter in one place. After a user action, the store updates or reloads the affected orders and dashboard totals.

### Reasoning ###
The stale data suggests screens hold separate copies or are not refreshed after changes, which I would confirm by reproducing one case; changing libraries alone would not fix that. With about 40 screens expected and only two developers, one junior, a consistent pattern is valuable, and SignalStore needs less ceremony than classic NgRx Store. I give up some of the strict event history and debugging tools of the classic store, accept a new dependency and a learning period, and will run old services and new stores side by side for a while, never for the same data. I would discard keeping unstructured BehaviorSubject services, because consistency depends on each developer's discipline, classic NgRx Store, as too much boilerplate for this team, and a rewrite of all screens at once, as too risky. I would change the decision if complex workflows needed a traceable action history (classic NgRx), or if the problem proved to be mostly server data caching (TanStack Query) or a few isolated bugs.

---

## Q09
### Decision ###
I would move the monolith to the cloud largely unchanged, then modernize it. First, in months 1-3, map the six integrations and stored procedure dependencies, check cloud compatibility, add monitoring and automated deployment, and write tests around critical flows and the two incident-prone modules. Second, in months 4-6, build the cloud environment, move test environments and give integrations stable addresses that can be redirected. Third, in months 7-9, rehearse and then cut over the application and database together, to a managed application platform and a managed SQL Server service.
Finally, in months 10-12, stabilize and begin separating the monthly-changing module inside the monolith. The point of no return is when users and integrations start writing to the cloud database without a tested way to synchronize those writes back; before that, we can redirect to the old system. I would plan a one-hour cutover, with a go/no-go check at 30 minutes, to stay within the two-hour quarterly limit.

### Reasoning ###
With eight developers and no automated tests, changing hosting and design together would make failures hard to diagnose. Moving the application and database together avoids slow or fragile connections between sites, and finishing by month 9 leaves three months of buffer. I would discard a full rewrite, immediate microservices and moving all 400 stored procedures into Java, because each adds risk without being needed to reach the cloud. The other incident-prone module would get targeted fixes, not a redesign. I would change the plan if compatibility checks ruled out the managed database, the application server could not run on the managed platform, or rehearsals could not fit the cutover window (improve replication before setting a date).

---

## Q10
### Decision ###
I would store the events in SQL Server, preferably in the database that holds the customer table, using one append-only CustomerEvent table. It would have typed columns for the common fields (CustomerId, OccurredAt, EventId, EventType), a JSON column for type-specific attributes validated by the application, and a clustered index on (CustomerId, OccurredAt DESC, EventId DESC). I would agree a retention period and load-test with realistic data before release.

### Reasoning ###
20 million events per month is about 8 writes per second on average, which SQL Server can handle comfortably if peaks are moderate. The index serves the 95% case by reading one customer's latest 50 events directly, the nightly report remains a simple join, and the team already knows how to operate it. The main pressure is growth: at an assumed 1 KB per event, this adds about 20 GB monthly before indexes, or 240 GB yearly, so I would plan archiving early and confirm that the total cost stays below 2,500 EUR per month. 
I give up some schema enforcement and the easy horizontal scaling of Cosmos DB. I would discard Cosmos DB for now, because the report would require copying data between stores; I would also discard 30 separate tables or an entity-attribute-value model as unnecessarily complex. I would change the decision if load tests showed harm to other workloads (first move events to a separate database), or if volume, peaks or multi-region needs exceeded SQL Server within budget (then use Cosmos DB, partitioned by customer).

---

## Q11
### Decision ###
Related to compliance leads, I would capture every request and response, but outside the normal logging pipeline. A Spring Boot filter would compress and encrypt each body, store it in immutable object storage, and publish a small record to a durable queue for indexing. The request is stored before processing and the response before it is returned; if capture fails, the API rejects the call or withholds the response. Retries must be safe, because an operation may succeed even when saving its response fails. Data would move to archive storage after about 90 days and be deleted after n years. 

### Reasoning ###
A missing record could decide a dispute, so fire-and-forget logging is not enough. Privacy is protected by keeping one encrypted copy, restricting and auditing access, excluding bodies from application logs, and indexing only request ID, time, client and a keyed hash of the national ID. Latency is protected by streaming and parallel uploads, with load tests at 1,200 requests per second against the 300 ms p95 target, including 2 MB payloads. At that size, peak traffic could reach large GB per second in each direction, so I would measure real payload sizes before committing to a cost. Compression and archive tiers reduce storage, although they may not offset the whole increase. I would discard full bodies in the logging platform or SQL database, as too costly, and sampling or masking the only copy. I would change the decision if the auditor accepted selected fields or hashes (store less), tests missed the latency target (use a replicated local buffer), or the business preferred availability over complete capture.

---

## Q12
### Decision ###
I would replace "skip approval" with rules based on amount. First, in two days, I would meet the sales director and compliance lead together and check order amounts, where the three days are spent, and which lost deals were due to delay. 
The requirements would be:
1. orders up to an agreed limit, initially proposed as 10,000, that pass credit and policy checks are approved automatically.
2. orders above that limit and up to 50,000 need one approver.
3. orders above 50,000 need two different approvers, neither being the requester.
4. approvers are notified immediately, with a backup after two working hours.
5. changing an order's amount restarts approval. 
Non-functional requirements: every decision is recorded in a tamper-evident audit trail showing who, when and which rule. The server enforces the rules, limits are configurable with restricted access and 95% of orders complete approval the same business day.

### Reasoning ###
This gives sales speed where risk is lower while strengthening control where it is highest, and fits six people in three weeks: one for rules, two for building and one for testing and monitoring. The 15% is an estimate, so I would measure results after release. I would discard the skip checkbox, because users could bypass control without consistent rules or accountability, and also discard removing all approvals or buying a new workflow engine now. I would change the decision if compliance or regulation required approval for every order (keep one, but speed it up), or if data showed most delayed deals exceed 50,000 (focus on parallel approval and backups).

---

## Q13
Subject: Decision needed: move partner onboarding by two weeks

Hello,
I recommend connecting the new partner two weeks after the original date, so we can first add automated checks that stop incompatible changes before release.

Our last three releases produced four integration defects and about 120 hours of support, roughly 40 hours per release. The fix needs two developers and about 80 hours. If it prevented most similar defects, it could pay for itself in about two to three releases. A second partner also increases the potential impact of each failure, on both our support team and our partner relationships.

These checks will not catch every problem, and delaying has a cost: the partner's benefits start two weeks later. I would limit the work to the most critical exchanges, report progress after one week and not extend the delay without your approval.

Decision needed: Do you approve moving the go-live by two weeks? Please let me know by Wednesday, so we can inform the partner.

If the original date cannot move, I need your explicit acceptance of the defect risk, plus reserved support capacity and a tested way to disable the new connection.

Regards,
Sebastian Polania

---

## Q14
### Decision ###
Profile before touching anything. I'd reproduce the freeze on one of those mid-range laptops and record it in Chrome and Angular DevTools. I also want to know what the WebSocket actually sends: one order at a time, or all 800 every time? For Friday, add trackBy on order ID, make the time pipe pure and feed it a "now" value every 30 seconds, and batch socket updates into one render every 2 seconds. Nothing else.

### Reasoning ###
My bet is that Angular is redoing far too much work: rebuilding rows because there's no trackBy, and possibly rerunning the pipe 800 times on every check if it's impure. It's still a bet until the profile says so. All three fixes are small, and two developers can ship and test them by Friday. OnPush can wait. Done in a hurry, it gives you rows that silently stop updating, which is worse than a stutter. Virtual scrolling also waits, since it can break browser search and selection. Rewriting state management or adding a web worker? No. Neither fixes slow rendering. If the profile shows the time going into layout and paint, I'm wrong, and virtual scrolling or pagination moves up. If it's still freezing on Thursday, turn the live column off and ship without it.

---

## Q15
### Decision ###
The fight here is DRY against loose coupling, and right now DRY is costing us outages. This sprint, I won't break up `Utils`. I'd spend about two days finding out why one change forced four redeploys, releasing the library with proper version numbers, pinning a fixed version in each service `(no SNAPSHOT)`, and freezing it: no new helpers, and no breaking changes before the release. A service upgrades when it needs to, not because someone else did. After the release, we delete dead methods, move business logic back to the service that owns it, and copy small helpers into the services that use them. Yes, that means duplicate code. I'm fine with it. Four copies of a ten-line date formatter are cheaper than a two-hour outage.

### Reasoning ###
A library with 120 helpers is probably a junk drawer: unrelated things that change for different reasons, shipped as one. That breaks cohesion and ties four services to each other's changes. Splitting it now means touching all four right before a release, which is asking for a second outage. Versioning and a freeze are cheap and cut most of the immediate risk. I wouldn't copy everything, though. Security code and rules that must behave identically everywhere stay shared, with one owner and real tests. I'd change the plan if the outage turns out to come from a shared message format or database contract. Version pinning won't save us there; old and new versions have to work side by side.

---

## Q16
Subject: Don't make AI coding assistants mandatory

My advice is no, not yet. Let developers use them if they want, with firm rules, and measure for three more months.

The vendor promises 40% faster delivery. Our six-week trial with six people didn't show that. Developers created 30% more pull requests (batches of code submitted for checking), but that isn't 30% more finished work. Review time went up 25%. Two faults were traced to AI-written code that nobody had reviewed. Test coverage stayed the same.

This doesn't prove the tools are useless. The trial was small and short. It also doesn't justify forcing them on everyone or planning budgets around the vendor's number.

The rules: the dev team reviews every pull request, and new work comes with tests. We also set clear boundaries for what the AI assistant may do and give it more context about our application. Every company and team has its own way of working, and the tool won't know ours unless we tell it.

We then track delivery time, faults reaching customers, review time and cost. If delivery gets clearly faster without more faults, we expand. If not, we stop paying for it.

I need your approval for that three-month trial.

Regards,
Sebastian Polania