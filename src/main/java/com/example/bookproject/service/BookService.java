package com.example.bookproject.service;

import com.example.bookproject.entity.Book;
import com.example.bookproject.entity.Member;
import com.example.bookproject.exception.BusinessException;
import com.example.bookproject.exception.ResourceNotFoundException;
import com.example.bookproject.repository.BookRepository;
import com.example.bookproject.repository.MemberRepository;
import com.example.bookproject.contract.BookRequest;
import com.example.bookproject.contract.BookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;


    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException("Book with this ISBN already exists");
        }
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setBorrowed(false);
        return toResponse(bookRepository.save(book));
    }

    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::toResponse);
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        return toResponse(book);
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        if (bookRepository.existsByIsbn(request.getIsbn()) &&
                !book.getIsbn().equals(request.getIsbn())) {
            throw new BusinessException("Book with this ISBN already exists");
        }
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        return toResponse(bookRepository.save(book));
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found");
        }
        bookRepository.deleteById(id);
    }


    public void borrowBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (book.isBorrowed()) {
            throw new BusinessException("Book is already borrowed");
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));

        book.setBorrowed(true);
        bookRepository.save(book);
    }

    public void returnBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (!book.isBorrowed()) {
            throw new BusinessException("Book is not currently borrowed");
        }
        book.setBorrowed(false);
        bookRepository.save(book);
    }

    private BookResponse toResponse(Book book) {
        BookResponse res = new BookResponse();
        res.setId(book.getId());
        res.setAuthor(book.getAuthor());
        res.setTitle(book.getTitle());
        res.setIsbn(book.getIsbn());
        res.setBorrowed(book.isBorrowed());
        return res;
    }
}
