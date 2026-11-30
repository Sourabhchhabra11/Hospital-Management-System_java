package com.hms;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.assertj.core.api.Assertions.*;
class StaticAssetsTest {
    @Test void allOriginalAssetsAreByteIdentical() throws Exception {
        var json=new ObjectMapper();
        try(var input=getClass().getResourceAsStream("/static-sha256.json")) {
            var fields=json.readTree(input).fields();
            int count=0;
            while(fields.hasNext()) {
                var entry=fields.next();
                try(var asset=getClass().getResourceAsStream("/static/"+entry.getKey())) {
                    assertThat(asset).as(entry.getKey()).isNotNull();
                    assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(asset.readAllBytes()))).isEqualTo(entry.getValue().asText());
                }
                count++;
            }
            assertThat(count).isEqualTo(17);
        }
    }
}
