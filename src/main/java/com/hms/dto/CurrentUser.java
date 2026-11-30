package com.hms.dto;
import com.hms.entity.User;
/** Anonymous Flask users render absent fields as empty strings. */
public record CurrentUser(boolean is_authenticated, String username, String usertype, String email) {
    public static CurrentUser from(User user) {
        return user == null ? new CurrentUser(false,"","","") : new CurrentUser(true,user.getUsername(),user.getUsertype(),user.getEmail());
    }
}
