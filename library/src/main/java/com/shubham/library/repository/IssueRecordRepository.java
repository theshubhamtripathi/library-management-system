package com.shubham.library.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shubham.library.entity.IssueRecord;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findByMemberId(Long memberId);

    List<IssueRecord> findByReturnDateIsNull();

}
