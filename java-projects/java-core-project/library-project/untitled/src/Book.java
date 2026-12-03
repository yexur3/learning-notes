import exceptions.NoElementException;
import exceptions.NotRightYearException;

import java.util.Objects;

public class Book implements Comparable<Book>{

    private final String isbn;
    private String title;
    private String author;
    private int year;

    private Book(String isbn, String title, String author, int year){
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book other = (Book) o;
        return isbn.equals(other.isbn);
    }

    @Override
    public int hashCode(){
        return Objects.hash(isbn);
    }

    @Override
    public int compareTo(Book other) {
        return isbn.compareTo(other.isbn);
    }

    @Override
    public String toString() {
        return "[" + isbn + "]: Name: " + title + ", Author: " + author + ", Year: " + year;
    }

    public static Book create(String isbn, String title, String author, int year){
        if (title == null || isbn == null) {
            throw new NoElementException("There is no title or isbn");
        } else if (year < 1450 || year > 2026) {
            throw new NotRightYearException("Year must be between 1450 and 2026 years");
        }

        return new Book(isbn, title, author, year);
    }

    public String getIsbn() {
        return isbn;
    }

    public int getYear() {
        return year;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

}
