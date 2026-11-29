package com.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import com.hibernate.entity.Students;

public class Main {
    public class Colors {
        public static final String RESET = "\u001B[0m";
        public static final String RED = "\u001B[31m";
        public static final String GREEN = "\u001B[32m";
        public static final String YELLOW = "\u001B[33m";
        public static final String BLUE = "\u001B[34m";
        public static final String CYAN = "\u001B[36m";
    }

    public static void main(String[] args) {
        System.out.println("Starting the demo Hibernate project...");
        System.out.println(Colors.CYAN + "Starting the demo Hibernate project..." + Colors.RESET);

        System.out.println(Colors.GREEN + "Step 1: Create the Hibernate configuration..." + Colors.RESET);
        Configuration conf = new Configuration().configure().addAnnotatedClass(Students.class);
        
        System.out.println(Colors.YELLOW + "By default, Level 1 caching is enabled in Hibernate." + Colors.RESET);

        SessionFactory sessionFactory = conf.buildSessionFactory();
        Session session = null;
        Transaction t = null;

        try {
            session = sessionFactory.openSession();
            t = session.beginTransaction();

            // The "L" at the end tells Java this number is a Long (it is too big for an
            // int)
            Students s1 = new Students(2310991572L, "Gagandeep", "Singh", 7);
            Students s2 = new Students(2310991573L, "Harpreet", "Kaur", 5);
            Students s3 = new Students(2310991574L, "Arjun", "Sharma", 3);

            session.persist(s1);
            session.persist(s2);
            session.persist(s3);

            t.commit();
            System.out.println(Colors.GREEN + "Saved " + 3 + " students." + Colors.RESET);
        } catch (Exception e) {
            // If something went wrong, undo the changes
            if (t != null && t.isActive()) {
                t.rollback();
            }
            e.printStackTrace();
        } finally {
            // Always close, even if there was an error
            if (session != null) {
                session.close();
            }
            sessionFactory.close();
        }
    }
}