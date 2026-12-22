# -*- coding: utf-8 -*-
"""brd_extract.py: BRD-ის ტექსტი და ID-ების სია.

გამოყენება:
    py -I brd_extract.py <BRD.docx | BRD.md> [--out td-work/brd.md] [--inventory td-work/inventory.md]

.docx ფაილიდან იღებს ტექსტს (სათაურები, აბზაცები, სიები, ცხრილები) Markdown-ის სახით და
ადგენს BRD-ის ყველა ID-ის სიას: BRD-n.m, BRD-5.n.m, BR-<სფერო>-NN, GLOBAL-NN, NEW-n, CLARIF-n.
მუშაობს მხოლოდ სტანდარტული ბიბლიოთეკით.
"""
import sys, os, re, io, zipfile, html, argparse

BRD_ID = re.compile(r'(?<![\w.-])BRD-(\d+)\.(\d+)(?:\.(\d+))?(?![\w]|\.\d)')
RULE_ID = re.compile(r'(?<![\w-])(?:BR-[A-Z]{2,5}-\d{1,3}|GLOBAL-\d{1,3})(?![\w-])')
OPEN_ID = re.compile(r'(?<![\w-])(?:NEW|CLARIF)-\d+(?![\w-])')
ANY_ID = re.compile(r'(?<![\w.-])(?:BRD-\d+\.\d+(?:\.\d+)?(?![\w]|\.\d)|(?:BR-[A-Z]{2,5}|GLOBAL|NEW|CLARIF)-\d+(?![\w-]))')

KINDS = [
    ('goal', 'ბიზნესმიზნები (BRD-1)', False),
    ('scope', 'ფარგლები (BRD-3)', False),
    ('process', 'ბიზნესპროცესები (BRD-4)', True),
    ('requirement', 'ფუნქციური მოთხოვნები (BRD-5)', True),
    ('rule', 'ბიზნესწესები (BRD-6)', True),
    ('data', 'მონაცემთა ობიექტები (BRD-7)', True),
    ('integration', 'ინტეგრაციები (BRD-8)', True),
    ('nfr', 'არაფუნქციური მოთხოვნები (BRD-9)', True),
    ('constraint', 'შეზღუდვები, დაშვებები, დამოკიდებულებები (BRD-10)', False),
    ('acceptance', 'მიღების სცენარები (BRD-12)', True),
    ('open', 'ღია საკითხები (NEW, CLARIF)', False),
    ('other', 'სხვა', False),
]
SECTION_KIND = {1: 'goal', 3: 'scope', 4: 'process', 5: 'requirement', 7: 'data', 8: 'integration',
                9: 'nfr', 10: 'constraint', 12: 'acceptance'}
REQUIRED_KINDS = {k for k, _, req in KINDS if req}


def _ptext(p):
    p = re.sub(r'<w:(?:tab|br|cr)(?:\s[^>]*)?/>', ' ', p)
    return html.unescape(''.join(re.findall(r'<w:t(?:\s[^>]*)?>([^<]*)</w:t>', p)))


def docx_to_md(path):
    """Word-ის ფაილის ტექსტი Markdown-ის სახით."""
    z = zipfile.ZipFile(path)
    doc = z.read('word/document.xml').decode('utf-8')
    body = doc[doc.find('<w:body'):]
    out = []
    for m in re.finditer(r'<w:tbl[ >].*?</w:tbl>|<w:p[ >].*?</w:p>', body, re.S):
        b = m.group(0)
        if b.startswith('<w:tbl'):
            rows = re.findall(r'<w:tr[ >].*?</w:tr>', b, re.S)
            first = True
            for r in rows:
                cells = []
                for c in re.findall(r'<w:tc[ >].*?</w:tc>', r, re.S):
                    ps = [_ptext(p).strip() for p in re.findall(r'<w:p[ >].*?</w:p>', c, re.S)]
                    cells.append(' / '.join(t for t in ps if t).replace('|', '/'))
                out.append('| ' + ' | '.join(cells) + ' |')
                if first:
                    out.append('|' + '---|' * len(cells))
                    first = False
            out.append('')
            continue
        t = _ptext(b).strip()
        if not t:
            continue
        s = re.search(r'<w:pStyle w:val="([^"]+)"', b)
        style = s.group(1) if s else ''
        h = re.match(r'Heading(\d)', style)
        if h:
            out.append('')
            out.append('#' * int(h.group(1)) + ' ' + t)
            out.append('')
        elif '<w:numPr>' in b:
            out.append('- ' + t)
        else:
            out.append(t)
            out.append('')
    return '\n'.join(out)


def read_brd(path):
    ext = os.path.splitext(path)[1].lower()
    if ext in ('.docx', '.dotx'):
        return docx_to_md(path)
    with io.open(path, encoding='utf-8-sig') as f:
        return f.read()


def id_key(i):
    return [int(x) if x.isdigit() else x for x in re.split(r'[-.]', i)]


def kind_of(i):
    if i.startswith('BR-') or i.startswith('GLOBAL-'):
        return 'rule'
    if i.startswith('NEW-') or i.startswith('CLARIF-'):
        return 'open'
    m = BRD_ID.match(i)
    if m:
        return SECTION_KIND.get(int(m.group(1)), 'other')
    return 'other'


def _title(cells):
    """სათაური ცხრილის სტრიქონიდან: მოკლე მეორე უჯრას (კატეგორია, ტიპი) მესამეც ემატება."""
    if len(cells) < 2:
        return ''
    t = cells[1]
    if len(t) <= 22 and len(cells) > 2 and cells[2]:
        t = t + ': ' + cells[2]
    return t


def inventory(text):
    """აბრუნებს: {kind: {id: სათაური}} და ყველა ნახსენები ID-ის სიმრავლეს."""
    titles, mentioned = {}, set()
    for line in text.split('\n'):
        ids = ANY_ID.findall(line)
        if not ids:
            continue
        mentioned.update(ids)
        s = line.strip()
        if s.startswith('|'):
            cells = [c.strip() for c in s.strip('|').split('|')]
            m = ANY_ID.match(cells[0].strip('*` '))
            if m and m.group(0) not in titles and len(cells) > 1:
                titles[m.group(0)] = _title(cells)
        else:
            s2 = s.lstrip('#-*> ').strip()
            m = ANY_ID.match(s2)
            if m and m.group(0) not in titles:
                rest = s2[m.end():].strip(' .:*-–')
                if rest:
                    titles[m.group(0)] = rest
    inv = {k: {} for k, _, _ in KINDS}
    for i in mentioned:
        inv[kind_of(i)][i] = titles.get(i, '')
    # BRD-5: ჯგუფის ნომერი (BRD-5.n) მოთხოვნა არ არის, თუ მას აქვს BRD-5.n.m
    req = inv['requirement']
    groups = {i for i in req if i.count('.') == 1 and any(j.startswith(i + '.') for j in req)}
    inv['requirement_groups'] = {i: req.pop(i) for i in sorted(groups, key=id_key)}
    return inv, mentioned


RULE_STATUSES = ('დადასტურებული', 'გადასამოწმებელი', 'დაუფარავი')
SEVERITIES = ('BLOCKING', 'HIGH', 'MEDIUM', 'LOW')


def attributes(text):
    """ID-ის თვისება, რომელიც გადაწყვეტას ცვლის: წესის სტატუსი, ფარგლების სია, ღია საკითხის ხარისხი."""
    attrs, header = {}, []
    lines = text.split('\n')
    for n, line in enumerate(lines):
        s = line.strip()
        if not s.startswith('|'):
            continue
        cells = [c.strip() for c in s.strip('|').split('|')]
        if n + 1 < len(lines) and set(lines[n + 1].strip()) <= set('|-: ') and '---' in lines[n + 1]:
            header = cells
            continue
        m = ANY_ID.match(cells[0].strip('*` '))
        if not m:
            continue
        i, k = m.group(0), kind_of(m.group(0))
        if i in attrs:
            continue
        if k == 'rule':
            for st in RULE_STATUSES:
                if any(c.startswith(st) for c in cells[1:]):
                    attrs[i] = st
                    break
        elif k == 'scope' and len(header) > 1:
            h = header[1]
            attrs[i] = 'არ შედის' if 'არ შედის' in h else 'შედის' if 'შედის' in h else 'გადასაწყვეტია'
        elif k == 'open':
            for sv in SEVERITIES:
                if sv in cells[1:]:
                    attrs[i] = sv
                    break
        elif k == 'constraint' and len(cells) > 1:
            attrs[i] = cells[1]
    return attrs


def required_ids(inv):
    out = []
    for k in REQUIRED_KINDS:
        out.extend(inv[k].keys())
    return sorted(out, key=id_key)


def short(t, n=90):
    t = re.sub(r'\s+', ' ', t.replace('**', '')).strip()
    return t if len(t) <= n else t[:n - 1].rstrip() + '…'


def inventory_md(inv, source, attrs=None):
    attrs = attrs or {}
    out = ['# BRD-ის ID-ების სია', '', 'წყარო: ' + source, '',
           'ამ სიით ივსება TD-16. სვეტი „TD-16“ აჩვენებს, სავალდებულოა თუ არა ID-ის სტრიქონი მიკვლევადობის ცხრილში. '
           'სვეტი „სტატუსი“ აჩვენებს იმას, რაც გადაწყვეტას ცვლის: წესის სტატუსს, ფარგლების სიას („შედის“, „არ შედის“, „გადასაწყვეტია“), '
           'ღია საკითხის მნიშვნელობის ხარისხს. მომხმარებლის როლებს (BRD-2) ID არ აქვს: ისინი BRD-ის ტექსტიდან ამოიწერება.', '']
    total = 0
    for k, label, req in KINDS:
        items = inv.get(k) or {}
        if not items:
            continue
        out += ['## %s: %d' % (label, len(items)), '', '| ID | რა არის | სტატუსი | TD-16 |', '|---|---|---|---|']
        for i in sorted(items, key=id_key):
            out.append('| %s | %s | %s | %s |' % (i, short(items[i]).replace('|', '/') or '(სათაური ვერ მოიძებნა: ნახეთ BRD)',
                                                 attrs.get(i, '-'), 'სავალდებულო' if req else '-'))
            total += 1
        out.append('')
        if k == 'requirement' and inv.get('requirement_groups'):
            out += ['ჯგუფები (TD-5-ში ყოველი ჯგუფი ერთ ნაწილს მაინც ეკუთვნის): ' +
                    ', '.join(inv['requirement_groups'].keys()), '']
    out.insert(4, 'სულ: %d ID; მათგან TD-16-ში სავალდებულოა %d.' % (total, len(required_ids(inv))))
    out.insert(5, '')
    return '\n'.join(out)


def main():
    ap = argparse.ArgumentParser(description='BRD-ის ტექსტი და ID-ების სია')
    ap.add_argument('brd')
    ap.add_argument('--out', help='სად ჩაიწეროს BRD-ის ტექსტი (Markdown)')
    ap.add_argument('--inventory', help='სად ჩაიწეროს ID-ების სია (Markdown)')
    a = ap.parse_args()
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    text = read_brd(a.brd)
    inv, _ = inventory(text)
    for path, content in ((a.out, text), (a.inventory, inventory_md(inv, os.path.basename(a.brd), attributes(text)))):
        if path:
            d = os.path.dirname(os.path.abspath(path))
            if not os.path.isdir(d):
                os.makedirs(d)
            with io.open(path, 'w', encoding='utf-8', newline='\n') as f:
                f.write(content + '\n')
    print('BRD წაკითხულია: %d სიმბოლო.' % len(text))
    for k, label, req in KINDS:
        if inv.get(k):
            print('  %-55s %3d%s' % (label, len(inv[k]), '  (TD-16-ში სავალდებულო)' if req else ''))
    print('TD-16-ში სავალდებულო სტრიქონები: %d' % len(required_ids(inv)))
    if len(required_ids(inv)) == 0:
        print('ყურადღება: BRD-ში ID-ები (BRD-5.n.m, BR-<სფერო>-NN) ვერ მოიძებნა. ეს BRD Softgen-ის შაბლონის '
              'ფორმატში არ არის. TD-ს სჭირდება შაბლონის ფორმატის BRD: მიკვლევადობა ID-ებს ეყრდნობა. '
              'სთხოვეთ მენტორს ან ლიდს BRD-ის ვერსია ID-ებით.')
    if a.out:
        print('ტექსტი: ' + a.out)
    if a.inventory:
        print('ID-ების სია: ' + a.inventory)


if __name__ == '__main__':
    main()
