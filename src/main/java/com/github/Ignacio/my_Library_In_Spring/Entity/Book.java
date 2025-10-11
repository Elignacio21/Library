package com.github.Ignacio.my_Library_In_Spring.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "author_id")
    @JsonBackReference
    private Author author;

    @NotBlank(message = "editorial not valid")
    private String editorial;

    @NotBlank(message = "gender not valid")
    private String gender;

    private String title;

    @Positive
    private Integer availableCopies;

    @Positive
    private Integer totalCopies;

    private boolean available;

    @OneToMany(mappedBy = "book")
    private List<Loan> loans;

    @Positive
    private Integer yearOfPublication;

    public Book(){};


    //for testing
    public Book(Long id,String title, Author author, String editorial, String gender, boolean available, Integer yearOfPublication,Integer totalCopies,Integer availableCopies) {
        this.availableCopies = availableCopies;
        this.totalCopies = totalCopies;
        this.id = id;
        this.title = title;
        this.author = author;
        this.editorial = editorial;
        this.gender = gender;
        this.available = available;
        this.yearOfPublication = yearOfPublication;
    }

    //for service
    public Book(String title, Author author, String editorial, String gender, int yearOfPublication,Integer totalCopies) {
        this.title = title;
        this.author = author;
        this.editorial = editorial;
        this.gender = gender;
        this.available = totalCopies > 0;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.yearOfPublication = yearOfPublication;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(Integer availableCopies) {
        this.availableCopies = availableCopies;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }

    public Long getId() {
        return id;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public boolean getAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getYearOfPublication() {
        return yearOfPublication;
    }

    public void setYearOfPublication(Integer yearOfPublication) {
        this.yearOfPublication = yearOfPublication;
    }

    public List<Loan> getLoans() {
        return loans;
    }

    public void setLoans(List<Loan> loans) {
        this.loans = loans;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
