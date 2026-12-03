package com.docmind.backend.security;

import com.docmind.backend.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
	private final UserRepository users;
	public DatabaseUserDetailsService(UserRepository users) { this.users = users; }
	@Override
	public UserDetails loadUserByUsername(String username) {
		var user = users.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));
		return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
				List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
	}
}
