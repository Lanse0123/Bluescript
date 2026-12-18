package lanse.bluescript.types.builtin;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;
import lanse.bluescript.types.builtin.numeric.BlueInt;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BlueDate extends BlueObject {

    private final LocalDateTime date;

    public BlueDate(BlueClass clazz) {
        super(clazz);
        this.date = LocalDateTime.now();
    }

    public BlueDate(LocalDateTime date) {
        super(BuiltinClassManager.dateClass);
        this.date = date;
    }

    public BlueDate(BlueDate other) {
        super(BuiltinClassManager.dateClass);
        this.date = other.date;
    }

    @BluescriptMethod
    public static BlueDate now() {
        return new BlueDate(LocalDateTime.now());
    }

    @BluescriptMethod
    public static BlueDate of(int year, int month, int day) {
        return new BlueDate(LocalDateTime.of(year, month, day, 0, 0));
    }

    @BluescriptMethod
    public BlueInt getYear() {
        return new BlueInt(date.getYear());
    }

    @BluescriptMethod
    public BlueInt getMonth() {
        return new BlueInt(date.getMonthValue());
    }

    @BluescriptMethod
    public BlueInt getDay() {
        return new BlueInt(date.getDayOfMonth());
    }

    @BluescriptMethod
    public BlueInt getDayOfWeek() {
        return new BlueInt(date.getDayOfWeek().getValue());
    }

    @BluescriptMethod
    public BlueInt getDayOfYear() {
        return new BlueInt(date.getDayOfYear());
    }

    @BluescriptMethod
    public BlueInt getHour() {
        return new BlueInt(date.getHour());
    }

    @BluescriptMethod
    public BlueInt getMinute() {
        return new BlueInt(date.getMinute());
    }

    @BluescriptMethod
    public BlueInt getSecond() {
        return new BlueInt(date.getSecond());
    }

    @BluescriptMethod
    public BlueInt getMillisecond() {
        return new BlueInt(date.getNano() / 1_000_000);
    }

    @BluescriptMethod
    public BlueDate addDays(BlueInt amount) {
        return new BlueDate(date.plusDays(amount.javaIntValue()));
    }

    @BluescriptMethod
    public BlueDate addMonths(BlueInt amount) {
        return new BlueDate(date.plusMonths(amount.javaIntValue()));
    }

    @BluescriptMethod
    public BlueDate addYears(BlueInt amount) {
        return new BlueDate(date.plusYears(amount.javaIntValue()));
    }

    @BluescriptMethod
    public BlueDate addHours(BlueInt amount) {
        return new BlueDate(date.plusHours(amount.javaIntValue()));
    }

    @BluescriptMethod
    public BlueDate addMinutes(BlueInt amount) {
        return new BlueDate(date.plusMinutes(amount.javaIntValue()));
    }

    @BluescriptMethod
    public BlueDate addSeconds(BlueInt amount) {
        return new BlueDate(date.plusSeconds(amount.javaIntValue()));
    }

    @BluescriptMethod
    public Bool isBefore(BlueDate other) {
        return new Bool(date.isBefore(other.date));
    }

    @BluescriptMethod
    public Bool isAfter(BlueDate other) {
        return new Bool(date.isAfter(other.date));
    }

    @BluescriptMethod
    public Bool isEqual(BlueDate other) {
        return new Bool(date.isEqual(other.date));
    }

    @BluescriptMethod
    public BlueString format() {
        return new BlueString(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    @BluescriptMethod
    public BlueString format(BlueString pattern) {
        return new BlueString(date.format(DateTimeFormatter.ofPattern(pattern.toString())));
    }

    public LocalDateTime javaDate() {
        return date;
    }

    @Override
    public String toString() {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
