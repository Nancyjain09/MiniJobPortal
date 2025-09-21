package com.lms.demo.dto;



import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String message;
    private String token;
    private String role;
    
    public AuthResponse(String message) {
        this.message = message;
    }
}