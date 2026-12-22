package com.collections.java;

import java.util.ArrayList;
import java.util.List;

public class StudentsMarks {
    public static void main(String[] args) {
        List<Integer> marks = new ArrayList<>();
        marks.add(85);
        marks.add(92);
        marks.add(85);   
        marks.add(76);

        System.out.println("All marks: " + marks);
        System.out.println("Mark at index 2: " + marks.get(2));

        for (int i = 0; i < marks.size(); i++) {
            System.out.println("Index " + i + " -> " + marks.get(i));
        }
    }
}
