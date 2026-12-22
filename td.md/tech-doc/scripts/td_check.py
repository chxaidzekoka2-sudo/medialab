# -*- coding: utf-8 -*-
"""td_check.py: TD-ის მექანიკური შემოწმება.

გამოყენება:
    py -I td_check.py <TD.md> --brd <BRD.docx | BRD.md | td-work/brd.md> [--outline]

--outline  არქიტექტურის მონახაზის შემოწმება (ეტაპი 3): მოწმდება მხოლოდ TD-0 – TD-5 და TD-13;
           მიკვლევადობა და დანარჩენი სექციები ჯერ არ მოითხოვება.

ამოწმებს: სექციების სისრულეს, შაბლონიდან დარჩენილ ადგილებს, TD-ის ID-ებს, მიკვლევადობას
ორივე მიმართულებით (BRD -> TD და TD -> BRD), სექციების დაფარვას (TD-6, TD-7, TD-8, TD-9, TD-11),
წესების სტატუსს, დაშვებებს, ღია საკითხებს, გადაწყვეტილებების ჩანაწერებს.
ERROR უნდა გასწორდეს; WARN და INFO წაიკითხეთ და გადაწყვიტეთ.
სკრიპტი ამოწმებს ფორმასა და კავშირებს. გადაწყვეტის სისწორეს ის ვერ შეაფასებს.
მუშაობს მხოლოდ სტანდარტული ბიბლიოთეკით.
"""
import sys, os, re, io, argparse
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import brd_extract as B

SECTIONS = {
    0: 'დოკუმენტის მართვა', 1: 'მიზნები და ხარისხის პრიორიტეტები', 2: 'შეზღუდვები და დაშვებები',
    3: 'კონტექსტი', 4: 'გადაწყვეტის სტრატეგია და ტექნოლოგიები', 5: 'სისტემის აგებულება',
    6: 'ძირითადი სცენარები', 7: 'მონაცემთა მოდელი', 8: 'API და ინტეგრაციები',
    9: 'ბიზნესწესები სისტემაში', 10: 'უსაფრთხოება და წვდომა',
    11: 'არაფუნქციური მოთხოვნების შესრულება', 12: 'გარემოები და განთავსება',
    13: 'გადაწყვეტილებების ჩანაწერები', 14: 'ტესტირების მიდგომა',
    15: 'რისკები, ტექნიკური ვალი, ღია საკითხები', 16: 'მიკვლევადობის ცხრილი', 17: 'ტერმინები',
}
OUTLINE_SECTIONS = (0, 1, 2, 3, 4, 5, 13)
# BRD-ის რომელი ელემენტი TD-ის რომელ სექციაში უნდა ჩანდეს
SECTION_COVERAGE = (('process', 6), ('data', 7), ('integration', 8), ('rule', 9), ('nfr', 11))
TD_ID = re.compile(r'(?<![\w.-])TD-(\d+)\.(\d+)(?![\w]|\.\d)')
TD_RANGE = re.compile(r'TD-(\d+)\.(\d+)\s*[–—-]\s*TD-(\d+)\.(\d+)')
TQ_ID = re.compile(r'(?<![\w-])TQ-\d+(?![\w-])')
PLACEHOLDER = re.compile(r'<(?!br\s*/?>)[^<>\n]{1,80}>')
GUIDE_LABELS = ('რა იწერება აქ', 'დასრულებულია, როცა', 'ხშირი შეცდომები')
DECISION_PARTS = ('სტატუსი', 'კონტექსტი და პრობლემა', 'რა განაპირობებს არჩევანს', 'განხილული ვარიანტები',
                  'გადაწყვეტილება', 'შედეგები', 'როგორ შემოწმდება')
SECRET = re.compile(r'(?i)(password|passwd|secret|api[_-]?key|token|პაროლი|გასაღები|ტოკენი)\s*[:=]\s*["\'„]?(?=[^\s"\'“]*\d)[A-Za-z0-9!@#$%^&*_\-/+=.]{8,}'
                    r'|Bearer\s+[A-Za-z0-9_\-.]{20,}')
# შაბლონის მაგალითის (აფთიაქების აპი) სიტყვები: TD-ში არ უნდა იყოს, თუ BRD თავად არ იყენებს
EXAMPLE_STEMS = ('აფთიაქ', 'ფარმაცევტ', 'რეცეპტ', 'წამალ', 'წამლ')
DASHES = ('-', '–', '—', '')


class Report:
    def __init__(self):
        self.items = []

    def add(self, level, line, msg):
        self.items.append((level, line, msg))

    def count(self, level):
        return sum(1 for l, _, _ in self.items if l == level)


def cells_of(line):
    return [c.strip() for c in line.strip().strip('|').split('|')]


def is_sep(line):
    return '---' in line and set(line.strip()) <= set('|-: ')


def no_code(line):
    return re.sub(r'`[^`]*`', '', line)


def td_ids(text):
    """TD-ის ID-ები ტექსტში; შუალედი „TD-8.1 – TD-8.8“ იშლება ყველა ID-ად."""
    out = [m.group(0) for m in TD_ID.finditer(text)]
    for m in TD_RANGE.finditer(text):
        if m.group(1) == m.group(3) and int(m.group(2)) < int(m.group(4)) <= int(m.group(2)) + 200:
            out += ['TD-%s.%d' % (m.group(1), k) for k in range(int(m.group(2)) + 1, int(m.group(4)))]
    return out


def load(path):
    """აბრუნებს სტრიქონებს: (ნომერი, ტექსტი, სექცია, კოდშია თუ არა)."""
    with io.open(path, encoding='utf-8-sig') as f:
        raw = f.read().replace('\r\n', '\n').split('\n')
    rows, sec, fence = [], None, False
    for n, line in enumerate(raw, 1):
        if re.match(r'^\s*(```|~~~)', line):
            fence = not fence
            rows.append((n, line, sec, True))
            continue
        if not fence:
            m = re.match(r'^##\s+TD-(\d+)\b', line)
            if m:
                sec = int(m.group(1))
            elif re.match(r'^#\s+', line):
                sec = None
            elif re.match(r'^##\s+', line):
                sec = -1          # სექცია, რომელიც TD-n არ არის
        rows.append((n, line, sec, fence))
    return rows


def check(td_path, brd_path, outline=False):
    R = Report()
    rows = load(td_path)
    text_rows = [(n, l, s) for n, l, s, code in rows if not code]
    brd_text = B.read_brd(brd_path)
    inv, brd_ids = B.inventory(brd_text)
    attrs = B.attributes(brd_text)
    required = B.required_ids(inv)
    if not required:
        R.add('ERROR', 0, 'BRD-ში ID-ები (BRD-5.n.m, BR-<სფერო>-NN) ვერ მოიძებნა: მიკვლევადობა ვერ შემოწმდება. '
                          'შემოწმებას სჭირდება BRD Softgen-ის შაბლონის ფორმატით')

    # A. სექციები
    found = {}
    for n, l, s in text_rows:
        m = re.match(r'^##\s+TD-(\d+)\.?\s*(.*)$', l)
        if m:
            found.setdefault(int(m.group(1)), n)
    for k in sorted(SECTIONS):
        if k not in found and (not outline or k in OUTLINE_SECTIONS):
            R.add('ERROR', 0, 'სექცია აკლია: TD-%d. %s (სექცია არ იშლება; თუ პროექტს არ ეხება, წერია „არ ეხება“ და მიზეზი)' % (k, SECTIONS[k]))
    order = [k for k, _ in sorted(found.items(), key=lambda x: x[1])]
    if order != sorted(order):
        R.add('ERROR', 0, 'სექციების თანმიმდევრობა შეცვლილია: ' + ', '.join('TD-%d' % k for k in order))
    for k in found:
        if k not in SECTIONS:
            R.add('ERROR', found[k], 'სექცია TD-%d შაბლონში არ არის: სექციას არ ამატებთ' % k)

    # B. შაბლონიდან დარჩენილი ადგილები, წვდომის მონაცემი, შაბლონის მაგალითი
    example_hit = False
    for n, l, s in text_rows:
        for m in PLACEHOLDER.finditer(no_code(l)):
            R.add('ERROR', n, 'შეუვსებელი ადგილი: %s (თუ მნიშვნელობა ჯერ უცნობია, იწერება „-“ ან TQ ID)' % m.group(0))
        bare = l.strip().strip('*').strip().rstrip(':')
        if bare in GUIDE_LABELS:
            R.add('ERROR', n, 'შაბლონის მითითება TD-ში არ იწერება: „%s“' % bare)
        if re.search(r'\b(TBD|TODO|FIXME)\b', l):
            R.add('ERROR', n, 'გაურკვეველი ადგილი (TBD/TODO): ღია საკითხს აქვს TQ ან CLARIF ID და TD-15-ში იწერება')
        if SECRET.search(l):
            R.add('ERROR', n, 'ტექსტი ჰგავს წვდომის მონაცემს (პაროლი, გასაღები, ტოკენი): TD-ში ის არ იწერება')
        if not example_hit:
            for stem in EXAMPLE_STEMS:
                if stem in l and stem not in brd_text:
                    example_hit = True
                    R.add('WARN', n, 'ტექსტი ჰგავს შაბლონის მაგალითს (აფთიაქების აპი): „%s…“. შაბლონის მაგალითი TD-ში არ გადადის' % stem)
                    break
    for n, l, s, code in rows:
        if code and SECRET.search(l):
            R.add('ERROR', n, 'კოდის ბლოკში ტექსტი ჰგავს წვდომის მონაცემს')

    # C. TD-ის ID-ები
    defined, def_rows = {}, {}
    for n, l, s in text_rows:
        st = l.strip()
        if st.startswith('|') and not is_sep(st):
            c = cells_of(st)
            first = c[0].strip('*` ')
            m = TD_ID.fullmatch(first)
            if m:
                if first in def_rows:
                    R.add('ERROR', n, 'ID %s ორჯერ არის განსაზღვრული (პირველად სტრიქონ %d-ში)' % (first, def_rows[first][0]))
                else:
                    def_rows[first] = (n, st, s)
                    defined.setdefault(first, (n, st, s))
                if s is not None and s >= 0 and int(m.group(1)) != s:
                    R.add('WARN', n, 'ID %s განსაზღვრულია სექციაში TD-%d' % (first, s))
        else:
            m = re.match(r'^(?:#{2,6}\s+|\*\*)(TD-\d+\.\d+)\b', st)
            if m:
                defined.setdefault(m.group(1), (n, st, s))
    referenced = {}
    for n, l, s in text_rows:
        for i in td_ids(l):
            referenced.setdefault(i, n)
    forward = 0
    for i in sorted(referenced, key=B.id_key):
        if i not in defined:
            sec = int(i.split('-')[1].split('.')[0])
            if outline and sec not in OUTLINE_SECTIONS:
                forward += 1
                continue
            R.add('ERROR', referenced[i], 'ნახსენებია %s, მაგრამ ასეთი ელემენტი TD-ში განსაზღვრული არ არის' % i)
    if forward:
        R.add('INFO', 0, 'მონახაზში ნახსენებია %d ელემენტი სექციებიდან, რომლებიც ჯერ არ დაწერილა (TD-6 – TD-12, TD-14 – TD-17): ისინი სრულ შემოწმებაზე შემოწმდება' % forward)

    # D. მიკვლევადობა: BRD -> TD (TD-16)
    matrix, in_matrix = {}, set()
    for n, l, s in text_rows:
        st = l.strip()
        if s == 16:
            in_matrix.update(td_ids(l))
        if s == 16 and st.startswith('|') and not is_sep(st):
            c = cells_of(st)
            ids = B.ANY_ID.findall(c[0])
            if not ids:
                continue
            td_cell = c[2].strip() if len(c) > 2 else ''
            note = c[-1].strip() if len(c) > 3 else ''
            for i in ids:
                if i in matrix:
                    R.add('WARN', n, 'TD-16-ში %s ორ სტრიქონშია' % i)
                matrix[i] = (n, bool(TD_ID.search(td_cell)), td_cell in DASHES, note not in DASHES, bool(re.search(r'TD-14\.\d+', st)))
    if not outline:
        for i in required:
            if i not in matrix:
                R.add('ERROR', 0, 'TD-16-ში სტრიქონი არ აქვს: %s  %s' % (i, B.short(inv[B.kind_of(i)].get(i, ''), 60)))
                continue
            n, has_td, dash, has_note, has_test = matrix[i]
            if not has_td and not (dash and has_note):
                R.add('ERROR', n, 'TD-16: %s-ს არ აქვს TD-ის ელემენტი. თუ გადაწყვეტა არ სჭირდება, სვეტში იწერება „-“, შენიშვნაში კი მიზეზი' % i)
            if has_td and not has_test and B.kind_of(i) in ('requirement', 'rule', 'nfr'):
                R.add('WARN', n, 'TD-16: %s-ს ტესტი (TD-14.n) არ აქვს' % i)
    seen_unknown = set()
    for n, l, s in text_rows:
        for i in B.ANY_ID.findall(l):
            if i not in brd_ids and i not in seen_unknown:
                seen_unknown.add(i)
                R.add('ERROR', n, 'TD-ში წერია %s, მაგრამ BRD-ში ასეთი ID არ არის' % i)

    # E. სექციების დაფარვა და წესების სტატუსი
    if not outline:
        sec_text = {}
        for n, l, s in text_rows:
            if s is not None and s >= 0:
                sec_text[s] = sec_text.get(s, '') + l + '\n'
        for kind, sec in SECTION_COVERAGE:
            here = set(B.ANY_ID.findall(sec_text.get(sec, '')))
            for i in sorted(inv[kind], key=B.id_key):
                if i not in here:
                    R.add('ERROR', found.get(sec, 0), 'TD-%d-ში არ ჩანს %s  %s' % (sec, i, B.short(inv[kind].get(i, ''), 60)))
        for n, l, s in text_rows:
            st = l.strip()
            if s == 9 and st.startswith('|') and not is_sep(st):
                c = cells_of(st)
                last = c[-1]
                for i in B.RULE_ID.findall(' '.join(c[:2])):
                    want = attrs.get(i)
                    if want and not last.startswith(want):
                        R.add('ERROR', n, 'TD-9: %s-ის სტატუსი BRD-ში არის „%s“, TD-ში კი წერია „%s“. სტატუსი BRD-იდან უცვლელად გადმოდის' % (i, want, B.short(last, 40)))

    # F. მიკვლევადობა: TD -> BRD
    for i in sorted(def_rows, key=B.id_key):
        n, st, s = def_rows[i]
        sec = int(i.split('-')[1].split('.')[0])
        if 3 <= sec <= 12:
            rest = st.split('|', 2)[-1]
            has_dec = bool(re.search(r'TD-13\.\d+', rest))
            # წყაროდ ითვლება BRD-ის ID, BRD-ის სექცია (მაგ. BRD-2, სადაც როლებს ID არ აქვს) ან გადაწყვეტილება
            # ... ან აღწერითი BRD-ის თავი: „BRD §7“
            if not (B.ANY_ID.search(rest) or re.search(r'\bBRD-\d+\b', rest) or re.search(r'BRD\s*§\s*\d+', rest) or has_dec):
                R.add('WARN', n, '%s-ს წყარო არ აქვს: არც BRD-ის ID, არც გადაწყვეტილება (TD-13.n)' % i)
            if not outline and 5 <= sec <= 12 and i not in in_matrix and not has_dec:
                R.add('WARN', n, '%s არ ჩანს TD-16-ში: ან რომელიმე მოთხოვნას ასრულებს, ან ზედმეტია' % i)
            if sec >= 4:
                for j in B.ANY_ID.findall(rest):
                    if attrs.get(j) in ('არ შედის', 'გადასაწყვეტია'):
                        R.add('WARN', n, '%s-ის წყაროა %s, რომელიც BRD-3-ის სიაშია „%s“: TD აპროექტებს მხოლოდ იმას, რაც „შედის“' % (i, j, attrs[j]))

    # G. დაშვებები
    marks = [(n, s) for n, l, s in text_rows if '(დაშვება)' in l and s != 2]
    td2 = 0
    for n, l, s in text_rows:
        st = l.strip()
        if s == 2 and st.startswith('|') and not is_sep(st):
            c = cells_of(st)
            if len(c) > 1 and c[1].startswith('დაშვება') and TD_ID.fullmatch(c[0].strip('*` ')):
                td2 += 1
                if not (TQ_ID.search(st) or B.OPEN_ID.search(st)):
                    R.add('ERROR', n, '%s: დაშვებას არ აქვს ღია საკითხის ID (TQ-n, ან BRD-ის NEW-n / CLARIF-n)' % c[0])
    if marks and td2 == 0:
        R.add('ERROR', marks[0][0], 'ტექსტში %d ადგილას წერია „(დაშვება)“, TD-2-ში კი დაშვების სტრიქონი არ არის' % len(marks))
    R.add('INFO', 0, 'დაშვებები: TD-2-ის გარეთ %d სტრიქონში წერია „(დაშვება)“, TD-2-ში %d დაშვებაა. შეადარეთ: ტექსტის ყოველი დაშვება TD-2-შიც უნდა იყოს' % (len(marks), td2))

    # H. ღია საკითხები
    in_15 = set()
    for n, l, s in text_rows:
        if s == 15:
            in_15.update(TQ_ID.findall(l))
            in_15.update(B.OPEN_ID.findall(l))
    if not outline:
        tq_seen = set()
        for n, l, s in text_rows:
            for t in TQ_ID.findall(l):
                if t not in in_15 and t not in tq_seen:
                    tq_seen.add(t)
                    R.add('ERROR', n, '%s ტექსტშია, TD-15-ში კი არ წერია' % t)
        open_brd = sorted(inv['open'], key=B.id_key)
        missing_open = [i for i in open_brd if i not in in_15]
        if open_brd:
            R.add('INFO', 0, 'BRD-ში %d ღია საკითხია; TD-15-ში ნახსენებია %d. დარჩენილი: %s. TD-15-ში ყოველი მათგანი ან სტრიქონია (ცვლის გადაწყვეტას), ან ჩამოთვლილია, როგორც განხილული (არ ცვლის)' % (
                len(open_brd), len(open_brd) - len(missing_open), ', '.join(missing_open) or '-'))

    # I. გადაწყვეტილებები
    dec, cur = {}, None
    for n, l, s in text_rows:
        if s == 13:
            m = re.match(r'^(?:#{2,6}\s+|\*\*)(TD-13\.\d+)\b', l.strip())
            if m:
                cur = m.group(1)
                dec[cur] = [n, '']
            elif cur:
                dec[cur][1] += l + '\n'
    for d in sorted(dec, key=B.id_key):
        n, body = dec[d]
        miss = [p for p in DECISION_PARTS if ('**%s' % p) not in body and (p + ':') not in body]
        if miss:
            R.add('WARN', n, '%s: ჩანაწერს აკლია ნაწილი: %s' % (d, ', '.join(miss)))
        opts = [x for x in body.split('\n') if x.strip().startswith('|') and not is_sep(x)]
        if len(opts) < 3:
            R.add('WARN', n, '%s: ვარიანტების ცხრილში ორი ვარიანტი მაინც უნდა იყოს' % d)
    for n, l, s in text_rows:
        if s == 4 and l.strip().startswith('|') and 'გადახვევა' in l and not re.search(r'TD-13\.\d+', l) and TD_ID.search(cells_of(l)[0]):
            R.add('ERROR', n, 'ნაგულისხმევი სტეკიდან გადახვევას გადაწყვეტილების ჩანაწერი (TD-13.n) არ აქვს')
    if not dec and 13 in found:
        R.add('WARN', found[13], 'TD-13-ში ჩანაწერი არ არის. თუ მნიშვნელოვანი არჩევანი მართლა არ ყოფილა, დაწერეთ ეს და მიზეზი')

    # J. დიაგრამები
    mermaid = sum(1 for n, l, s, code in rows if code and re.match(r'^\s*(```|~~~)\s*mermaid', l))
    if mermaid < 2:
        R.add('WARN', 0, 'დიაგრამა (Mermaid) %d-ია: TD-3-სა და TD-5-ს თითო დიაგრამა მაინც სჭირდება' % mermaid)

    # K. მტკიცე ფორმა
    weak = [(n, l) for n, l, s in text_rows if s is not None and 3 <= s <= 12 and re.search(r'(შესაძლოა|სავარაუდოდ|ალბათ)', l)]
    if weak:
        R.add('INFO', weak[0][0], 'სექციებში TD-3 – TD-12 %d სტრიქონში წერია „შესაძლოა“, „სავარაუდოდ“ ან „ალბათ“: გადაწყვეტა მტკიცე ფორმით იწერება, გაურკვეველი ადგილი კი დაშვება ან ღია საკითხია' % len(weak))

    # L. მოცულობა
    words = sum(len(l.split()) for n, l, s in text_rows)
    if not outline and words > 15000:
        R.add('INFO', 0, 'დოკუმენტში დაახლოებით %d სიტყვაა. TD-ს დეველოპერი თავიდან ბოლომდე კითხულობს: შეამოწმეთ, ხომ არ მეორდება ერთი ფაქტი რამდენიმე სექციაში' % words)

    stats = {
        'sections': len([k for k in found if k in SECTIONS]),
        'td_ids': len(defined), 'required': len(required),
        'covered': sum(1 for i in required if i in matrix and (matrix[i][1] or (matrix[i][2] and matrix[i][3]))),
        'decisions': len(dec), 'diagrams': mermaid, 'words': words,
    }
    return R, stats


def main():
    ap = argparse.ArgumentParser(description='TD-ის მექანიკური შემოწმება')
    ap.add_argument('td')
    ap.add_argument('--brd', required=True, help='BRD: .docx, .md ან brd_extract.py-ის შედეგი')
    ap.add_argument('--outline', action='store_true', help='არქიტექტურის მონახაზი: მოწმდება მხოლოდ TD-0 – TD-5 და TD-13')
    a = ap.parse_args()
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    R, st = check(a.td, a.brd, a.outline)
    print('== %s%s' % (os.path.basename(a.td), '  (მონახაზის შემოწმება)' if a.outline else ''))
    print('სექციები: %d/18 · TD-ის ელემენტები: %d · გადაწყვეტილებები: %d · დიაგრამები: %d · სიტყვები: %d' % (
        st['sections'], st['td_ids'], st['decisions'], st['diagrams'], st['words']))
    if not a.outline:
        print('მიკვლევადობა: BRD-ის %d სავალდებულო ელემენტიდან დაფარულია %d' % (st['required'], st['covered']))
    print('%d ERROR, %d WARN, %d INFO' % (R.count('ERROR'), R.count('WARN'), R.count('INFO')))
    order = {'ERROR': 0, 'WARN': 1, 'INFO': 2}
    for level, line, msg in sorted(R.items, key=lambda x: (order[x[0]], x[1])):
        where = ('სტრიქონი %4d' % line) if line else ' ' * 13
        print('%-5s %s  %s' % (level, where, msg))
    sys.exit(1 if R.count('ERROR') else 0)


if __name__ == '__main__':
    main()
