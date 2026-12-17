package com.oops.java;


class Student {

    String name;
    int age;

    Student(String n) {
        this.name = n;
    }

    Student(String n, int a) {
        this.name = n;
        this.age = a;
    }

    void display() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
    }

    public static void main(String[] args) {

        Student s1 = new Student("Arun");
        Student s2 = new Student("Divya", 22);

        s1.display();
        s2.display();
    }
}


