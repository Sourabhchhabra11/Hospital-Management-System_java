# HMS Spring Boot migration

Java 21, Spring Boot 3.5.16, Maven. The original Flask application remains in `../hms_final` and has not been modified.

## Run against your existing database

Requirements: JDK 21 or later, Maven 3.6.3+, and the existing MySQL/MariaDB database with all 12 tables and its patient audit triggers. Java 21 is the compilation target.

From this folder:

```bash
cp .env.example .env
# Edit DATABASE_URL, MAIL_USERNAME and MAIL_PASSWORD in .env.
mvn clean verify
mvn spring-boot:run
```

Open <http://localhost:5000>. Alternatively run `./run.sh`.

To reuse the existing Flask environment file instead of making another:

```bash
HMS_ENV_FILE=/absolute/path/to/your/existing/.env mvn spring-boot:run
```

To build and run the executable JAR:

```bash
mvn clean verify
java -jar target/hms-1.0.0.jar
```

Run commands from this folder so `.env` resolves consistently. Process environment variables override `.env`. The loader supports plain `KEY=value`, `export KEY=value`, quoted values, and unquoted inline comments; it does not expand `${OTHER_VARIABLE}` inside `.env` values. The database defaults to the original `mysql://root:@localhost/hmdbms_final`.

Supported database configurations:

- `DATABASE_URL=mysql://user:password@host:3306/database` (percent-encode reserved characters in credentials).
- `DATABASE_URL=mariadb://user:password@host:3306/database` with `HMS_HIBERNATE_DIALECT=org.hibernate.dialect.MariaDBDialect` for MariaDB-specific dialect behavior.
- Or set `HMS_JDBC_URL`, `HMS_DB_USERNAME`, and `HMS_DB_PASSWORD` directly. This is useful for JDBC-specific options.
- `PORT` defaults to `5000`.

The production configuration uses `ddl-auto: none` and `spring.sql.init.mode: never`. **It never creates/updates tables, imports sample data, or rewrites passwords.** Do not import `hms.sql` into an existing populated database for this migration. Its historical table-creation order also needs adjustment for a fresh import; test-only schemas place primary keys before foreign keys.

Keep the JVM/server timezone equal to the original Flask server timezone so `date.today()` and discharge dates agree. For example, if the original server uses India time:

```bash
java -Duser.timezone=Asia/Kolkata -jar target/hms-1.0.0.jar
```

## What was preserved

All 28 application paths and their methods, existing HTML form field names, redirects, flash messages/categories, the public doctor-registration route, booking visibility, permissive access rules, the 10-character booking phone check, prescription list truncation/blank-ID behavior, bed state changes, manual billing, and synchronous confirmation mail behavior.

The 24 Jinja templates are converted to Thymeleaf, with one additional internal medicine-options fragment. All 17 static files are copied byte for byte. Bootstrap/jQuery URLs, CSS, labels, navigation, confirmation dialogs, receipt printing, and prescription-row JavaScript functions are retained. The medicine-options constant uses Thymeleaf JavaScript serialization to emit the same options safely. Legacy unquoted input attributes are deliberately preserved to retain browser parsing behavior, even for values containing spaces. Relative asset paths are also retained.

`SESSION_SECRET` defaults to the original Flask secret. Keeping the secret, cookie name (`session`), hostname and path preserves compatible existing signed Flask login cookies. The implementation reads/writes Flask's HMAC-SHA1 URL-safe timed cookies, compressed payloads and tagged flash tuples; it does not replace them with `JSESSIONID`. There is no new JWT, CSRF token, CORS policy, role restriction, or upload feature.

Passwords retain the original equality comparison and plaintext signup storage. Existing hash strings remain untouched and behave as they do in the supplied Flask source; hash verification was not added.

See [mapping and inventory](docs/MAPPING.md), [endpoint checklist](docs/ENDPOINTS.md), and [verification results and limitations](docs/VERIFICATION.md).

## Tests

```bash
mvn test
```

The default tests use an isolated H2 database in MySQL mode. No production database or email account is used. They check every route mapping, critical form flows, role-dependent markup, all static-file hashes, and Flask cookie fixtures. Fifty rendered-page snapshots were generated from the original Flask 1.1.2 / Jinja2 2.11.2 templates. DOM comparisons ignore whitespace/comments and normalize the equivalent JavaScript string representation; they compare elements, attributes, text, option contents and JavaScript functions.

An optional real MySQL test creates tables and records **only in a disposable empty database named `hms_migration_test`**:

```bash
HMS_TEST_MYSQL_URL='jdbc:mysql://127.0.0.1:3306/hms_migration_test?useSSL=false&allowPublicKeyRetrieval=true' \
HMS_TEST_MYSQL_USER=test_user \
HMS_TEST_MYSQL_PASSWORD=test_password \
mvn -Dtest=MySqlCompatibilityTest test
```

Create the empty test database beforehand using a disposable server/account. The test rejects other database names and fails rather than dropping existing tables. It leaves test records in that disposable database. Never point this test at the live HMS database.

The optional fixture generator requires the original Python libraries and Python 3.12 or another version compatible with Flask 1.1.2:

```bash
python tools/generate_flask_fixtures.py
```

Ordinary Java builds do not need Python. `tools/convert_templates.py` reproduces the template conversion from the untouched original sources.

Patient deletion compatibility: the original SQLAlchemy backrefs attempt to set dependent foreign keys to NULL before deletion. Because those columns are NOT NULL, the original route returns 500 and leaves the patient intact when admissions, prescriptions, reports, or bills exist. This was reproduced against the original Flask/SQLAlchemy versions on temporary MySQL and is preserved explicitly. Direct SQL deletes still use the existing database cascades and triggers.
