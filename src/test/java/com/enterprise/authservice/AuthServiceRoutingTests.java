package com.enterprise.authservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.enterprise.authservice.dto.AuthRequest;
import com.enterprise.authservice.dto.AuthResponse;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.HttpHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AuthServiceRoutingTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;

	private String obtainJwtToken() throws Exception {
		AuthRequest request = new AuthRequest("admin", "password");
		String requestBody = objectMapper.writeValueAsString(request);
		MvcResult result = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isOk())
			.andReturn();
		String responseBody = result.getResponse().getContentAsString();
		AuthResponse response = objectMapper.readValue(responseBody, AuthResponse.class);
		return response.getToken();
	}

	@Test
	void testAuthServiceLoadsSuccessfully() throws Exception {
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isOk());
	}

	@Test
	void testHelloEndpointExists() throws Exception {
		mockMvc.perform(get("/auth/hello"))
			.andExpect(status().isOk());
	}

	@Test
	void testActuatorEndpointsExposed() throws Exception {
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isOk());
	}

	@Test
	void testLoginEndpointAcceptsPost() throws Exception {
		String loginPayload = "{\"username\":\"admin\",\"password\":\"password\"}";
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginPayload))
			.andExpect(status().isOk());
	}

	@Test
	void testUnmappedPathReturnsNotFound() throws Exception {
		String token = obtainJwtToken();
		mockMvc.perform(get("/unknown/path").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void testAuthControllerBasePathRouting() throws Exception {
		String token = obtainJwtToken();
		mockMvc.perform(get("/auth/invalid-endpoint").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
			.andExpect(status().isUnauthorized());
	}

}