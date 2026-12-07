package com.college.hostel.util;

public final class ValidationPatterns {
    private ValidationPatterns() {}

    /** Room format: 1-3 letters, hyphen, 2-4 digits. Examples: A-101, B-204, AB-1205. (max 10 chars) */
    public static final String ROOM_REGEX = "^[A-Za-z]{1,3}-\\d{2,4}$";
    public static final String ROOM_MESSAGE = "Room number must match pattern like A-101 (1-3 letters, hyphen, 2-4 digits)";
}
