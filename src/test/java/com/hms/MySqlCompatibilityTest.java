package com.hms;
import com.hms.config.FlaskSessionCodec;
import com.hms.service.BookingMailService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Map;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Opt-in: creates tables ONLY in an empty disposable database named hms_migration_test. */
@SpringBootTest @AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="HMS_TEST_MYSQL_URL",matches=".+")
class MySqlCompatibilityTest {
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        String url=System.getenv("HMS_TEST_MYSQL_URL");
        if(url==null || !url.matches("jdbc:mysql://[^/]+/hms_migration_test(?:\\?.*)?"))
            throw new IllegalArgumentException("MySQL tests require a disposable database named hms_migration_test");
        registry.add("spring.datasource.url",()->url);
        registry.add("spring.datasource.username",()->System.getenv().getOrDefault("HMS_TEST_MYSQL_USER","root"));
        registry.add("spring.datasource.password",()->System.getenv().getOrDefault("HMS_TEST_MYSQL_PASSWORD",""));
        registry.add("spring.sql.init.mode",()->"always");
        registry.add("spring.sql.init.schema-locations",()->"classpath:schema-mysql.sql");
    }
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired FlaskSessionCodec codec;
    @MockitoBean BookingMailService mail;
    @Test void originalSchemaTriggersCascadesGeneratedTotalsAndDischargeWork() throws Exception {
        jdbc.update("INSERT INTO `user` (username,usertype,email,password) VALUES ('Migration Doctor','Doctor','migration@example.com','secret')");
        int user=jdbc.queryForObject("SELECT id FROM `user` WHERE email='migration@example.com'",Integer.class);
        Cookie session=new Cookie("session",codec.encode(Map.of("_user_id",String.valueOf(user))));
        mvc.perform(post("/patients").cookie(session).formField("email","check@example.com").formField("name","Migration Patient").formField("gender","Male")
            .formField("slot","morning").formField("disease","Fever").formField("time","10:30").formField("date","2026-11-30").formField("dept","Cardiology").formField("number","1234567890"))
            .andExpect(status().isOk());
        int pid=jdbc.queryForObject("SELECT pid FROM patients WHERE email='check@example.com'",Integer.class);
        assertThat(jdbc.queryForObject("SELECT action FROM trigr WHERE pid=?",String.class,pid)).isEqualTo("PATIENT INSERTED");
        mvc.perform(post("/edit/"+pid).cookie(session).formField("email","check@example.com").formField("name","Updated Patient").formField("gender","Male")
            .formField("slot","evening").formField("disease","Fever").formField("time","18:00").formField("date","2026-12-01").formField("dept","Cardiology").formField("number","1234567890"))
            .andExpect(redirectedUrl("http://localhost/bookings"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM trigr WHERE pid=? AND action='PATIENT UPDATED'",Integer.class,pid)).isEqualTo(1);
        mvc.perform(post("/beds/add").cookie(session).formField("ward_name","General").formField("room_no","G-1").formField("bed_type","Standard")).andExpect(redirectedUrl("http://localhost/beds"));
        int bed=jdbc.queryForObject("SELECT bed_id FROM bed LIMIT 1",Integer.class);
        mvc.perform(post("/admissions/add").cookie(session).formField("patient_id",String.valueOf(pid)).formField("bed_id",String.valueOf(bed)).formField("admit_date","2026-11-30"))
            .andExpect(redirectedUrl("http://localhost/admissions"));
        int admission=jdbc.queryForObject("SELECT admission_id FROM admission LIMIT 1",Integer.class);
        assertThat(jdbc.queryForObject("SELECT is_occupied FROM bed WHERE bed_id=?",Boolean.class,bed)).isTrue();
        mvc.perform(post("/admissions/discharge/"+admission).cookie(session)).andExpect(redirectedUrl("http://localhost/admissions"));
        assertThat(jdbc.queryForObject("SELECT is_occupied FROM bed WHERE bed_id=?",Boolean.class,bed)).isFalse();
        mvc.perform(post("/bills/add").cookie(session).formField("patient_id",String.valueOf(pid)).formField("consult_fee","100.25").formField("lab_charge","50"))
            .andExpect(redirectedUrl("http://localhost/bills"));
        assertThat(jdbc.queryForObject("SELECT total FROM bill LIMIT 1",java.math.BigDecimal.class)).isEqualByComparingTo("150.25");
        mvc.perform(get("/bills").cookie(session)).andExpect(status().isOk());
        mvc.perform(get("/details").cookie(session)).andExpect(status().isOk());
        mvc.perform(get("/delete/"+pid).cookie(session)).andExpect(status().isInternalServerError());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM patients WHERE pid=?",Integer.class,pid)).isEqualTo(1);
        // The schema itself still cascades direct SQL deletes, independently of ORM behavior.
        jdbc.update("DELETE FROM patients WHERE pid=?",pid);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM admission WHERE patient_id=?",Integer.class,pid)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bill WHERE patient_id=?",Integer.class,pid)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM trigr WHERE pid=? AND action='PATIENT DELETED'",Integer.class,pid)).isEqualTo(1);
    }
}
