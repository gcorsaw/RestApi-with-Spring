package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@SpringBootApplication
@RestController
public class DemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	/*
	The @GetMapping will map the function of ResponseEntity to the localhost with port 8080 with the ending of the link being
	"hello". The function is going to have type of Map with the key-value paris being both Strings. This function is going to
	then return a ResponseEntity is going to 
	*/
	@GetMapping("/hello")
	public ResponseEntity<Map<String, String>> sayHello(){
		return ResponseEntity.ok(Map.of("message", "World!"));
	}
}
