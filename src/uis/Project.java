package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class Project {
    final String name;
    final LocalDate start;
    final LocalDate end;
    final List<ProjectParticipation> participants = new ArrayList<>();
    private String status = "Запланирован";

    Project(String name, LocalDate start, LocalDate end) {
        this.name = Employee.required(name, "Название проекта");
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Дата окончания предшествует дате начала.");
        }
        this.start = start;
        this.end = end;
    }

    void addParticipant(ResearchEmployee researcher, int hours) {
        if (status.equals("Завершён")) {
            throw new IllegalArgumentException("Проект завершён.");
        }
        if (participants.stream().anyMatch(entry -> entry.researcher == researcher)) {
            throw new IllegalArgumentException("Участие уже зарегистрировано.");
        }
        ProjectParticipation entry = new ProjectParticipation(researcher, hours);
        participants.add(entry);
    }

    String describe() {
        return name + " | " + start + " — " + end + " | "
            + String.join(", ", participants.stream().map(ProjectParticipation::describe).toList()) + " | " + status;
    }

    void transition(String action) {
        status = switch (status + "/" + action) {
            case "Запланирован/start", "Приостановлен/resume" -> "В работе";
            case "В работе/pause" -> "Приостановлен";
            case "В работе/finish" -> "Завершён";
            default -> throw new IllegalArgumentException("Недопустимый переход: " + status + " / " + action);
        };
    }
}
