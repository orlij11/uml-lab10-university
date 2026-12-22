package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class Course {
    final int id;
    final String name;
    final int weeklyHours;
    Lecturer lecturer;

    Course(int id, String name, int weeklyHours, Lecturer lecturer) {
        if (id <= 0 || weeklyHours <= 0) {
            throw new IllegalArgumentException("Номер курса и часы в неделю должны быть больше нуля.");
        }
        this.id = id;
        this.name = Employee.required(name, "Название курса");
        this.weeklyHours = weeklyHours;
        this.lecturer = Objects.requireNonNull(lecturer);
    }

    String describe() {
        return id + " | " + name + " | " + weeklyHours + " ч/нед. | " + lecturer.socialCode;
    }
}
