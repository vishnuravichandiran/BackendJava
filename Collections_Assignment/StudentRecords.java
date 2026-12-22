package com.collections.java;

import java.util.Vector;

public class StudentRecords {
    public static void main(String[] args) throws InterruptedException {
        Vector<String> records = new Vector<>();

        Thread t1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) records.add("ClassA-Student" + i);
        });
        Thread t2 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) records.add("ClassB-Student" + i);
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        records.replaceAll(String::toUpperCase);   
        System.out.println("Total records: " + records.size());

        synchronized (records) {                   
            for (String record : records) System.out.println(record);
        }
    }
}
