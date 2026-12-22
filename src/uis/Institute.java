package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class Institute {
    final String name;
    final String address;

    Institute(String name, String address) {
        this.name = Employee.required(name, "Название кафедры");
        this.address = Employee.required(address, "Адрес");
    }

    String describe() {
        return name + " (" + address + ")";
    }
}
