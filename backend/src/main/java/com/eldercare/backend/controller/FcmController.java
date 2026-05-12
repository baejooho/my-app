package com.eldercare.backend.controller;

import com.eldercare.backend.dto.FcmSendDto;
import com.eldercare.backend.dto.FcmTokenDto;
import com.eldercare.backend.service.ElderService;
import com.eldercare.backend.service.FcmService;
import com.google.firebase.messaging.BatchResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fcm")
public class FcmController {

    private final FcmService fcmService;
    private final ElderService elderService;

    public FcmController(FcmService fcmService, ElderService elderService) {
        this.fcmService = fcmService;
        this.elderService = elderService;
    }

    // 특정 어르신의 FCM 토큰 등록/갱신
    @PostMapping("/token/{elderId}")
    public ResponseEntity<Map<String, String>> registerToken(
            @PathVariable Long elderId,
            @Valid @RequestBody FcmTokenDto dto) {
        elderService.updateFcmToken(elderId, dto.getToken());
        return ResponseEntity.ok(Map.of("message", "FCM 토큰이 등록되었습니다"));
    }

    // 특정 어르신에게 푸시 전송
    @PostMapping("/send/{elderId}")
    public ResponseEntity<Map<String, String>> sendToElder(
            @PathVariable Long elderId,
            @Valid @RequestBody FcmSendDto dto) throws Exception {
        String token = elderService.getFcmToken(elderId);
        String messageId = fcmService.sendToToken(token, dto.getTitle(), dto.getBody());
        return ResponseEntity.ok(Map.of("messageId", messageId));
    }

    // 전체 어르신에게 푸시 전송
    @PostMapping("/send/all")
    public ResponseEntity<Map<String, Object>> sendToAll(
            @Valid @RequestBody FcmSendDto dto) throws Exception {
        List<String> tokens = elderService.getAllFcmTokens();
        if (tokens.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "등록된 FCM 토큰이 없습니다", "successCount", 0));
        }
        BatchResponse response = fcmService.sendToMultipleTokens(tokens, dto.getTitle(), dto.getBody());
        return ResponseEntity.ok(Map.of(
                "successCount", response.getSuccessCount(),
                "failureCount", response.getFailureCount()
        ));
    }
}
