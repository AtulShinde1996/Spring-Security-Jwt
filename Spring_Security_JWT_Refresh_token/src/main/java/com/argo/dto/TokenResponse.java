package com.argo.dto;

public class TokenResponse {

	private String accessToken;
	
	private String refreshToken;

	public TokenResponse(String accessToken, String refreshToken) {
		super();
		this.accessToken = accessToken;
		this.refreshToken = refreshToken;
	}

	public TokenResponse() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	@Override
	public String toString() {
		return "tokenResponse [accessToken=" + accessToken + ", refreshToken=" + refreshToken + "]";
	}
	
	
}
