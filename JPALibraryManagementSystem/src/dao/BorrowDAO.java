package dao;

import config.JPAUtil;
import models.Book;
import models.Borrow;
import models.Student;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BorrowDAO {

    private static final Logger LOGGER = Logger.getLogger(BorrowDAO.class.getName());

    public List<Borrow> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Borrow> borrows = new ArrayList<>();
        try {
            TypedQuery<Borrow> query = em.createQuery(
                    "SELECT b FROM Borrow b JOIN FETCH b.student JOIN FETCH b.book ORDER BY b.borrowId",
                    Borrow.class
            );
            borrows = query.getResultList();

            // Set transient fields for display
            for (Borrow b : borrows) {
                if (b.getStudent() != null) {
                    b.setStudentName(b.getStudent().getName());
                }
                if (b.getBook() != null) {
                    b.setBookTitle(b.getBook().getTitle());
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error finding all borrows", ex);
        } finally {
            em.close();
        }
        return borrows;
    }

    public boolean insertOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Load managed entities
            Student student = em.find(Student.class, borrow.getStudentId());
            Book book = em.find(Book.class, borrow.getBookId());

            if (student == null || book == null) {
                return false;
            }

            em.getTransaction().begin();
            Borrow newBorrow = new Borrow(student, book, borrow.getBorrowDate());
            em.persist(newBorrow);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error inserting borrow", ex);
            return false;
        } finally {
            em.close();
        }
    }

    public boolean updateOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Borrow existing = em.find(Borrow.class, borrow.getBorrowId());
            if (existing == null) {
                return false;
            }

            existing.setReturnDate(borrow.getReturnDate());
            existing.setStatus(borrow.getStatus());

            em.merge(existing);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error updating borrow", ex);
            return false;
        } finally {
            em.close();
        }
    }

    public boolean deleteOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Borrow existing = em.find(Borrow.class, borrow.getBorrowId());
            if (existing != null) {
                em.remove(existing);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error deleting borrow", ex);
            return false;
        } finally {
            em.close();
        }
    }

    public List<Borrow> findBorrowedBooks() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Borrow> borrows = new ArrayList<>();
        try {
            TypedQuery<Borrow> query = em.createQuery(
                    "SELECT b FROM Borrow b WHERE b.status = false OR b.returnDate IS NULL",
                    Borrow.class
            );
            borrows = query.getResultList();

            // Set transient fields for display
            for (Borrow b : borrows) {
                if (b.getStudent() != null) {
                    b.setStudentName(b.getStudent().getName());
                }
                if (b.getBook() != null) {
                    b.setBookTitle(b.getBook().getTitle());
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error finding borrowed books", ex);
        } finally {
            em.close();
        }
        return borrows;
    }

    public List<Borrow> searchByStudentAndBook(int studentId, int bookId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Borrow> borrows = new ArrayList<>();
        try {
            TypedQuery<Borrow> query = em.createQuery(
                    "SELECT b FROM Borrow b WHERE b.student.studentId = :studentId AND b.book.bookId = :bookId",
                    Borrow.class
            );
            query.setParameter("studentId", studentId);
            query.setParameter("bookId", bookId);
            borrows = query.getResultList();

            // Set transient fields for display
            for (Borrow b : borrows) {
                if (b.getStudent() != null) {
                    b.setStudentName(b.getStudent().getName());
                }
                if (b.getBook() != null) {
                    b.setBookTitle(b.getBook().getTitle());
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error searching by student and book", ex);
        } finally {
            em.close();
        }
        return borrows;
    }
}
