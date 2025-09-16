package com.agri.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class Encoder {
    public static void main(String[] args) {
        String rawPassword = "admin123"; // Change as needed
        String encoded = new BCryptPasswordEncoder().encode(rawPassword);
        System.out.println("Encoded password: " + encoded);
    }
}
