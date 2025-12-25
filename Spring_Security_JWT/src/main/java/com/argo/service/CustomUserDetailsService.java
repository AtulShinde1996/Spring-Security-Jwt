package com.argo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.argo.entity.User;
@Service
public class CustomUserDetailsService implements UserDetailsService{

	@Autowired
	FileUserDetailsService fileUserDetailsSerive;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		
		User user = fileUserDetailsSerive.findByUsername(username);
		if(user==null) {
			throw new UsernameNotFoundException("User not Found."+username);
		}
		  return new org.springframework.security.core.userdetails.User(
	            user.getUserName(),
	            user.getPassword(),
	            List.of(new SimpleGrantedAuthority(user.getRole()))
	    );
	}

}
