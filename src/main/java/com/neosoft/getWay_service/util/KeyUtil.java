package com.neosoft.getWay_service.util;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

public class KeyUtil {
    public static KeyPair generateRsaKey() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        return gen.generateKeyPair();
    }
}