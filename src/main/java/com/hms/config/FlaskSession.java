package com.hms.config;

import com.hms.dto.FlashMessage;
import com.hms.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

public class FlaskSession {
    public static final String ATTRIBUTE = FlaskSession.class.getName();
    final Map<String, Object> data;
    boolean modified;
    private User user;
    public FlaskSession(Map<String, Object> data) { this.data = data; }
    public static FlaskSession of(HttpServletRequest request) { return (FlaskSession) request.getAttribute(ATTRIBUTE); }
    public User user() { return user; }
    public void restore(User value) { user = value; }
    public Integer userId() {
        Object value = data.getOrDefault("_user_id", data.get("user_id"));
        try { return value == null ? null : Integer.valueOf(value.toString()); }
        catch (NumberFormatException e) { return null; }
    }
    public void login(User value) {
        user = value;
        data.put("_user_id", value.getId().toString());
        data.put("_fresh", true);
        modified = true;
    }
    public void logout() {
        user = null;
        for (String key : List.of("_user_id", "user_id", "_fresh", "_id")) data.remove(key);
        modified = true;
    }
    @SuppressWarnings("unchecked")
    public void flash(String message, String category) {
        var messages = (List<Object>) data.computeIfAbsent("_flashes", k -> new ArrayList<>());
        // Flask's TaggedJSONSerializer uses this representation for tuples.
        messages.add(Map.of(" t", List.of(category, message)));
        modified = true;
    }
    public List<FlashMessage> consumeMessages() {
        Object raw = data.remove("_flashes");
        if (!(raw instanceof List<?> messages)) return List.of();
        modified = true;
        List<FlashMessage> result = new ArrayList<>();
        for (Object message : messages) {
            Object tuple = message instanceof Map<?, ?> map ? map.get(" t") : message;
            if (tuple instanceof List<?> pair && pair.size() == 2)
                result.add(new FlashMessage(pair.get(0).toString(), pair.get(1).toString()));
        }
        return result;
    }
}
