package com.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.stat.Statistics;

import com.hibernate.entity.Students;

public class Main {
    public static class Colors {
        public static final String RESET = "\u001B[0m";
        public static final String GREEN = "\u001B[32m";
        public static final String YELLOW = "\u001B[33m";
        public static final String CYAN = "\u001B[36m";
    }

    public static void main(String[] args) {
        System.out.println(Colors.CYAN + "Starting the demo Hibernate project..." + Colors.RESET);

        Long rollNo = 2310991575L;

        Configuration conf = new Configuration()
                .configure()
                .addAnnotatedClass(Students.class);

        try (SessionFactory sessionFactory = conf.buildSessionFactory()) {

            Statistics statistics = sessionFactory.getStatistics();
            statistics.setStatisticsEnabled(true);

            // Seed: insert the student only if it doesn't exist yet
            try (Session session = sessionFactory.openSession()) {
                Transaction t = session.beginTransaction();
                Long existing = session
                        .createQuery("select s.id from Students s where s.rollNo = :roll", Long.class)
                        .setParameter("roll", rollNo)
                        .uniqueResult();
                if (existing == null) {
                    session.persist(new Students(rollNo, "Arshiya", "Gupta", 7));
                    System.out.println(Colors.GREEN + "Inserted seed student." + Colors.RESET);
                }
                t.commit();
            }

            // Look up the real primary key (MySQL-generated)
            Long studentId;
            try (Session session = sessionFactory.openSession()) {
                studentId = session
                        .createQuery("select s.id from Students s where s.rollNo = :roll", Long.class)
                        .setParameter("roll", rollNo)
                        .uniqueResult();
            }
            System.out.println("Student primary key: " + studentId);

            // FIRST SESSION
            System.out.println(Colors.YELLOW + "\nFirst Session: Fetching Student" + Colors.RESET);
            try (Session session1 = sessionFactory.openSession()) {
                session1.beginTransaction();
                Students student1 = session1.find(Students.class, studentId);
                System.out.println("Student: " + student1.getFirstName() + " " + student1.getLastName());
                session1.getTransaction().commit();
            }

            // SECOND SESSION
            System.out.println(Colors.YELLOW + "\nSecond Session: Fetching Same Student" + Colors.RESET);
            try (Session session2 = sessionFactory.openSession()) {
                session2.beginTransaction();
                Students student2 = session2.find(Students.class, studentId);
                System.out.println("Student: " + student2.getFirstName() + " " + student2.getLastName());
                session2.getTransaction().commit();
            }

            // CACHE STATISTICS
            System.out.println(Colors.GREEN + "\nSecond Level Cache Statistics" + Colors.RESET);
            System.out.println("Cache Hits: " + statistics.getSecondLevelCacheHitCount());
            System.out.println("Cache Misses: " + statistics.getSecondLevelCacheMissCount());
            System.out.println("Cache Puts: " + statistics.getSecondLevelCachePutCount());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}