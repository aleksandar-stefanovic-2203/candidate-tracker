package com.manageitout.candidate_tracker.features.employee.changePassword;

import com.manageitout.candidate_tracker.features.employee.changePassword.contracts.*;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.manageitout.candidate_tracker.common.models.Employee;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ChangePasswordController implements ChangePasswordApi {

	private final ChangePasswordValidator validator;
	private final ChangePasswordService service;

	public ChangePasswordController(ChangePasswordValidator validator, ChangePasswordService service) {
		this.validator = validator;
		this.service = service;
	}
	
	@Override
	public ResponseEntity<Void> changePassword(PasswordChangeRequest request, HttpServletRequest httpRequest) {
		Optional<Employee> employee = validator.employee(httpRequest);
		if (employee.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		
		PasswordChangeRequest valid = validator.validate(request);
		return service.change(employee.get(), valid)
				? ResponseEntity.noContent().build() : ResponseEntity.badRequest().build();
	}

}
