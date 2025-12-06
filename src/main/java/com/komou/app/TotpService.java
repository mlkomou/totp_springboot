//By Mohamed Lamine KOMOU
package com.komou.app;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class TotpService {

    private final TotpSecretRepository totpSecretRepository;

    private final GoogleAuthenticator gAuth;

    public TotpService(TotpSecretRepository totpSecretRepository) {
        this.totpSecretRepository = totpSecretRepository;
        this.gAuth = new GoogleAuthenticator();
    }

    /**
     * Génère un secret TOTP pour un utilisateur
     */
    @Transactional
    public EnableTotpResponse generateSecret(Long userId) {
        // Supprimer les anciens secrets
        totpSecretRepository.deleteByUserId(userId);
        System.err.println("User deleted");

        // Générer un nouveau secret
        final GoogleAuthenticatorKey key = gAuth.createCredentials();
        String secret = key.getKey();

        String appName = "MonApp Sécurisée";
        String otpauthUrl = GoogleAuthenticatorQRGenerator.getOtpAuthURL(appName, userId.toString(), key);

        System.err.println(otpauthUrl);

        // Sauvegarder le secret
        TotpSecret totpSecret = new TotpSecret();
        totpSecret.setUserId(userId);
        totpSecret.setSecret(secret);
        totpSecret.setIsEnabled(false);
        totpSecretRepository.save(totpSecret);

        return new EnableTotpResponse(otpauthUrl, secret, otpauthUrl);
    }

    /**
     * Vérifie un token TOTP
     */
    public boolean verifyToken(Long userId, String token) {
        Optional<TotpSecret> totpSecretOpt = totpSecretRepository.findByUserIdAndIsEnabled(userId, true);

        if (totpSecretOpt.isEmpty()) {
            throw new RuntimeException("TOTP non activé pour cet utilisateur");
        }

        TotpSecret totpSecret = totpSecretOpt.get();
        return gAuth.authorize(totpSecret.getSecret(), Integer.parseInt(token));
    }

    /**
     * Active le TOTP après vérification
     */
    public boolean enableTotp(VerifyTotpRequest request) {
        Optional<TotpSecret> totpSecretOpt = totpSecretRepository.findByUserId(request.getUserId());

        if (totpSecretOpt.isEmpty()) {
            throw new RuntimeException("Aucun secret TOTP trouvé ou déjà activé");
        }

        TotpSecret totpSecret = totpSecretOpt.get();
        boolean isValid = gAuth.authorize(totpSecret.getSecret(), Integer.parseInt(request.getToken()));

        if (isValid) {
            // Générer les codes de secours
            List<String> backupCodes = generateBackupCodes();
            totpSecret.setBackupCodes(String.join(",", backupCodes));
            totpSecret.setIsEnabled(true);
            totpSecretRepository.save(totpSecret);
            return true;
        }

        return false;
    }

    /**
     * Vérifie un code de secours
     */
    public boolean verifyBackupCode(Long userId, String code) {
        Optional<TotpSecret> totpSecretOpt = totpSecretRepository.findByUserIdAndIsEnabled(userId, true);

        if (totpSecretOpt.isEmpty() || totpSecretOpt.get().getBackupCodes() == null) {
            return false;
        }

        TotpSecret totpSecret = totpSecretOpt.get();
        String[] backupCodes = totpSecret.getBackupCodes().split(",");

        for (int i = 0; i < backupCodes.length; i++) {
            if (backupCodes[i].equals(code)) {
                // Supprimer le code utilisé
                List<String> updatedCodes = new ArrayList<>();
                for (int j = 0; j < backupCodes.length; j++) {
                    if (j != i) {
                        updatedCodes.add(backupCodes[j]);
                    }
                }
                totpSecret.setBackupCodes(String.join(",", updatedCodes));
                totpSecretRepository.save(totpSecret);
                return true;
            }
        }

        return false;
    }

    /**
     * Génère des codes de secours
     */
    private List<String> generateBackupCodes() {
        List<String> codes = new ArrayList<>();
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < 10; i++) {
            int code = random.nextInt(900000) + 100000; // 6-digit codes
            codes.add(String.valueOf(code));
        }

        return codes;
    }

    /**
     * Désactive le TOTP
     */
    public void disableTotp(Long userId) {
        totpSecretRepository.deleteByUserId(userId);
    }

    /**
     * Vérifie si le TOTP est activé
     */
    public boolean isTotpEnabled(Long userId) {
        Optional<TotpSecret> totpSecretOpt = totpSecretRepository.findByUserIdAndIsEnabled(userId, true);
        return totpSecretOpt.isPresent();
    }

}