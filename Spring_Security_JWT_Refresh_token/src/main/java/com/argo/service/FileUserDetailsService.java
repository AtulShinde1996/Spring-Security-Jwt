//package com.argo.service;
//
//import java.io.EOFException;
//import java.io.FileInputStream;
//import java.io.FileNotFoundException;
//import java.io.IOException;
//import java.io.ObjectInputStream;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import com.argo.entity.User;
//
//@Service
//public class FileUserDetailsService {
//
//	@Value("${filePath}")
//	private String filePath;
//	
//	public User findByUsername(String userName)  {
//		Path path=Paths.get(filePath,"user.ser");
//		try(ObjectInputStream ois=new ObjectInputStream(new FileInputStream(path.toFile()))){
//			while(true) {
//				User user= (User) ois.readObject();
//				if(user.getUserName().equals(userName)) {
//					 return user;
//				}
//			} 
//		}catch (EOFException e) {
//		    // ✅ End of file reached → loop stops automatically
//		    return null;
//		}
//		catch (FileNotFoundException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//			return null;
//		} catch (IOException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//			return null;
//		} catch (ClassNotFoundException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//			return null;
//		}
//		
//	}
//	
//}
