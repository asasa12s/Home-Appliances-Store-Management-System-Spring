package com.appliances.service;

import com.appliances.data.StoreMapper;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.transaction.annotation.Transactional;

public class AccountService {
    private static final int ITERATIONS = 600000;
    private static final String PREFIX = "pbkdf2-sha256$";
    private final StoreMapper mapper;
    private final SecureRandom random = new SecureRandom();

    public AccountService(StoreMapper mapper) { this.mapper = mapper; }

    public int register(String username, String email, String password, String fullName) {
        return mapper.createAccount(username, email, encode(password), fullName);
    }

    @Transactional
    public List<Map<String, Object>> authenticate(String login, String password) {
        if (login == null || password == null) return List.of();
        for (Map<String, Object> account : mapper.loginAccounts(login)) {
            String stored = (String) account.remove("password");
            if (!matches(password, stored)) continue;
            if (!stored.startsWith(PREFIX)) {
                int updated = mapper.replacePassword(((Number) account.get("id")).intValue(), stored, encode(password));
                if (updated != 1) return List.of();
            }
            return List.of(account);
        }
        return List.of();
    }

    @Transactional
    public boolean changePassword(int id, String current, String replacement) {
        String stored = mapper.passwordById(id);
        return matches(current, stored) && mapper.replacePassword(id, stored, encode(replacement)) == 1;
    }

    private String encode(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIX + ITERATIONS + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(derive(password, salt, ITERATIONS));
    }

    private boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        if (!stored.startsWith(PREFIX)) {
            return MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
        }
        String[] fields = stored.split("\\$", -1);
        if (fields.length != 4) return false;
        int rounds = Integer.parseInt(fields[1]);
        if (rounds < 1 || rounds > 2000000) return false;
        Base64.Decoder base64 = Base64.getDecoder();
        return MessageDigest.isEqual(derive(password, base64.decode(fields[2]), rounds), base64.decode(fields[3]));
    }

    private static byte[] derive(String password, byte[] salt, int rounds) {
        PBEKeySpec key = new PBEKeySpec(password.toCharArray(), salt, rounds, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        } finally { key.clearPassword(); }
    }
}