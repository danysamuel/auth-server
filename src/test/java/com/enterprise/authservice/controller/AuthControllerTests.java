package com.enterprise.authservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.enterprise.authservice.dto.AuthRequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DisplayName("Auth Controller Integration Tests")
class AuthControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void setup() {
		// Setup test data if needed
	}

	@Test
	@DisplayName("Should return hello message from auth service")
	void testHelloEndpoint() throws Exception {
		mockMvc.perform(get("/auth/hello"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8"))
			.andExpect(content().string(containsString("Hello from Auth Service")));
	}

	@Test
	@DisplayName("Should successfully login with valid credentials")
	void testLoginWithValidCredentials() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.authenticated").value(true))
			.andExpect(jsonPath("$.message").value("Login successful!"))
			.andExpect(jsonPath("$.token").isString());
	}

	@Test
	@DisplayName("Should reject login with invalid credentials")
	void testLoginWithInvalidCredentials() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("wronguser", "wrongpass");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.authenticated").value(false))
			.andExpect(jsonPath("$.message").value("Invalid credentials"));
	}

	@Test
	@DisplayName("Should reject login with wrong password but correct username")
	void testLoginWithWrongPassword() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "wrongpass");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.authenticated").value(false))
			.andExpect(jsonPath("$.message").value("Invalid credentials"));
	}

	@Test
	@DisplayName("Should handle JSON request with all fields")
	void testLoginRequestStructure() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.authenticated").exists())
			.andExpect(jsonPath("$.message").exists());
	}

	@Test
	@DisplayName("Should return 400 for invalid JSON request")
	void testLoginWithInvalidJson() throws Exception {
		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{invalid json}"))
			.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Should return 400 for missing request body")
	void testLoginWithMissingBody() throws Exception {
		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON))
			.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Should handle multiple consecutive login requests")
	void testMultipleLoginRequests() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert - Call multiple times
		for (int i = 0; i < 3; i++) {
			mockMvc.perform(post("/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticated").value(true))
				.andExpect(jsonPath("$.token").isString());
		}
	}

	@Test
	@DisplayName("Should handle POST without proper content type")
	void testLoginWithoutContentType() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert - Returns 415 Unsupported Media Type when content-type is missing
		mockMvc.perform(post("/auth/login")
				.content(requestBody))
			.andExpect(status().isUnsupportedMediaType());
	}

	@Test
	@DisplayName("Should accept authentication attempts with empty credentials")
	void testLoginWithEmptyCredentials() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("", "");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.authenticated").value(false));
	}

	@Test
	@DisplayName("Should return proper response structure for authenticated users")
	void testAuthResponseStructure() throws Exception {
		// Arrange
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);

		// Act & Assert
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.authenticated").isBoolean())
			.andExpect(jsonPath("$.message").isString())
			.andExpect(jsonPath("$.token").isString());
	}

}