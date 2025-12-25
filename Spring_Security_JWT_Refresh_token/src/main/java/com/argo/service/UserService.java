package com.argo.service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.io.EOFException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.argo.entity.User;
import com.argo.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	UserRepository userRepo;
	

	private final PasswordEncoder encoder = new BCryptPasswordEncoder();

	

	public User newCreateUser(User user) {
	    if (user.getPassword() == null || user.getPassword().isBlank()) {
	        throw new RuntimeException("Password cannot be empty");
	    }

	    // Encode password
	    user.setPassword(encoder.encode(user.getPassword()));
	    userRepo.save(user);
	
	    return user;
	}


	public List<User> getAllUserDetails() {
		return userRepo.findAll();
	}

	

	public String deleteUserByUserName(String userName) {
		userRepo.deleteByUserName(userName);
		return userName + " deleted successfully";
	}

}
