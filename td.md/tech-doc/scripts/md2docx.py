# -*- coding: utf-8 -*-
"""md2docx.py: Markdown -> Word (.docx) Softgen-ის სტილებით.

გამოყენება:
    py -I md2docx.py <შემავალი.md> <გამომავალი.docx> [--title "სათაური"] [--footer "ქვედა კოლონტიტული"]
                     [--diagrams საქაღალდე] [--template სტილების.docx]

სტილებს იღებს ფაილიდან assets/softgen-template.docx. იცნობს: სათაურებს (#, ##, ###, ####), აბზაცებს,
სიებს (-, 1., - [ ]), ცხრილებს, ციტატას (>), კოდის ბლოკს, **მუქს**, `კოდს`, ბმულს, სურათს.
Mermaid დიაგრამა Word-ში კოდად რჩება, თუ --diagrams საქაღალდეში არ დევს მისი სურათი:
diagram-1.png, diagram-2.png ... (ნომერი დიაგრამის რიგია დოკუმენტში).
მუშაობს მხოლოდ სტანდარტული ბიბლიოთეკით.
"""
import sys, os, re, io, zipfile, struct, argparse, datetime
from xml.sax.saxutils import escape
from xml.etree import ElementTree as ET

W_TOTAL = 9835            # ტექსტის სიგანე, twip
BULLET, CHECK = 1001, 1004
DECIMAL_ABS = 99411
HL = re.compile(r'(NEW-\d+|TQ-\d+|<[^<>\n`]+>)')
LINK = re.compile(r'(?<!!)\[([^\]]+)\]\(([^)\s]+)\)')
EMU_PER_PX = 9525
MAX_IMG_EMU = int(6.6 * 914400)


def run(text, bold=False, hl=False, code=False, sz=None):
    if text == '':
        return ''
    rpr = ''
    if code:
        rpr += '<w:rStyle w:val="VerbatimChar" />'
    elif hl:
        rpr += '<w:rStyle w:val="Placeholder" />'
    if bold:
        rpr += '<w:b /><w:bCs />'
    if sz:
        rpr += '<w:sz w:val="%d" /><w:szCs w:val="%d" />' % (sz, sz)
    if hl:
        rpr += '<w:highlight w:val="yellow" />'
    rpr += '<w:lang w:val="ka" />'
    return '<w:r><w:rPr>%s</w:rPr><w:t xml:space="preserve">%s</w:t></w:r>' % (rpr, escape(text))


def inline(text, sz=None, bold=False):
    text = LINK.sub(lambda m: m.group(1) if m.group(1) == m.group(2) else '%s (%s)' % (m.group(1), m.group(2)), text)
    out, b = [], bold
    for part in re.split(r'(`[^`]+`)', text):
        if len(part) > 2 and part[0] == '`' and part[-1] == '`':
            c = part[1:-1]
            out.append(run(c, bold=b, code=True, hl=bool(re.fullmatch(r'<[^<>]+>', c)), sz=sz))
            continue
        for i, seg in enumerate(part.split('**')):
            if i > 0:
                b = not b
            for j, p in enumerate(HL.split(seg)):
                out.append(run(p, bold=b, hl=(j % 2 == 1), sz=sz))
    return ''.join(out)


def para(text, style='BodyText', num=None, lvl=0, sz=None, bold=False, keep=False):
    ppr = '<w:pStyle w:val="%s" />' % style
    if keep:
        ppr += '<w:keepNext />'
    if num:
        ppr += '<w:numPr><w:ilvl w:val="%d" /><w:numId w:val="%d" /></w:numPr>' % (lvl, num)
    return '<w:p><w:pPr>%s</w:pPr>%s</w:p>' % (ppr, inline(text, sz, bold))


def code_para(lines):
    runs = []
    for i, ln in enumerate(lines):
        if i:
            runs.append('<w:r><w:br /></w:r>')
        if ln:
            runs.append('<w:r><w:rPr><w:rStyle w:val="VerbatimChar" /></w:rPr><w:t xml:space="preserve">%s</w:t></w:r>' % escape(ln))
    return '<w:p><w:pPr><w:pStyle w:val="SourceCode" /></w:pPr>%s</w:p>' % ''.join(runs)


def cell(text, width, header, sz):
    tcpr = '<w:tcW w:w="%d" w:type="dxa" />' % width
    if header:
        tcpr += '<w:shd w:val="clear" w:fill="E8EEF9" /><w:vAlign w:val="center" />'
    else:
        tcpr += '<w:vAlign w:val="top" />'
    return '<w:tc><w:tcPr>%s</w:tcPr>%s</w:tc>' % (tcpr, para(text, 'Compact', sz=sz, bold=header, keep=header))


def plain_len(t):
    return len(re.sub(r'[`*]', '', t))


def table(headers, rows):
    n = len(headers)
    sz = 16 if n >= 7 else 18 if n >= 5 else 20
    per_char = sz * 6.2          # სიმბოლოს საშუალო სიგანე, twip
    weights, mins = [], []
    for i in range(n):
        texts = [re.sub(r'[`*]', '', x) for x in [headers[i]] + [r[i] for r in rows]]
        longest = max(len(t) for t in texts)
        # ყველაზე გრძელი სიტყვა (ID-ის ჩათვლით) ერთ სტრიქონში უნდა ეტეოდეს
        word = max([max([len(w) for w in t.split()] or [0]) for t in texts])
        mins.append(int(min(word, 16) * per_char) + 230)
        weights.append(max(min(longest, 60) - min(word, 16), 1))
    if sum(mins) >= W_TOTAL:
        tot = float(sum(mins))
        widths = [int(W_TOTAL * m / tot) for m in mins]
    else:
        rest, tot = W_TOTAL - sum(mins), float(sum(weights))
        widths = [mins[i] + int(rest * weights[i] / tot) for i in range(n)]
    widths[-1] += W_TOTAL - sum(widths)
    b = '<w:%s w:val="single" w:sz="4" w:color="D9D9D9" />'
    borders = ''.join(b % k for k in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV'))
    mar = ''.join('<w:%s w:w="90" w:type="dxa" />' % k for k in ('top', 'left', 'bottom', 'right'))
    x = ['<w:tbl><w:tblPr><w:tblStyle w:val="Table" /><w:tblW w:w="%d" w:type="dxa" />'
         '<w:tblBorders>%s</w:tblBorders><w:tblLayout w:type="fixed" /><w:tblCellMar>%s</w:tblCellMar>'
         '<w:tblLook w:val="0020" w:firstRow="1" w:lastRow="0" w:firstColumn="0" w:lastColumn="0" w:noHBand="0" w:noVBand="0" />'
         '</w:tblPr>' % (W_TOTAL, borders, mar)]
    x.append('<w:tblGrid>%s</w:tblGrid>' % ''.join('<w:gridCol w:w="%d" />' % w for w in widths))
    x.append('<w:tr><w:trPr><w:tblHeader /></w:trPr>%s</w:tr>' % ''.join(cell(h, widths[i], True, sz) for i, h in enumerate(headers)))
    for r in rows:
        long_row = sum(plain_len(c) for c in r) > 700
        trpr = '' if long_row else '<w:trPr><w:cantSplit /></w:trPr>'
        x.append('<w:tr>%s%s</w:tr>' % (trpr, ''.join(cell(c, widths[i], False, sz) for i, c in enumerate(r))))
    x.append('</w:tbl>')
    return ''.join(x)


def png_size(data):
    if data[:8] != b'\x89PNG\r\n\x1a\n':
        raise ValueError('სურათი PNG ფორმატში უნდა იყოს')
    return struct.unpack('>II', data[16:24])


def image_para(rid, cx, cy, n):
    return ('<w:p><w:pPr><w:pStyle w:val="CaptionedFigure" /></w:pPr><w:r><w:drawing>'
            '<wp:inline xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" distT="0" distB="0" distL="0" distR="0">'
            '<wp:extent cx="%d" cy="%d" /><wp:docPr id="%d" name="Picture %d" />'
            '<a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">'
            '<a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">'
            '<pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">'
            '<pic:nvPicPr><pic:cNvPr id="%d" name="Picture %d" /><pic:cNvPicPr /></pic:nvPicPr>'
            '<pic:blipFill><a:blip r:embed="%s" /><a:stretch><a:fillRect /></a:stretch></pic:blipFill>'
            '<pic:spPr><a:xfrm><a:off x="0" y="0" /><a:ext cx="%d" cy="%d" /></a:xfrm>'
            '<a:prstGeom prst="rect"><a:avLst /></a:prstGeom></pic:spPr>'
            '</pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r></w:p>'
            % (cx, cy, 100 + n, n, 100 + n, n, rid, cx, cy))


def split_row(line):
    s = line.strip()
    if s.startswith('|'):
        s = s[1:]
    if s.endswith('|') and not s.endswith('\\|'):
        s = s[:-1]
    cells, cur, in_code, i = [], '', False, 0
    while i < len(s):
        ch = s[i]
        if ch == '\\' and i + 1 < len(s) and s[i + 1] == '|':
            cur += '|'
            i += 2
            continue
        if ch == '`':
            in_code = not in_code
        if ch == '|' and not in_code:
            cells.append(cur.strip())
            cur = ''
        else:
            cur += ch
        i += 1
    cells.append(cur.strip())
    return cells


LIST_RE = re.compile(r'^(\s*)([-*+]|\d+[.)])\s+(.*)$')
FENCE_RE = re.compile(r'^\s*(```+|~~~+)\s*([\w-]*)\s*$')
HEAD_RE = re.compile(r'^(#{1,6})\s+(.*?)\s*#*\s*$')
IMG_RE = re.compile(r'^!\[([^\]]*)\]\(([^)]+)\)\s*$')
SEP_RE = re.compile(r'^\s*\|?\s*:?-{3,}:?\s*(\|\s*:?-{3,}:?\s*)*\|?\s*$')


def parse(md):
    lines = md.replace('\r\n', '\n').replace('\t', '    ').split('\n')
    blocks, i, n = [], 0, len(lines)

    def starts_block(ln):
        return (ln.strip() == '' or FENCE_RE.match(ln) or HEAD_RE.match(ln) or ln.lstrip().startswith('|')
                or ln.startswith('>') or LIST_RE.match(ln) or IMG_RE.match(ln.strip()))

    while i < n:
        ln = lines[i]
        if ln.strip() == '':
            i += 1
            continue
        m = FENCE_RE.match(ln)
        if m:
            body, i = [], i + 1
            close = re.compile(r'^\s*%s{3,}\s*$' % re.escape(m.group(1)[0]))
            while i < n and not close.match(lines[i]):
                body.append(lines[i])
                i += 1
            i += 1
            blocks.append(('code', m.group(2).lower(), body))
            continue
        m = HEAD_RE.match(ln)
        if m:
            blocks.append(('h', len(m.group(1)), m.group(2)))
            i += 1
            continue
        if re.match(r'^\s*(-{3,}|\*{3,}|_{3,})\s*$', ln):
            i += 1
            continue
        if ln.lstrip().startswith('|'):
            rows = []
            while i < n and lines[i].lstrip().startswith('|'):
                if not SEP_RE.match(lines[i]):
                    rows.append(split_row(lines[i]))
                i += 1
            width = len(rows[0])
            rows = [(r + [''] * width)[:width] for r in rows]
            blocks.append(('table', rows[0], rows[1:]))
            continue
        if ln.startswith('>'):
            buf, paras = [], []
            while i < n and lines[i].startswith('>'):
                t = lines[i][1:].strip()
                if t == '':
                    if buf:
                        paras.append(' '.join(buf))
                        buf = []
                else:
                    buf.append(t)
                i += 1
            if buf:
                paras.append(' '.join(buf))
            blocks.append(('quote', paras))
            continue
        m = IMG_RE.match(ln.strip())
        if m:
            blocks.append(('img', m.group(1), m.group(2)))
            i += 1
            continue
        m = LIST_RE.match(ln)
        if m:
            items = []
            while i < n:
                m = LIST_RE.match(lines[i])
                if m:
                    lvl = 1 if len(m.group(1)) >= 2 else 0
                    text = m.group(3)
                    kind = 'num' if m.group(2)[0].isdigit() else 'bullet'
                    c = re.match(r'^\[([ xX])\]\s+(.*)$', text)
                    if c and kind == 'bullet':
                        kind, text = 'check', c.group(2)
                    items.append([lvl, kind, text])
                    i += 1
                elif lines[i].strip() != '' and lines[i].startswith(' ') and items and not lines[i].lstrip().startswith('|'):
                    items[-1][2] += ' ' + lines[i].strip()
                    i += 1
                else:
                    break
            blocks.append(('list', items))
            continue
        buf = [ln.strip()]
        i += 1
        while i < n and not starts_block(lines[i]):
            buf.append(lines[i].strip())
            i += 1
        blocks.append(('p', ' '.join(buf)))
    return blocks


def build(blocks, diagrams_dir, base_dir):
    x, images, nums = [], [], []
    prev, mermaid_n = None, 0

    def add_image(path):
        with open(path, 'rb') as f:
            data = f.read()
        w, h = png_size(data)
        cx, cy = w * EMU_PER_PX, h * EMU_PER_PX
        if cx > MAX_IMG_EMU:
            cy = int(cy * MAX_IMG_EMU / float(cx))
            cx = MAX_IMG_EMU
        images.append(data)
        k = len(images)
        x.append(image_para('rIdImg%d' % k, cx, cy, k))

    for b in blocks:
        kind = b[0]
        if kind == 'h':
            x.append(para(b[2], 'Heading%d' % min(b[1], 4)))
        elif kind == 'p':
            x.append(para(b[1], 'BodyText' if prev == 'p' else 'FirstParagraph'))
        elif kind == 'quote':
            for t in b[1]:
                x.append(para(t, 'BlockText'))
        elif kind == 'list':
            num_id = None
            for lvl, k, text in b[1]:
                if k == 'check':
                    x.append(para(text, 'Compact', CHECK, 0))
                elif k == 'num':
                    if num_id is None:
                        num_id = 2000 + len(nums)
                        nums.append(num_id)
                    x.append(para(text, 'Compact', num_id, lvl))
                else:
                    x.append(para(text, 'Compact', BULLET, lvl))
        elif kind == 'table':
            if prev == 'table':
                x.append(para('', 'Compact'))
            x.append(table(b[1], b[2]))
        elif kind == 'code':
            done = False
            if b[1] == 'mermaid':
                mermaid_n += 1
                if diagrams_dir:
                    p = os.path.join(diagrams_dir, 'diagram-%d.png' % mermaid_n)
                    if os.path.isfile(p):
                        add_image(p)
                        done = True
            if not done:
                x.append(code_para(b[2]))
        elif kind == 'img':
            p = b[2] if os.path.isabs(b[2]) else os.path.join(base_dir, b[2])
            if os.path.isfile(p):
                add_image(p)
                if b[1]:
                    x.append(para(b[1], 'ImageCaption'))
            else:
                x.append(para('[სურათი ვერ მოიძებნა: %s]' % b[2], 'BodyText'))
        prev = kind
    if prev == 'table':
        x.append(para('', 'Compact'))
    return ''.join(x), images, nums, mermaid_n


def ns_prefix(xml, tag):
    m = re.search(r'<(\w+:)?%s[\s>]' % tag, xml)
    return (m.group(1) or '') if m else ''


def main():
    ap = argparse.ArgumentParser(description='Markdown -> Word, Softgen-ის სტილებით')
    ap.add_argument('src')
    ap.add_argument('out')
    ap.add_argument('--template', default=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'assets', 'softgen-template.docx'))
    ap.add_argument('--title')
    ap.add_argument('--footer')
    ap.add_argument('--diagrams', help='საქაღალდე, სადაც დევს diagram-1.png, diagram-2.png ...')
    a = ap.parse_args()
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

    with io.open(a.src, encoding='utf-8-sig') as f:
        md = f.read()
    blocks = parse(md)
    title = a.title or next((b[2] for b in blocks if b[0] == 'h' and b[1] == 1), os.path.splitext(os.path.basename(a.src))[0])
    today = datetime.date.today().isoformat()
    footer_text = a.footer or '%s · %s' % (title, today)
    body, images, nums, mermaid_n = build(blocks, a.diagrams, os.path.dirname(os.path.abspath(a.src)))

    zin = zipfile.ZipFile(a.template)
    src = zin.read('word/document.xml').decode('utf-8')
    head = src[:src.find('<w:body>') + len('<w:body>')]
    sect = src[src.rfind('<w:sectPr'):]
    new_doc = head + body + sect

    footer = zin.read('word/footer-hub.xml').decode('utf-8')
    footer = re.sub(r'<w:t>.*?</w:t>', lambda m: '<w:t>%s</w:t>' % escape(footer_text), footer, flags=re.S)
    core = zin.read('docProps/core.xml').decode('utf-8')
    core = re.sub(r'<dc:title>.*?</dc:title>|<dc:title\s*/>', lambda m: '<dc:title>%s</dc:title>' % escape(title), core, flags=re.S)
    core = re.sub(r'<dc:subject>.*?</dc:subject>', lambda m: '<dc:subject>%s</dc:subject>' % escape(footer_text), core, flags=re.S)
    core = core.replace('1970-01-01T00:00:00Z', today + 'T00:00:00Z')

    numbering = zin.read('word/numbering.xml').decode('utf-8')
    if nums:
        extra = ''.join('<w:num w:numId="%d"><w:abstractNumId w:val="%d" /><w:lvlOverride w:ilvl="0"><w:startOverride w:val="1" /></w:lvlOverride>'
                        '<w:lvlOverride w:ilvl="1"><w:startOverride w:val="1" /></w:lvlOverride></w:num>' % (k, DECIMAL_ABS) for k in nums)
        numbering = numbering.replace('</w:numbering>', extra + '</w:numbering>')

    rels = zin.read('word/_rels/document.xml.rels').decode('utf-8')
    ctypes = zin.read('[Content_Types].xml').decode('utf-8')
    if images:
        p = ns_prefix(rels, 'Relationship')
        extra = ''.join('<%sRelationship Id="rIdImg%d" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/image%d.png" />'
                        % (p, k, k) for k in range(1, len(images) + 1))
        rels = rels.replace('</%sRelationships>' % p, extra + '</%sRelationships>' % p)
        if 'Extension="png"' not in ctypes:
            p = ns_prefix(ctypes, 'Default')
            ctypes = re.sub(r'(<%sTypes[^>]*>)' % p, lambda m: m.group(1) + '<%sDefault Extension="png" ContentType="image/png" />' % p, ctypes, count=1)

    replace = {'word/document.xml': new_doc, 'word/footer-hub.xml': footer, 'docProps/core.xml': core,
               'word/numbering.xml': numbering, 'word/_rels/document.xml.rels': rels, '[Content_Types].xml': ctypes}
    zout = zipfile.ZipFile(a.out, 'w', zipfile.ZIP_DEFLATED)
    for info in zin.infolist():
        if info.filename.endswith('/'):
            continue
        data = replace[info.filename].encode('utf-8') if info.filename in replace else zin.read(info.filename)
        zout.writestr(info.filename, data)
    for k, data in enumerate(images, 1):
        zout.writestr('word/media/image%d.png' % k, data)
    zout.close()

    z = zipfile.ZipFile(a.out)
    for name in replace:
        ET.fromstring(z.read(name))
    print('მზადაა: %s' % a.out)
    print('აბზაცი: %d · ცხრილი: %d · სურათი: %d · Mermaid დიაგრამა: %d (სურათად: %d)' % (
        new_doc.count('<w:p>'), new_doc.count('<w:tbl>'), len(images), mermaid_n,
        min(len(images), mermaid_n) if a.diagrams else 0))
    if mermaid_n and not images:
        print('შენიშვნა: Mermaid დიაგრამები Word-ში კოდად დარჩა. სურათად ჩასასმელად შეინახეთ ისინი ფაილებად '
              'diagram-1.png, diagram-2.png ... და გაუშვით სკრიპტი პარამეტრით --diagrams <საქაღალდე>.')


if __name__ == '__main__':
    main()
