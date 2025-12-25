package com.argo.dto;

public class RefreshRequset {

	private String refreshToken;

	public RefreshRequset() {
		super();
		// TODO Auto-generated constructor stub
	}

	public RefreshRequset(String refreshToken) {
		super();
		this.refreshToken = refreshToken;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	@Override
	public String toString() {
		return "RefershRequset [refreshToken=" + refreshToken + "]";
	}
	
	
}
