package com.warehouse.warehouse_management_system.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

/**
 * Utility class providing date and time helper methods used throughout the
 * warehouse management system.
 *
 * <p>All methods are {@code static}. This class cannot be instantiated.</p>
 */
public final class DateUtil {

    // -------------------------------------------------------------------------
    // Formatters (pre-compiled for performance)
    // -------------------------------------------------------------------------

    /** Standard date formatter: {@code yyyy-MM-dd}. */
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);

    /** Standard date-time formatter: {@code yyyy-MM-dd HH:mm:ss}. */
    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.DATE_TIME_FORMAT);

    /** ISO 8601 date-time formatter: {@code yyyy-MM-dd'T'HH:mm:ss}. */
    public static final DateTimeFormatter ISO_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.ISO_DATE_TIME_FORMAT);

    /** Display-friendly date formatter: {@code dd MMM yyyy}. */
    public static final DateTimeFormatter DISPLAY_DATE_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.DISPLAY_DATE_FORMAT);

    // -------------------------------------------------------------------------
    // Private constructor
    // -------------------------------------------------------------------------

    private DateUtil() {
        throw new UnsupportedOperationException("DateUtil is a utility class.");
    }

    // =========================================================================
    // Current Date / Time
    // =========================================================================

    /**
     * Returns the current date and time in the system default time zone.
     *
     * @return current {@link LocalDateTime}
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    /**
     * Returns the current date (no time component) in the system default time zone.
     *
     * @return current {@link LocalDate}
     */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /**
     * Returns the current UTC date and time.
     *
     * @return current UTC {@link ZonedDateTime}
     */
    public static ZonedDateTime nowUtc() {
        return ZonedDateTime.now(ZoneId.of("UTC"));
    }

    // =========================================================================
    // Formatting
    // =========================================================================

    /**
     * Formats a {@link LocalDateTime} using the standard date-time pattern
     * ({@code yyyy-MM-dd HH:mm:ss}).
     *
     * @param dateTime the date-time to format; may be {@code null}
     * @return formatted string or {@code null} if input is {@code null}
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * Formats a {@link LocalDate} using the standard date pattern
     * ({@code yyyy-MM-dd}).
     *
     * @param date the date to format; may be {@code null}
     * @return formatted string or {@code null} if input is {@code null}
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DATE_FORMATTER);
    }

    /**
     * Formats a {@link LocalDateTime} into ISO 8601 format
     * ({@code yyyy-MM-dd'T'HH:mm:ss}).
     *
     * @param dateTime the date-time to format; may be {@code null}
     * @return formatted string or {@code null} if input is {@code null}
     */
    public static String formatIso(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(ISO_DATE_TIME_FORMATTER);
    }

    /**
     * Formats a {@link LocalDate} into a display-friendly string
     * (e.g., {@code "06 Jul 2026"}).
     *
     * @param date the date to format; may be {@code null}
     * @return display-friendly string or {@code null} if input is {@code null}
     */
    public static String formatDisplayDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DISPLAY_DATE_FORMATTER);
    }

    /**
     * Formats a {@link LocalDateTime} using a custom pattern.
     *
     * @param dateTime the date-time to format; may be {@code null}
     * @param pattern  the pattern string (e.g., {@code "dd/MM/yyyy"})
     * @return formatted string or {@code null} if input is {@code null}
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public static String format(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) return null;
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    // =========================================================================
    // Parsing
    // =========================================================================

    /**
     * Parses a date string in {@code yyyy-MM-dd} format into a {@link LocalDate}.
     *
     * @param dateStr date string to parse
     * @return parsed {@link LocalDate}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * Safely parses a date string, returning an empty {@link Optional} on failure.
     *
     * @param dateStr date string to parse
     * @return {@link Optional} containing the parsed date, or empty on error
     */
    public static Optional<LocalDate> parseDateSafe(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return Optional.empty();
        try {
            return Optional.of(LocalDate.parse(dateStr, DATE_FORMATTER));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /**
     * Parses a date-time string in {@code yyyy-MM-dd HH:mm:ss} format.
     *
     * @param dateTimeStr date-time string to parse
     * @return parsed {@link LocalDateTime}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
    }

    /**
     * Safely parses a date-time string, returning an empty {@link Optional} on failure.
     *
     * @param dateTimeStr date-time string to parse
     * @return {@link Optional} containing the parsed date-time, or empty on error
     */
    public static Optional<LocalDateTime> parseDateTimeSafe(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isBlank()) return Optional.empty();
        try {
            return Optional.of(LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    // =========================================================================
    // Conversion Helpers
    // =========================================================================

    /**
     * Converts a legacy {@link Date} to a {@link LocalDateTime} using the
     * system default time zone.
     *
     * @param date the legacy {@link Date}; may be {@code null}
     * @return corresponding {@link LocalDateTime} or {@code null} if input is {@code null}
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant()
                   .atZone(ZoneId.systemDefault())
                   .toLocalDateTime();
    }

    /**
     * Converts a {@link LocalDateTime} to a legacy {@link Date} using the
     * system default time zone.
     *
     * @param localDateTime the {@link LocalDateTime}; may be {@code null}
     * @return corresponding {@link Date} or {@code null} if input is {@code null}
     */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Converts a {@link LocalDate} to a legacy {@link Date} (at start of day)
     * using the system default time zone.
     *
     * @param localDate the {@link LocalDate}; may be {@code null}
     * @return corresponding {@link Date} or {@code null} if input is {@code null}
     */
    public static Date toDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    // =========================================================================
    // Calculation Helpers
    // =========================================================================

    /**
     * Returns the number of days between two {@link LocalDate} instances.
     * The result is always non-negative (absolute difference).
     *
     * @param from start date
     * @param to   end date
     * @return absolute number of days between the two dates
     */
    public static long daysBetween(LocalDate from, LocalDate to) {
        return Math.abs(ChronoUnit.DAYS.between(from, to));
    }

    /**
     * Returns the number of hours between two {@link LocalDateTime} instances.
     * The result is always non-negative.
     *
     * @param from start date-time
     * @param to   end date-time
     * @return absolute number of hours between the two date-times
     */
    public static long hoursBetween(LocalDateTime from, LocalDateTime to) {
        return Math.abs(ChronoUnit.HOURS.between(from, to));
    }

    /**
     * Returns the {@link Duration} between two {@link LocalDateTime} instances.
     *
     * @param from start date-time
     * @param to   end date-time
     * @return {@link Duration} (may be negative if {@code from} is after {@code to})
     */
    public static Duration durationBetween(LocalDateTime from, LocalDateTime to) {
        return Duration.between(from, to);
    }

    /**
     * Adds the given number of days to a {@link LocalDate}.
     *
     * @param date the base date
     * @param days number of days to add (may be negative to subtract)
     * @return resulting {@link LocalDate}
     */
    public static LocalDate addDays(LocalDate date, long days) {
        return date.plusDays(days);
    }

    /**
     * Adds the given number of hours to a {@link LocalDateTime}.
     *
     * @param dateTime the base date-time
     * @param hours    number of hours to add (may be negative)
     * @return resulting {@link LocalDateTime}
     */
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        return dateTime.plusHours(hours);
    }

    // =========================================================================
    // Comparison / Validation Helpers
    // =========================================================================

    /**
     * Checks whether a given {@link LocalDate} is in the past.
     *
     * @param date the date to check
     * @return {@code true} if the date is strictly before today
     */
    public static boolean isPast(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }

    /**
     * Checks whether a given {@link LocalDateTime} is in the past.
     *
     * @param dateTime the date-time to check
     * @return {@code true} if the date-time is strictly before now
     */
    public static boolean isPast(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isBefore(LocalDateTime.now());
    }

    /**
     * Checks whether a given {@link LocalDate} is in the future.
     *
     * @param date the date to check
     * @return {@code true} if the date is strictly after today
     */
    public static boolean isFuture(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }

    /**
     * Checks whether a given {@link LocalDateTime} is in the future.
     *
     * @param dateTime the date-time to check
     * @return {@code true} if the date-time is strictly after now
     */
    public static boolean isFuture(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /**
     * Checks whether a given {@link LocalDate} falls within an inclusive range.
     *
     * @param date      the date to check
     * @param rangeFrom start of the range (inclusive)
     * @param rangeTo   end of the range (inclusive)
     * @return {@code true} if {@code date} is within [rangeFrom, rangeTo]
     */
    public static boolean isWithinRange(LocalDate date, LocalDate rangeFrom, LocalDate rangeTo) {
        if (date == null || rangeFrom == null || rangeTo == null) return false;
        return !date.isBefore(rangeFrom) && !date.isAfter(rangeTo);
    }

    /**
     * Returns the start of the current month ({@code yyyy-MM-01}).
     *
     * @return first day of the current month as {@link LocalDate}
     */
    public static LocalDate startOfCurrentMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    /**
     * Returns the end of the current month.
     *
     * @return last day of the current month as {@link LocalDate}
     */
    public static LocalDate endOfCurrentMonth() {
        LocalDate today = LocalDate.now();
        return today.withDayOfMonth(today.lengthOfMonth());
    }
}
