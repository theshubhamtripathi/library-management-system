package com.shubham.library.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

// Flat DTO instead of returning the full IssueRecord entity: avoids exposing
// the nested Book/Member entities (including the member's email) in the API
// response, and decouples the API contract from the database schema.
@Data
@AllArgsConstructor
public class IssueResponseDTO {

    private Long issueId;
    private String bookTitle;
    private String memberName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Double fine;

}
