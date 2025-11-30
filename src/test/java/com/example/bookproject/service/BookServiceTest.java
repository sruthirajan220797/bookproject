package com.example.bookproject.service;


import com.example.bookproject.contract.BookRequest;
import com.example.bookproject.contract.BookResponse;
import com.example.bookproject.entity.Book;
import com.example.bookproject.entity.Member;
import com.example.bookproject.exception.BusinessException;
import com.example.bookproject.exception.ResourceNotFoundException;
import com.example.bookproject.repository.BookRepository;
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

class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private BookService bookService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createBook_shouldCreateSuccessfully() {
        BookRequest request = new BookRequest();
        request.setTitle("Java");
        request.setAuthor("Sruthi");
        request.setIsbn("111");

        Book savedBook = new Book();
        savedBook.setId(1L);
        savedBook.setTitle("Java");
        savedBook.setAuthor("Sruthi");
        savedBook.setIsbn("111");
        savedBook.setBorrowed(false);

        when(bookRepository.existsByIsbn("111")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        var result = bookService.createBook(request);

        assertEquals("Java", result.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void createBook_duplicateIsbn_shouldThrow() {
        when(bookRepository.existsByIsbn("111")).thenReturn(true);

        BookRequest req = new BookRequest();
        req.setIsbn("111");

        assertThrows(BusinessException.class, () -> bookService.createBook(req));
    }

    @Test
    void getBookById_shouldReturnBook() {
        Book book = new Book();
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        var result = bookService.getBookById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void getBookById_notFound_shouldThrow() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void updateBook_shouldUpdateSuccessfully() {
        BookRequest request = new BookRequest();
        request.setTitle("Updated");
        request.setAuthor("Sruthi");
        request.setIsbn("111");

        Book existing = new Book();
        existing.setId(1L);
        existing.setIsbn("111");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(existing);

        var result = bookService.updateBook(1L, request);
        assertEquals("Updated", result.getTitle());
    }

    @Test
    void updateBook_duplicateIsbn_shouldThrow() {
        Book existing = new Book();
        existing.setId(1L);
        existing.setIsbn("111");

        BookRequest req = new BookRequest();
        req.setIsbn("222");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bookRepository.existsByIsbn("222")).thenReturn(true);

        assertThrows(BusinessException.class, () -> bookService.updateBook(1L, req));
    }

    @Test
    void deleteBook_shouldDeleteSuccessfully() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        bookService.deleteBook(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteBook_notFound_shouldThrow() {
        when(bookRepository.existsById(1L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteBook(1L));
    }

    @Test
    void borrowBook_success() {
        Book book = new Book();
        book.setBorrowed(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(new Member()));

        bookService.borrowBook(1L, 1L);

        assertTrue(book.isBorrowed());
    }

    @Test
    void borrowBook_alreadyBorrowed_shouldThrow() {
        Book book = new Book();
        book.setBorrowed(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BusinessException.class, () -> bookService.borrowBook(1L, 1L));
    }

    @Test
    void borrowBook_bookNotFound_shouldThrow() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookService.borrowBook(1L, 1L));
    }

    @Test
    void borrowBook_memberNotFound_shouldThrow() {
        Book book = new Book();
        book.setBorrowed(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.borrowBook(1L, 1L));
    }

    @Test
    void returnBook_success() {
        Book book = new Book();
        book.setBorrowed(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.returnBook(1L);
        assertFalse(book.isBorrowed());
    }

    @Test
    void returnBook_notBorrowed_shouldThrow() {
        Book book = new Book();
        book.setBorrowed(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BusinessException.class, () -> bookService.returnBook(1L));
    }

    @Test
    void returnBook_bookNotFound_shouldThrow() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookService.returnBook(1L));
    }

    @Test
    void getAllBooks_shouldReturnPage() {
        Book book = new Book();
        book.setTitle("Python");

        Page<Book> page = new PageImpl<>(List.of(book));

        when(bookRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<BookResponse> result = bookService.getAllBooks(Pageable.unpaged());
        assertThat(result.getContent().size()).isEqualTo(1);
    }
}
