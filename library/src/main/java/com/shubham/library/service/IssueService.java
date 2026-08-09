package com.shubham.library.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shubham.library.dto.IssueResponseDTO;
import com.shubham.library.entity.Book;
import com.shubham.library.entity.IssueRecord;
import com.shubham.library.entity.Member;
import com.shubham.library.exception.BookNotAvailableException;
import com.shubham.library.exception.ResourceNotFoundException;
import com.shubham.library.repository.BookRepository;
import com.shubham.library.repository.IssueRecordRepository;
import com.shubham.library.repository.MemberRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IssueService {

    private static final int LOAN_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0;

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueRecordRepository issueRecordRepository;

    public IssueService(BookRepository bookRepository, MemberRepository memberRepository,
                         IssueRecordRepository issueRecordRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRecordRepository = issueRecordRepository;
    }

    // @Transactional is required here because issuing a book performs two
    // writes: flipping the book's availability and creating the issue record.
    // Without a transaction, a failure between the two writes could leave a
    // book marked unavailable with no record of who holds it.
    @Transactional
    public IssueResponseDTO issueBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Book is not available for issuing: " + book.getTitle());
        }

        book.setAvailable(false);
        bookRepository.save(book);

        IssueRecord issueRecord = new IssueRecord();
        issueRecord.setBook(book);
        issueRecord.setMember(member);
        issueRecord.setIssueDate(LocalDate.now());
        issueRecord.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));
        issueRecord.setFine(0.0);
        issueRecordRepository.save(issueRecord);

        log.info("Issued book {} to member {}", bookId, memberId);
        return toDTO(issueRecord);
    }

    @Transactional
    public IssueResponseDTO returnBook(Long issueId) {
        IssueRecord issueRecord = issueRecordRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue record not found with id: " + issueId));

        if (issueRecord.getReturnDate() != null) {
            throw new BookNotAvailableException("Book already returned for issue id: " + issueId);
        }

        LocalDate returnDate = LocalDate.now();
        issueRecord.setReturnDate(returnDate);
        issueRecord.setFine(calculateFine(issueRecord.getDueDate(), returnDate));

        Book book = issueRecord.getBook();
        book.setAvailable(true);
        bookRepository.save(book);
        issueRecordRepository.save(issueRecord);

        log.info("Returned book for issue id {}", issueId);
        return toDTO(issueRecord);
    }

    public List<IssueResponseDTO> getAllIssues() {
        return issueRecordRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            return daysLate * FINE_PER_DAY;
        }
        return 0.0;
    }

    private IssueResponseDTO toDTO(IssueRecord issueRecord) {
        return new IssueResponseDTO(
                issueRecord.getId(),
                issueRecord.getBook().getTitle(),
                issueRecord.getMember().getName(),
                issueRecord.getIssueDate(),
                issueRecord.getDueDate(),
                issueRecord.getReturnDate(),
                issueRecord.getFine()
        );
    }

}
