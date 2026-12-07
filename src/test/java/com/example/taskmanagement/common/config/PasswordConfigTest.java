package com.example.taskmanagement.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordConfigTest {

    private final PasswordEncoder passwordEncoder =
            new PasswordConfig().passwordEncoder();

    @Test
    void encodesPasswordAsOneWayBcryptHash() {
        String rawPassword = "correct-horse-battery-staple";

        String firstHash = passwordEncoder.encode(rawPassword);
        String secondHash = passwordEncoder.encode(rawPassword);

        assertThat(firstHash).startsWith("$2");
        assertThat(firstHash).isNotEqualTo(rawPassword);
        assertThat(secondHash).isNotEqualTo(firstHash);
        assertThat(passwordEncoder.matches(rawPassword, firstHash)).isTrue();
        assertThat(passwordEncoder.matches("wrong-password", firstHash)).isFalse();
    }
}
