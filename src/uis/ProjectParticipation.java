package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

final class ProjectParticipation {
    final ResearchEmployee researcher;
    final int hours;

    ProjectParticipation(ResearchEmployee researcher, int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Часы участия должны быть больше нуля.");
        }
        this.researcher = Objects.requireNonNull(researcher);
        this.hours = hours;
    }

    String describe() {
        return researcher.socialCode + " (" + hours + " ч)";
    }
}
