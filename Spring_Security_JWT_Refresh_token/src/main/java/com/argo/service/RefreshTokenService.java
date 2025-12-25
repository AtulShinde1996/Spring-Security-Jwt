package com.argo.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.argo.dto.RefreshRequset;
import com.argo.entity.RefreshToken;
import com.argo.entity.User;
import com.argo.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

	@Autowired
	 RefreshTokenRepository repo;
	
    private static final long REFRESH_TOKEN_DAYS = 14;

	
	public RefreshToken createRefreshToken(User user) {
		RefreshToken refToken=new RefreshToken();
		refToken.setUser(user);
		refToken.setToken(UUID.randomUUID().toString());
		refToken.setExpiryDate(LocalDateTime.now().plusDays(REFRESH_TOKEN_DAYS));
		return repo.save(refToken);
		
	}


	public RefreshToken validateRefreshToken(RefreshRequset refRequest) {
		RefreshToken refreshToken = null;
		Optional<RefreshToken> byRefreshToken = repo.findByToken(refRequest);
		if(byRefreshToken.isPresent()) {
			 refreshToken = byRefreshToken.get();
		}else {
			throw new NullPointerException("RefreshToken not valid...");
		}
		if(refreshToken.isRevoked() || refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
			  throw new RuntimeException("Refresh token expired");
		}
		return refreshToken;
	}


	public RefreshToken rotateRefreshToken(RefreshToken oldRefreshToken) {
		oldRefreshToken.setRevoked(true);
		repo.save(oldRefreshToken);
		
		RefreshToken rotateRefreshToken = createRefreshToken(oldRefreshToken.getUser());
		return rotateRefreshToken;
	}

}
