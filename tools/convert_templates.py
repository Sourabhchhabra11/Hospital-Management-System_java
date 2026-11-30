"""Reproducible Jinja -> Thymeleaf conversion for this project's existing templates.
Only template directives change; CSS, assets and JavaScript functions remain intact.
"""
from pathlib import Path
import re, html
SOURCE=Path(__file__).resolve().parents[2]/'hms_final/PROJECT/templates'
TARGET=Path(__file__).resolve().parents[1]/'src/main/resources/templates'

def expression(s):
    s=s.strip()
    s=s.replace('a.discharge_date if a.discharge_date else "—"', 'a.discharge_date != null ? a.discharge_date : \'—\'')
    s=s.replace('p.patient_id != ns.prev_patient_id', '@ui.firstPatient(prescriptions, pStat.index)')
    s=s.replace('current_user.is_authenticated','current_user.is_authenticated')
    s=s.replace('category','flash.category') if s=='category' else s
    s='flash.message' if s=='message' else s
    if s in ('post.time','posts.time'): s='@ui.time('+s+')'
    if s=='post.timestamp':s='@ui.timestamp(post.timestamp)'
    s=s.replace('"Doctor"',"'Doctor'")
    s=s.replace('not a.discharge_date','a.discharge_date == null')
    # collections in Jinja are false when empty
    if s in ('messages','prescriptions'):s='!#lists.isEmpty('+s+')'
    return s

def convert(s):
    s=re.sub(r'{#.*?#}','',s,flags=re.S)
    # Thymeleaf normally quotes attributes. Preserve legacy unquoted input values exactly.
    def unquoted(m):
        before,expr,after=m.groups()
        call="${@ui.legacyInput('"+before.replace("'", "''")+"',"+expression(expr)+",'"+after.replace("'", "''")+"')}"
        return '<th:block th:with="legacyInput='+html.escape(call,quote=True)+'" th:utext="${legacyInput}"></th:block>'
    s=re.sub(r'(<input\b[^<>]*?\bvalue=){{(.*?)}}([^<>]*>)',unquoted,s,flags=re.S)
    # Dynamic attributes: retain literal pieces and replace only substitutions.
    def tag(m):
        t=m.group()
        def attr(a):
            name=a.group(1);value=next(x for x in a.groups()[1:] if x is not None)
            if '{{' not in value:return a.group()
            pieces=re.split(r'({{.*?}})',value,flags=re.S)
            if len(pieces)==3 and pieces[0]==pieces[2]=='':
                val='${'+expression(pieces[1][2:-2])+'}'
            else:
                val='|'+''.join('${'+expression(p[2:-2])+'}' if p.startswith('{{') else p for p in pieces)+'|'
            return f'th:{name}="{html.escape(val,quote=True)}"'
        return re.sub(r'([\w:-]+)\s*=\s*(?:"([^"]*)"|\'([^\']*)\'|({{.*?}}))',attr,t,flags=re.S)
    # Do not treat comparisons in template directives as HTML tags.
    s=re.sub(r'<[A-Za-z][^<>]*>',tag,s)
    tokens=re.split(r'({%.*?%}|{{.*?}})',s,flags=re.S)
    out=[];stack=[]
    for tok in tokens:
        if tok.startswith('{{'):
            out.append('<th:block th:text="'+html.escape('${'+expression(tok[2:-2])+'}',quote=True)+'"></th:block>')
        elif tok.startswith('{%'):
            cmd=tok[2:-2].strip()
            if cmd.startswith(('with ','endwith','set ')):continue
            if cmd.startswith('if '):
                expr=expression(cmd[3:]);stack.append(['if',[expr]])
                out.append('<th:block th:if="'+html.escape('${'+expr+'}',quote=True)+'">')
            elif cmd.startswith('for '):
                names,collection=cmd[4:].split(' in ',1)
                if names=='category, message': names,collection='flash','messages'
                stack.append(['for',collection])
                out.append(f'<th:block th:each="{names}, {names}Stat : ${{{collection}}}">')
            elif cmd.startswith('elif '):
                expr=expression(cmd[5:]);previous=stack[-1][1]
                condition='!('+ ' or '.join('('+x+')' for x in previous)+') and ('+expr+')'
                previous.append(expr)
                out.append('</th:block><th:block th:if="'+html.escape('${'+condition+'}',quote=True)+'">')
            elif cmd=='else':
                kind,detail=stack[-1]
                if kind=='for':condition='#lists.isEmpty('+detail+')'
                else:condition='!('+ ' or '.join('('+x+')' for x in detail)+')'
                out.append('</th:block><th:block th:if="'+html.escape('${'+condition+'}',quote=True)+'">')
            elif cmd in ('endif','endfor'):stack.pop();out.append('</th:block>')
            else:raise ValueError(cmd)
        else:out.append(tok)
    if stack:raise ValueError(stack)
    return ''.join(out)

base=(SOURCE/'base.html').read_text()
base=base.replace('<html lang="en">','<html lang="en" xmlns:th="http://www.thymeleaf.org" th:fragment="page(title, content)">')
base=re.sub(r'{% block css %}.*?{% endblock css %}','',base,flags=re.S)
base=re.sub(r'{% block title %}.*?{% endblock title %}','',base,flags=re.S)
base=base.replace('<title></title>','<title th:text="${title}"></title>')
base=re.sub(r'{% block body %}.*?{% endblock body %}','<th:block th:replace="${content}"></th:block>',base,flags=re.S)
(TARGET/'base.html').write_text(convert(base))
for path in SOURCE.glob('*.html'):
    if path.name=='base.html':continue
    s=path.read_text()
    title=re.search(r'{% block title %}(.*?){% endblock title %}',s,re.S).group(1).strip()
    body=re.search(r'{% block body %}(.*?){% endblock body %}',s,re.S).group(1)
    # Jinja inside a JS template string must emit literal option markup, not a th:block string.
    # Render identical options in a hidden template fragment and inline its HTML with Thymeleaf.
    if path.name=='add_prescription.html':
        pattern=r'  const medicineOptions = `.*?  `;'
        original=re.search(pattern,body,re.S).group()
        options=re.search(r'`(.*)`;',original,re.S).group(1)
        body=re.sub(pattern,'  const medicineOptions = /*[[${medicineOptionsHtml}]]*/ "";',body,flags=re.S)
        # Populate medicineOptionsHtml in the view interceptor using a dedicated Thymeleaf fragment.
        body=body.replace('<script>','<script th:inline="javascript">')
        (TARGET/'medicine_options.html').write_text(convert(options))
    page='<!doctype html>\n<html xmlns:th="http://www.thymeleaf.org" th:replace="~{base :: page(\''+title+'\', ~{::content})}">\n<th:block th:fragment="content">'+convert(body)+'</th:block>\n</html>\n'
    # Missing bookings render empty Jinja attributes; keep GET /edit/missing renderable.
    if path.name=='edit.html':
        page=re.sub(r'\bposts\.(\w+)',r'posts?.\1',page)
        page=page.replace('${posts?.pid}',"${posts?.pid ?: ''}")
    (TARGET/path.name).write_text(page)
