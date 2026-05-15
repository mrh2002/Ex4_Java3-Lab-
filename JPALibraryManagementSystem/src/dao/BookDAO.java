package dao;

import config.JPAUtil;
import models.Book;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BookDAO {

    private static final Logger LOGGER = Logger.getLogger(BookDAO.class.getName());

    public List<Integer> getAllBooksIds() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Integer> ids = new ArrayList<>();
        try {
            TypedQuery<Integer> query = em.createQuery(
                    "SELECT b.bookId FROM Book b ORDER BY b.bookId", Integer.class);
            ids = query.getResultList();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error getting all book IDs", ex);
        } finally {
            em.close();
        }
        return ids;
    }

    public List<Book> getAllBooks() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Book> books = new ArrayList<>();
        try {
            TypedQuery<Book> query = em.createQuery("SELECT b FROM Book b ORDER BY b.title", Book.class);
            books = query.getResultList();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error getting all books", ex);
        } finally {
            em.close();
        }
        return books;
    }

    public Book findById(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Book.class, id);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error finding book by id", ex);
            return null;
        } finally {
            em.close();
        }
    }

    public boolean save(Book book) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (book.getBookId() == 0) {
                em.persist(book);
            } else {
                em.merge(book);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error saving book", ex);
            return false;
        } finally {
            em.close();
        }
    }

    public boolean delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Book book = em.find(Book.class, id);
            if (book != null) {
                em.remove(book);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error deleting book", ex);
            return false;
        } finally {
            em.close();
        }
    }
}
