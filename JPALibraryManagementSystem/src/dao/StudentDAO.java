package dao;

import config.JPAUtil;
import models.Student;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StudentDAO {

    private static final Logger LOGGER = Logger.getLogger(StudentDAO.class.getName());

    public List<Integer> getAllStudentsIds() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Integer> ids = new ArrayList<>();
        try {
            TypedQuery<Integer> query = em.createQuery(
                    "SELECT s.studentId FROM Student s ORDER BY s.studentId", Integer.class);
            ids = query.getResultList();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error getting all student IDs", ex);
        } finally {
            em.close();
        }
        return ids;
    }

    public List<Student> getAllStudents() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Student> students = new ArrayList<>();
        try {
            TypedQuery<Student> query = em.createQuery("SELECT s FROM Student s ORDER BY s.name", Student.class);
            students = query.getResultList();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error getting all students", ex);
        } finally {
            em.close();
        }
        return students;
    }

    public Student findById(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Student.class, id);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error finding student by id", ex);
            return null;
        } finally {
            em.close();
        }
    }

    public boolean save(Student student) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (student.getStudentId() == 0) {
                em.persist(student);
            } else {
                em.merge(student);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error saving student", ex);
            return false;
        } finally {
            em.close();
        }
    }

    public boolean delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Student student = em.find(Student.class, id);
            if (student != null) {
                em.remove(student);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error deleting student", ex);
            return false;
        } finally {
            em.close();
        }
    }
}
