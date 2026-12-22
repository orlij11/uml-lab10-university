package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class ConsoleApp {
    final University university;
    final BufferedReader input;
    final PrintStream output;

    ConsoleApp(University university, BufferedReader input, PrintStream output) {
        this.university = university;
        this.input = input;
        this.output = output;
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            throw new IllegalArgumentException("Ожидается имя одного файла команд.");
        }
        try (BufferedReader input = args.length == 0
                ? new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))
                : Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8)) {
            University university = new University("Воронежский государственный университет");
            PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
            new ConsoleApp(university, input, output).run();
        }
    }

    void run() throws IOException {
        output.println("Университетская информационная система. Введите help.");
        String line;
        while ((line = input.readLine()) != null) {
            if (line.isBlank() || line.stripLeading().startsWith("#")) {
                continue;
            }
            if (line.strip().equals("exit")) {
                output.println("Работа завершена.");
                return;
            }
            output.println("> " + line);
            execute(line);
        }
    }

    void execute(String line) {
        String[] a = Arrays.stream(line.split("\\|", -1)).map(String::strip).toArray(String[]::new);
        try {
            switch (a[0]) {
                case "admin" -> {
                    requireArguments(a, 3);
                    university.addAdmin(a[1], a[2], a[3]);
                }
                case "researcher" -> {
                    requireArguments(a, 6);
                    university.addResearcher(a[1], a[2], a[3], a[4], a[5], a[6]);
                }
                case "lecturer" -> {
                    requireArguments(a, 6);
                    university.addLecturer(a[1], a[2], a[3], a[4], a[5], a[6]);
                }
                case "faculty" -> {
                    requireArguments(a, 2);
                    university.addFaculty(a[1], a[2]);
                }
                case "institute" -> {
                    requireArguments(a, 3);
                    university.addInstitute(a[1], a[2], a[3]);
                }
                case "dean" -> {
                    requireArguments(a, 2);
                    university.assignDean(a[1], a[2]);
                }
                case "attach" -> {
                    requireArguments(a, 3);
                    university.attachResearcher(a[1], a[2], a[3]);
                }
                case "project" -> {
                    requireArguments(a, 3);
                    university.addProject(a[1], LocalDate.parse(a[2]), LocalDate.parse(a[3]));
                }
                case "participate" -> {
                    requireArguments(a, 3);
                    university.assignToProject(a[1], a[2], Integer.parseInt(a[3]));
                }
                case "course" -> {
                    requireArguments(a, 4);
                    university.addCourse(Integer.parseInt(a[1]), a[2], Integer.parseInt(a[3]), a[4]);
                }
                case "overview" -> {
                    requireArguments(a, 0);
                    output.println(university.overview());
                    return;
                }
                case "status" -> {
                    requireArguments(a, 2);
                    university.changeStatus(a[1], a[2]);
                }
                case "card" -> {
                    requireArguments(a, 1);
                    output.println(university.staffCard(a[1]));
                    return;
                }
                case "department" -> {
                    requireArguments(a, 2);
                    output.println(university.department(a[1], a[2]));
                    return;
                }
                case "load" -> {
                    requireArguments(a, 1);
                    output.println(university.weeklyLoad(a[1]));
                    return;
                }
                case "reassign" -> {
                    requireArguments(a, 2);
                    university.reassign(Integer.parseInt(a[1]), a[2]);
                }
                case "registry" -> {
                    requireArguments(a, 0);
                    output.println(university.registry());
                    return;
                }
                case "help" -> {
                    requireArguments(a, 0);
                    showHelp();
                    return;
                }
                default -> throw new IllegalArgumentException("Неизвестная команда. Введите help.");
            }
            output.println("Запись сохранена.");
        } catch (NumberFormatException exception) {
            output.println("Ошибка: введите целое число.");
        } catch (DateTimeParseException exception) {
            output.println("Ошибка: введите существующую дату в формате ГГГГ-ММ-ДД.");
        } catch (IllegalArgumentException exception) {
            output.println("Ошибка: " + exception.getMessage());
        }
    }

    void requireArguments(String[] args, int count) {
        if (args.length != count + 1) {
            throw new IllegalArgumentException("Ожидается аргументов: " + count + ". Введите help.");
        }
    }

    void showHelp() {
        output.println("""
            admin | соцкод | имя | email
            researcher | соцкод | имя | email | область исследований | факультет | кафедра
            lecturer | соцкод | имя | email | область исследований | факультет | кафедра
            faculty | название | соцкод декана
            institute | факультет | название | адрес
            dean | факультет | соцкод нового декана
            attach | соцкод | факультет | кафедра
            project | название | начало | окончание
            participate | соцкод | проект | часы
            course | номер | название | часов в неделю | соцкод преподавателя
            overview
            status | проект | start, pause, resume или finish
            card | соцкод
            department | факультет | кафедра
            load | соцкод преподавателя
            reassign | номер курса | соцкод
            registry
            exit
            """);
    }
}
