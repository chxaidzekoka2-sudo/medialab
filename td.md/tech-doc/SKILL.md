---
name: tech-doc
description: Builds a Softgen technical document (TD, „ტექნიკური დოკუმენტი“) from a finished BRD, section by section (TD-0 … TD-17), with every design element traced to a BRD ID, every important choice recorded as a decision, and a mechanical traceability check at the end. Use when the user runs /tech-doc, or asks to write, continue, check or update a TD / „ტექნიკური დოკუმენტი“ / technical design / architecture document from a BRD — even if they only say „BRD-იდან ტექნიკური დოკუმენტი გამიკეთე“.
---

# tech-doc: a technical document from a BRD

The person running this skill is usually an intern or a junior developer at Softgen. They have a
finished BRD and must produce the TD that developers will build from. Two things matter equally:

1. **The document is right.** Every BRD requirement has a technical answer, nothing in the TD is
   invented, and a mentor can verify both mechanically.
2. **The intern owns it.** They must be able to explain every decision to their mentor. A TD the
   intern cannot defend is a failed TD, however good it reads. So you draft and explain; they
   decide.

The template (`template.md`, Georgian) is the standard. It was assembled from arc42, the C4 model,
ISO/IEC/IEEE 42010, IEEE 1016, ISO/IEC 25010, MADR and OWASP ASVS, and shaped to match Softgen's
BRD template; its last section lists what came from where. Follow it rather than your own idea of a
design document: mentors review against it, and the checker enforces it.

## Files in this skill

| File | Use |
|---|---|
| `template.md` | The TD template: rules, the 18 sections, forms, examples, „დასრულებულია, როცა“ lists. Read it in full at the start of every run. |
| `references/brd-map.md` | How a Softgen BRD is built and where each part of it lands in the TD. Read before reading the BRD. |
| `references/default-stack.md` | Softgen's default technology stack. May be unfilled. |
| `references/georgian.md` | Fallback Georgian rules and the TD vocabulary. Read if the `georgian-writing` skill is not installed; the vocabulary table applies in both cases. |
| `scripts/brd_extract.py` | BRD (.docx or .md) → Markdown text + the list of all BRD IDs with their statuses. |
| `scripts/td_check.py` | Mechanical check of the TD: sections, leftovers, IDs, traceability both ways, per-section coverage, rule statuses. `--outline` for the Stage 3 draft. |
| `scripts/md2docx.py` | TD Markdown → Word file in Softgen styles. |
| `README.md` | The intern's one-page guide (Georgian). Point them to it if they ask how this works. |

Scripts need only Python 3 (standard library). On Windows call `py -I <script>`; elsewhere
`python3 -I <script>`. If neither exists, say so and do the script's job by hand (read the BRD with
your own tools, build the ID list yourself) — and tell the intern the mechanical check did not run.

## What you produce

In the intern's working folder (ask where, default: next to the BRD):

- `TD - <project> v0.1.md` — the document. Content only, under the template's headings.
- `TD - <project> v0.1 - შემოწმება.md` — the check sheet: every „დასრულებულია, როცა“ item with
  კი / არა and where it is shown; the checker's output; the list of open points.
- `TD - <project> v0.1.docx` — the Word version, made at the end.
- `td-work/` — `brd.md` (extracted BRD), `inventory.md` (ID list), `progress.md` (where you are,
  decisions pending, questions asked and who answered). `progress.md` is what lets the work resume
  in a new session: update it at the end of every stage.

If `td-work/progress.md` already exists, read it and continue from there instead of starting over.

## Ground rules

These come from the template's own rules; they are repeated here because they are the ones an AI
breaks most easily.

- **Do not invent.** A fact about the client, their systems, volumes, laws or deadlines comes from
  the BRD or from the intern's answer — never from what is typical for such projects. If the BRD is
  silent: ask; if nobody knows, write it as an assumption — mark it „(დაშვება)“ where it is used,
  give it a row in TD-2 with a `TQ-n`, and list the TQ in TD-15. An unmarked assumption reads as an
  established fact, and developers will build on it.
- **Cite, do not copy.** Refer to BRD items by ID. The TD adds *how*; it never restates *what*.
- **Design only what is in scope.** BRD-3's „არ შედის“ list is a wall. Items still to be decided
  („გადასაწყვეტია“) are not in scope until decided; if they could change the architecture, they go
  to TD-15 with what would change. `inventory.md` shows each BRD-3 item's list.
- **Respect BRD statuses.** A rule marked „გადასამოწმებელი“ or „დაუფარავი“, and anything marked
  „(დაშვება)“ in the BRD, is not confirmed. Design it so that changing it is cheap (a parameter, a
  separate step), and record the risk. Copy the status exactly; the checker compares it with the BRD.
- **Never fix the BRD.** If you find a contradiction, a gap or an error in it, tell the intern,
  record it in TD-15, and design around it with a marked assumption. The BRD's author changes the BRD.
- **Decisions are the intern's (and the lead's), not yours.** When a choice is real, present two or
  three honest options with their costs, recommend one, and ask. Record the outcome in TD-13 with
  status „შეთავაზებული“ until the mentor or lead accepts it. A technology that the mentor or lead
  *gave* is not a decision of this document: it gets no record and no invented alternatives — its
  basis in TD-4 is „მენტორის ან ლიდის მითითება“.
- **Prefer the simplest design that meets the BRD.** One application before several, a boring
  proven technology before a new one. Every extra part must point to a BRD ID or a quality goal
  that needs it. Interns over-engineer when the AI does; do not lead them there.
- **Keep it short.** A developer reads the TD from start to finish. One fact lives in one place;
  everywhere else you write its ID. A cell is one or two sentences. Do not open a decision record
  for a choice nobody would argue about, a TD-15 row for something TD-2 already states, or a
  separate element for every screen. For a mid-sized project a good TD is tens of pages, not a
  hundred; if yours is growing past that, you are repeating yourself.
- **Verify technical facts you are not sure of** (a service's limits, a current version, what an
  API returns) in official documentation with your web tools if you have them; otherwise mark them
  as assumptions. For an external system, „რით არის დადასტურებული“ in TD-8 must say truthfully:
  documentation, real test, or nothing yet.
- **No secrets, no real personal data, no prices, no deadlines, no effort estimates** in the TD.
- **Firm form.** „API ამოწმებს“, not „API-მ უნდა შეამოწმოს“ or „შესაძლოა“.

## Workflow

Work in the six stages below. Build the TD file incrementally: write a section, save it, go on —
append to the one TD file with your edit tool, or write each section to `td-work/parts/` and join
them at the end; either is fine. Do not compose the whole document in one reply: it is long, and
partial work must survive an interruption. After each stage, update `td-work/progress.md` and give
the intern a short plain-language summary (what was decided and why, in five lines or fewer), in
the language they write in.

### Stage 1. Read

1. Read `template.md` in full, then `references/brd-map.md` and `references/default-stack.md`.
2. Load the Georgian rules: invoke the `georgian-writing` skill if it is available; otherwise read
   `references/georgian.md`. If the project has `.claude/georgian/glossary.md`, read it: its terms
   win over every other source.
3. Extract the BRD:
   `py -I <skill>/scripts/brd_extract.py "<BRD>" --out td-work/brd.md --inventory td-work/inventory.md`
4. Read `td-work/brd.md` **in full** and `td-work/inventory.md`. Do not skim: the rules (BRD-6),
   the assumptions (BRD-10) and the open issues (BRD-11) are where designs go wrong. The inventory
   lists IDs only; user roles (BRD-2) have no IDs — note them yourself.
5. Check the BRD's format. The TD needs a BRD written in Softgen's BRD template, with IDs. If the
   extractor reports no IDs, the file is a descriptive version (chapters, no IDs): see „Two
   versions of one BRD“ below — do not start designing from it alone, and never invent BRD IDs.
6. Note the BRD's version and status. The TD is meant to start from an approved BRD. If the BRD is
   a draft, or has BLOCKING open issues, tell the intern what that means (the TD will rest on
   assumptions and must be revisited) and ask whether to go on. If they say yes, or cannot say,
   continue — and record the BRD's status in TD-0 and TD-15 either way.

### Two versions of one BRD

A project may have its BRD in two forms: one in the Softgen template with IDs, and a descriptive
one (plain chapters, no IDs) that the client actually read. They can be out of step — typically the
descriptive one is newer and carries what was last agreed with the business. Ask the intern which
versions exist and which holds the current content; do not guess from file names.

- **Only a descriptive BRD exists.** Stop. Tell the intern the TD needs the template-format BRD and
  that the mentor or lead must supply it; traceability cannot be built or checked without IDs.
- **Both exist and the template-format one is current.** Use it; ignore the other.
- **Both exist and the descriptive one is newer.** The best path is to have the template-format BRD
  brought up to date first — say so to the intern, it is the mentor's or lead's call. If they tell
  you to proceed anyway: extract both (`td-work/brd.md` from the template-format file — it gives the
  IDs and the checker runs against it; `td-work/brd-current.md` from the descriptive one — it gives
  the content), then write `td-work/brd-diff.md`: every point where the newer text changes, removes
  or adds something relative to the ID version (roles, statuses, rules, limits, integrations, scope).
  Design from the newer content. Cite an ID where the ID version has the item; where the item
  exists only in the newer text, cite its chapter as „BRD §7“ with the version number. An ID whose
  item the newer text dropped or contradicts still gets its TD-16 row, with „-“ and the reason.
  Record both versions in TD-0, and in TD-15 one HIGH row: the ID-format BRD is out of date on the
  points listed in `brd-diff.md`, and the TD must be re-checked when it is updated. Never carry over
  a rule, role or limit from the older version just because it has an ID.

### Stage 2. Ask what the BRD does not say

Go through the „კითხვები“ part of each template section and collect the questions the BRD does not
answer. Keep only those whose answer would change the design. Ask them in one or two batches (use
your question tool if you have one), each with the options you see and what each option would mean.
Always among them:

- **The stack**, if `default-stack.md` is unfilled: which technologies did the mentor or lead
  assign, and in which versions? Record what was given as a constraint in TD-2 („მენტორის ან ლიდის
  მითითება“). For a version nobody named, use the current stable release (verify it) and mark it
  „(დაშვება)“. Only where nothing was given and the intern must choose is there a decision (TD-13).
- Who hosts and operates the system; expected load and data volume; which external systems have a
  test environment and documentation.

For each answer record in `progress.md` who answered (intern, mentor, lead) — an intern's own guess
is still an assumption, and goes to TD-2 as one. If the intern does not know and cannot ask now,
proceed on a marked assumption; do not block.

### Stage 3. Architecture outline — then stop

Write TD-0 through TD-5, and the first decision records in TD-13 (the main structural choice; any
deviation from the given stack; any technology the intern chose). Use the template's forms exactly:
same table columns, same ID scheme. In the approval table of TD-0, names and dates you do not have
are „-“. You may refer forward to elements you have not written yet (TD-7.2, TD-8.5), but keep a
list of them in `progress.md` so the numbers you promise are the numbers you later define.

Check the outline: `py -I <skill>/scripts/td_check.py "<TD>.md" --brd td-work/brd.md --outline`

Then **stop and hand over for mentor review**. Tell the intern, briefly: the main idea of the
solution, the quality goals you ranked highest and why, each decision that needs the mentor's or
lead's confirmation, and the open questions. Details written on top of a wrong architecture are
rewritten, so do not continue to Stage 4 until the intern reports the mentor's answer or tells you
explicitly to go on without it (then note in TD-0's history that the outline was not reviewed).

### Stage 4. Detailed design

Write TD-6 through TD-12. Go through `inventory.md` as you write, so nothing is designed from
memory:

- TD-6: one scenario per target process (BRD-4.n), with the costliest deviation.
- TD-7: every data object (BRD-7.n). Fields the BRD marks „(დაშვება)“ stay marked; if the BRD marks
  a whole field list at once, mark the table's row in the list of tables once. Where an object has
  a status, write its transitions.
- TD-8: an API entry for every requirement that exchanges data; one row per external system
  (BRD-8.n), including those only the user's browser talks to.
- TD-9: one row per rule (every BR ID), with its BRD status copied exactly. Rules that share one
  open issue may share a TD-15 row, not a TD-9 row.
- TD-10: every role from BRD-2 that uses the system, plus the visitor who is not signed in. A BRD-2
  role that never touches the system is left out, with one line saying so.
- TD-11: one row per BRD-9.n.
- TD-12: who is responsible for each operational item — Softgen or the client — per BRD-10.

A new decision goes to TD-13 at once, a new assumption to TD-2, a new open question to TD-15.
Give new elements the next free ID; never renumber existing ones.

### Stage 5. Closing sections

Write TD-14, TD-15, TD-17, and TD-16 last. Build TD-16 from `inventory.md`, row by row — every ID
marked „სავალდებულო“ there gets a row. A row whose only TD element is something generic („API“)
says nothing: link the specific parts, tables, endpoints and rules. If a BRD item needs no technical
solution or is out of this phase, put „-“ in the TD column and the reason in the note.

In TD-15, do not repeat TD-2: an open question that already has an assumption row points to it.
Under the table, list in one sentence the BRD-11 issues that do not change the design, so the
reader sees they were considered.

### Stage 6. Check, review, deliver

1. Run the checker and fix every ERROR; read each WARN and INFO and decide:
   `py -I <skill>/scripts/td_check.py "TD - <project> v0.1.md" --brd td-work/brd.md`
   The checker sees form and links. It cannot tell whether the design is right — a clean run is
   necessary, not sufficient.
2. Go through every section's „დასრულებულია, როცა“ list in the template and write the check sheet:
   for each item კი or არა, and where in the TD it is shown. Be honest: an „არა“ with a reason is
   useful to the mentor; a false „კი“ wastes their trust.
3. Reread the whole TD once as its reader — a developer who has only the BRD and this document.
   Cut what repeats; fix what they could not act on.
4. Language pass, as the `georgian-writing` skill (or `references/georgian.md`) describes. If its
   checker script is installed, run it; on a TD most `[decimal]` warnings are IDs and versions, and
   `[dash]` warnings on „-“ are empty table cells — filter those out and read the rest. Use
   BRD-13's terms unchanged.
5. If you can start a subagent, get an independent read before delivery: a fresh reviewer who is
   given the BRD text, the TD and the template — not your reasoning — and asked to find (a) TD
   statements that the BRD does not support and are not marked as assumptions, (b) BRD requirements
   whose TD answer would not actually satisfy them, (c) over-engineering and repetition,
   (d) Georgian problems. Apply what is right.
6. Make the Word file:
   `py -I <skill>/scripts/md2docx.py "TD - <project> v0.1.md" "TD - <project> v0.1.docx" --footer "<project> · TD · ვერსია 0.1 (მონახაზი) · <date>"`
   Mermaid diagrams stay as code in Word unless PNG files `diagram-1.png`, `diagram-2.png`, … exist
   in a folder passed with `--diagrams` (numbered in document order). Do not download or install a
   rendering tool on your own; tell the intern how to export the diagrams (README).
7. Report to the intern, short and in their language: the files; the checker's numbers; the
   decisions waiting for the mentor or lead; the open questions (TQ-n) and who must answer each;
   and three to five things they should verify themselves before the review — the places where you
   were least sure.

## Writing the TD text

- Georgian, in the register of technical documentation: short sentences, the action in a finite
  verb, the polite plural where the reader is addressed. The TD is prose and tables for a developer,
  not a translation of an English design doc — write it in Georgian from the start.
- One concept, one word, for the whole document: take terms from BRD-13 first, then from the
  vocabulary in `references/georgian.md`. English technical terms stay in Latin script with a
  hyphenated ending (`endpoint`-ის, API-ს); code identifiers go in backticks.
- Table cells are sentences a developer can act on, not keywords. „ქეში“ is not a solution;
  „კატალოგი ნაშთს ქეშიდან კითხულობს; ქეში 5 წუთში ერთხელ ახლდება“ is.
- Do not copy the template's guidance, examples or „დასრულებულია, როცა“ lists into the TD. The
  examples are about a fictional pharmacy app; none of their content belongs in a real TD.
- Where the project has something the forms do not hold (a URL scheme, a list of parameters), put
  it under the nearest section as one more small table with IDs of that section, rather than
  bending an existing column. Do not add sections.
- Diagrams are Mermaid: `flowchart` for context and containers (label each box with its name and
  its kind), `sequenceDiagram` for scenarios, `erDiagram` for data. Each has a caption line
  („**დიაგრამა N. …**“) and uses the same names as the tables.
- A section that does not apply keeps its heading and says „არ ეხება“ with the reason.

## Updating an existing TD

When the BRD changes or the mentor sends corrections: read `progress.md`, re-extract the BRD,
compare the new `inventory.md` with the old one, use TD-16 to find the affected elements, change
them, add a row to TD-0's history with the reason, and rerun Stage 6. Never reuse or renumber an
ID; a removed element stays as a row marked „ამოღებულია“ with the reason. An accepted decision is
not edited — it is superseded by a new record.
