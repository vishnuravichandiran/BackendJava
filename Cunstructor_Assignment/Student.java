package com.cunstructor.jajva;


class Student {

    int studentId;
    String studentName;
    String course;

    void displayDetails() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Student Name: " + studentName);
        System.out.println("Course: " + course);
    }

    public static void main(String[] args) {

        Student obj = new Student();

        obj.displayDetails();
    }
}

