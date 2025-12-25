package com.argo.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SigningRSAKeysConfig  {


	 @Bean
	    public PrivateKey privateKey() throws Exception {
	        String key = Files.readString(
	                Path.of("src/main/resources/keys/private_key_pkcs8.pem"));

	        key = key
	                .replace("-----BEGIN PRIVATE KEY-----", "")
	                .replace("-----END PRIVATE KEY-----", "")
	                .replaceAll("\\s", "");

	        byte[] decoded = Base64.getDecoder().decode(key);
	        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);

	        return KeyFactory.getInstance("RSA").generatePrivate(keySpec);
	    }

	    @Bean
	    public PublicKey publicKey() throws Exception {
	        String key = Files.readString(
	                Path.of("src/main/resources/keys/public_key.pem"));

	        key = key
	                .replace("-----BEGIN PUBLIC KEY-----", "")
	                .replace("-----END PUBLIC KEY-----", "")
	                .replaceAll("\\s", "");

	        byte[] decoded = Base64.getDecoder().decode(key);
	        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);

	        return KeyFactory.getInstance("RSA").generatePublic(keySpec);
	    }
}
