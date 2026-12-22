# How a Softgen BRD is built, and where each part lands in the TD

Read this before reading the BRD. A Softgen BRD always has sections BRD-0 … BRD-13 with the same
numbers; what differs is the content. The TD does not restate any of it — it cites IDs.

## IDs you will meet

| Form | What it is | Notes |
|---|---|---|
| `BRD-1.n` | business goal | with a success measure |
| `BRD-3.n` | scope item | one counter for three lists: „შედის“, „არ შედის“, sometimes „გადასაწყვეტია“ |
| `BRD-4.n` | business process | current („დღევანდელი“) and target („სამიზნე“) tables with numbered steps |
| `BRD-5.n` | requirement group | heading only; names its process |
| `BRD-5.n.m` | functional requirement | „მოთხოვნა“, „მიღების კრიტერიუმები“, „წესები“, „პრიორიტეტი“, „წყარო“, „ღია საკითხი“ |
| `BR-<area>-NN`, `GLOBAL-NN` | business rule (BRD-6) | has a **status**, see below |
| `BRD-7.n` | data object | main fields, source, who changes, retention, personal data |
| `BRD-8.n` | external system | direction, responsible organisation, test environment |
| `BRD-9.n` | non-functional requirement | category, number or testable condition, how it is checked |
| `BRD-10.n` | constraint / assumption / dependency | type is in the second column |
| `BRD-12.n` | business acceptance scenario | links goals and requirements |
| `CLARIF-n` | open issue from the clarification register | final ID |
| `NEW-n` | open issue in a draft BRD | temporary; do not renumber, do not treat as closed |

IDs are permanent. Never renumber, merge or "tidy" them, and never invent one: the checker reports
any BRD-style ID in the TD that the BRD does not contain.

`td-work/inventory.md` lists every ID with a short title and, in the „სტატუსი“ column, the attribute
that changes the design: a rule's status, a scope item's list („შედის“ / „არ შედის“ / „გადასაწყვეტია“),
an open issue's severity, a BRD-10 item's type. User roles (BRD-2) and process steps have no IDs and
are not in the inventory: take them from the BRD text. A requirement can also hide in an acceptance
scenario (BRD-12) or a process table (BRD-4) without a BRD-5 entry — if you find one, design for it,
cite the place you found it, and report the gap to the intern (TD-15).

## Statuses and marks that change how you design

- Rule status **„დადასტურებული“** — confirmed in writing by the client (or by a real test, for the
  behaviour of an existing system). Design it as fixed.
- Rule status **„გადასამოწმებელი“** — there is an answer, not yet confirmed in writing. **„დაუფარავი“**
  — no source at all. Both carry a CLARIF or NEW ID. Design them so a different answer is cheap:
  a parameter instead of a constant, a separate step instead of logic woven through the flow. Copy
  the status into TD-9 exactly, and add a TD-15 row saying what changes if the answer differs.
- **„(დაშვება)“** next to a goal, field, number or limit — the team's assumption, not a fact. It
  stays marked in the TD wherever you rely on it, and appears in TD-2.
- Open-issue severity **BLOCKING / HIGH / MEDIUM / LOW** (BRD-11). A part that depends on a BLOCKING
  issue is designed provisionally and flagged in TD-15: building it does not start until the issue closes.
- BRD-0 gives the BRD's own status (მონახაზი, …, დამტკიცებული) and version. Record both in TD-0.

## Where each BRD section goes

| BRD section | Read it for | Lands in |
|---|---|---|
| BRD-0 დოკუმენტის მართვა | version, status, sources | TD-0 (the BRD version the TD relies on) |
| BRD-1 მიზანი და კონტექსტი | the problem; goals and their measures | TD-1 intro (two or three sentences, cited), quality goals |
| BRD-2 დაინტერესებული მხარეები და როლები | user roles: who sees and does what; roughly how many | TD-3 actors; TD-10 rights table; load figures for TD-11 |
| BRD-3 ფარგლები | what is in, what is out, phases | boundary of everything; TD-3 „რა რჩება სისტემის გარეთ“ |
| BRD-4 ბიზნეს პროცესები | target process steps and deviations | TD-6 scenarios (one per process at least) |
| BRD-5 ფუნქციური მოთხოვნები | behaviour and acceptance criteria | TD-5 parts (by group), TD-8 API, TD-14 tests, TD-16 rows |
| BRD-6 ბიზნეს წესები | every rule and its status | TD-9, one row per rule; TD-7 constraints; TD-14 boundary tests |
| BRD-7 მონაცემები | objects, fields, retention, personal data | TD-7 tables and fields |
| BRD-8 ინტეგრაციები | external systems | TD-3 context; TD-8 integration rows |
| BRD-9 არაფუნქციური მოთხოვნები | numbers and conditions | TD-1 quality goals (the top 3–5), TD-11 (all), TD-10 (security ones), TD-12 |
| BRD-10 შეზღუდვები, დაშვებები, დამოკიდებულებები | what limits the solution; who provides what | TD-2; TD-12 responsibility column |
| BRD-11 ღია საკითხები | what is still unknown | TD-15 (only those that change the design) |
| BRD-12 მიღება ბიზნეს დონეზე | acceptance scenarios | TD-14 system tests |
| BRD-13 ტერმინები | the project's words | used unchanged everywhere; TD-17 adds code names |

The BRD template itself says which things it leaves to the TD: the technical data model (BRD-7) and
the technical side of integrations — API, authentication, error handling (BRD-8).

## Traps

- **A descriptive BRD.** Some projects also keep a plain-language version of the BRD: numbered
  chapters („რას ხედავს და აკეთებს მნახველი“, „წესები, რომლებსაც პლატფორმა იცავს“), no IDs, no rule
  statuses, no open-issue list. It may be newer than the template-format one. It is not a substitute:
  see „Two versions of one BRD“ in SKILL.md. Note what such a version lacks — without statuses you
  cannot tell a confirmed rule from a proposal, so ask.

- **Scope lists.** An item mentioned in the BRD is not necessarily in scope. Check which BRD-3 list
  it is on before designing anything for it. Comparison tables with other products are context, not
  requirements.
- **Assumed limits.** Numbers such as file-size limits, lockout thresholds or retention periods are
  often marked „(დაშვება)“. They are parameters in the design, not constants.
- **Draft BRDs.** A BRD with `NEW-n` marks is a draft: many rules will be „დაუფარავი“. The TD can
  still be written, but TD-0 must say it rests on a draft, and TD-15 will be long. That is correct,
  not a defect.
- **Two documents, one vocabulary.** If the BRD says „მასალა“, the TD never says „კონტენტი“ or
  „პოსტი“ for the same thing. Screen and status names are quoted exactly as the BRD gives them.
- **„accessibility“ and „ხელმისაწვდომობა“.** In Softgen BRDs „ხელმისაწვდომობა“ means availability
  (uptime); accessibility for people with disabilities is written „accessibility“. Keep the same use.
- **Who is responsible.** BRD-10 often says the client hosts and operates the system. Then backup,
  monitoring and uptime are partly outside Softgen's control: say so in TD-11 and TD-12 instead of
  promising them.
