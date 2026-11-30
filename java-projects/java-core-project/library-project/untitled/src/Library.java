import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class Library {

    private Map<String, Book> map;
    private final LRUCache<String, Book> recentlyViewed = new LRUCache<>(3);

    public Library() {
        this.map = new HashMap<>();
    }

    public void addBook(Book book) {
        map.put(book.getIsbn(), book);
    }

    public Optional<Book> findByIsbn(String isbn){
        return Optional.ofNullable(map.get(isbn));
    }

    public Book view(String isbn){
        Optional<Book> book = findByIsbn(isbn);

        if (book.isEmpty()) {
            throw new NoSuchElementException("There is no book with isbn: " + isbn);
        }

        recentlyViewed.put(isbn, book.get());

        return book.get();
    }

}
