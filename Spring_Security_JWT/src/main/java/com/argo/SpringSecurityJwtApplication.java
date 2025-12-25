package com.argo;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.argo.entity.User;

@SpringBootApplication
public class SpringSecurityJwtApplication implements CommandLineRunner  {

	@Autowired
	PasswordEncoder encoder;
	
	@Value("${filePath}")
	private String filePath;
	
	public static void main(String[] args) {
		SpringApplication.run(SpringSecurityJwtApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
		
		Path path=Paths.get(filePath,"user.ser");

//		List<User> uerList=Arrays.asList(new User("Atul", encoder.encode("Atul@123"), "USER"),
//				new User("Rahul", encoder.encode("Rahul@123"), "ADMIN"));
//		
		User user=new User("Atul", encoder.encode("Atul@123"), "USER");
		
		try(ObjectOutputStream oos=new ObjectOutputStream(new FileOutputStream(path.toFile()))){
			oos.writeObject(user);
		}
		
		
}
}
