package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookCreateRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.BookResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.DTOs.book.Genre;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.Entity.Book;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotBooksAvailableException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryAuthor;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private RepositoryBook repoBook;

    @Mock
    private RepositoryLoan repoLoan;

    @Mock
    private RepositoryAuthor repoAuthor;
    @Mock
    private Mapper mapper;

    @InjectMocks
    private BookService underTest;

    @Captor
    ArgumentCaptor<Book> captor;

    private Author author;
    private Author author2;
    private Book book;
    private BookResponse response;
    private BookRequest request;
    private BookCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        author = Author.builder()
                .id(1L)
                .name("Isabel Allende")
                .nationality("Chile")
                .biography("Escritora chilena conocida por novelas como 'La casa de los espíritus'.")
                .books(new ArrayList<>())
                .build();

        book = Book.builder()
                .id(1L)
                .author(author)
                .editorial("Ballantine Books")
                .gender(Genre.SCIENCE_FICTION)
                .title("Fahrenheit 451")
                .totalCopies(25)
                .availableCopies(10)
                .yearOfPublication(1953)
                .loans(new ArrayList<>())
                .build();

        author.getBooks().add(book);

        response = BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .authorName(book.getAuthor().getName())
                .authorId(book.getAuthor().getId())
                .gender(book.getGender().name())
                .availableCopies(book.getAvailableCopies())
                .totalCopies(book.getTotalCopies())
                .available(book.isAvailable())
                .build();

        request = BookRequest.builder()
                .title(book.getTitle())
                .authorId(author.getId())
                .gender(book.getGender())
                .yearOfPublication(book.getYearOfPublication())
                .editorial(book.getEditorial())
                .build();

        createRequest = BookCreateRequest.builder()
                .title(book.getTitle())
                .authorId(author.getId())
                .gender(book.getGender())
                .yearOfPublication(book.getYearOfPublication())
                .editorial(book.getEditorial())
                .stock(10)
                .build();
    }

    @Test
    void getAllBooks() {
        Author author2 = Author.builder()
                .id(2L)
                .name("Jane Austen")
                .nationality("Argentina")
                .biography("Fue un escritor, poeta y ensayista argentino, figura clave de la literatura en lengua española.")
                .books(new ArrayList<>())
                .build();

        Book book2 = Book.builder()
                .id(2L)
                .title("Kafka en la orilla")
                .author(author2)
                .editorial("Shinchosha")
                .gender(Genre.MAGICAL_REALISM)
                .yearOfPublication(2002)
                .totalCopies(100)
                .availableCopies(50)
                .loans(new ArrayList<>())
                .build();

        author2.getBooks().add(book2);

        BookResponse response2 = BookResponse.builder()
                .id(book2.getId())
                .title(book2.getTitle())
                .authorName(book2.getAuthor().getName())
                .authorId(book2.getAuthor().getId())
                .gender(book2.getGender().name())
                .availableCopies(book2.getAvailableCopies())
                .totalCopies(book2.getTotalCopies())
                .available(book2.isAvailable())
                .build();

        List<Book>list = List.of(book,book2);
        //when
        when(repoBook.findAll()).thenReturn(list);
        when(mapper.toBookResponse(book)).thenReturn(response);
        when(mapper.toBookResponse(book2)).thenReturn(response2);

        List<BookResponse> result = underTest.getAllBooks();
        //then

        assertEquals(list.size(),result.size());
        assertThat(response).usingRecursiveComparison().isEqualTo(result.get(0));
        assertThat(response2).usingRecursiveComparison().isEqualTo(result.get(1));
        verify(repoBook).findAll();
    }


    @Test
    void getAllBooks_shouldReturnEmptyList_whenNoBooksExist(){
        //given
        when(repoBook.findAll()).thenReturn(Collections.emptyList());

        //when
        List<BookResponse> result = underTest.getAllBooks();

        //then
        assertTrue(result.isEmpty());
    }

    @Test
    void getBookByName() {
        //given
        String bookTitle = book.getTitle();
        Book duplicateBook = Book.builder()
                .id(2L)
                .title(bookTitle)
                .author(author)
                .build();
        BookResponse duplicateResponse = BookResponse.builder()
                .id(2L)
                .title(bookTitle)
                .build();

        //when
        when(repoBook.findByTitle(bookTitle)).thenReturn(List.of(book, duplicateBook));
        when(mapper.toBookResponse(book)).thenReturn(response);
        when(mapper.toBookResponse(duplicateBook)).thenReturn(duplicateResponse);

        List<BookResponse> result = underTest.getBookByName(bookTitle);

        //then
        verify(repoBook).findByTitle(bookTitle);
        verify(mapper).toBookResponse(book);
        verify(mapper).toBookResponse(duplicateBook);
        assertEquals(2, result.size());
        assertThat(response).usingRecursiveComparison().isEqualTo(result.get(0));
        assertThat(duplicateResponse).usingRecursiveComparison().isEqualTo(result.get(1));

    }

    @Test
    void getBookByName_shouldReturnException_whenNameNotExist(){
        //given
        String bookTitle = "name";
        when(repoBook.findByTitle(bookTitle)).thenReturn(List.of());

        //when + that
        assertThatThrownBy(() -> underTest.getBookByName(bookTitle))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with name: "+bookTitle+" not found");
    }

    @Test
    void getBookById() {
        //when
        when(repoBook.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toBookResponse(book)).thenReturn(response);

        BookResponse result = underTest.getBookById(1L);
        //then
        assertThat(result).usingRecursiveComparison().isEqualTo(response);
        verify(mapper).toBookResponse(book);
        verify(repoBook).findById(1L);
    }

    @Test
    void getBookById_shouldReturnException_whenBookIdNotExist(){
        //given
        when(repoBook.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.getBookById(1L)).isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with id: "+1L+" not found");
    }

    @Test
    void postBook() {
        //when
        when(repoAuthor.findById(1L)).thenReturn(Optional.of(author));
        when(mapper.toEntityBookCreate(createRequest,author)).thenReturn(book);
        when(mapper.toBookResponse(book)).thenReturn(response);
        when(repoBook.save(any(Book.class))).thenAnswer(invocation ->
                invocation.getArgument(0));


        BookResponse result = underTest.postBook(createRequest);
        //then
        verify(repoAuthor).findById(1L);
        verify(mapper).toBookResponse(book);
        verify(mapper).toEntityBookCreate(createRequest,author);
        verify(repoBook).save(book);
        assertThat(response).isEqualTo(result);
    }

    @Test
    void postBook_shouldThrowExceptionWhenAuthorNotFound() {
        when(repoAuthor.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.postBook(createRequest))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Author not found with id: 1");

        verify(repoBook, never()).save(any());
    }

    @Test
    void deleteBookById() {
        //when
        when(repoBook.findById(1L)).thenReturn(Optional.of(book));

        boolean result = underTest.deleteBookById(1L);
        //then
        verify(repoBook).findById(1L);
        verify(repoBook).delete(captor.capture());
        verifyNoMoreInteractions(repoBook);

        Book bookCapture = captor.getValue();
        assertThat(result).isTrue();
        assertThat(bookCapture).isEqualTo(book);

    }

    @Test
    void deleteBookById_shouldReturnException_whenBookIsNotDeleted(){
        when(repoBook.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.deleteBookById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book not with id: "+1L+" not deleted");
        verify(repoBook,never()).delete(any());
    }

    @Test
    void putBookById() {
        when(repoBook.findById(1L)).thenReturn(java.util.Optional.of(book));
        when(repoBook.save(any(Book.class))).thenReturn(book);
        when(mapper.toBookResponse(any(Book.class))).thenReturn(response);

        BookRequest updateRequest = BookRequest.builder()
                .title("new title")
                .authorId(author.getId())
                .gender(Genre.FICTION)
                .yearOfPublication(2020)
                .editorial("new editorial")
                .build();

        BookResponse result = underTest.putBookById(1L, updateRequest);

        verify(repoBook).findById(1L);
        verify(repoBook).save(captor.capture());
        verify(mapper).toBookResponse(any(Book.class));

        Book savedBook = captor.getValue();
        assertEquals("new title", savedBook.getTitle());
        assertEquals(Genre.FICTION, savedBook.getGender());
        assertEquals(2020, savedBook.getYearOfPublication());
        assertEquals("new editorial", savedBook.getEditorial());
        assertEquals(author, savedBook.getAuthor());

        assertNotNull(result);

    }

    @Test
    void putBookById_shouldReturnException_whenBookIdNotExist(){
        //given
        BookRequest update = BookRequest.builder().build();
        when(repoBook.findById(1L)).thenReturn(Optional.empty());

        //when + then
        assertThatThrownBy(() -> underTest.putBookById(1L,update)).isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with id: "+1L+" not found");
    }

    @Test
    void putBookByName() {
        when(repoBook.findByTitle("Fahrenheit 451")).thenReturn(List.of(book));
        when(repoBook.findById(1L)).thenReturn(Optional.of(book));
        when(repoBook.save(any(Book.class))).thenReturn(book);
        when(mapper.toBookResponse(any(Book.class))).thenReturn(response);

        BookRequest updateRequest = BookRequest.builder()
                .title("new title")
                .authorId(author.getId())
                .gender(Genre.FICTION)
                .yearOfPublication(2020)
                .editorial("new editorial")
                .build();
        BookResponse result = underTest.putBookByName("Fahrenheit 451", updateRequest);

        verify(repoBook).findByTitle("Fahrenheit 451");
        verify(repoBook).findById(1L);
        verify(repoBook).save(captor.capture());
        verify(mapper).toBookResponse(any(Book.class));

        Book savedBook = captor.getValue();
        assertEquals("new title", savedBook.getTitle());
        assertEquals(Genre.FICTION, savedBook.getGender());
        assertEquals(2020, savedBook.getYearOfPublication());
        assertEquals("new editorial", savedBook.getEditorial());
        assertEquals(author, savedBook.getAuthor());

        assertNotNull(result);
    }

    @Test
    void putBookByName_shouldReturnException_whenBookNameNotExist(){
        //given
        String name = "Richard";
        BookRequest update = BookRequest.builder().build();
        when(repoBook.findByTitle(any(String.class))).thenReturn(List.of());

        //when + then
        assertThatThrownBy(() -> underTest.putBookByName("Richard",update)).isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with title: "+name+" not found");

    }

    @Test
    void patchBookById() {
        //given
        Author orwell = Author.builder()
                .id(2L)
                .name("George Orwell")
                .nationality("Reino Unido")
                .biography("Novelista, ensayista y periodista británico.")
                .books(new ArrayList<>())
                .build();

        BookPatchRequest input = BookPatchRequest.builder()
                .title("1984")
                .authorId(orwell.getId())
                .gender(Genre.FICTION)
                .editorial("Secker & Warburg")
                .yearOfPublication(1949)
                .build();

        //when
        when(repoBook.findById(1L)).thenReturn(Optional.of(book));
        when(repoAuthor.findById(orwell.getId())).thenReturn(Optional.of(orwell));
        when(repoBook.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toBookResponse(any(Book.class))).thenReturn(response);

        BookResponse result = underTest.patchBookById(1L, input);

        //then
        verify(repoBook).findById(1L);
        verify(repoBook).save(captor.capture());

        Book saved = captor.getValue();
        assertEquals("1984", saved.getTitle());
        assertEquals(orwell, saved.getAuthor());
        assertEquals(Genre.FICTION, saved.getGender());
        assertEquals("Secker & Warburg", saved.getEditorial());
        assertEquals(1949, saved.getYearOfPublication());
        assertSame(response, result);
    }

    @Test
    void patchBookById_shouldReturnException_whenBookIdNotExist(){
        when(repoBook.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.patchBookById(1L, BookPatchRequest.builder().build()))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with id: 1 not found");

    }

    @Test
    void putBookByName_shouldRejectDuplicateTitles() {
        Book duplicateBook = Book.builder()
                .id(2L)
                .title(book.getTitle())
                .author(author)
                .build();
        when(repoBook.findByTitle(book.getTitle())).thenReturn(List.of(book, duplicateBook));

        assertThatThrownBy(() -> underTest.putBookByName(book.getTitle(), BookRequest.builder().build()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Multiple books found with title");

        verify(repoBook, never()).findById(anyLong());
        verify(repoBook, never()).save(any());
    }

    @Test
    void patchBookByName() {
        //given
        Author orwell = Author.builder()
                .id(2L)
                .name("George Orwell")
                .nationality("Reino Unido")
                .biography("Novelista, ensayista y periodista británico.")
                .books(new ArrayList<>())
                .build();

        BookPatchRequest input = BookPatchRequest.builder()
                .title("1984")
                .authorId(orwell.getId())
                .gender(Genre.DYSTOPIAN)
                .editorial("Secker & Warburg")
                .yearOfPublication(1949)
                .build();

        //when
        when(repoBook.findByTitle("Fahrenheit 451")).thenReturn(List.of(book));
        when(repoBook.findById(1L)).thenReturn(Optional.of(book));
        when(repoAuthor.findById(orwell.getId())).thenReturn(Optional.of(orwell));
        when(repoBook.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toBookResponse(any(Book.class))).thenReturn(response);

        BookResponse result = underTest.patchBookByName("Fahrenheit 451", input);

        //then
        verify(repoBook).findByTitle("Fahrenheit 451");
        verify(repoBook).findById(1L);
        verify(repoBook).save(captor.capture());

        Book saved = captor.getValue();
        assertEquals("1984", saved.getTitle());
        assertEquals(orwell, saved.getAuthor());
        assertEquals(Genre.DYSTOPIAN, saved.getGender());
        assertEquals("Secker & Warburg", saved.getEditorial());
        assertEquals(1949, saved.getYearOfPublication());

        assertEquals(25, saved.getTotalCopies());
        assertEquals(10, saved.getAvailableCopies());

        assertSame(response, result);
    }

    @Test
    void patchBookByName_shouldReturnException_whenBookNameNotExist(){
        //given
        String name = "name";
        when(repoBook.findByTitle(any(String.class))).thenReturn(List.of());

        //when + then
        assertThatThrownBy(() -> underTest.patchBookByName(name, BookPatchRequest.builder().build()))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book with title: "+name+" not found");
    }

    @Test
    void patchBookByName_shouldRejectDuplicateTitles() {
        Book duplicateBook = Book.builder()
                .id(2L)
                .title(book.getTitle())
                .author(author)
                .build();
        when(repoBook.findByTitle(book.getTitle())).thenReturn(List.of(book, duplicateBook));

        assertThatThrownBy(() -> underTest.patchBookByName(book.getTitle(), BookPatchRequest.builder().build()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Multiple books found with title");

        verify(repoBook, never()).findById(anyLong());
        verify(repoBook, never()).save(any());
    }

    @Test
    void getBookByGender() {
        when(repoBook.findBookByGender(Genre.SCIENCE_FICTION)).thenReturn(List.of(book));
        when(mapper.toBookResponse(book)).thenReturn(response);

        List<BookResponse> result = underTest.getBookByGender(Genre.SCIENCE_FICTION);

        assertEquals(1, result.size());
        verify(repoBook).findBookByGender(Genre.SCIENCE_FICTION);
    }

    @Test
    void getBookByGender_shouldThrow_whenNoBooks() {
        when(repoBook.findBookByGender(Genre.FANTASY)).thenReturn(List.of());

        assertThatThrownBy(() -> underTest.getBookByGender(Genre.FANTASY))
                .isInstanceOf(NotBooksAvailableException.class)
                .hasMessageContaining("Gender not registered");
    }
    // BookServiceTest
    @Test
    void deleteBookById_shouldThrowConflict_whenBookIsOnLoan() {
        when(repoLoan.existsByBookIdAndReturnedFalse(1L)).thenReturn(true);

        assertThatThrownBy(() -> underTest.deleteBookById(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("is currently on loan");

        verify(repoBook, never()).delete(any());
    }

    @Test
    void deleteBookById_shouldThrowConflict_whenBookHasLoanHistory() {
        when(repoLoan.existsByBookId(1L)).thenReturn(true);

        assertThatThrownBy(() -> underTest.deleteBookById(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("has loan history");

        verify(repoBook, never()).delete(any());
    }
}