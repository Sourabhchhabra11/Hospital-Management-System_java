# Final build result

Verified on 2026-11-30 using Java 21 and Spring Boot 3.5.16.

| Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| com.hms.EnvironmentConfigTest | 2 | 0 | 0 | 0 |
| com.hms.FlaskSessionCodecTest | 2 | 0 | 0 | 0 |
| com.hms.HospitalFlowTest | 89 | 0 | 0 | 0 |
| com.hms.MySqlCompatibilityTest | 1 | 0 | 0 | 0 |
| com.hms.StaticAssetsTest | 1 | 0 | 0 | 0 |

Total: **95 passed**, including the opt-in MySQL test. `mvn verify`: **BUILD SUCCESS**.

Artifact: `target/hms-1.0.0.jar` (executable Spring Boot JAR).

The real-MySQL test used an isolated server on port 33071 and a disposable `hms_migration_test` database. The JAR HTTP smoke test used temporary port 15000. Both test servers were stopped afterward. The existing database server and data were not modified.
