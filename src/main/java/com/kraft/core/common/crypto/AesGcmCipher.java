package com.kraft.core.common.crypto;

import com.kraft.core.common.error.InvalidAesKeyException;
import com.kraft.core.config.CryptoProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * AES-256-GCM 암복호화.
 * <p>출력 포맷: {@code [IV (12B)] || [ciphertext + tag]} 단일 byte[].
 */
@Component
public class AesGcmCipher {

    private static final int KEY_BYTES = 32;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecureRandom secureRandom = new SecureRandom();
    private final String aesKeyBase64;

    public AesGcmCipher(CryptoProperties cryptoProperties) {
        this.aesKeyBase64 = cryptoProperties.aesKey();
    }

    @PostConstruct
    public void init() {
        decodeKey();
    }

    public byte[] encrypt(String plainText) {
        byte[] keyBytes = decodeKey();
        try {
            byte[] iv = new byte[IV_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec gcm = new GCMParameterSpec(TAG_BITS, iv);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), gcm);

            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] out = Arrays.copyOf(iv, iv.length + encrypted.length);
            System.arraycopy(encrypted, 0, out, iv.length, encrypted.length);
            return out;
        } catch (InvalidAesKeyException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("암호화에 실패했습니다.", e);
        }
    }

    public String decrypt(byte[] cipherWithIv) {
        byte[] keyBytes = decodeKey();
        try {
            byte[] iv = Arrays.copyOfRange(cipherWithIv, 0, IV_BYTES);
            byte[] encrypted = Arrays.copyOfRange(cipherWithIv, IV_BYTES, cipherWithIv.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec gcm = new GCMParameterSpec(TAG_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), gcm);

            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (InvalidAesKeyException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("복호화에 실패했습니다.", e);
        }
    }

    private byte[] decodeKey() {
        if (aesKeyBase64 == null || aesKeyBase64.isBlank()) {
            throw new InvalidAesKeyException("KRAFT_AES_KEY가 비어 있습니다. Base64 인코딩된 32바이트 키를 설정하세요.");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(aesKeyBase64);
        } catch (IllegalArgumentException e) {
            throw new InvalidAesKeyException("KRAFT_AES_KEY가 유효한 Base64가 아닙니다.", e);
        }
        if (decoded.length != KEY_BYTES) {
            throw new InvalidAesKeyException("KRAFT_AES_KEY는 정확히 32바이트(256bit)여야 합니다. 현재 " + decoded.length + "바이트.");
        }
        return decoded;
    }
}
