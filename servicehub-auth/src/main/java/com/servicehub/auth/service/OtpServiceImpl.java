package com.servicehub.auth.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;

    // In-memory, per-instance — Caffeine's own expiry handles the 5-minute TTL directly
    private final Cache<String, String> otpStore = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(10_000)
            .build();

    private final Cache<String, AtomicInteger> attempts = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(10_000).build();


    @Override
    public String generateAndStore(String phoneNumber) {
        String otp = String.format("%906d", RANDOM.nextInt(1_000_000));
        otpStore.put(phoneNumber, otp);
        attempts.invalidate(phoneNumber);

        return otp;
    }

    @Override
    public boolean verify(String phoneNumber, String otp) {
        String stored = otpStore.getIfPresent(phoneNumber);
        if (stored == null || otp == null) {
            return false;
        }
        if(attempts.get(phoneNumber, k -> new AtomicInteger()).incrementAndGet() > MAX_ATTEMPTS) {
            otpStore.invalidate(phoneNumber);
            return false;
        }
        boolean valid = MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8), otp.getBytes(StandardCharsets.UTF_8));
        if(valid) {
            otpStore.invalidate(phoneNumber);
            attempts.invalidate(phoneNumber);
        }
        return valid;
    }
}
