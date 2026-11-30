# Endpoint compatibility checklist

The Original and Spring columns are identical by design. Automated route-mapping tests compare all 28 declarations; MockMvc tests cover all rendered pages and critical mutations. There are no JSON endpoints. POST bodies use application/x-www-form-urlencoded, including repeated bracketed keys.

| Original method/path | Spring method/path | Login | Request | Response / side effects |
|---|---|---|---|---|
| `GET /` | `GET /` | Public | — | 200 index.html |
| `GET, POST /doctors` | `GET, POST /doctors` | Public | email, doctorname, dept | 200 doctor.html; POST inserts and flashes |
| `GET, POST /patients` | `GET, POST /patients` | Required | email, name, gender, slot, disease, time, date, dept, number | 200 patient.html; POST validates number, saves booking, attempts email |
| `GET /bookings` | `GET /bookings` | Required | — | 200 booking.html; Doctor gets all, others filtered by email |
| `GET, POST /edit/{pid}` | `GET, POST /edit/{pid}` | Required | Path pid; POST: same fields as /patients | GET 200 edit.html; POST 302 /bookings |
| `GET, POST /delete/{pid}` | `GET, POST /delete/{pid}` | Required | Path pid | GET and POST delete; 302 /bookings if no dependent records; otherwise original ORM-compatible 500 |
| `GET, POST /signup` | `GET, POST /signup` | Public | username, usertype, email, password | GET 200 signup.html; duplicate POST 200 signup.html; success POST 200 login.html |
| `GET, POST /login` | `GET, POST /login` | Public | email, password | GET/failure 200 login.html; success 302 / |
| `GET /logout` | `GET /logout` | Required | — | 302 /login; remove login identity |
| `GET /test` | `GET /test` | Public | — | 200 text/html body: My database is Connected OR My db is not Connected |
| `GET /details` | `GET /details` | Required | — | 200 trigers.html, all audit records |
| `GET, POST /search` | `GET, POST /search` | Required | search | 200 index.html; POST exact doctorname match flash |
| `GET /beds` | `GET /beds` | Required | — | 200 beds.html, all beds |
| `GET, POST /beds/add` | `GET, POST /beds/add` | Required | ward_name, room_no, bed_type | GET 200 add_bed.html; POST inserts unoccupied bed, 302 /beds |
| `GET /admissions` | `GET /admissions` | Required | — | 200 admissions.html, all records and current date |
| `GET, POST /admissions/add` | `GET, POST /admissions/add` | Required | patient_id, bed_id, admit_date, optional discharge_date | GET 200 add_admission.html; POST saves admission and occupied bed, 302 /admissions |
| `POST /admissions/discharge/{admission_id}` | `POST /admissions/discharge/{admission_id}` | Required | Path integer admission_id | 302 /admissions; today discharge and free bed; missing ID 404 |
| `GET /medicines` | `GET /medicines` | Required | — | 200 medicines.html; quantity <= reorder_level badge |
| `GET, POST /medicines/add` | `GET, POST /medicines/add` | Required | name, category, quantity, unit_price, reorder_level | GET 200 add_medicine.html; POST 302 /medicines |
| `GET /prescriptions` | `GET /prescriptions` | Required | — | 200 prescriptions.html; patient_id, pres_id order, grouped display |
| `GET, POST /prescriptions/add` | `GET, POST /prescriptions/add` | Required | patient_id, doctor_id, repeated med_id[], dosage[], duration[] | GET 200 add_prescription.html; missing list POST 200 same page; otherwise POST 302 /prescriptions |
| `GET /labtests` | `GET /labtests` | Required | — | 200 lab_tests.html |
| `GET, POST /labtests/add` | `GET, POST /labtests/add` | Required | test_name, normal_range, price | GET 200 add_lab_test.html; POST 302 /labtests |
| `GET /labreports` | `GET /labreports` | Required | — | 200 lab_reports.html; all patients |
| `GET, POST /labreports/add` | `GET, POST /labreports/add` | Required | patient_id, test_id, result, report_date | GET 200 add_lab_report.html; POST 302 /labreports |
| `GET /bills` | `GET /bills` | Required | — | 200 bills.html; all patients |
| `GET, POST /bills/add` | `GET, POST /bills/add` | Required | patient_id, consult_fee, bed_charge, med_charge, lab_charge | GET 200 add_bill.html; POST defaults empty charges to zero; 302 /bills |
| `GET /bills/view/{bill_id}` | `GET /bills/view/{bill_id}` | Required | Path integer bill_id | 200 view_bill.html; missing ID 404 |

- [x] All explicit routes and methods mapped; implicit HEAD for GET and automatic OPTIONS retained.
- [x] Static resources remain at `/static/{filename}`; all 17 original hashes match.
- [x] Protected valid requests redirect anonymous users to `/login?next=...` with the original login-required flash.
- [x] Wrong methods return 405, unknown routes 404; integer path converters reject nonnumeric IDs.
- [x] Redirects return 302, Werkzeug-style HTML, and an absolute Location derived from the request host.
- [x] Login ignores `next` after success and redirects to `/`, as in the source.
- [x] Original public `/doctors`, GET deletion, missing role gates, and booking ownership gaps retained.
- [x] No new API, CSRF, CORS, stock deduction, automatic billing, or upload behavior added.

## Exact flash messages

Categories are the existing Bootstrap alert categories; omitted Python categories use `message`.

| Route/function | Category | Message |
|---|---|---|
| `doctors` | `primary` | Information is Stored |
| `patient` | `message` | Please give 10 digit number |
| `patient` | `info` | Booking Confirmed! A confirmation email has been sent to you. |
| `patient` | `warning` | Booking Confirmed! (Email could not be sent, check mail config.) |
| `edit` | `success` | Slot is Updated |
| `delete` | `danger` | Slot Deleted Successful |
| `signup` | `success` | Signup Success Please Login |
| `signup` | `warning` | Email Already Exist |
| `login` | `primary` | Login Success |
| `login` | `danger` | Invalid credentials |
| `logout` | `warning` | Logout Successful |
| `search` | `info` | Doctor is Available |
| `search` | `danger` | Doctor is Not Available |
| `add_bed` | `success` | Bed added successfully |
| `add_admission` | `success` | Patient admitted successfully |
| `discharge` | `info` | Patient discharged successfully |
| `add_medicine` | `success` | Medicine added successfully |
| `add_prescription` | `success` | f'Prescription saved — {saved} medicine(s) added successfully.' |
| `add_prescription` | `warning` | Please add at least one medicine. |
| `add_lab_test` | `success` | Lab test added successfully |
| `add_lab_report` | `success` | Lab report saved successfully |
| `add_bill` | `success` | f'Bill generated. Total: ₹{bill.total:.2f}' |
| Login-required gate | `message` | Please log in to access this page. |

All messages are kept in the implementation, including the original spelling and punctuation. See VERIFICATION.md for remaining limits on malformed-input and infrastructure behavior.
