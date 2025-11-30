package com.example.bookproject.service;


import com.example.bookproject.contract.MemberRequest;
import com.example.bookproject.contract.MemberResponse;
import com.example.bookproject.entity.Member;
import com.example.bookproject.exception.BusinessException;
import com.example.bookproject.exception.ResourceNotFoundException;
import com.example.bookproject.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- CREATE MEMBER ----------
    @Test
    void createMember_shouldCreateSuccessfully() {
        MemberRequest request = new MemberRequest("Sruthi", "sruthi@example.com");

        Member saved = new Member();
        saved.setId(1L);
        saved.setName("Sruthi");
        saved.setEmail("sruthi@example.com");

        when(memberRepository.existsByEmail("sruthi@example.com")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenReturn(saved);

        MemberResponse result = memberService.createMember(request);

        assertEquals("Sruthi", result.getName());
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void createMember_duplicateEmail_shouldThrow() {
        when(memberRepository.existsByEmail("sruthi@example.com")).thenReturn(true);

        MemberRequest request = new MemberRequest("Sruthi", "sruthi@example.com");

        assertThrows(BusinessException.class, () -> memberService.createMember(request));
    }

    // ---------- GET ALL MEMBERS ----------
    @Test
    void getAllMembers_shouldReturnPage() {
        Member member = new Member();
        member.setId(1L);
        member.setName("John");

        Page<Member> page = new PageImpl<>(List.of(member));
        when(memberRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<MemberResponse> result = memberService.getAllMembers(PageRequest.of(0, 10));

        assertThat(result.getContent().size()).isEqualTo(1);
        assertEquals("John", result.getContent().get(0).getName());
    }

    // ---------- GET MEMBER BY ID ----------
    @Test
    void getMemberById_shouldReturnMember() {
        Member member = new Member();
        member.setId(1L);
        member.setName("John");

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        MemberResponse result = memberService.getMemberById(1L);
        assertEquals("John", result.getName());
    }

    @Test
    void getMemberById_notFound_shouldThrow() {
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> memberService.getMemberById(1L));
    }

    // ---------- UPDATE MEMBER ----------
    @Test
    void updateMember_shouldUpdateSuccessfully() {
        Member existing = new Member();
        existing.setId(1L);
        existing.setEmail("old@example.com");
        existing.setName("Old");

        MemberRequest request = new MemberRequest("Updated", "updated@example.com");

        when(memberRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(memberRepository.existsByEmail("updated@example.com")).thenReturn(false);
        when(memberRepository.save(existing)).thenReturn(existing);

        MemberResponse result = memberService.updateMember(1L, request);

        assertEquals("Updated", result.getName());
        assertEquals("updated@example.com", result.getEmail());
    }

    @Test
    void updateMember_duplicateEmail_shouldThrow() {
        Member existing = new Member();
        existing.setId(1L);
        existing.setEmail("old@example.com");

        MemberRequest request = new MemberRequest("New", "duplicate@example.com");

        when(memberRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(memberRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> memberService.updateMember(1L, request));
    }

    @Test
    void updateMember_notFound_shouldThrow() {
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        MemberRequest request = new MemberRequest("X", "x@example.com");

        assertThrows(ResourceNotFoundException.class, () -> memberService.updateMember(1L, request));
    }
}