package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

class ResearchEmployee extends Employee {
    final String area;
    final List<Institute> institutes = new ArrayList<>();

    ResearchEmployee(String socialCode, String name, String email, String area, Institute firstInstitute) {
        super(socialCode, name, email);
        this.area = required(area, "Область исследований");
        attach(firstInstitute);
    }

    void attach(Institute institute) {
        Objects.requireNonNull(institute);
        if (institutes.contains(institute)) {
            throw new IllegalArgumentException("Сотрудник уже прикреплён к кафедре.");
        }
        institutes.add(institute);
    }

    String describe() {
        return super.describe() + " | " + area + " | "
            + String.join(", ", institutes.stream().map(Institute::describe).toList());
    }
}
