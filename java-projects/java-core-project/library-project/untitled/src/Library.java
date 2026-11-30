import java.util.*;

public class Library {

    private Map<String, Book> map;
    private final LRUCache<String, Book> recentlyViewed = new LRUCache<>(3);
    private final TreeSet<Book> tree = new TreeSet<>(Comparator.comparing(Book::getYear)
                        .thenComparing(Comparator.naturalOrder()));
    private final ArrayDeque<String> addHistory = new ArrayDeque<>();

    public Library() {
        this.map = new HashMap<>();
    }

    public boolean addBook(Book book) {
        if (map.putIfAbsent(book.getIsbn(), book) != null) {

            return false;

        } else {

            tree.add(book);
            addHistory.push(book.getIsbn());
            return true;

        }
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

    public Optional<Book> undoLastAdd() {
        if (addHistory.isEmpty()) {
            return Optional.empty();
        }

        String isbn = addHistory.pop();
        Book book = map.remove(isbn);

        recentlyViewed.remove(isbn);
        tree.remove(book);

        return Optional.of(book);
    }

    public LRUCache<String, Book> getCache() {
        return recentlyViewed;
    }

}
