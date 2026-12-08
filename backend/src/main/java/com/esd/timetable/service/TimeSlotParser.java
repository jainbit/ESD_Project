package com.esd.timetable.service;

import com.esd.timetable.exception.BadRequestException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class TimeSlotParser {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private TimeSlotParser() {}

    public record TimeRange(LocalTime start, LocalTime end) {
        public boolean overlaps(TimeRange other) {
            return this.start.isBefore(other.end) && other.start.isBefore(this.end);
        }

        public String formatted() {
            return start.format(TIME_FMT) + " - " + end.format(TIME_FMT);
        }
    }

    public static TimeRange parse(String rawTime) {
        if (rawTime == null || rawTime.isBlank()) {
            throw new BadRequestException("INVALID_TIME_RANGE", "Time slot cannot be blank.");
        }
        String[] parts = rawTime.split("-");
        if (parts.length != 2) {
            throw new BadRequestException("INVALID_TIME_RANGE",
                    "Time must follow HH:MM - HH:MM format (e.g., 09:30 - 11:00).");
        }
        try {
            LocalTime start = LocalTime.parse(parts[0].trim(), TIME_FMT);
            LocalTime end = LocalTime.parse(parts[1].trim(), TIME_FMT);
            if (!start.isBefore(end)) {
                throw new BadRequestException("INVALID_TIME_RANGE",
                        "Start time (" + start + ") must be strictly before end time (" + end + ").");
            }
            return new TimeRange(start, end);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("INVALID_TIME_RANGE",
                    "Time must follow 24-hour HH:MM - HH:MM format (e.g., 09:30 - 11:00).");
        }
    }

    public static boolean overlaps(String timeA, String timeB) {
        return parse(timeA).overlaps(parse(timeB));
    }

    public static int startMinutes(String rawTime) {
        LocalTime start = parse(rawTime).start();
        return start.getHour() * 60 + start.getMinute();
    }
}
