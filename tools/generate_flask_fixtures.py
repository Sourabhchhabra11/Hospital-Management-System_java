"""Generate test fixtures using the ORIGINAL Flask 1.1.2 / Jinja 2.11.2 templates.
Run with Flask==1.1.2 Jinja2==2.11.2 Werkzeug==1.0.1 itsdangerous==1.1.0 MarkupSafe==2.0.1.
No original application imports, database writes, or network calls.
"""
from pathlib import Path
from types import SimpleNamespace as NS
from datetime import date, time, datetime
from decimal import Decimal
import json,time as clock
from flask import Flask,render_template
ROOT=Path(__file__).resolve().parents[2]
OUT=ROOT/'spring-boot/src/test/resources/golden'
OUT.mkdir(exist_ok=True)
app=Flask(__name__,instance_path='/tmp/hms-flask-instance',template_folder=str(ROOT/'hms_final/PROJECT/templates'))
app.secret_key='hmsprojects'
users={
 'anonymous':NS(is_authenticated=False,username='',email='',usertype=''),
 'doctor':NS(is_authenticated=True,username='Doctor One',email='doctor@example.com',usertype='Doctor'),
 'patient':NS(is_authenticated=True,username='Patient One',email='patient@example.com',usertype='Patient')}
p1=NS(pid=1,email='patient@example.com',name='Patient One',gender='Male',slot='morning',disease='Fever',time=time(10,30),date=date(2026,11,30),dept='Cardiology',number='1234567890')
p2=NS(pid=2,email='other@example.com',name='Other Patient',gender='Female',slot='evening',disease='Cold',time=time(18),date=date(2026,11,30),dept='Cardiology',number='1234567890')
d=NS(did=1,email='doctor@example.com',doctorname='Doctor One',dept='Cardiology')
b=NS(bed_id=1,ward_name='General Ward',room_no='G-101',bed_type='Standard',is_occupied=False)
meds=[NS(med_id=1,name='Paracetamol',category='Analgesic',quantity=10,unit_price=Decimal('2.50'),reorder_level=10),NS(med_id=2,name='Amoxicillin',category='Antibiotic',quantity=50,unit_price=Decimal('8.00'),reorder_level=5)]
t=NS(test_id=1,test_name='CBC',normal_range='Normal',price=Decimal('250.00'))
bill=NS(bill_id=1,patient=p1,consult_fee=Decimal('100.00'),bed_charge=Decimal('200.00'),med_charge=Decimal('25.00'),lab_charge=Decimal('50.00'),total=375.0)
pages={
 'index':('/',{}),'login':('/login',{}),'signup':('/signup',{}),'doctor':('/doctors',{}),
 'patient':('/patients',{'doct':[d]}),'booking':('/bookings',{}),'edit':('/edit/1',{'posts':p1}),
 'trigers':('/details',{'posts':[]}), 'beds':('/beds',{'beds':[b]}),'add_bed':('/beds/add',{}),
 'admissions':('/admissions',{'admissions':[],'today':date.today()}),'add_admission':('/admissions/add',{'patients':[p1,p2],'beds':[b]}),
 'medicines':('/medicines',{'medicines':meds}),'add_medicine':('/medicines/add',{}),
 'prescriptions':('/prescriptions',{'prescriptions':[]}), 'add_prescription':('/prescriptions/add',{'patients':[p1,p2],'doctors':[d],'medicines':meds}),
 'lab_tests':('/labtests',{'tests':[t]}),'add_lab_test':('/labtests/add',{}),
 'lab_reports':('/labreports',{'reports':[]}), 'add_lab_report':('/labreports/add',{'patients':[p1,p2],'tests':[t]}),
 'bills':('/bills',{'bills':[bill]}),'add_bill':('/bills/add',{'patients':[p1,p2]}),'view_bill':('/bills/view/1',{'bill':bill})}
manifest=[]
with app.test_request_context('/'):
 for role,user in users.items():
  for template,(path,context) in pages.items():
   if role=='anonymous' and template not in ('index','login','signup','doctor'):continue
   context=dict(context)
   if template=='booking':context['query']=[p1,p2] if role=='doctor' else [p1]
   filename=f'{role}-{template}.html'
   (OUT/filename).write_text(render_template(template+'.html',current_user=user,**context))
   manifest.append({'role':role,'path':path,'file':filename})
(OUT/'manifest.json').write_text(json.dumps(manifest,indent=2))
serializer=app.session_interface.get_signing_serializer(app)
sessions=[{}, {'_user_id':'1','_fresh':True,'_id':'existing-fingerprint'}, {'_user_id':'2','_flashes':[('info','Flask → Java ✓')],'payload':'long repeated value '*50}]
fixture={'timestamp':int(clock.time()),'secret':app.secret_key,'vectors':[{'cookie':serializer.dumps(s),'session':json.loads(serializer.serializer.dumps(s))} for s in sessions]}
(ROOT/'spring-boot/src/test/resources/flask-cookies.json').write_text(json.dumps(fixture,ensure_ascii=False,indent=2))
print(f'Generated {len(manifest)} original rendered pages and {len(sessions)} signed cookies.')
