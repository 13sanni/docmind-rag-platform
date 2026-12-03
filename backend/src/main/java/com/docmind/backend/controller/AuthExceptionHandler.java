package com.docmind.backend.controller;

import com.docmind.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {
	@ExceptionHandler(AuthService.DuplicateAccountException.class)
	ProblemDetail duplicateAccount() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Username or email is already registered");
	}
}
