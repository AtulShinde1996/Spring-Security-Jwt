package com.argo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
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
	public ResponseEntity<?> login(@RequestBody User user) {
		try {
			// 1️⃣ Authenticate username/password
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(user.getUserName(), user.getPassword()));
		} catch (BadCredentialsException e) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		UserDetails userDetails = customUserDetailService.loadUserByUsername(user.getUserName());
		String accessToken = jwtUtil.generateToken(userDetails);

		// refreshToken
		RefreshToken refToken = refreshTokenService.createRefreshToken(user);
		TokenResponse tokenResponse = new TokenResponse();
		tokenResponse.setAccessToken(accessToken);
		tokenResponse.setRefreshToken(refToken.getToken());

		return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
	}

	@PostMapping("/refreshToken")
	public ResponseEntity<TokenResponse> refershToken(@RequestBody RefreshRequset refRequest) {

		RefreshToken oldRefreshToken = refreshTokenService.validateRefreshToken(refRequest);

		UserDetails userDetails = customUserDetailService.loadUserByUsername(oldRefreshToken.getUser().getUserName());

		String newAccessToken = jwtUtil.generateToken(userDetails);
		
		

		// Refresh Token Rotation
		/*
		 * Old refresh token ❌ New refresh token ✅ Why? If a refresh token is stolen →
		 * attacker can use it only once This is how Google, Netflix, etc. work
		 */

		RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(oldRefreshToken);
		TokenResponse tokenResponse = new TokenResponse();
		tokenResponse.setAccessToken(newAccessToken);
		tokenResponse.setRefreshToken(newAccessToken);
		return new ResponseEntity<TokenResponse>(tokenResponse, HttpStatus.OK);

	}

	/*
	 * Token Blacklisting
	 *  Token Revocation / Logout
	 */

	@PostMapping("/logout")
	public ResponseEntity<String> logout(@RequestBody TokenResponse tokenResponse) {
		String accessToken = tokenResponse.getAccessToken();
		String refreshToken = tokenResponse.getRefreshToken();

		if (accessToken != null && !jwtUtil.isTokenExpired(accessToken)) {
			Token_Blacklisting_Revocation.revokeToken(accessToken);
		}

		if (refreshToken != null && !jwtUtil.isTokenExpired(refreshToken)) {
			Token_Blacklisting_Revocation.revokeToken(refreshToken);
		}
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
