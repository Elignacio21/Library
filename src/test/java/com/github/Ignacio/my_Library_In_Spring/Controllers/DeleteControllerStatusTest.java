package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.Service.AuthorService;
import com.github.Ignacio.my_Library_In_Spring.Service.BookService;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import com.github.Ignacio.my_Library_In_Spring.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DeleteControllerStatusTest {

    @Mock
    private AuthorService authorService;

    @Mock
    private BookService bookService;

    @Mock
    private UserService userService;

    @Mock
    private LoanService loanService;

    private MockMvc authorMockMvc;
    private MockMvc bookMockMvc;
    private MockMvc userMockMvc;

    @BeforeEach
    void setUp() {
        authorMockMvc = MockMvcBuilders.standaloneSetup(new AuthorController(authorService)).build();
        bookMockMvc = MockMvcBuilders.standaloneSetup(new BookController(bookService)).build();
        userMockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService, loanService)).build();
    }

    @Test
    void deletingAuthorReturnsNoContentWithoutBody() throws Exception {
        when(authorService.deleteAuthorById(1L)).thenReturn(true);

        authorMockMvc.perform(delete("/authors/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(authorService).deleteAuthorById(1L);
    }

    @Test
    void deletingBookReturnsNoContentWithoutBody() throws Exception {
        when(bookService.deleteBookById(1L)).thenReturn(true);

        bookMockMvc.perform(delete("/books/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).deleteBookById(1L);
    }

    @Test
    void deletingUserReturnsNoContentWithoutBody() throws Exception {
        when(userService.deleteUserById(1L)).thenReturn(true);

        userMockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUserById(1L);
    }
}