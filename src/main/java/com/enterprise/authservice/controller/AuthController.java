package com.enterprise.authservice.controller;

import com.enterprise.authservice.dto.AuthRequest;
import com.enterprise.authservice.dto.AuthResponse;
import com.enterprise.authservice.util.JwtUtil;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/auth")
public class AuthController {
	
	// Inject server port for logging
	@Value("${server.port}")
	private String serverPort;

	private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
	private final JwtUtil jwtUtil;

	public AuthController(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}

	@GetMapping("/hello")
	public String helloAuth() {
	    logger.info("Request(helloAuth) served by port: {}", serverPort);
	    return "Hello from Auth Service on port " + serverPort;
	}

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        logger.info("Request(login) served by port: {}", serverPort);
        // Simple dummy logic
        if ("admin".equals(request.getUsername()) && "password".equals(request.getPassword())) {
        	
            logger.info("Request(login) inside username {} pass {} ", request.getUsername(), request.getPassword());

            String token = jwtUtil.generateToken(request.getUsername());
            return new AuthResponse(true, "Login successful!", token);
        } else {
            return new AuthResponse(false, "Invalid credentials", null);
        }
    }
}