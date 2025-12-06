//By Mohamed Lamine KOMOU
package com.komou.app;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/totp")
public class TotpController {

    private final TotpService totpService;

    public TotpController(TotpService totpService) {
        this.totpService = totpService;
    }

    @GetMapping("/enable/{userId}")
    public ResponseEntity<?> enableTotp(@PathVariable Long userId) {
        EnableTotpResponse response = totpService.generateSecret(userId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyTotp(@RequestBody VerifyTotpRequest request) {

        boolean isValid = totpService.enableTotp(request);

        if (isValid) {
            return ResponseEntity.ok().body(Map.of("message", "TOTP activé avec succès"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("message", "Code TOTP invalide"));
        }
    }

    @PostMapping("/disable/{userId}")
    public ResponseEntity<?> disableTotp(@PathVariable Long userId) {
        totpService.disableTotp(userId);
        return ResponseEntity.ok().body(Map.of("message", "TOTP désactivé avec succès"));
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<?> getTotpStatus(@PathVariable Long userId) {
        boolean isEnabled = totpService.isTotpEnabled(userId);
        return ResponseEntity.ok().body(Map.of("isEnabled", isEnabled));
    }
}