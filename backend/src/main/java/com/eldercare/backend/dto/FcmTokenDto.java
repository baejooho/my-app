package com.eldercare.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class FcmTokenDto {

    @NotBlank(message = "FCM 토큰은 필수입니다")
    private String token;

    public FcmTokenDto() {}

    public FcmTokenDto(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
