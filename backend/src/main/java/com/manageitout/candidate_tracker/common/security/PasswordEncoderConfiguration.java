package com.manageitout.candidate_tracker.common.security;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfiguration {

	@Bean
	PasswordEncoder passwordEncoder() {
		BCryptPasswordEncoder bcryptPasswordEncoder = new BCryptPasswordEncoder();
		DelegatingPasswordEncoder delegatingPasswordEncoder = new DelegatingPasswordEncoder(
				"bcrypt",
				Map.of("bcrypt", bcryptPasswordEncoder));
		delegatingPasswordEncoder.setDefaultPasswordEncoderForMatches(bcryptPasswordEncoder);
		return delegatingPasswordEncoder;
	}
}
