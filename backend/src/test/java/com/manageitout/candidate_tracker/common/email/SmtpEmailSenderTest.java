package com.manageitout.candidate_tracker.common.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class SmtpEmailSenderTest {

	@Test
	void sendsConfiguredPlainTextMessage() {
		JavaMailSender mailSender = mock(JavaMailSender.class);
		SmtpEmailSender emailSender = new SmtpEmailSender(mailSender, "no-reply@example.test");

		emailSender.send("candidate@example.test", "Application update", "Your application was received.");

		ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
		verify(mailSender).send(messageCaptor.capture());
		SimpleMailMessage sentMessage = messageCaptor.getValue();

		assertThat(sentMessage.getFrom()).isEqualTo("no-reply@example.test");
		assertThat(sentMessage.getTo()).containsExactly("candidate@example.test");
		assertThat(sentMessage.getSubject()).isEqualTo("Application update");
		assertThat(sentMessage.getText()).isEqualTo("Your application was received.");
	}
}
