package com.example.bookproject.controller;

import com.example.bookproject.contract.BookRequest;
import com.example.bookproject.contract.BookResponse;
import com.example.bookproject.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createBook_shouldReturn200() throws Exception {
        BookResponse response = new BookResponse(1L, "Python", "Anu", "111", false);

        Mockito.when(bookService.createBook(any())).thenReturn(response);

        BookRequest request = new BookRequest("Python", "Anu", "111");

        mockMvc.perform(post("/api/books")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Python"));
    }

    @Test
    void getAllBooks_shouldReturn200() throws Exception {
        BookResponse res = new BookResponse(1L, "Java", "Sruthi", "111", false);
        Page<BookResponse> page = new PageImpl<>(List.of(res));

        Mockito.when(bookService.getAllBooks(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books")
                        .with(jwt())
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java"));
    }

    @Test
    void getBook_shouldReturn200() throws Exception {
        BookResponse res = new BookResponse(1L, "Java", "Sruthi", "111", false);

        Mockito.when(bookService.getBookById(1L)).thenReturn(res);

        mockMvc.perform(get("/api/books/1")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java"));
    }

    @Test
    void updateBook_shouldReturn200() throws Exception {
        BookResponse response = new BookResponse(1L, "Updated", "Sruthi", "222", false);

        Mockito.when(bookService.updateBook(eq(1L), any())).thenReturn(response);

        BookRequest req = new BookRequest("Updated", "Sruthi", "222");

        mockMvc.perform(put("/api/books/1")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void deleteBook_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/books/1")
                        .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void borrowBook_shouldReturn200() throws Exception {
        mockMvc.perform(post("/api/books/borrow/1/member/1")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    void returnBook_shouldReturn200() throws Exception {
        mockMvc.perform(post("/api/books/return/1")
                        .with(jwt()))
                .andExpect(status().isOk());
    }
}
