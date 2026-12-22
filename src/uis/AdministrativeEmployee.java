package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class AdministrativeEmployee extends Employee {


    AdministrativeEmployee(String socialCode, String name, String email) {
        super(socialCode, name, email);
    }
}
