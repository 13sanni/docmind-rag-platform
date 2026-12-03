package com.docmind.backend.controller;

import com.docmind.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.http.HttpStatus;

@RestControllerAdvice
public class AuthExceptionHandler {
	@ExceptionHandler(AuthService.DuplicateAccountException.class)
	ProblemDetail duplicateAccount() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Username or email is already registered");
	}
	@ExceptionHandler(BadCredentialsException.class)
	ProblemDetail badCredentials() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid username or password");
	}
}
