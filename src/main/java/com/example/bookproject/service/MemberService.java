package com.example.bookproject.service;

import com.example.bookproject.entity.Member;
import com.example.bookproject.exception.BusinessException;
import com.example.bookproject.exception.ResourceNotFoundException;
import com.example.bookproject.repository.MemberRepository;
import com.example.bookproject.contract.MemberRequest;
import com.example.bookproject.contract.MemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;

    public MemberResponse createMember(MemberRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Member with this email already exists");
        }
        Member member = new Member();
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        return toResponse(memberRepository.save(member));
    }

    public Page<MemberResponse> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable).map(this::toResponse);
    }

    public MemberResponse getMemberById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return toResponse(member);
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if (memberRepository.existsByEmail(request.getEmail()) &&
                !member.getEmail().equals(request.getEmail())) {
            throw new BusinessException("Email already registered");
        }
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        return toResponse(memberRepository.save(member));
    }

    private MemberResponse toResponse(Member member) {
        MemberResponse res = new MemberResponse();
        res.setId(member.getId());
        res.setName(member.getName());
        res.setEmail(member.getEmail());
        return res;
    }
}
