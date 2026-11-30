# Verification and remaining limits

## Completed checks

- Java 21 compilation and executable Spring Boot JAR packaging with Maven.
- Automated comparison of all 28 original route declarations against Spring MVC paths/methods.
- MockMvc rendering checks for every page route.
- Fifty DOM comparisons against pages rendered using the original Flask 1.1.2 and Jinja2 2.11.2 templates: anonymous, Doctor and Patient views. Comparisons include attributes, field names, text, option values, role navigation and JavaScript functions; they normalize comments/whitespace and equivalent JavaScript string serialization.
- SHA-256 verification of all 17 original static assets.
- Signup, duplicate email, invalid/valid login, logout, login-required redirects, flash persistence/consumption, and existing Flask-cookie login.
- Booking phone validation, no extra digits-only check, email success/failure behavior, booking visibility, permissive edit/delete access, exact-name doctor search.
- Bed creation, admission occupancy, discharge date and bed release.
- Medicine creation, multiple prescription rows, trimming, empty-ID skipping, zip truncation and unchanged stock.
- Lab-test/report creation and rendering; billing defaults, totals and receipt rendering.
- Missing IDs, wrong methods, automatic OPTIONS, HEAD response bodies, and form-body/query-parameter separation.
- Original Flask-signed session fixtures decoded in Java, including compression and tagged flash tuples; tampered/expired/future cookies rejected. Original Flask decoded a Java-issued cookie and recovered its user ID and flash tuple.
- Real MySQL 8.4 compatibility test on a temporary server, separate from the existing server: mapped SQL types, patient audit triggers, generated bill total, admission/discharge, the original ORM-dependent deletion failure, and direct-SQL foreign-key cascades.
- Executable JAR HTTP smoke test: startup using the Flask DATABASE_URL form, home/login pages, `/test`, CSS serving, HEAD, and authentication using a cookie issued by the original Flask serializer.

The full suite has 95 cases when the optional MySQL test is enabled; ordinary `mvn test` skips that one case. Synthetic fixtures and a disposable test database are used. No existing application data was changed.

## Preserved behavior that may be surprising

1. Passwords are compared as strings and signup stores plaintext. The historical SQL dump contains hash strings; those accounts have the same login limitation as the source. No passwords were converted.
2. Public doctor insertion, user-selected Doctor signup, GET-based deletion, missing booking ownership checks, and management access for any authenticated user are retained. Navigation hiding remains separate from authorization.
3. Only `/bookings` filters by the current patient's email. Reports, prescriptions and bills remain unfiltered, as in the source.
4. New booking phone validation checks length only. Edit does not repeat it. Most required/minimum constraints are browser-only.
5. Admission POST can reuse an occupied bed and marks it occupied even if a discharge date is supplied. No new availability rule was invented.
6. Prescriptions do not deduct inventory and bill charges remain manually entered.
7. Although the database defines cascades, the original SQLAlchemy backrefs prevent route-based patient deletion when dependent records exist, producing 500. This was reproduced with Flask-SQLAlchemy 2.4.3 and SQLAlchemy 1.3.17 against temporary MySQL and is explicitly retained. Direct database deletes still cascade and audit.
8. Legacy unquoted input values and relative static URLs remain unchanged, including their existing browser behavior on multiword values and nested routes.

## Differences and limits requiring deployment review

- **Live schema not inspected:** the existing local root login failed with `Plugin 'mysql_native_password' is not loaded`. Nothing was changed to work around it. The supplied SQL schema is the mapping authority, and temporary MySQL tests validate it. Compare the live schema, especially DATE/TIME/DATETIME columns and lengths, before cutover if it has diverged from the dump.
- **Actual SMTP delivery not exercised:** no `.env` or real mail credentials were supplied. Flow tests mock mail delivery and verify both outcomes; the original subject and HTML are retained. Configure Gmail credentials and test one booking in the deployment environment.
- **Debug/infrastructure errors:** Python's interactive debug traceback cannot be reproduced by Java. Stable Flask-style generic HTTP errors are returned instead. Servlet-container rejection of malformed URLs/bodies and underlying database/SMTP exception details can differ; arbitrary malformed inputs are not exhaustively equivalent.
- **Template output encoding:** Thymeleaf may use different whitespace, quote/entity spelling, and JavaScript string serialization. DOM comparisons establish equivalent browser elements, attributes and function content for the 50 fixtures. This is not an exhaustive screenshot or browser interaction test for every data value or viewport. The static files themselves are byte-identical.
- **Environment file parsing:** plain/quoted values and comments are supported, but python-dotenv interpolation and multiline values are not implemented. Supply expanded values through the environment if your deployment relies on them.
- **Session compatibility scope:** the source application's user ID, freshness fields, compressed cookies, and flash tuples are supported. Cookie length/decompression limits protect the Java decoder. No application code uses other Flask TaggedJSONSerializer types. Keep the old secret, cookie host/path and server clocks aligned; changing the secret invalidates prior sessions. There is no generic port of Flask's interactive-debug or arbitrary extension session internals.
- **Database versions:** temporary MySQL 8.4 was tested. MariaDB driver support is included, but the historical MariaDB 10.4 server from the dump was not available for a separate runtime test.
- **Calendar behavior:** configure the same server timezone as Flask so discharge dates and admission badges agree. No timezone conversion or historical data rewrite occurs.

## Before cutover

- [ ] Set the existing database URL/credentials and mail environment variables.
- [ ] Verify that the live schema matches the supplied SQL dump and includes all original audit triggers and FK constraints.
- [ ] Run against a staging copy of existing data; confirm representative user logins, booking edits, discharge, receipt printing and one delivered email.
- [ ] Keep SESSION_SECRET and the hostname/path unchanged if existing login sessions must survive.
- [ ] Use the original port/reverse-proxy routes and server timezone.

These deployment checks do not require a schema or data migration. The source Flask folder remains available for comparison/rollback.
