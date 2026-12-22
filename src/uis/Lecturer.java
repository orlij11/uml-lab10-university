package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class Lecturer extends ResearchEmployee {


    Lecturer(String socialCode, String name, String email, String area, Institute institute) {
        super(socialCode, name, email, area, institute);
    }
}
