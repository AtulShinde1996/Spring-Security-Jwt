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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.argo.entity.User;

@Service
public class UserService {

	@Value("${filePath}")
	private String filePath;

	private final PasswordEncoder encoder = new BCryptPasswordEncoder();

	

	public User newCreateUser(User user) {
	    if (user.getPassword() == null || user.getPassword().isBlank()) {
	        throw new RuntimeException("Password cannot be empty");
	    }

	    // Encode password
	    user.setPassword(encoder.encode(user.getPassword()));

	    Path path = Paths.get(filePath, "user.ser");
	    List<User> users = new ArrayList<>();

	    // 1️⃣ Read existing users safely
	    if (Files.exists(path)) {
	        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
	            while (true) {
	                try {
	                    User u = (User) ois.readObject();
	                    users.add(u);
	                } catch (EOFException e) {
	                    break; // End of file reached
	                }
	            }
	        } catch (IOException | ClassNotFoundException e) {
	            throw new RuntimeException("Error reading user.ser file", e);
	        }
	    }

	    // 2️⃣ Optional: check duplicate username
	    boolean exists = users.stream()
	            .anyMatch(u -> u.getUserName().equals(user.getUserName()));
	    if (exists) {
	        throw new RuntimeException("Username already exists");
	    }

	    // 3️⃣ Add new user
	    users.add(user);

	    // 4️⃣ Write back all users
	    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
	        for (User u : users) {
	            oos.writeObject(u);
	        }
	    } catch (IOException e) {
	        throw new RuntimeException("Error writing user.ser file", e);
	    }

	    return user;
	}


	public List<User> getAllUserDetails() {
		Path path = Paths.get(filePath, "user.ser");

		if (!Files.exists(path)) {
			return new ArrayList<>();
		}

		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
			return (List<User>) ois.readObject();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return new ArrayList<>();
	}

	public User updateDeatails(User user) {
		List<User> users = getAllUserDetails();

		User existingUser = users.stream().filter(u -> u.getUserName().equals(user.getUserName())).findFirst()
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (user.getPassword() != null) {
			existingUser.setPassword(encoder.encode(user.getPassword()));
		}
		if (user.getRole() != null) {
			existingUser.setRole(user.getRole());
		}

		// save back
		Path path = Paths.get(filePath, "user.ser");
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
			oos.writeObject(users);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return existingUser;
	}

	public String deleteUserByUserName(String userName) {
		List<User> users = getAllUserDetails();

		boolean removed = users.removeIf(u -> u.getUserName().equalsIgnoreCase(userName));

		if (!removed) {
			return "NO USER FOUND";
		}

		Path path = Paths.get(filePath, "user.ser");
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
			oos.writeObject(users);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return userName + " deleted successfully";
	}

}
