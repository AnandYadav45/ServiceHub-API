package com.servicehub.auth.service;

import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;

    private static final String OTP_STORE = "otpStore";
    private static final String OTP_ATTEMPTS = "otpAttempts";

    private final Cache<String, String> otpStore;
    private final Cache<String, Integer> otpAttempts;

    public OtpServiceImpl(CacheManager cacheManager) {
       org.springframework.cache.Cache otpCache = cacheManager.getCache(OTP_STORE);
       org.springframework.cache.Cache attemptsCache = cacheManager.getCache(OTP_ATTEMPTS);

       if(otpCache == null) {
           throw new IllegalStateException( "Cache '" + OTP_STORE + "' is not configured");
       }
       if(attemptsCache == null) {
           throw new IllegalStateException( "Cache '" + OTP_ATTEMPTS + "' is not configured");
       }
        /*
         * Spring's Cache abstraction does not expose Caffeine's
         * atomic asMap().merge() operation directly.
         *
         * We therefore retrieve the native Caffeine cache.
         */

        this.otpStore = (Cache<String,String>) otpCache.getNativeCache();
        this.otpAttempts = (Cache<String,Integer>) attemptsCache.getNativeCache();
    }



    @Override
    public String generateOtp(String phoneNumber) {
        String otp = String.format("%906d", RANDOM.nextInt(1_000_000));

        otpStore.put(phoneNumber, otp);
        otpAttempts.invalidate(phoneNumber);

        return otp;
    }

    @Override
    public boolean verifyOtp(String phoneNumber, String otp) {
        Integer currentAttempts = otpAttempts.getIfPresent(phoneNumber);

        if(currentAttempts != null && currentAttempts >= MAX_ATTEMPTS) {
            otpStore.invalidate(phoneNumber);
            return false;
        }
        String storedOtp = otpStore.getIfPresent(phoneNumber);
        if(storedOtp == null) {
            return false;
        }
        if(!storedOtp.equals(otp)) {
            otpAttempts.asMap().merge(
                    phoneNumber,
                    1,
                    Integer::sum
            );
            Integer updatedAttempts = otpAttempts.getIfPresent(phoneNumber);
            if (updatedAttempts != null
                    && updatedAttempts >= MAX_ATTEMPTS) {

                otpStore.invalidate(phoneNumber);
            }
            return false;
        }
        otpStore.invalidate(phoneNumber);
        otpAttempts.invalidate(phoneNumber);
        return true;
    }
}
