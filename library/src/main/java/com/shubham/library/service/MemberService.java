package com.shubham.library.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shubham.library.entity.Member;
import com.shubham.library.exception.ResourceNotFoundException;
import com.shubham.library.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> getAll() {
        return memberRepository.findAll();
    }

    public Member create(Member member) {
        return memberRepository.save(member);
    }

    public Member getById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

}
