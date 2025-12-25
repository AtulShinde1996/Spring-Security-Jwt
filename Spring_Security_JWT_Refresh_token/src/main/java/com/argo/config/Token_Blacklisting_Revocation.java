package com.argo.config;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Token_Blacklisting_Revocation {
// in -memory
	public  static Set<String> blacklist=ConcurrentHashMap.newKeySet();
	
	 public static void revokeToken(String token) {
	        blacklist.add(token);
	    }

	    public static boolean isRevoked(String token) {
	        return blacklist.contains(token);
	    }
}
