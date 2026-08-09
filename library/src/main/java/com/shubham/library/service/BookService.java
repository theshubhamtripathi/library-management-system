package com.shubham.library.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shubham.library.entity.Book;
import com.shubham.library.exception.ResourceNotFoundException;
import com.shubham.library.repository.BookRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAll() {
        return bookRepository.findAll();
    }

    public List<Book> getAvailable() {
        return bookRepository.findByAvailableTrue();
    }

    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    public Book create(Book book) {
        log.info("Creating book with title: {}", book.getTitle());
        return bookRepository.save(book);
    }

    public Book update(Long id, Book bookDetails) {
        Book book = getById(id);
        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setIsbn(bookDetails.getIsbn());
        book.setAvailable(bookDetails.isAvailable());
        return bookRepository.save(book);
    }

    public void delete(Long id) {
        Book book = getById(id);
        log.warn("Deleting book with id: {}", id);
        bookRepository.delete(book);
    }

}
