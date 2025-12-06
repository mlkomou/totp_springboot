//By Mohamed Lamine KOMOU
package com.komou.app;
public class EnableTotpResponse {
    private String qrCodeUrl;
    private String secret;
    private String otpauthUrl;

    public EnableTotpResponse(String qrCodeUrl, String secret, String otpauthUrl) {
        this.qrCodeUrl = qrCodeUrl;
        this.secret = secret;
        this.otpauthUrl = otpauthUrl;
    }

    // Getters et Setters
    public String getQrCodeUrl() { return qrCodeUrl; }
    public void setQrCodeUrl(String qrCodeUrl) { this.qrCodeUrl = qrCodeUrl; }

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public String getOtpAuthUrl() { return otpauthUrl; }
    public void setOtpAuthUrl(String otpauthUrl) { this.otpauthUrl = otpauthUrl; }
}