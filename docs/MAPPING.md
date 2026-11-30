# Inventory and mapping

## Scope and decisions

The source is `hms_final/PROJECT/main.py` (one Flask app), `hms_final/hms.sql`, `requirements.txt`, 24 Jinja templates and 17 static assets. There are 28 explicit routes, 12 SQLAlchemy models, no blueprints, no JSON APIs, no standalone service modules, and no supplied tests, deployment files or `.env`.

After analysis, the user confirmed implementation. The implementation uses Java 21, Spring Boot 3.5.16 and Maven, follows the supplied SQL schema when it differs from the model declarations, keeps password equality and existing permissive access rules, and supports existing signed session cookies. It leaves the original folder unchanged and requires no data migration.

## Component mapping

| Flask component | Spring implementation | Compatibility detail |
|---|---|---|
| `app = Flask(...)`, main block | `HmsApplication` | Executable JAR, port 5000 by default |
| `@app.route` functions | `controller/HospitalController` | Same paths and explicit methods; all are HTML controllers except the plain-text `/test` body |
| Inline route logic | `service/HospitalService` | Transaction boundaries surround each original commit; email happens afterward |
| `request.form` / `getlist` | `dto/FormData` / `MultiValueMap` | Preserve original names including bracketed prescription keys; no extra Jakarta constraints |
| SQLAlchemy models | Twelve classes in `entity` | Explicit table/column names; SQL schema types and lengths; generated IDs |
| SQLAlchemy queries | Twelve Spring Data interfaces in `repository` | Explicit JPQL for underscore-named properties and prescription ordering |
| Flask-Login | `SecurityConfig`, `ProtectedRoutes`, `FlaskSessionFilter` | Method-aware login gate; existing role/ownership gaps retained |
| Flask signed sessions | `FlaskSessionCodec`, `FlaskSession` | Flask salt/key derivation, timestamp, compression, tagged flash tuples, same cookie name |
| `current_user` | `dto/CurrentUser`, `ViewConfig` | Anonymous values render empty; exact `Doctor` navigation condition |
| `flash` / `get_flashed_messages` | `FlashMessage`, `FlaskSession`, `ViewConfig` | Same messages/categories; consumption happens after controller logic and before rendering |
| Jinja inheritance/loops/conditions | Thymeleaf templates, `TemplateHelpers` | Shared base fragment, empty-list rows, grouped prescription rows, date/time formatting |
| Inline prescription medicine options | Internal `medicine_options.html` | Same options and JS functions; JavaScript-safe string serialization |
| `/static/...` | Spring MVC resources | All 17 files have matching SHA-256 checksums |
| `redirect`, `url_for` | `FlaskRedirectResolver`, explicit original paths | Werkzeug-style HTML body, 302 status, absolute Location header |
| Flask/Werkzeug error pages | `FlaskExceptionAdvice`, `FlaskErrorController` | Stable 400/404/405/500 HTML; Python debug tracebacks excluded |
| `load_dotenv`, `os.environ` | `EnvironmentConfig`, `application.yml` | Existing variable names; URL credential decoding; optional `.env` path |
| Flask-Mail, `Message` | `BookingMailService`, Spring Mail / Jakarta Mail | Original subject and HTML email; Gmail TLS/587; failure does not roll back booking |
| `date.today()` | `LocalDate.now()` | Match original server timezone during deployment |
| MySQL patient audit triggers | Existing database triggers | No duplicate audit service or entity listener |
| Database FK cascades | Existing database constraints | Existing SQLAlchemy dependent-record delete failure retained; no JPA remove cascade added |
| Celery/schedulers | None | No source jobs to convert |
| CORS/uploads/custom middleware | None added | None exists in the supplied source |

## Models

All IDs are integer identity columns. Unless noted otherwise, the SQL dump defines columns as NOT NULL; the SQLAlchemy declarations are looser for several original models.

| Model/table | ID | Columns and SQL types |
|---|---|---|
| `Test` / `test` | `id` | `name varchar(20)`, `email varchar(20)` |
| `User` / `user` | `id` | `username varchar(50)`, `usertype varchar(50)`, unique `email varchar(50)`, `password varchar(1000)` |
| `Patients` / `patients` | `pid` | `email`, `name`, `gender`, `slot`, `disease`, `dept`: varchar(50); `time TIME`, `date DATE`, `number varchar(12)` |
| `Doctors` / `doctors` | `did` | `email varchar(50)`, `doctorname varchar(50)`, `dept varchar(100)` |
| `Trigr` / `trigr` | `tid` | `pid int`; `email`, `name`, `action`: varchar(50); `timestamp DATETIME` |
| `Bed` / `bed` | `bed_id` | `ward_name varchar(100)`, `room_no varchar(20)`, `bed_type varchar(50)`, `is_occupied tinyint(1)` default 0 |
| `Admission` / `admission` | `admission_id` | `patient_id int` FK, `bed_id int` FK, `admit_date DATE`, nullable `discharge_date DATE` |
| `Medicine` / `medicine` | `med_id` | `name varchar(100)`, `category varchar(100)`, `quantity int` default 0, `unit_price decimal(10,2)`, `reorder_level int` default 10 |
| `Prescription` / `prescription` | `pres_id` | `patient_id`, `doctor_id`, `med_id`: integer FKs; `dosage varchar(100)`, `duration varchar(50)` |
| `LabTest` / `lab_test` | `test_id` | `test_name varchar(100)`, `normal_range varchar(100)`, `price decimal(10,2)` |
| `LabReport` / `lab_report` | `report_id` | `patient_id`, `test_id`: integer FKs; `result TEXT`, `report_date DATE` |
| `Bill` / `bill` | `bill_id` | `patient_id int` FK; `consult_fee`, `bed_charge`, `med_charge`, `lab_charge`: decimal(10,2), default 0; SQL generated stored `total` |

`Bill.total` remains a computed Java floating-point property, as in Python; Hibernate never writes the SQL generated column. Relationships remain read-only associations over the original FK fields, and related entities are accessed through getters so Hibernate proxies initialize correctly.

Three existing triggers write `PATIENT INSERTED`, `PATIENT UPDATED`, and `PATIENT DELETED` into `trigr`. Patient FKs in admission, prescription, lab_report and bill retain their database-level delete cascades.

## Templates and frontend libraries

- Shared: `base.html`.
- Original pages: `index`, `login`, `signup`, `doctor`, `patient`, `booking`, `edit`, `trigers`.
- Management: `beds`, `add_bed`, `admissions`, `add_admission`, `medicines`, `add_medicine`, `prescriptions`, `add_prescription`, `lab_tests`, `add_lab_test`, `lab_reports`, `add_lab_report`, `bills`, `add_bill`, `view_bill`.
- Internal added fragment: `medicine_options.html`.
- Frontend dependencies: Bootstrap 4.5.3, jQuery 3.5.1 Slim, Bootstrap bundle, all original CDN URLs/integrity attributes.
- Static resources: 16 JPEGs and `css/virtualregister.css`.

## Configuration inventory

Original: hardcoded Flask secret, `DATABASE_URL` with MySQL fallback, `MAIL_USERNAME`, `MAIL_PASSWORD`, Gmail SMTP host/port/TLS, `load_dotenv()`, Flask debug launch. `local_server=True` is unused. There is no environment-based CORS, upload, scheduler or logging configuration to port.

Spring: same business environment variables plus optional `SESSION_SECRET`, `PORT`, `HMS_ENV_FILE`, `HMS_JDBC_URL`, `HMS_DB_USERNAME`, `HMS_DB_PASSWORD`, `HMS_HIBERNATE_DIALECT`. Cookie Secure is false by default, matching Flask; it can be configured with `hms.session-cookie-secure`.

## Python library inventory

| Library | Source use | Java equivalent/action |
|---|---|---|
| Flask 1.1.2 | Routing, requests, rendering, redirects, sessions, flash | Spring MVC + compatibility components |
| Flask-SQLAlchemy 2.4.3 / SQLAlchemy 1.3.17 | ORM | Spring Data JPA / Hibernate |
| Flask-Mail 0.9.1 | Confirmation mail | Spring Mail / Jakarta Mail |
| Jinja2 2.11.2 / MarkupSafe 1.1.1 | Templates/escaping | Thymeleaf; explicit legacy attribute escaping |
| mysqlclient 2.0.1 | Database driver | MySQL Connector/J, MariaDB JDBC driver |
| Flask-Login (not declared) | Session authentication | Spring Security + Flask cookie codec |
| python-dotenv (not declared) | `.env` loading | `EnvironmentConfig` |
| Werkzeug (not explicitly pinned) | Password helpers imported but unused; Flask HTTP behavior | Existing password comparison + compatibility redirect/error pages |
| future 0.18.2, jmespath 0.9.5, Js2Py 0.70, MarkupPy 1.14, Naked 0.1.31, packaging 20.4, Pillow 7.1.1, pipenv 2018.11.26, pipwin 0.5.0, pyttsx3 2.90, pytz 2020.1, pywin32 228, sqlparse 0.3.1 | Declared but no direct application use | No Java replacement needed |
| `json`, Flask `session`, password hash helpers | Imported but unused in route logic | No new behavior added |

Spring Boot 3.5 supports Java 21: <https://docs.spring.io/spring-boot/3.5/system-requirements.html>. Cookie signing references: <https://itsdangerous.palletsprojects.com/en/stable/signer/> and original Flask 1.1.2 runtime fixtures.

Patient deletion compatibility: the original SQLAlchemy backrefs attempt to set dependent foreign keys to NULL before deletion. Because those columns are NOT NULL, the original route returns 500 and leaves the patient intact when admissions, prescriptions, reports, or bills exist. This was reproduced against the original Flask/SQLAlchemy versions on temporary MySQL and is preserved explicitly. Direct SQL deletes still use the existing database cascades and triggers.
