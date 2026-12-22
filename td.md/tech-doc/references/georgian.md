# Georgian for a TD: fallback rules and vocabulary

If the `georgian-writing` skill is installed, use it — it is the full standard, with a checker
script. This file is the short version for when it is not, plus the TD vocabulary, which applies
in both cases.

## The rules that are broken most often

**Sentence**

- The action is in a finite verb with a visible subject: „სისტემა შეკვეთას ამოწმებს“, not „ხდება
  შეკვეთის შემოწმება“, „ახორციელებს შემოწმებას“, „ადგილი აქვს“. Write who does what.
- No chains of genitives or verbal nouns; turn them into a clause: not „შეკვეთის სტატუსის ცვლილების
  შეტყობინების გაგზავნა“ but „როცა შეკვეთის სტატუსი იცვლება, სისტემა შეტყობინებას აგზავნის“.
- Active over passive with „მიერ“ wherever the meaning stays: „როცა ადმინისტრატორი დაადასტურებს“.
- Drop pronouns the verb already carries. Neutral order is subject – object – verb; the new
  information stands right before the verb.
- If a sentence maps word for word onto an English one, rewrite it. Ask: would I say this aloud to
  a colleague?

**Forms**

- After a numeral or a quantity word the noun is singular: „ხუთი ცხრილი“, „ყველა მოთხოვნა“,
  „რამდენიმე ველი“, „ყოველი წესი“.
- An inanimate plural subject takes a singular verb: „შეკვეთები იგზავნება“, „ფაილები აიტვირთა“.
- „რომლებიც“ after a plural noun or a numeral: „ორი ცხრილი, რომლებიც…“.
- „იგივე“ only in the nominative: „იმავე წესით“, „ერთსა და იმავე ველს“.
- Numerals with endings: „5-იდან“, „17-ამდე“ (but „8-მდე“, „9-მდე“), „მე-3“, „30-დღიანი“, „1-ელი“.
- One postposition on the second of two joined nouns: „კოდსა და მონაცემთა ბაზაში“.
- „სჭირდება“, „ჰყოფნის“, „ჰყავს“ keep their prefixes; „შედგება“ has none.

**Marks**

- Georgian quotes „ “. A dash between words ( – ), a hyphen inside them: „API-ს“, „5-ჯერ“.
- No comma at a mere pause: not after „შემთხვევაში“, „მიზნით“, „ფარგლებში“, a date, „თუმცა“, „ასევე“.
  A comma before „რომ“, „რომელიც“, „როცა“, „თუ“, „მაგრამ“, „ხოლო“.
- Decimal comma: „1,5“; versions keep the point: „PostgreSQL 17.2“. Dates: „2026 წლის 14 დეკემბერი“.
- Every Georgian word in Georgian letters only. Latin stays for product names, abbreviations, code;
  the ending is attached with a hyphen: „Redis-ში“, „endpoint-ის“. No „-ი“ in the nominative: „Redis“.

**Words**

- One concept, one word through the whole TD. Synonyms for variety make the reader think two things
  are meant.
- Not „ფუნქციონალი“ (→ ფუნქცია, შესაძლებლობა), „ვალიდაცია“ (→ შემოწმება), „იუზერი“ (→ მომხმარებელი),
  „ლინკი“ (→ ბმული), „სეთინგები“ (→ პარამეტრები), „ბაგი“ (→ ხარვეზი), „დეპლოი“ (→ განთავსება),
  „იმპლემენტაცია“ (→ შესრულება, დანერგვა), „ტიკეტი“ (→ დავალება).
- Do not coin a Georgian term. If none is established, describe the thing or keep the English term
  in Latin script.

## TD vocabulary

Use these forms; they are the ones the template uses. A term from the project's BRD-13 wins over
this table.

| Concept | In the TD | Not |
|---|---|---|
| solution (the design) | გადაწყვეტა | გადაწყვეტილება (that is a decision) |
| decision; decision record | გადაწყვეტილება; გადაწყვეტილების ჩანაწერი | ADR without explanation |
| traceability | მიკვლევადობა | ტრეისაბილითი |
| identifier of an element | ID (TD-5.3, BRD-9.1, TQ-2) | ნომერი, ნიშანი for the same thing |
| to cite a BRD item | წერთ მის ID-ს; ეყრდნობა | იმოწმებს (reads like ამოწმებს) |
| assumption / constraint / dependency | დაშვება / შეზღუდვა / დამოკიდებულება | |
| open issue | ღია საკითხი | |
| container, component (C4) | კონტეინერი, კომპონენტი; together: ნაწილი | სერვისი for everything |
| scenario; deviation | სცენარი; გადახრა | ქეისი, ექსეფშენი |
| quality goal | ხარისხის მიზანი | |
| non-functional requirement | არაფუნქციური მოთხოვნა | |
| performance | წარმადობა | პერფორმანსი |
| availability (uptime) | ხელმისაწვდომობა | |
| accessibility | accessibility (as in the BRD) | ხელმისაწვდომობა |
| load; scalability | დატვირთვა; მასშტაბურობა | |
| authentication; authorization | ავთენტიფიკაცია; ავტორიზაცია | აუტენტიფიკაცია |
| role; access rights | როლი; წვდომის უფლებები, უფლება | პერმიშენი |
| session; token; API key | სესია; ტოკენი; API გასაღები | |
| endpoint | მისამართი; first mention: მისამართი (endpoint) | ენდპოინტი |
| request / response | HTTP მოთხოვნა / პასუხი; a call to an external system: გამოძახება | რექვესთი; bare „მოთხოვნა“ where it could be read as a BRD requirement |
| timeout; retry | დროის ლიმიტი, დროის ამოწურვა; ხელახლა ცდა | ტაიმაუტი, რეტრაი |
| database; table; field; record | მონაცემთა ბაზა; ცხრილი; ველი; ჩანაწერი | |
| retention period | შენახვის ვადა | |
| personal data | პერსონალური მონაცემი | |
| cache | ქეში | |
| log | ლოგი | (if the BRD names a feature, e.g. „მოქმედებების ისტორია“, use the BRD's name for it) |
| backup; restore | სარეზერვო ასლი; აღდგენა | ბეკაპი |
| monitoring | მონიტორინგი | |
| environment: dev / test / production | development გარემო / სატესტო გარემო / სამუშაო გარემო | პროდი, პროდაქშენი, დეველოპმენტის გარემო |
| deployment; rollback | განთავსება; წინა ვერსიაზე დაბრუნება | დეპლოი, როლბექი |
| release; version | გამოშვება; ვერსია | რელიზი |
| default stack; deviation | ნაგულისხმევი სტეკი; გადახვევა | |
| risk; technical debt | რისკი; ტექნიკური ვალი | |
| unit / integration / system / acceptance test | მოდულის ტესტი (unit test) / ინტეგრაციის ტესტი / სისტემის ტესტი / მიღების ტესტი | |
| boundary value | ზღვრული მნიშვნელობა | |
| file storage | ფაილების საცავი | |
| client side / server side | კლიენტის მხარე / სერვერის მხარე | ფრონტი, ბექი |
| configuration; parameter | კონფიგურაცია; პარამეტრი | |
| bug; fix | ხარვეზი; გასწორება | |

The norm writes a compound with a foreign first part as one word, and the principal chose the norm
(„ბიზნესმოთხოვნები“, 14.12.2026): the TD writes „ბიზნესპროცესი“, „ბიზნესწესი“, „ბიზნესმიზანი“. Older BRDs
in the Softgen template write them as two words; quote a BRD heading as the BRD has it, and use the
one-word form in your own text.

If the project has `.claude/georgian/glossary.md`, read it first: its terms win over this table
and over your habits (for example, a project may forbid „სისტემა“ for its product and require
„პლატფორმა“).
