package com.hms;
import com.hms.config.EnvironmentConfig;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class EnvironmentConfigTest {
    @Test void preservesEncodedCredentialsAndMysqlLocation() {
        var values=EnvironmentConfig.databaseProperties("mysql://user%40host:p%3Aa%2Bss@localhost:3307/hmdbms_final?useSSL=false");
        assertThat(values).containsEntry("HMS_DB_USERNAME","user@host").containsEntry("HMS_DB_PASSWORD","p:a+ss")
            .containsEntry("HMS_JDBC_URL","jdbc:mysql://localhost:3307/hmdbms_final?useSSL=false");
    }
    @Test void acceptsMariaDbAndJdbc() {
        assertThat(EnvironmentConfig.databaseProperties("mariadb://root:@localhost/hms")).containsEntry("HMS_JDBC_URL","jdbc:mariadb://localhost/hms");
        assertThat(EnvironmentConfig.databaseProperties("jdbc:mysql://localhost/hms")).containsEntry("HMS_JDBC_URL","jdbc:mysql://localhost/hms");
    }
}
