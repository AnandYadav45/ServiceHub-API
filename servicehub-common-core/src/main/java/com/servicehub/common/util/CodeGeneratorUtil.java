package com.servicehub.common.util;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ThreadLocalRandom;

public class CodeGeneratorUtil {
    private CodeGeneratorUtil(){}

    public static String generate(String prefix){
        long timestampPart = Instant.now().toEpochMilli();
        int randomPart = ThreadLocalRandom.current().nextInt(100, 1000);
//        return String.format("%s-%06d%d", prefix,timestampPart,randomPart);
        return prefix + "-" + timestampPart + randomPart;
    }

    public static void main(String[] args) throws Exception {

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256);

        SecretKey key = keyGenerator.generateKey();

        String base64Key =
                Base64.getEncoder().encodeToString(key.getEncoded());

        System.out.println("AES-256 Key:");
        System.out.println(base64Key);


        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        String password = Base64.getEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        System.out.println("password : "+password);
    }
}
