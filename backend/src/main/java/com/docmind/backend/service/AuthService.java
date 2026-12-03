package com.docmind.backend.service;

import com.docmind.backend.dto.AuthResponse;
import com.docmind.backend.dto.LoginRequest;
import com.docmind.backend.dto.RegisterRequest;
import com.docmind.backend.entity.Role;
import com.docmind.backend.entity.User;
import com.docmind.backend.repository.UserRepository;
import com.docmind.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class AuthService {
	private final UserRepository users;
	private final PasswordEncoder passwords;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwt;

	public AuthService(UserRepository users, PasswordEncoder passwords, AuthenticationManager authenticationManager, JwtService jwt) {
		this.users = users; this.passwords = passwords; this.authenticationManager = authenticationManager; this.jwt = jwt;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String username = request.username().trim();
		String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
		if (users.existsByUsername(username) || users.existsByEmail(email))
			throw new DuplicateAccountException();
		User user;
		try {
			user = users.saveAndFlush(new User(username, passwords.encode(request.password()), email, Role.USER));
		} catch (DataIntegrityViolationException ex) {
			throw new DuplicateAccountException();
		}
		return response(user);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		var authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		return response((User) authentication.getPrincipal());
	}

	private AuthResponse response(User user) {
		return new AuthResponse(jwt.issue(user), new AuthResponse.UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name()));
	}

	public static class DuplicateAccountException extends RuntimeException { }
}
