package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class Faculty {
    final String name;
    Employee dean;
    final Map<String, Institute> institutes = new LinkedHashMap<>();

    Faculty(String name, Employee dean) {
        this.name = Employee.required(name, "Название факультета");
        appointDean(dean);
    }

    void appointDean(Employee dean) {
        this.dean = Objects.requireNonNull(dean);
    }

    void addInstitute(String name, String address) {
        Institute institute = new Institute(name, address);
        if (institutes.putIfAbsent(institute.name, institute) != null) {
            throw new IllegalArgumentException("Кафедра с таким названием уже существует.");
        }
    }

    Institute findInstitute(String name) {
        Institute institute = institutes.get(name);
        if (institute == null) {
            throw new IllegalArgumentException("Кафедра не найдена: " + name);
        }
        return institute;
    }

    String describe() {
        return name + " | декан " + dean.name + " | "
            + String.join(", ", institutes.values().stream().map(Institute::describe).toList());
    }
}
