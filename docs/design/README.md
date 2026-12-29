# დიზაინის შეჯამება

## ფაილები

| ფაილი | ეკრანი | სახე |
|---|---|---|
| `PUB-001 მთავარი გვერდი — hi-fi, კომპიუტერი.pdf` | მთავარი გვერდი | საბოლოო დიზაინი, 1440px |
| `PUB-005 SEU On Air, სია — კომპიუტერი.pdf` | On Air-ის სია | სქემა (wireframe) |
| `PUB-006 + PUB-007 აუდიოს გვერდი — კომპიუტერი.pdf` | აუდიოს გვერდი და ფლეერი | სქემა |
| `PUB-013 ძებნის შედეგები — კომპიუტერი.pdf` | ძებნის შედეგები | სქემა |
| `სეუ ბრენდბუქი.pdf` | ლოგო (გვ. 2–10), შრიფტი (გვ. 12), ფერები (გვ. 14), პატერნი (გვ. 26) | git-ში არ ინახება (158 MB) |

სქემებიდან აიღება მხოლოდ განლაგება. ფერი, შრიფტი და ზომა აიღება ამ თემიდან.

## თემა (`frontend/src/app/globals.css`)

| სახელი | მნიშვნელობა | სად |
|---|---|---|
| `navy` | #042352 | სათაურები, მუქი ბლოკი |
| `gold` | #F2AC1D | აქცენტის ხაზი, აქტიური მენიუ |
| `orange`, `sky` | #F4831F, #6FCCE0 | დამატებითი ფერები |
| `indigo` | #2E368F | განყოფილების წარწერა, იკონის ფონი |
| `ink`, `muted`, `placeholder` | #222A37, #555D69, #757575 | ტექსტი |
| `line`, `field`, `surface` | #E2E3E7, #C9CED2, #E7ECF2 | ხაზი, ველის ჩარჩო, ფონი |
| `text-eyebrow` … `text-display` | 12–40px | ტექსტის ზომები (`text-detail` 15px: განყოფილების აღწერა) |
| `rounded-base` | 4px | მომრგვალება |
| `max-w-page` | 1280px | გვერდის სიგანე (1440px-ზე 80px დაშორება) |

შრიფტები (`frontend/src/app/fonts/`): სათაურები BPG Banner Caps (`font-heading`), ტექსტი FiraGO (`font-sans`, ლიცენზია OFL). `№` BPG-ში არ არის და FiraGO-თი ჩანს. PUB-001-ზე სათაურებიც FiraGO-თია; გადაწყვეტილებით ბრენდბუქს მივყვებით.

ლოგო: `frontend/public/seu-logo.svg` (ღია ფონი) და `seu-logo-dark.svg` (მუქი ფონი, ლურჯი ასოები თეთრია). ოფიციალური სურათიდან გადახაზულია და დროებითია: უნივერსიტეტის ორიგინალი ვექტორი თუ მოვა, იგივე სახელით ჩაანაცვლე. ბრაუზერის ჩანართის იკონი: `frontend/src/app/icon.svg`, `favicon.ico`, `apple-icon.png`.

ბრენდის ფერები ბრენდბუქიდანაა. ნეიტრალური ფერები და ზომები PUB-001-ის სურათიდან გაზომილია (±1px).

## რა აკლია

- ლოგო SVG ფორმატით (ახლა დროებითი PNG-ა).
- ტელეფონის ვერსია, ცარიელი სიისა და შეცდომის ეკრანები.

## საერთო კომპონენტები (`frontend/src/components/ui/`)

`Button`, `TextField`, `SelectField`, `Card`, `Table`, `Modal`, `StateMessage`. სანახავად: `/components` (დროებითი გვერდი).

`Modal` და `StateMessage` დიზაინში არ არის, აწყობილია თემით.

## ეკრანები

| ეკრანი | ფაილები |
|---|---|
| მთავარი (PUB-001) | `frontend/src/app/[locale]/page.tsx`, `components/home/`, `components/layout/` |
| აუდიოს გვერდი (PUB-006) | `frontend/src/app/[locale]/m/[publicId]/page.tsx`, `components/detail/`, `components/audio/InlinePlayer.tsx` |
| ქვედა აუდიოფლეერი (PUB-007) | `frontend/src/components/audio/` (საიტის ჩარჩოშია, გვერდის შეცვლისას არ წყდება; ხმას SoundCloud-ის ფლეერი უკრავს) |
| SEU Stories (სტატიები, BRD 0.8) | `frontend/src/app/[locale]/stories/`, `frontend/src/components/detail/StoryDetail.tsx` (დიზაინში ცალკე ეკრანი არ არის, აწყობილია სექციის და დეტალის საერთო კომპონენტებით) |
| სტუდენტის პროფილი (BRD 9, TD-18.5) | `frontend/src/app/[locale]/u/[code]/` (დიზაინში ეკრანი არ არის: სექციის სათაურის სტილი და მასალების ბადე) |
| ანალიტიკა (BRD 10, TD-18.6) | `frontend/src/app/[locale]/admin/analytics/` (ისტორიის ცხრილის მსგავსად, საერთო Table და Pager) |
| დოკუმენტები (BRD 11, TD-18.8) | ადმინი: `frontend/src/app/[locale]/admin/documents/`; საჯარო: `frontend/src/app/[locale]/documents/` (მუდმივი ბმული `/documents/RULES` PDF-ზე გადადის) |
| საიტის ქვედა ნაწილი (footer) | `frontend/src/components/layout/Footer.tsx` (დიზაინში არ არის: ზედა ზოლის ხაზი `border-line`, ტექსტი `text-meta`, ბმულები `text-navy`) |
| განყოფილებების მართვა (TD-2.19, TD-8.17) | ადმინი: `frontend/src/app/[locale]/admin/sections/`; ლოგო: `frontend/src/components/section/SectionLogo.tsx` (ლოგოს გარეშე ძველი ხატულა ჩანს `bg-indigo text-sky`) |
| Google-ით შესვლა (TD-2.7, TD-18.3) | ღილაკი: `frontend/src/components/auth/GoogleButton.tsx` (საერთო Button); დასრულება: `frontend/src/app/[locale]/register/google/` |
| მუქი რეჟიმი | ფერები: `frontend/src/app/globals.css` (`[data-theme="dark"]`: იგივე სახელები, ბრენდის ლურჯზე; შავი არ გამოიყენება); ღილაკი: `frontend/src/components/layout/ThemeToggle.tsx`; ლოგო მუქი ფონისთვის: `frontend/public/seu-logo-dark.svg`. ახალი სახელები: `deep`, `on-deep` (მუქი ბლოკი და მასზე ტექსტი) |
| მენიუ და გადასვლა | მონიშნული პუნქტი: `selected` (navy-ზე ოდნავ მუქი, მომხმარებლის თხოვნით, ბრენდბუქში არ არის; მუქ რეჟიმში თეთრი). ოქროსფერი ხაზი მონიშნულ პუნქტზე გადაცურავს (`MainMenu.tsx`). გვერდებს შორის რბილი გადასვლა და ჩატვირთვის ხაზი: `globals.css` (`.page`), `NavigationProgress.tsx` |
| ვიდეო და ფოტორეპორტაჟი (სქემა არ არის) | `frontend/src/components/detail/` |
| ჟურნალი, გადასაფურცლი (სქემა არ არის) | `frontend/src/components/detail/magazine/` |
| სიახლეები, ჩვენ შესახებ, კონტაქტი (სქემა არ არის) | `frontend/src/components/news/`, `components/info/` |
| ადმინის პანელი: მასალები, სიახლეები, ტექსტის გვერდები (სქემა არ არის) | `frontend/src/app/[locale]/admin/`, `components/admin/` |
| ძებნის შედეგები (PUB-013) | `frontend/src/app/[locale]/search/page.tsx`, `components/search/` |
| Print Media, TV, Frame (სქემა არ არის) | `frontend/src/components/section/SectionPage.tsx`, `CardList.tsx` |
| SEU On Air (PUB-005) | `frontend/src/app/[locale]/on-air/page.tsx`, `components/section/` |

ტელეფონის ვერსია დიზაინში არ არის: ბლოკები ერთ სვეტად ლაგდება, მენიუ ღილაკით იხსნება. შეთანხმებული განლაგება: ღილაკი ლოგოს გასწვრივაა, ენა მენიუში, ძებნა მთელ სიგანეზე; მასალის გვერდზე რიგი: სათაური, ყდა, ფლეერი, აღწერა, ავტორები, ტექსტი, გაზიარება. `frontend/public/demo/` სატესტო ყდებია, დიზაინიდან ამოჭრილი.

## შესვლა და რეგისტრაცია

დიზაინი არ არსებობს. გვერდები (`/login`, `/register`, `/confirm`, `/forgot`, `/reset`, `/account`) საერთო კომპონენტებითაა აწყობილი; ახალია მხოლოდ „i“ ნიშანი (`components/ui/InfoTip.tsx`). საიტის მენიუში შესვლის ღილაკი არ არის.
