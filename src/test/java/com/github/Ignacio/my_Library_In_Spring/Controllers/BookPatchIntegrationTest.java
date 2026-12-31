package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryAuthor;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
class BookPatchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepositoryBook repositoryBook;

    @Autowired
    private RepositoryAuthor repositoryAuthor;

    @Autowired
    private RepositoryLoan repositoryLoan;

    @BeforeEach
    void setUp() {
        repositoryLoan.deleteAll();
        repositoryBook.deleteAll();
        repositoryAuthor.deleteAll();
    }

    @Test
    void rejectsUnknownFieldAndNamesIt() throws Exception {
        Book book = createBook("patch-unknown-field");

        mockMvc.perform(patch("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unknownField\":\"value\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("unknownField")));
    }

    @Test
    void returnsEmptyArrayWhenNoBooksExist() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void returnsAllBooksWhenTitlesAreDuplicated() throws Exception {
        createBook("duplicate-title");
        Book secondBook = createBook("temporary-title");
        secondBook.setTitle("duplicate-title");
        repositoryBook.save(secondBook);

        mockMvc.perform(get("/books/name/duplicate-title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("duplicate-title"))
                .andExpect(jsonPath("$[1].title").value("duplicate-title"));
    }

    @Test
    void createsAndFiltersBooksByGenreUsingGenreJsonField() throws Exception {
        Author author = createAuthor("genre-api-author");

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"genre-api-book","authorId":%d,"genre":"FICTION",
                                "stock":5,"yearOfPublication":2020,"editorial":"test publisher"}
                                """.formatted(author.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.genre").value("FICTION"))
                .andExpect(jsonPath("$.gender").doesNotExist());

        mockMvc.perform(get("/books/genre/FICTION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genre").value("FICTION"))
                .andExpect(jsonPath("$[0].gender").doesNotExist());

        Book book = repositoryBook.findByTitle("genre-api-book").get(0);
        mockMvc.perform(patch("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"genre\":\"FANTASY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("FANTASY"))
                .andExpect(jsonPath("$.gender").doesNotExist());
    }

    @Test
    void rejectsByNameUpdatesWhenTitlesAreDuplicated() throws Exception {
        Book firstBook = createBook("duplicate-title");
        Book secondBook = createBook("temporary-title");
        secondBook.setTitle("duplicate-title");
        repositoryBook.save(secondBook);

        mockMvc.perform(put("/books/name/duplicate-title")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"replacement","authorId":%d,"genre":"FICTION",
                                "yearOfPublication":2020,"editorial":"publisher"}
                                """.formatted(firstBook.getAuthor().getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));

        mockMvc.perform(patch("/books/name/duplicate-title")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"replacement\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    @Test
    void rejectsInvalidGenreAndListsValidValues() throws Exception {
        Book book = createBook("patch-invalid-genre");

        mockMvc.perform(patch("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"genre\":\"INVALID_GENRE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(
                        Arrays.toString(Genre.values()))));
    }

    @Test
    void appliesValidPartialUpdateAndChangesAuthorById() throws Exception {
        Book book = createBook("patch-valid-update");
        Author newAuthor = createAuthor("updated-author");

        mockMvc.perform(patch("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"updated-title\",\"authorId\":%d}".formatted(newAuthor.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("updated-title"))
                .andExpect(jsonPath("$.authorId").value(newAuthor.getId()))
                .andExpect(jsonPath("$.authorName").value("updated-author"));
    }

    @Test
    void enforcesValidationConstraintsOnPatchBody() throws Exception {
        Book book = createBook("patch-validation");

        mockMvc.perform(patch("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("title"));
    }

    private Book createBook(String title) {
        Author author = createAuthor("author-" + title);
        return repositoryBook.save(Book.builder()
                .title(title)
                .author(author)
                .editorial("test publisher")
                .genre(Genre.FICTION)
                .totalCopies(5)
                .availableCopies(5)
                .yearOfPublication(2020)
                .build());
    }

    private Author createAuthor(String name) {
        return repositoryAuthor.save(Author.builder()
                .name(name)
                .nationality("test")
                .biography("integration test author")
                .build());
    }
}