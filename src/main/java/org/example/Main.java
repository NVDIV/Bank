package org.example;

import java.util.Random;

class Journal {
    private final int[][] grades; // [group][student]

    public Journal(int groups, int studentsPerGroup) {
        grades = new int[groups][studentsPerGroup];
    }

    public synchronized void setGrade(int group, int student, int grade, String teacher) {
        grades[group][student] = grade;
        System.out.println(teacher + " set grade " + grade +
                " for student " + student + " in group " + group);
    }

    public void printJournal() {
        for (int i = 0; i < grades.length; i++) {
            System.out.println("Group " + i + ":");
            for (int j = 0; j < grades[i].length; j++) {
                System.out.print(grades[i][j] + " ");
            }
            System.out.println();
        }
    }
}

class Teacher extends Thread {
    private final Journal journal;
    private final String name;
    private final int weeks;
    private final Random rand = new Random();

    public Teacher(Journal journal, String name, int weeks) {
        this.journal = journal;
        this.name = name;
        this.weeks = weeks;
    }

    public void run() {
        try {
            for (int w = 0; w < weeks; w++) {
                for (int g = 0; g < 3; g++) {
                    for (int s = 0; s < 5; s++) {
                        int grade = rand.nextInt(101); // 0–100
                        journal.setGrade(g, s, grade, name);
                        Thread.sleep(10);
                    }
                }
            }
        } catch (InterruptedException e) {}
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Journal journal = new Journal(3, 5);

        Teacher lecturer = new Teacher(journal, "Lecturer", 3);
        Teacher assistant1 = new Teacher(journal, "Assistant 1", 3);
        Teacher assistant2 = new Teacher(journal, "Assistant 2", 3);
        Teacher assistant3 = new Teacher(journal, "Assistant 3", 3);

        lecturer.start();
        assistant1.start();
        assistant2.start();
        assistant3.start();

        lecturer.join();
        assistant1.join();
        assistant2.join();
        assistant3.join();

        System.out.println("\nFinal Journal:");
        journal.printJournal();
    }
}
