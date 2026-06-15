package com.dollop.smartschoolbharat.service.interfaces;

import org.springframework.security.core.userdetails.UserDetails;

import com.dollop.smartschoolbharat.exception.UsernameNotFoundException;

public interface CustomUserDetailsService {
	UserDetails loadUserByUsername(String username)
	        throws UsernameNotFoundException;

}
