package com.hms;

import com.hms.config.FlaskSessionCodec;
import com.hms.service.BookingMailService;
import com.hms.repository.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class HospitalFlowTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired FlaskSessionCodec codec;
    @MockitoBean BookingMailService mail;
    Cookie doctor,patient;
    @BeforeEach void seed() {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        for(String table:List.of("prescription","admission","lab_report","bill","bed","medicine","lab_test","patients","doctors","trigr","user","test"))
            jdbc.execute("TRUNCATE TABLE `"+table+"` RESTART IDENTITY");
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
        jdbc.update("INSERT INTO `user` (id,username,usertype,email,password) VALUES (1,'Doctor One','Doctor','doctor@example.com','secret'),(2,'Patient One','Patient','patient@example.com','secret')");
        jdbc.update("INSERT INTO doctors (did,email,doctorname,dept) VALUES (1,'doctor@example.com','Doctor One','Cardiology')");
        jdbc.update("INSERT INTO patients (pid,email,name,gender,slot,disease,time,date,dept,number) VALUES (1,'patient@example.com','Patient One','Male','morning','Fever','10:30:00','2026-11-30','Cardiology','1234567890'),(2,'other@example.com','Other Patient','Female','evening','Cold','18:00:00','2026-11-30','Cardiology','1234567890')");
        jdbc.update("INSERT INTO bed (bed_id,ward_name,room_no,bed_type,is_occupied) VALUES (1,'General Ward','G-101','Standard',false)");
        jdbc.update("INSERT INTO medicine (med_id,name,category,quantity,unit_price,reorder_level) VALUES (1,'Paracetamol','Analgesic',10,2.50,10),(2,'Amoxicillin','Antibiotic',50,8,5)");
        jdbc.update("INSERT INTO lab_test (test_id,test_name,normal_range,price) VALUES (1,'CBC','Normal',250)");
        jdbc.update("INSERT INTO bill (bill_id,patient_id,consult_fee,bed_charge,med_charge,lab_charge) VALUES (1,1,100,200,25,50)");
        doctor=cookie(1);patient=cookie(2);
        when(mail.sendBookingEmail(anyString(),anyString(),anyString(),anyString(),anyString(),anyString(),anyString(),anyString())).thenReturn(true);
    }
    Cookie cookie(int id) { return new Cookie("session",codec.encode(Map.of("_user_id",String.valueOf(id),"_fresh",true))); }
    String body(MvcResult result) throws Exception { return result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8); }
    @ParameterizedTest @ValueSource(strings={"/","/signup","/login","/doctors","/test"})
    void publicPages(String path) throws Exception { mvc.perform(get(path)).andExpect(status().isOk()); }
    @ParameterizedTest @ValueSource(strings={"/patients","/bookings","/edit/1","/details","/search","/beds","/beds/add","/admissions","/admissions/add","/medicines","/medicines/add","/prescriptions","/prescriptions/add","/labtests","/labtests/add","/labreports","/labreports/add","/bills","/bills/add","/bills/view/1"})
    void authenticatedPagesRender(String path) throws Exception {
        mvc.perform(get(path).cookie(doctor)).andExpect(status().isOk()).andExpect(content().string(containsString("H.M.S")));
    }
    @Test void anonymousRedirectAndFlashes() throws Exception {
        var result=mvc.perform(get("/bookings")).andExpect(status().isFound()).andExpect(redirectedUrl("http://localhost/login?next=%2Fbookings")).andReturn();
        String header=result.getResponse().getHeader("Set-Cookie");
        mvc.perform(get("/login").cookie(new Cookie("session",header.split(";",2)[0].substring(8))))
            .andExpect(content().string(containsString("Please log in to access this page.")));
    }
    @Test void signupDuplicateLoginLogout() throws Exception {
        mvc.perform(post("/signup").formField("username","New User").formField("usertype","Patient").formField("email","new@example.com").formField("password","new-password"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Signup Success Please Login")));
        assertThat(jdbc.queryForObject("SELECT password FROM `user` WHERE email='new@example.com'",String.class)).isEqualTo("new-password");
        mvc.perform(post("/signup").formField("email","new@example.com")).andExpect(status().isOk()).andExpect(content().string(containsString("Email Already Exist")));
        mvc.perform(post("/login").formField("email","new@example.com").formField("password","wrong")).andExpect(status().isOk()).andExpect(content().string(containsString("Invalid credentials")));
        var result=mvc.perform(post("/login").formField("email","new@example.com").formField("password","new-password"))
            .andExpect(status().isFound()).andExpect(redirectedUrl("http://localhost/")).andReturn();
        String header=result.getResponse().getHeader("Set-Cookie");
        Cookie login=new Cookie("session",header.split(";",2)[0].substring(8));
        assertThat(codec.decode(login.getValue()).get("_user_id")).isNotNull();
        mvc.perform(get("/").cookie(login)).andExpect(content().string(containsString("Welcome New User")));
        var logout=mvc.perform(get("/logout").cookie(login)).andExpect(redirectedUrl("http://localhost/login")).andReturn();
        assertThat(codec.decode(logout.getResponse().getHeader("Set-Cookie").split(";",2)[0].substring(8))).doesNotContainKey("_user_id");
    }
    @Test void bookingValidationMailAndScope() throws Exception {
        var request=post("/patients").cookie(patient).formField("email","patient@example.com").formField("name","New Booking").formField("gender","Male")
            .formField("slot","morning").formField("disease","Fever").formField("time","10:30").formField("date","2026-11-30").formField("dept","Cardiology");
        mvc.perform(request.formField("number","123")).andExpect(status().isOk()).andExpect(content().string(containsString("Please give 10 digit number")));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM patients",Integer.class)).isEqualTo(2);
        verifyNoInteractions(mail);
        request=post("/patients").cookie(patient).formField("email","patient@example.com").formField("name","New Booking").formField("gender","Male")
            .formField("slot","morning").formField("disease","Fever").formField("time","10:30").formField("date","2026-11-30").formField("dept","Cardiology").formField("number","abcdefghij");
        mvc.perform(request).andExpect(status().isOk()).andExpect(content().string(containsString("Booking Confirmed! A confirmation email has been sent to you.")));
        verify(mail).sendBookingEmail("patient@example.com","New Booking","Cardiology","2026-11-30","10:30","morning","Fever","abcdefghij");
        mvc.perform(get("/bookings").cookie(patient)).andExpect(content().string(containsString("New Booking"))).andExpect(content().string(not(containsString("Other Patient"))));
        mvc.perform(get("/bookings").cookie(doctor)).andExpect(content().string(containsString("Other Patient")));
    }
    @Test void bookingSurvivesEmailFailure() throws Exception {
        when(mail.sendBookingEmail(anyString(),anyString(),anyString(),anyString(),anyString(),anyString(),anyString(),anyString())).thenReturn(false);
        mvc.perform(post("/patients").cookie(patient).formField("email","patient@example.com").formField("name","Mail Failed").formField("gender","Male")
            .formField("slot","morning").formField("disease","Fever").formField("time","10:30").formField("date","2026-11-30").formField("dept","Cardiology").formField("number","1234567890"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Booking Confirmed! (Email could not be sent, check mail config.)")));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM patients WHERE name='Mail Failed'",Integer.class)).isEqualTo(1);
    }
    @Test void editAndDeletePreservePermissiveRules() throws Exception {
        mvc.perform(post("/edit/2").cookie(patient).formField("email","changed@example.com").formField("name","Changed").formField("gender","Female")
            .formField("slot","night").formField("disease","Cold").formField("time","21:00").formField("date","2026-12-01").formField("dept","Cardiology").formField("number","12"))
            .andExpect(redirectedUrl("http://localhost/bookings"));
        assertThat(jdbc.queryForObject("SELECT number FROM patients WHERE pid=2",String.class)).isEqualTo("12");
        mvc.perform(get("/delete/2").cookie(patient)).andExpect(redirectedUrl("http://localhost/bookings"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM patients WHERE pid=2",Integer.class)).isZero();
    }
    @Test void doctorsAndSearch() throws Exception {
        mvc.perform(post("/doctors").formField("email","newdoc@example.com").formField("doctorname","New Doctor").formField("dept","Neurology"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Information is Stored")));
        mvc.perform(post("/search").cookie(patient).formField("search","New Doctor")).andExpect(content().string(containsString("Doctor is Available")));
        mvc.perform(post("/search").cookie(patient).formField("search","Neurology")).andExpect(content().string(containsString("Doctor is Not Available")));
    }
    @Test void admissionAndDischarge() throws Exception {
        mvc.perform(post("/beds/add").cookie(patient).formField("ward_name","ICU").formField("room_no","I-201").formField("bed_type","ICU")).andExpect(redirectedUrl("http://localhost/beds"));
        mvc.perform(post("/admissions/add").cookie(patient).formField("patient_id","1").formField("bed_id","1").formField("admit_date","2026-11-30").formField("discharge_date",""))
            .andExpect(redirectedUrl("http://localhost/admissions"));
        assertThat(jdbc.queryForObject("SELECT is_occupied FROM bed WHERE bed_id=1",Boolean.class)).isTrue();
        mvc.perform(get("/admissions").cookie(patient)).andExpect(status().isOk()).andExpect(content().string(containsString("Under Observation")));
        mvc.perform(post("/admissions/discharge/1").cookie(patient)).andExpect(redirectedUrl("http://localhost/admissions"));
        assertThat(jdbc.queryForObject("SELECT is_occupied FROM bed WHERE bed_id=1",Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT discharge_date FROM admission WHERE admission_id=1",java.sql.Date.class).toLocalDate()).isEqualTo(java.time.LocalDate.now());
    }
    @Test void medicineAndMultiMedicinePrescription() throws Exception {
        mvc.perform(post("/medicines/add").cookie(patient).formField("name","New Medicine").formField("category","Other").formField("quantity","0").formField("unit_price","1.25").formField("reorder_level","10"))
            .andExpect(redirectedUrl("http://localhost/medicines"));
        mvc.perform(post("/prescriptions/add").cookie(patient).formField("patient_id","1").formField("doctor_id","1"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Please add at least one medicine.")));
        mvc.perform(post("/prescriptions/add").cookie(patient).formField("patient_id","1").formField("doctor_id","1").formField("med_id[]","1","2")
            .formField("dosage[]"," 1 tablet ","2 tablets").formField("duration[]"," 5 days ","7 days"))
            .andExpect(redirectedUrl("http://localhost/prescriptions"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM prescription",Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT dosage FROM prescription WHERE pres_id=1",String.class)).isEqualTo("1 tablet");
        assertThat(jdbc.queryForObject("SELECT quantity FROM medicine WHERE med_id=1",Integer.class)).isEqualTo(10);
        mvc.perform(get("/prescriptions").cookie(patient)).andExpect(status().isOk()).andExpect(content().string(containsString("↳"))).andExpect(content().string(containsString("Paracetamol")));
        mvc.perform(get("/prescriptions/add").cookie(doctor)).andExpect(content().string(containsString("const medicineOptions =")));
    }
    @Test void prescriptionZipTruncationAndEmptyIds() throws Exception {
        mvc.perform(post("/prescriptions/add").cookie(doctor).formField("patient_id","1").formField("doctor_id","1")
            .formField("med_id[]","","1","2").formField("dosage[]","skip","tablet").formField("duration[]","skip","3 days"))
            .andExpect(redirectedUrl("http://localhost/prescriptions"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM prescription",Integer.class)).isEqualTo(1);
    }
    @Test void labAndBilling() throws Exception {
        mvc.perform(post("/labtests/add").cookie(patient).formField("test_name","Glucose").formField("normal_range","70-100").formField("price","80"))
            .andExpect(redirectedUrl("http://localhost/labtests"));
        mvc.perform(post("/labreports/add").cookie(patient).formField("patient_id","1").formField("test_id","1").formField("result","Normal result").formField("report_date","2026-11-30"))
            .andExpect(redirectedUrl("http://localhost/labreports"));
        mvc.perform(get("/labreports").cookie(patient)).andExpect(status().isOk()).andExpect(content().string(containsString("Normal result")));
        mvc.perform(post("/bills/add").cookie(patient).formField("patient_id","1").formField("consult_fee","100.25").formField("bed_charge","200").formField("med_charge","").formField("lab_charge","50"))
            .andExpect(redirectedUrl("http://localhost/bills"));
        mvc.perform(get("/bills/view/2").cookie(patient)).andExpect(status().isOk()).andExpect(content().string(containsString("350.25"))).andExpect(content().string(containsString("window.print()")));
        assertThat(jdbc.queryForObject("SELECT total FROM bill WHERE bill_id=2",java.math.BigDecimal.class)).isEqualByComparingTo("350.25");
    }
    @Test void missingIdsMethodsAndOptions() throws Exception {
        mvc.perform(get("/bills/view/999").cookie(patient)).andExpect(status().isNotFound());
        mvc.perform(post("/admissions/discharge/999").cookie(patient)).andExpect(status().isNotFound());
        mvc.perform(get("/bills/view/nope")).andExpect(status().isNotFound());
        mvc.perform(put("/beds")).andExpect(status().isMethodNotAllowed());
        mvc.perform(options("/patients")).andExpect(status().isOk());
        mvc.perform(head("/login")).andExpect(status().isOk()).andExpect(content().string(""));
        mvc.perform(get("/static/css/virtualregister.css")).andExpect(status().isOk());
    }

    static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> originalPages() throws Exception {
        var json=new com.fasterxml.jackson.databind.ObjectMapper();
        try(var input=HospitalFlowTest.class.getResourceAsStream("/golden/manifest.json")) {
            java.util.List<org.junit.jupiter.params.provider.Arguments> rows=new java.util.ArrayList<>();
            for(var row:json.readTree(input)) rows.add(org.junit.jupiter.params.provider.Arguments.of(row.get("role").asText(),row.get("path").asText(),row.get("file").asText()));
            return rows.stream();
        }
    }
    @ParameterizedTest(name="{0} {1}") @org.junit.jupiter.params.provider.MethodSource("originalPages")
    void renderedMarkupMatchesOriginalJinja(String role,String path,String file) throws Exception {
        var request=get(path);
        if(!role.equals("anonymous")) request.cookie(role.equals("doctor") ? doctor : patient);
        String actual=body(mvc.perform(request).andExpect(status().isOk()).andReturn());
        String expected;
        try(var input=getClass().getResourceAsStream("/golden/"+file)) {expected=new String(input.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);}
        assertThat(canonical(expected)).as(file).isEqualTo(canonical(actual));
    }
    static java.util.List<String> canonical(String source) throws Exception {
        var document=org.jsoup.Jsoup.parse(source);
        var result=new java.util.ArrayList<String>();
        collect(document,result);
        return result;
    }
    static void collect(org.jsoup.nodes.Node node,java.util.List<String> result) throws Exception {
        if(node instanceof org.jsoup.nodes.Element element) {
            var attrs=new java.util.TreeMap<String,String>();
            for(var attr:element.attributes()) if(!attr.getKey().equals("xmlns:th")) attrs.put(attr.getKey(),attr.getValue());
            result.add("<"+element.tagName()+attrs+">");
        } else if(node instanceof org.jsoup.nodes.TextNode text) {
            String value=text.getWholeText().replaceAll("\\s+"," ").strip();
            if(!value.isEmpty()) result.add(value);
        } else if(node instanceof org.jsoup.nodes.DataNode data) {
            String value=data.getWholeData();
            var matcher=java.util.regex.Pattern.compile("(?s)const medicineOptions = (.*?);").matcher(value);
            if(matcher.find()) {
                String expression=matcher.group(1).strip(),options;
                if(expression.startsWith("`")) options=expression.substring(1,expression.length()-1);
                else options=new com.fasterxml.jackson.databind.ObjectMapper().readValue(expression,String.class);
                result.add("medicineOptions="+canonical(options));
                value=matcher.replaceFirst("const medicineOptions = OPTIONS;");
            }
            result.add(value.replaceAll("\\s+"," ").strip());
        }
        for(var child:node.childNodes()) collect(child,result);
        if(node instanceof org.jsoup.nodes.Element element) result.add("</"+element.tagName()+">");
    }

    @Autowired @org.springframework.beans.factory.annotation.Qualifier("requestMappingHandlerMapping")
    org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping mappings;
    @Test void everyOriginalRouteAndMethodHasAnExactSpringMapping() throws Exception {
        var actual=new java.util.TreeMap<String,java.util.Set<String>>();
        for(var entry:mappings.getHandlerMethods().entrySet()) {
            if(!entry.getValue().getBeanType().equals(com.hms.controller.HospitalController.class)) continue;
            var methods=new java.util.TreeSet<String>();
            entry.getKey().getMethodsCondition().getMethods().forEach(m -> methods.add(m.name()));
            for(String path:entry.getKey().getPatternValues()) actual.put(path.replace(":[0-9]+", ""),methods);
        }
        var expected=new java.util.TreeMap<String,java.util.Set<String>>();
        var json=new com.fasterxml.jackson.databind.ObjectMapper();
        try(var input=getClass().getResourceAsStream("/flask-routes.json")) {
            for(var route:json.readTree(input)) {
                var methods=new java.util.TreeSet<String>();route.get("methods").forEach(m -> methods.add(m.asText()));
                expected.put(route.get("path").asText(),methods);
            }
        }
        assertThat(actual).isEqualTo(expected);
    }

    @Test void queryParametersDoNotSubstituteForFormBodies() throws Exception {
        mvc.perform(post("/login").queryParam("email","doctor@example.com").queryParam("password","secret"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Invalid credentials")));
    }

    @Test void relatedRecordsPreventPatientDeletionAsInOriginalSqlAlchemy() throws Exception {
        mvc.perform(get("/delete/1").cookie(doctor)).andExpect(status().isInternalServerError());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM patients WHERE pid=1",Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM bill WHERE patient_id=1",Integer.class)).isEqualTo(1);
    }
}
