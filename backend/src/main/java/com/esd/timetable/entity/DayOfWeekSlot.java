package com.esd.timetable.entity;

public enum DayOfWeekSlot {
    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6);

    private final int order;

    DayOfWeekSlot(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }
}
