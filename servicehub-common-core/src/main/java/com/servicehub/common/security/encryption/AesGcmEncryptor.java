package com.servicehub.common.security.encryption;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;


public class AesGcmEncryptor {

    private static final String ALGORITHM = "AES/GCM/NoPadding"; //symmetric encryption
    private static final int GCM_IV_LENGTH_BYTES = 12;    // 96-bit nonce — the size GCM is designed for
    private static final int GCM_TAG_LENGTH_BITS = 128;   // authentication tag — this is what detects tampering

    private final SecretKeySpec keySpec;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmEncryptor(String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("AES key must be 256 bits (32 bytes) after Base64 decoding");
        }
        this.keySpec = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);   // a FRESH random IV every call — reusing an IV with GCM breaks its security guarantee entirely

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // The IV isn't secret — prepend it so the receiver has what it needs to decrypt.
            byte[] combined = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    public String decrypt(String base64CipherText) {
        try {
            byte[] combined = Base64.getDecoder().decode(base64CipherText);
            byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
            byte[] ciphertext = new byte[combined.length - GCM_IV_LENGTH_BYTES];
            System.arraycopy(combined, 0, iv, 0, iv.length);
            System.arraycopy(combined, iv.length, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));

            byte[] plaintextBytes = cipher.doFinal(ciphertext);   // throws automatically if tampered or wrong key
            return new String(plaintextBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed — payload may be corrupted, tampered, or the key is wrong", e);
        }
    }

    public static void main(String[] args) {
        String secretKey = "8WT0wPcFBMsWgy0c1Nt3PwRXcuigXnAGI/xnyJLF2Jk=";
        AesGcmEncryptor encryptor = new AesGcmEncryptor(secretKey);
        String loginBody = """
            {"phoneNumber":"9876543210","password":"password"}
            """;

        String encryptedBody =  encryptor.encrypt(loginBody);

        System.out.println("Encrypted body:");
        System.out.println(encryptedBody);

      //  String decryptedBody = encryptor.decrypt(encryptedBody);
        String decryptedBody2 = encryptor.decrypt("Hlx7Yvok+wOfBaatRqD0ajNy6O31HV9O32c84Adxx5LMQfFnPRLH/FP1x8/CLdcmIcqKxn9egFozhE4d49hhvrEUFRDI958UOwwY2tEbQtfSAXPkvoLm98xxHEAhXhaN43vziriv5sARanu/Yvz4roOot4AeYXx3m3XKQTvo98WnPajuUgqamY2yzxGXgLXQ1pbaMJYHMLx2yLxqfv76dpE2W7IPbCGnRA+1qY1bqat4s7tGXpT2SF1TOscYhLAnCuzogPiBCHHFisqbUTv2rd5ZwCihgEcKn0cU11toGzCxnwb7rokId+OYvUupCZF5RA0FHZ0JwaY7EtPydfwCYXTrsusn62I+xvZxSrIAzjEguR89Fy+i29m/NICpckKXKJx4hUTIR+WT3Od3aCWNUVfB1K+3bWFD6YDyWeieonX6Usd5G3RHsk4Ue43jYe438FvWT4hR7JNytBD2H+ESL3jJ72DyBbc1cCA8+1+xoDqDlC/Ej2VTkmf1op8DsOYHjYpZ1AqQZ7tGO+Cw86ElmHGEh14k8Bimx1BMzoSFu3d55bR1Cwr2BO7QEsbJ68tIevmdYTzLsdMSBDQfMwshvV1+0pLkotaw7I//PXbya0t9IjRJZw214v6haEB+PbHWQYBOWIg98nzy1uGBzl/j9CaJlgBKzmvaemLv10PPyeQ7elv2mIxSaTOcDdsL5lIjajmgX5XdyNqugbQ00v059Q==");

        System.out.println("Decrypted body:");
        System.out.println(decryptedBody2);





    }
}
