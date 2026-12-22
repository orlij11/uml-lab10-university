package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class University {
    final String name;
    final Map<String, Faculty> faculties = new LinkedHashMap<>();
    final Map<String, Employee> employees = new LinkedHashMap<>();
    final Map<String, Project> projects = new LinkedHashMap<>();
    final Map<Integer, Course> courses = new LinkedHashMap<>();

    University(String name) {
        this.name = Employee.required(name, "Университет");
    }

    void addAdmin(String socialCode, String name, String email) {
        addEmployee(new AdministrativeEmployee(socialCode, name, email));
    }

    void addResearcher(String socialCode, String name, String email, String area, String faculty, String institute) {
        Institute department = findFaculty(faculty).findInstitute(institute);
        addEmployee(new ResearchEmployee(socialCode, name, email, area, department));
    }

    void addLecturer(String socialCode, String name, String email, String area, String faculty, String institute) {
        Institute department = findFaculty(faculty).findInstitute(institute);
        addEmployee(new Lecturer(socialCode, name, email, area, department));
    }

    void addEmployee(Employee employee) {
        if (employees.putIfAbsent(employee.socialCode, employee) != null) {
            throw new IllegalArgumentException("Социальный код уже зарегистрирован.");
        }
    }

    void addFaculty(String name, String deanCode) {
        Faculty faculty = new Faculty(name, findEmployee(deanCode));
        if (faculties.putIfAbsent(faculty.name, faculty) != null) {
            throw new IllegalArgumentException("Факультет с таким названием уже существует.");
        }
    }

    void addInstitute(String faculty, String name, String address) {
        findFaculty(faculty).addInstitute(name, address);
    }

    void assignDean(String faculty, String deanCode) {
        findFaculty(faculty).appointDean(findEmployee(deanCode));
    }

    void attachResearcher(String socialCode, String faculty, String institute) {
        findResearcher(socialCode).attach(findFaculty(faculty).findInstitute(institute));
    }

    void addProject(String name, LocalDate start, LocalDate end) {
        Project project = new Project(name, start, end);
        if (projects.putIfAbsent(project.name, project) != null) {
            throw new IllegalArgumentException("Проект с таким названием уже существует.");
        }
    }

    void assignToProject(String socialCode, String projectName, int hours) {
        ResearchEmployee researcher = findResearcher(socialCode);
        Project project = findProject(projectName);
        project.addParticipant(researcher, hours);
    }

    void addCourse(int id, String name, int weeklyHours, String lecturerCode) {
        Employee employee = findEmployee(lecturerCode);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalArgumentException("Вести курс может преподаватель.");
        }
        Course course = new Course(id, name, weeklyHours, lecturer);
        if (courses.putIfAbsent(id, course) != null) {
            throw new IllegalArgumentException("Курс с таким номером уже существует.");
        }
    }

    int employeeCount() {
        return employees.size();
    }

    String overview() {
        StringJoiner out = new StringJoiner("\n");
        out.add(name + " | сотрудников: " + employeeCount());
        out.add("Факультеты и кафедры");
        faculties.values().forEach(faculty -> out.add(faculty.describe()));
        out.add("Сотрудники");
        employees.values().forEach(employee -> out.add(employee.getClass().getSimpleName() + " | " + employee.describe()));
        out.add(registry());
        return out.toString();
    }

    Employee findEmployee(String socialCode) {
        Employee employee = employees.get(socialCode);
        if (employee == null) {
            throw new IllegalArgumentException("Сотрудник не найден: " + socialCode);
        }
        return employee;
    }

    ResearchEmployee findResearcher(String socialCode) {
        Employee employee = findEmployee(socialCode);
        if (!(employee instanceof ResearchEmployee researcher)) {
            throw new IllegalArgumentException("Нужен научный сотрудник или преподаватель.");
        }
        return researcher;
    }

    Faculty findFaculty(String name) {
        Faculty faculty = faculties.get(name);
        if (faculty == null) {
            throw new IllegalArgumentException("Факультет не найден: " + name);
        }
        return faculty;
    }

    Project findProject(String name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new IllegalArgumentException("Проект не найден: " + name);
        }
        return project;
    }

    void changeStatus(String name, String action) {
        findProject(name).transition(action);
    }

    String staffCard(String code) {
        return findEmployee(code).describe();
    }

    String department(String faculty, String institute) {
        Institute unit = findFaculty(faculty).findInstitute(institute);
        StringJoiner rows = new StringJoiner("\n");
        rows.add(faculty + " / " + unit.describe());
        for (Employee employee : employees.values()) {
            if (employee instanceof ResearchEmployee researcher && researcher.institutes.contains(unit)) {
                rows.add(employee.socialCode + " | " + employee.name);
            }
        }
        return rows.toString();
    }

    String weeklyLoad(String code) {
        if (!(findEmployee(code) instanceof Lecturer lecturer)) {
            throw new IllegalArgumentException("Нагрузка доступна только для преподавателя.");
        }
        long hours = courses.values().stream().filter(course -> course.lecturer == lecturer)
            .mapToLong(course -> course.weeklyHours).sum();
        return lecturer.name + " | " + hours + " ч/нед.";
    }

    void reassign(int id, String code) {
        Course course = courses.get(id);
        if (course == null) {
            throw new IllegalArgumentException("Курс не найден: " + id);
        }
        if (!(findEmployee(code) instanceof Lecturer lecturer)) {
            throw new IllegalArgumentException("Вести курс может преподаватель.");
        }
        course.lecturer = lecturer;
    }

    String registry() {
        StringJoiner rows = new StringJoiner("\n");
        rows.add("Проекты");
        projects.values().forEach(project -> rows.add(project.describe()));
        rows.add("Курсы");
        courses.values().forEach(course -> rows.add(course.describe()));
        return rows.toString();
    }
}
