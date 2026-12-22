package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

abstract class Employee {
    final String socialCode;
    final String name;
    final String email;

    Employee(String socialCode, String name, String email) {
        this.socialCode = required(socialCode, "Соцкод");
        this.name = required(name, "Имя");
        this.email = required(email, "Электронная почта");
    }

    static String required(String value, String label) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Пустое поле: " + label);
        }
        return value.strip();
    }

    String describe() {
        return socialCode + " | " + name + " | " + email;
    }
}
