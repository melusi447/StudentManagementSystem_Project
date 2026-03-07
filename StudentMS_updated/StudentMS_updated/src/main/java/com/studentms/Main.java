package com.studentms;

import com.studentms.db.DatabaseConnection;
import com.studentms.ui.ConsoleUI;

/**
 * Application entry point.
 *
 * HOW TO RUN:
 *  1. Make sure MySQL is running and you've executed sql/schema.sql
 *  2. Update DatabaseConnection.java with your MySQL password if needed
 *  3. Compile:  javac -cp lib/mysql-connector-j.jar -d out $(find src -name "*.java")
 *  4. Run:      java  -cp out:lib/mysql-connector-j.jar com.studentms.Main
 *
 *  Or with Maven:  mvn compile exec:java
 */
public class Main {
    public static void main(String[] args) {
        try {
            // Test connection on startup
            DatabaseConnection.getInstance();
            new ConsoleUI().start();
        } catch (Exception e) {
            System.err.println("\n[ERROR] Could not connect to the database.");
            System.err.println("  → Make sure MySQL is running.");
            System.err.println("  → Make sure you ran sql/schema.sql.");
            System.err.println("  → Check your credentials in DatabaseConnection.java");
            System.err.println("\n  Details: " + e.getMessage());
        } finally {
            DatabaseConnection.close();
        }
    }
}
