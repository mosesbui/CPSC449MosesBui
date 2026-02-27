package com.example.webbackend.controller;

import com.example.webbackend.entity.Book;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class BookController {

    private List<Book> books = new ArrayList<>();

    private Long nextId = 1L;

    public BookController() {
        // Add 15 books with varied data for testing
        books.add(new Book(nextId++, "Spring Boot in Action", "Craig Walls", 39.99));
        books.add(new Book(nextId++, "Effective Java", "Joshua Bloch", 45.00));
        books.add(new Book(nextId++, "Clean Code", "Robert Martin", 42.50));
        books.add(new Book(nextId++, "Java Concurrency in Practice", "Brian Goetz", 49.99));
        books.add(new Book(nextId++, "Design Patterns", "Gang of Four", 54.99));
        books.add(new Book(nextId++, "Head First Java", "Kathy Sierra", 35.00));
        books.add(new Book(nextId++, "Spring in Action", "Craig Walls", 44.99));
        books.add(new Book(nextId++, "Clean Architecture", "Robert Martin", 39.99));
        books.add(new Book(nextId++, "Refactoring", "Martin Fowler", 47.50));
        books.add(new Book(nextId++, "The Pragmatic Programmer", "Andrew Hunt", 41.99));
        books.add(new Book(nextId++, "You Don't Know JS", "Kyle Simpson", 29.99));
        books.add(new Book(nextId++, "JavaScript: The Good Parts", "Douglas Crockford", 32.50));
        books.add(new Book(nextId++, "Eloquent JavaScript", "Marijn Haverbeke", 27.99));
        books.add(new Book(nextId++, "Python Crash Course", "Eric Matthes", 38.00));
        books.add(new Book(nextId++, "Automate the Boring Stuff", "Al Sweigart", 33.50));
    }

    // get all books - /api/books
    @GetMapping("/books")
    public List<Book> getBooks() {
        return books;
    }

    // get book by id
    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable Long id) {
        return books.stream().filter(book -> book.getId().equals(id))
                .findFirst().orElse(null);
    }

    // create a new book
    @PostMapping("/books")
    public List<Book> createBook(@RequestBody Book book) {
        books.add(book);
        return books;
    }

    // search by title
    @GetMapping("/books/search")
    public List<Book> searchByTitle(
            @RequestParam(required = false, defaultValue = "") String title
    ) {
        if(title.isEmpty()) {
            return books;
        }

        return books.stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());

    }

    // price range
    @GetMapping("/books/price-range")
    public List<Book> getBooksByPrice(
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice
    ) {
        return books.stream()
                .filter(book -> {
                    boolean min = minPrice == null || book.getPrice() >= minPrice;
                    boolean max = maxPrice == null || book.getPrice() <= maxPrice;

                    return min && max;
                }).collect(Collectors.toList());
    }

    // sort
    @GetMapping("/books/sorted")
    public List<Book> getSortedBooks(
            @RequestParam(required = false, defaultValue = "title") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order
    ){
        Comparator<Book> comparator;

        switch(sortBy.toLowerCase()) {
            case "author":
                comparator = Comparator.comparing(Book::getAuthor);
                break;
                case "title":
                comparator = Comparator.comparing(Book::getTitle);
            default:
                comparator = Comparator.comparing(Book::getTitle);
                break;
        }

        if("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }

        return books.stream().sorted(comparator)
                .collect(Collectors.toList());



    }

    //Put(Update Entire Books)
    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book updatedBook)
    {
        //Iterates through the book to find ID
        for (Book book : books)
        {
            //If there is a match on Book ID change update that book entirely
            if(book.getId().equals(id))
            {
            book.setTitle(updatedBook.getTitle());
            book.setAuthor(updatedBook.getAuthor());
            book.setPrice(updatedBook.getPrice());

            return book;

            }
        }
        return null;
    }

    //Patch (Partially Update)
    @PatchMapping("/books/{id}")
    public Book patchBook(@PathVariable Long id, @RequestBody Book patchedBook)
    {
        for (Book book : books)
        {
            //If Book ID is equal to the get, only patched the partial data as long as it was not null and sent.
            if (book.getId().equals(id))
            {
                //If title data was given to patch , patch it otherwise if it's null don't change.
                if (patchedBook.getTitle() != null)
                {
                    book.setTitle(patchedBook.getTitle());
                }
                //If Author data was given to patch , patch it otherwise if it's null don't change.
                if (patchedBook.getAuthor() != null)
                {
                    book.setAuthor(patchedBook.getAuthor());
                }

                //If price data was given to patch , patch it otherwise if it's null don't change.
                if (patchedBook.getPrice() != null)
                {
                    book.setPrice(patchedBook.getPrice());
                }
                return book;
            }
        }
        return null;
    }
    //Delete Method
    @DeleteMapping("/books/{id}")
    public String deleteBook(@PathVariable Long id)
    {
        //Create a boolean called removed to check if ID matches book will get removed
        boolean removed = books.removeIf(book -> book.getId().equals(id));

        //If successfully removing data set of the book
        if (removed)
        {
            return "Book successfully deleted";
        }

        // If book is not found or not successful
    return "Book not found!";
    }

    //Pagination
    @GetMapping("/books/paginated")
    public List<Book> getBooksPaginated
    (
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size
    )
    {
        int start = page * size;
        int end = Math.min(start + size, books.size());

        if (start > books.size())
        {
            return new ArrayList<>();
        }
        return books.subList(start,end);
    }

    //Advanced Get : Filter + Sort + Pagination
   @GetMapping("/books/advanced")
    public List<Book> getAdvancedBooks
   (
           @RequestParam(required = false) String title,
           @RequestParam(required = false) String author,
           @RequestParam(required = false) Double minPrice,
           @RequestParam(required = false) Double maxPrice,
           @RequestParam(defaultValue = "title") String sortBy,
           @RequestParam(defaultValue = "asc") String order,
           @RequestParam(defaultValue = "0") int page,
           @RequestParam(defaultValue = "5") int size
   )

   {
       //Filtering
       List<Book> filtered = books.stream()
               .filter(book->
                               (title==null || book.getTitle().toLowerCase().contains(title.toLowerCase()))
                                && (author==null || book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                                && (minPrice == null || book.getPrice() >= minPrice)
                                && (maxPrice == null || book.getPrice() <= maxPrice)


               )
               .collect(Collectors.toList());

       //Sort
       Comparator<Book> comparator;
       //Switch Cases for author prie and title
       switch(sortBy.toLowerCase()) {
           case "author":
               comparator = Comparator.comparing(Book::getAuthor);
               break;
           case "price":
               comparator = Comparator.comparing(Book::getPrice);
               break;
           default:
               comparator = Comparator.comparing(Book::getTitle);
               break;
       }

       //descending sort
       if ("desc".equalsIgnoreCase(order))
       {
           comparator = comparator.reversed();
       }

       List<Book> sorted = filtered.stream().sorted(comparator).collect(Collectors.toList());

       //Pagination

       int start = page * size;
       int end = Math.min(start + size, sorted.size());

       if(start > sorted.size())
       {
           return new ArrayList<>();
       }
    return sorted.subList(start,end);
   }
}
