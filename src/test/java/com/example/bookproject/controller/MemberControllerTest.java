package com.example.bookproject.controller;
import com.example.bookproject.contract.MemberRequest;
import com.example.bookproject.contract.MemberResponse;
import com.example.bookproject.exception.BusinessException;
import com.example.bookproject.exception.ResourceNotFoundException;
import com.example.bookproject.service.MemberService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MemberService memberService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createMember_shouldReturn200() throws Exception {
        MemberResponse response = new MemberResponse(1L, "anu", "sruthi@example.com");
        Mockito.when(memberService.createMember(any())).thenReturn(response);

        MemberRequest request = new MemberRequest("anu", "sruthi@example.com");

        mockMvc.perform(post("/api/members")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("anu"));
    }

    @Test
    void createMember_invalidRequest_shouldReturn400() throws Exception {
        MemberRequest request = new MemberRequest("", "invalid-email");

        mockMvc.perform(post("/api/members")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); // validation error
    }

    @Test
    void createMember_duplicateEmail_shouldReturn409() throws Exception {
        MemberRequest request = new MemberRequest("Sruthi", "sruthi@example.com");
        Mockito.when(memberService.createMember(any()))
                .thenThrow(new BusinessException("Email already exists"));

        mockMvc.perform(post("/api/members")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllMembers_shouldReturn200() throws Exception {
        MemberResponse res = new MemberResponse(1L, "John", "john@example.com");
        Page<MemberResponse> page = new PageImpl<>(List.of(res));
        Mockito.when(memberService.getAllMembers(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/members")
                        .with(jwt())
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void getMember_shouldReturn200() throws Exception {
        MemberResponse res = new MemberResponse(1L, "John", "john@example.com");
        Mockito.when(memberService.getMemberById(1L)).thenReturn(res);

        mockMvc.perform(get("/api/members/1")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getMember_notFound_shouldReturn404() throws Exception {
        Mockito.when(memberService.getMemberById(5L))
                .thenThrow(new ResourceNotFoundException("Member not found"));

        mockMvc.perform(get("/api/members/5")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMember_shouldReturn200() throws Exception {
        MemberResponse response = new MemberResponse(1L, "Updated", "updated@example.com");
        Mockito.when(memberService.updateMember(eq(1L), any())).thenReturn(response);

        MemberRequest req = new MemberRequest("Updated", "updated@example.com");

        mockMvc.perform(put("/api/members/1")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void updateMember_invalidData_shouldReturn400() throws Exception {
        MemberRequest req = new MemberRequest("", "");

        mockMvc.perform(put("/api/members/1")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMember_duplicateEmail_shouldReturn409() throws Exception {
        MemberRequest req = new MemberRequest("anu", "duplicate@example.com");
        Mockito.when(memberService.updateMember(eq(1L), any()))
                .thenThrow(new BusinessException("Email already exists"));

        mockMvc.perform(put("/api/members/1")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void updateMember_notFound_shouldReturn404() throws Exception {
        MemberRequest req = new MemberRequest("Test", "test@example.com");
        Mockito.when(memberService.updateMember(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Member not found"));

        mockMvc.perform(put("/api/members/99")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    // ---------- SECURITY ----------
    @Test
    void securedEndpoint_withoutJwt_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/members"))
                .andExpect(status().isUnauthorized());
    }
}
