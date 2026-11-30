package com.hms.service;
import com.hms.entity.Prescription;
import org.springframework.stereotype.Component;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
@Component("ui")
public class TemplateHelpers {
    /** Preserve the original templates' unquoted value attributes, including browser parsing. */
    public String legacyInput(String before,Object value,String after) {
        String text=value==null ? "" : value.toString();
        text=text.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("'","&#39;").replace("\"","&#34;");
        return before+text+after;
    }
    public boolean firstPatient(List<Prescription> rows,int index) {
        return index==0 || !rows.get(index).getPatient_id().equals(rows.get(index-1).getPatient_id());
    }
    public String time(LocalTime value) { return value==null ? "" : value.format(DateTimeFormatter.ofPattern("HH:mm:ss")); }
    public String timestamp(LocalDateTime value) { return value==null ? "" : value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")); }
}
