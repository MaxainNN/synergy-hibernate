package com.synergy;

import com.synergy.entity.Student;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class StudentHibernate {
    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        // Conf
        sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Student.class)
                .buildSessionFactory();

        // Create
        Student student = createStudent("Alice", 23);

        // Read
        readStudent(student.getId());

        // Update
        updateStudent(student.getId(), 24);

        // Delete
        deleteStudent(student.getId());

        sessionFactory.close();
    }

    /**
     * Create student in table "students"
     * @param name student's name
     * @param age student's age
     * @return created student entity
     **/
    private static Student createStudent(String name, int age) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        Student student = new Student(name, age);
        session.persist(student);
        tx.commit();
        session.close();

        return  student;
    }

    /**
     * Read student's data
     * @param studentId student's id
     **/
    private static void readStudent(Long studentId) {
        Session session = sessionFactory.openSession();
        Student student = session.find(Student.class, studentId);
        session.close();

        if (student != null) {
            System.out.println("Student " + student.getName() + " has been read");
        } else  {
            System.out.println("Student " + student.getName() + " not found!");
        }
    }


    /**
     * Update student's age
     * @param studentId student's id
     * @param newAge age that will be assigned
     **/
    private static void updateStudent(Long studentId, int newAge) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        Student student = session.find(Student.class, studentId);

        if (student != null) {
            student.setAge(newAge);
            session.merge(student);
            tx.commit();
            System.out.println("Student " + student.getName() + " has been updated");
        } else  {
            System.out.println("Student " + studentId + " not found!");
            tx.rollback();
        }
        session.close();
    }

    /**
     * Delete student
     * @param studentId student's id
     **/
    private static void deleteStudent(Long studentId) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        Student student = session.find(Student.class, studentId);

        if (student != null) {
            session.remove(student);
            tx.commit();
            System.out.println("Student " + student.getName() + " has been deleted");
        } else {
            System.out.println("Student " + studentId + " not found!");
            tx.rollback();
        }
        session.close();
    }
}
