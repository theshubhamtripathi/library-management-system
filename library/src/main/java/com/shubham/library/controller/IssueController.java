package com.shubham.library.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shubham.library.dto.IssueResponseDTO;
import com.shubham.library.service.IssueService;

@RestController
@RequestMapping("/api/issues")
@CrossOrigin(origins = "http://localhost:5173")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    public List<IssueResponseDTO> getAll() {
        return issueService.getAllIssues();
    }

    @PostMapping("/issue")
    public ResponseEntity<IssueResponseDTO> issue(@RequestParam Long bookId, @RequestParam Long memberId) {
        IssueResponseDTO dto = issueService.issueBook(bookId, memberId);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/return/{issueId}")
    public IssueResponseDTO returnBook(@PathVariable Long issueId) {
        return issueService.returnBook(issueId);
    }

}
