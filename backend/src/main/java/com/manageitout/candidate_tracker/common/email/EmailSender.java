package com.manageitout.candidate_tracker.common.email;

public interface EmailSender {
	void send(String recipient, String subject, String body);
}
