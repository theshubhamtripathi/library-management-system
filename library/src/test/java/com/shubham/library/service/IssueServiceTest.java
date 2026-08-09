package com.shubham.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shubham.library.dto.IssueResponseDTO;
import com.shubham.library.entity.Book;
import com.shubham.library.entity.IssueRecord;
import com.shubham.library.entity.Member;
import com.shubham.library.exception.BookNotAvailableException;
import com.shubham.library.exception.ResourceNotFoundException;
import com.shubham.library.repository.BookRepository;
import com.shubham.library.repository.IssueRecordRepository;
import com.shubham.library.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private IssueRecordRepository issueRecordRepository;

    @InjectMocks
    private IssueService issueService;

    @Test
    void testIssueBookSuccess() {
        Book book = new Book(1L, "Clean Code", "Robert Martin", "111-1", true);
        Member member = new Member(1L, "Alice", "alice@example.com");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(issueRecordRepository.save(any(IssueRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IssueResponseDTO result = issueService.issueBook(1L, 1L);

        assertEquals("Clean Code", result.getBookTitle());
        assertEquals("Alice", result.getMemberName());
        assertEquals(LocalDate.now(), result.getIssueDate());
        assertEquals(LocalDate.now().plusDays(14), result.getDueDate());
        assertEquals(0.0, result.getFine());
        assertFalse(book.isAvailable());
        verify(bookRepository).save(book);
    }

    @Test
    void testIssueUnavailableBookThrows() {
        Book book = new Book(1L, "Clean Code", "Robert Martin", "111-1", false);
        Member member = new Member(1L, "Alice", "alice@example.com");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        assertThrows(BookNotAvailableException.class, () -> issueService.issueBook(1L, 1L));

        verify(issueRecordRepository, never()).save(any(IssueRecord.class));
    }

    @Test
    void testReturnBookCalculatesFine() {
        Book book = new Book(1L, "Clean Code", "Robert Martin", "111-1", false);
        Member member = new Member(1L, "Alice", "alice@example.com");

        IssueRecord issueRecord = new IssueRecord();
        issueRecord.setId(1L);
        issueRecord.setBook(book);
        issueRecord.setMember(member);
        issueRecord.setIssueDate(LocalDate.now().minusDays(20));
        issueRecord.setDueDate(LocalDate.now().minusDays(6));
        issueRecord.setFine(0.0);

        when(issueRecordRepository.findById(1L)).thenReturn(Optional.of(issueRecord));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(issueRecordRepository.save(any(IssueRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IssueResponseDTO result = issueService.returnBook(1L);

        assertEquals(30.0, result.getFine());
        assertTrue(book.isAvailable());
    }

    @Test
    void testIssueBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> issueService.issueBook(99L, 1L));
    }

}
