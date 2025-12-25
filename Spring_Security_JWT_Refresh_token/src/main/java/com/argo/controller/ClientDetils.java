package com.argo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/client")
public class ClientDetils {

	@GetMapping("/details")
	public ResponseEntity<Map<String,String>> clientDeatils(){
		Map<String, String> details=new HashMap<>();
		details.put("Max", "Infosys");
		details.put("Thomus", "TCS");
		details.put("Glinda", "Wipro");
		return new ResponseEntity<Map<String,String>>(details,HttpStatus.OK);
	}
	
}
