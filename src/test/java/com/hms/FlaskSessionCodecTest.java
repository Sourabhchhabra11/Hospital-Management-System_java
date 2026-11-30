package com.hms;
import com.hms.config.FlaskSessionCodec;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
class FlaskSessionCodecTest {
    @Test void acceptsOriginalFlaskCookiesAndRejectsTamperingAndExpiration() throws Exception {
        var json=new ObjectMapper();
        var fixture=json.readTree(getClass().getResourceAsStream("/flask-cookies.json"));
        Instant issued=Instant.ofEpochSecond(fixture.get("timestamp").asLong());
        var codec=new FlaskSessionCodec(fixture.get("secret").asText(),Clock.fixed(issued.plusSeconds(20),ZoneOffset.UTC));
        for(var vector:fixture.get("vectors")) {
            String signed=vector.get("cookie").asText();
            assertThat((com.fasterxml.jackson.databind.JsonNode)json.valueToTree(codec.decode(signed))).isEqualTo(vector.get("session"));
            assertThat(codec.decode(signed+"tampered")).isEmpty();
            var expired=new FlaskSessionCodec("hmsprojects",Clock.fixed(issued.plusSeconds(32L*86400),ZoneOffset.UTC));
            assertThat(expired.decode(signed)).isEmpty();
            var future=new FlaskSessionCodec("hmsprojects",Clock.fixed(issued.minusSeconds(60),ZoneOffset.UTC));
            assertThat(future.decode(signed)).isEmpty();
        }
        var original=Map.<String,Object>of("_user_id","1","_fresh",true,"_flashes",List.of(Map.of(" t",List.of("info","Java → Flask ✓"))));
        String encoded=codec.encode(original);
        assertThat(codec.decode(encoded)).isEqualTo(original);
        java.nio.file.Files.writeString(java.nio.file.Path.of("target/java-session-cookie.txt"),encoded);
    }
    @Test void invalidCookiesAreAnonymous() {
        var codec=new FlaskSessionCodec("hmsprojects");
        for(String value:List.of("","not-a-cookie","a.b.c","...",".".repeat(20000))) assertThat(codec.decode(value)).isEmpty();
        assertThat(codec.decode(null)).isEmpty();
    }
}
