package com.shubham.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shubham.library.entity.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
}
