package com.water.monitor.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private UserProfile profile;

    @Data
    @AllArgsConstructor
    public static class UserProfile {
        private String username;
        private String name;
        private String role;
        private String roleLabel;
    }
}
