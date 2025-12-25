package com.argo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.argo.config.Token_Blacklisting_Revocation;
import com.argo.dto.RefreshRequset;
import com.argo.dto.TokenResponse;
import com.argo.entity.RefreshToken;
import com.argo.entity.User;
import com.argo.service.CustomUserDetailsService;
import com.argo.service.RefreshTokenService;
import com.argo.service.UserService;
import com.argo.util.JwtUtil;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserService service;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	JwtUtil jwtUtil;

	@Autowired
	CustomUserDetailsService customUserDetailService;

	@Autowired
	RefreshTokenService refreshTokenService;

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody User user, HttpServletResponse response) {
		try {
			// 1️⃣ Authenticate username/password
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(user.getUserName(), user.getPassword()));
		} catch (BadCredentialsException e) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		UserDetails userDetails = customUserDetailService.loadUserByUsername(user.getUserName());
		String accessToken = jwtUtil.generateToken(userDetails);

		Cookie cookie = new Cookie("JWT_TOKEN", accessToken);
		cookie.setHttpOnly(true); // 🔐 prevent JS access --> xss
		cookie.setSecure(false); // true in prod (HTTPS) --> localhost (False)
		cookie.setPath("/"); // send to all APIs
		cookie.setMaxAge(15 * 60); // 15 minutes

		// refreshToken
		RefreshToken refToken = refreshTokenService.createRefreshToken(user);
		Cookie refreshCookie = new Cookie("REFRESH_TOKEN", refToken.getToken());
		refreshCookie.setHttpOnly(true); // 🔐 Only accessible by server
		refreshCookie.setSecure(false); // True in production
		refreshCookie.setPath("/refreshToken"); // Only sent for refresh API
		refreshCookie.setMaxAge(14 * 24 * 60 * 60); // 14 days

		response.addCookie(cookie);
		response.addCookie(refreshCookie);

		return ResponseEntity.ok("Login successful");
	}

	@PostMapping("/refreshToken")
	public ResponseEntity<?> refershToken(@CookieValue("REFRESH_TOKEN") String refreshToken,
			HttpServletResponse response) {

		RefreshToken oldRefreshToken = refreshTokenService.validateRefreshToken(refreshToken);

		UserDetails userDetails = customUserDetailService.loadUserByUsername(oldRefreshToken.getUser().getUserName());

		String newAccessToken = jwtUtil.generateToken(userDetails);

		Cookie jwtCookie = new Cookie("JWT_TOKEN", newAccessToken);
		jwtCookie.setHttpOnly(true); // 🔐 prevent JS access --> xss
		jwtCookie.setSecure(false); // true in prod (HTTPS) --> localhost (False)
		jwtCookie.setPath("/"); // send to all APIs
		jwtCookie.setMaxAge(15 * 60); // 15 minutes
		
		// Refresh Token Rotation
		/*
		 * Old refresh token ❌ New refresh token ✅ Why? If a refresh token is stolen →
		 * attacker can use it only once This is how Google, Netflix, etc. work
		 */

		RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(oldRefreshToken);
	    Cookie refreshCookie = new Cookie("REFRESH_TOKEN", newRefreshToken.getToken());
	    refreshCookie.setHttpOnly(true);
	    refreshCookie.setSecure(false);
	    refreshCookie.setPath("/refreshToken");
	    refreshCookie.setMaxAge(14 * 24 * 60 * 60);
	    
	    response.addCookie(jwtCookie);
	    response.addCookie(refreshCookie);
		
		return new ResponseEntity<>(HttpStatus.OK);

	}

	/*
	 * Token Blacklisting Token Revocation / Logout
	 */

	@PostMapping("/logout")
	public ResponseEntity<String> logout(@CookieValue(value = "JWT_TOKEN", required = false) String jwt,
	                                     @CookieValue(value = "REFRESH_TOKEN", required = false) String refreshToken,
	                                     HttpServletResponse response) {

	    if(jwt != null) {
	        Token_Blacklisting_Revocation.revokeToken(jwt);
	    }
	    if(refreshToken != null) {
	        Token_Blacklisting_Revocation.revokeToken(refreshToken);
	    }

	    // Clear cookies
	    Cookie jwtCookie = new Cookie("JWT_TOKEN", null);
	    jwtCookie.setHttpOnly(true);
	    jwtCookie.setPath("/");
	    jwtCookie.setMaxAge(0);

	    Cookie refreshCookie = new Cookie("REFRESH_TOKEN", null);
	    refreshCookie.setHttpOnly(true);
	    refreshCookie.setPath("/refreshToken");
	    refreshCookie.setMaxAge(0);

	    response.addCookie(jwtCookie);
	    response.addCookie(refreshCookie);

	    return ResponseEntity.ok("Logged out successfully");
	}


	@PostMapping("/newUser")
	public ResponseEntity<User> newUser(@RequestBody User user) {
		if (user == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		user.setRole((user.getRole() != null && user.getRole().equalsIgnoreCase("Admin")) ? "Admin" : "user");

		User newCreateUser = service.newCreateUser(user);
		if (newCreateUser != null) {
			return new ResponseEntity<User>(newCreateUser, HttpStatus.CREATED);
		}
		return new ResponseEntity<User>(HttpStatus.NO_CONTENT);
	}

	@GetMapping("/allUsers")
	public ResponseEntity<List<User>> alluserList() {
		List<User> allUserDetails = service.getAllUserDetails();
		if (allUserDetails.isEmpty()) {
			return new ResponseEntity<List<User>>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<List<User>>(allUserDetails, HttpStatus.OK);
	}

	@PostMapping("/deleteUser/{userName}")
	public ResponseEntity<String> deletaUser(@PathVariable String userName) {
		String massage = service.deleteUserByUserName(userName);
		return new ResponseEntity<String>(massage, HttpStatus.OK);
	}
}
