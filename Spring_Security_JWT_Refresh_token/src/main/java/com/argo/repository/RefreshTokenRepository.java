package com.argo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.argo.dto.RefreshRequset;
import com.argo.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer>{

	Optional<RefreshToken> findByToken(RefreshRequset refRequest);

}
