package com.healo.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healo.module.auth.dto.AuthDTOs.*;
import com.healo.module.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should register a new patient")
    void shouldRegisterNewPatient() throws Exception {
        RegisterPatientRequest request = RegisterPatientRequest.builder()
                .email("patient@test.com")
                .password("password123")
                .firstName("Test")
                .lastName("Patient")
                .phone("+49123456789")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.user.email").value("patient@test.com"))
                .andExpect(jsonPath("$.data.user.role").value("PATIENT"))
                .andReturn();

        assertThat(userRepository.existsByEmail("patient@test.com")).isTrue();
    }

    @Test
    @DisplayName("Should register a new doctor")
    void shouldRegisterNewDoctor() throws Exception {
        RegisterDoctorRequest request = RegisterDoctorRequest.builder()
                .email("doctor@test.com")
                .password("password123")
                .firstName("Test")
                .lastName("Doctor")
                .specialty("CARDIOLOGY")
                .licenseNumber("DOC-12345")
                .phone("+49123456789")
                .build();

        mockMvc.perform(post("/api/auth/register/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.user.role").value("DOCTOR"))
                .andExpect(jsonPath("$.data.user.firstName").value("Test"));
    }

    @Test
    @DisplayName("Should fail registration with existing email")
    void shouldFailRegistrationWithExistingEmail() throws Exception {
        RegisterPatientRequest request = RegisterPatientRequest.builder()
                .email("existing@test.com")
                .password("password123")
                .firstName("Test")
                .lastName("Patient")
                .build();

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    @DisplayName("Should login successfully after registration")
    void shouldLoginSuccessfully() throws Exception {
        RegisterPatientRequest registerRequest = RegisterPatientRequest.builder()
                .email("login@test.com")
                .password("password123")
                .firstName("Test")
                .lastName("Patient")
                .build();

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        LoginRequest loginRequest = LoginRequest.builder()
                .email("login@test.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.user.email").value("login@test.com"));
    }
}
