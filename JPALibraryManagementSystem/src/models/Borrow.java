package models;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "borrow")
public class Borrow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "borrow_id")
    private int borrowId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "borrow_date", nullable = false)
    private String borrowDate;

    @Column(name = "return_date")
    private String returnDate;

    @Column(name = "status", nullable = false)
    private boolean status;

    // Transient fields for display (same pattern as Enrollment)
    @Transient
    private String studentName;

    @Transient
    private String bookTitle;

    public Borrow() {
    }

    public Borrow(Student student, Book book, LocalDate borrowDate) {
        this.student = student;
        this.book = book;
        this.borrowDate = borrowDate.toString();
        this.status = false;
    }

    public Borrow(Student student, Book book, String borrowDate) {
        this.student = student;
        this.book = book;
        this.borrowDate = borrowDate;
        this.status = false;
    }

    public int getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(int borrowId) {
        this.borrowId = borrowId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate.toString();
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate != null ? returnDate.toString() : null;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    // Helper methods for display (same pattern as Enrollment)
    public String getStudentName() {
        return student != null ? student.getName() : studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getBookTitle() {
        return book != null ? book.getTitle() : bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public int getStudentId() {
        return student != null ? student.getStudentId() : 0;
    }

    public void setStudentId(int studentId) {
        if (this.student == null) {
            this.student = new Student();
        }
        this.student.setStudentId(studentId);
    }

    public int getBookId() {
        return book != null ? book.getBookId() : 0;
    }

    public void setBookId(int bookId) {
        if (this.book == null) {
            this.book = new Book();
        }
        this.book.setBookId(bookId);
    }

    public LocalDate getBorrowDateAsLocalDate() {
        return borrowDate != null ? LocalDate.parse(borrowDate) : null;
    }

    public LocalDate getReturnDateAsLocalDate() {
        return returnDate != null ? LocalDate.parse(returnDate) : null;
    }

    @Override
    public String toString() {
        return "Borrow{"
                + "borrowId=" + borrowId
                + ", studentId=" + getStudentId()
                + ", bookId=" + getBookId()
                + ", borrowDate='" + borrowDate + '\''
                + ", returnDate='" + returnDate + '\''
                + ", status=" + status
                + '}';
    }
}
