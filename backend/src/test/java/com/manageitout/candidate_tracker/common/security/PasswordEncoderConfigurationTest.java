package com.manageitout.candidate_tracker.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordEncoderConfigurationTest {

	private final PasswordEncoder passwordEncoder = new PasswordEncoderConfiguration().passwordEncoder();

	@Test
	void createsPrefixedBcryptHashes() {
		String encodedPassword = passwordEncoder.encode("test-password");

		assertThat(passwordEncoder).isInstanceOf(DelegatingPasswordEncoder.class);
		assertThat(encodedPassword).startsWith("{bcrypt}");
		assertThat(passwordEncoder.matches("test-password", encodedPassword)).isTrue();
		assertThat(passwordEncoder.matches("wrong-password", encodedPassword)).isFalse();
	}

	@Test
	void matchesExistingUnprefixedBcryptHashes() {
		String legacyHash = new BCryptPasswordEncoder().encode("existing-password");
		legacyHash = "$2b$" + legacyHash.substring(4);

		assertThat(passwordEncoder.matches("existing-password", legacyHash)).isTrue();
	}
}
