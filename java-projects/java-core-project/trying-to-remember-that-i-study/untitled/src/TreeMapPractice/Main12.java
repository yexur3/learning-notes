package TreeMapPractice;

import java.util.Map;
import java.util.TreeMap;

public class Main12 {

    public record Product(String name, double price) implements Comparable<Product>{

        @Override
        public int compareTo (Product o) {
            return Double.compare(price, o.price);
        }

    }

    public static void main(String[] args){

        Map<Product, String> tree = new TreeMap<>();
        tree.put(new Product("apple", 20.0), "first");
        tree.put(new Product("banana", 20.0), "second");

        System.out.println(tree.size());
        System.out.println(tree.values());
        System.out.println(tree.keySet());
    }
}
