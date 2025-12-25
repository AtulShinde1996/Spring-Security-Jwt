package com.argo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.argo.entity.User;
import com.argo.repository.UserRepository;
@Service
public class CustomUserDetailsService implements UserDetailsService{

	@Autowired
	UserRepository userRepo;
	
	@Override
	public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
		
		
		User user = userRepo.findByUserName(userName);
		if(user==null) {
			throw new UsernameNotFoundException("User not Found."+userName);
		}
		  return new org.springframework.security.core.userdetails.User(
	            user.getUserName(),
	            user.getPassword(),
	            List.of(new SimpleGrantedAuthority(user.getRole()))
	    );
	}

}
