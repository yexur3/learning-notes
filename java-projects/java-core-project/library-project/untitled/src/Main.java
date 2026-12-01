public class Main {
    public static void main(String[] args){
        Book b1 = Book.create("ss1", "kdasas", "ppppsdsds", 1999);
        Book b2 = Book.create("ss2", "fdfpdfd", "fdofdsw", 2000);
        Book b3 = Book.create("ss3", "Principy", "fdfddqee", 2016);
        Book b4 = Book.create("ss4", "dslpdttrer", "pfodomvcw", 1843);

        Library lb = new Library();

        lb.addBook(b1);
        lb.addBook(b2);
        lb.addBook(b3);
        lb.addBook(b4);

        lb.view(b1.getIsbn());
        lb.view(b2.getIsbn());
        lb.view(b3.getIsbn());
        lb.view(b1.getIsbn());
        lb.view(b4.getIsbn());

        System.out.println(lb.getCache());

        lb.printBooks();
    }
}
