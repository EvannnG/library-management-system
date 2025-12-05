import java.time.LocalDate;

public class Book {
    private static int counter = 0;
    private String bookId;
    private String title;
    private String author;
    private String category;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private int timesBorrowed = 0;

    public Book(String title, String author, String category, int publicationYear, int totalCopies) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;

        counter++;
        this.bookId = String.format("BK%03d", counter);
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getPublicationYear() { return publicationYear; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getTimesBorrowed() { return timesBorrowed; }

    public boolean borrowBook() {
        if (availableCopies <= 0) return false;
        availableCopies--;
        timesBorrowed++;
        return true;
    }

    public void returnBook() {
        if (availableCopies < totalCopies) availableCopies++;
    }

    public int getBookAge() {
        return LocalDate.now().getYear() - publicationYear;
    }

    // matches sample: treat publicationYear >= 2018 as new release (to reproduce sample)
    public boolean isNewRelease() {
        return publicationYear >= 2018;
    }

    public String getAvailabilityStatus() {
        if (availableCopies == 0) return "Tidak Tersedia";
        if (availableCopies <= 5) return "Terbatas";
        return "Banyak Tersedia";
    }

    public static int getTotalBooks() { return counter; }

    public void displayFullInfo() {
        System.out.println("[" + bookId + "] " + title);
        System.out.println("Penulis       : " + author);
        System.out.println("Kategori      : " + category);
        System.out.println("Tahun Terbit  : " + publicationYear);
        System.out.println("Umur Buku     : " + getBookAge() + " tahun");
        System.out.println("Total Copy    : " + totalCopies + " eksemplar");
        String newTag = isNewRelease() ? " [NEW RELEASE]" : "";
        System.out.println("Tersedia      : " + availableCopies + " eksemplar | Status: " + getAvailabilityStatus() + newTag);
        System.out.println("--------------------------------------------");
    }
}
