package com.healo.common;

/**
 * Application-wide constants.
 * Centralized to avoid magic numbers/strings scattered throughout the codebase.
 * 
 * KISS Principle: Simple, straightforward constant definitions.
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation
    }

    /**
     * Security-related constants.
     */
    public static final class Security {
        public static final String TOKEN_PREFIX = "Bearer ";
        public static final String HEADER_AUTHORIZATION = "Authorization";
        public static final int TOKEN_PREFIX_LENGTH = 7;
        
        private Security() {}
    }

    /**
     * Pagination defaults.
     */
    public static final class Pagination {
        public static final int DEFAULT_PAGE = 0;
        public static final int DEFAULT_SIZE = 10;
        public static final int MAX_SIZE = 100;
        
        private Pagination() {}
    }

    /**
     * Date/time formats.
     */
    public static final class DateFormat {
        public static final String ISO_DATE = "yyyy-MM-dd";
        public static final String ISO_DATETIME = "yyyy-MM-dd'T'HH:mm:ss";
        public static final String DISPLAY_DATE = "EEEE, MMMM d";
        public static final String DISPLAY_DATETIME = "EEEE, MMMM d 'at' HH:mm";
        
        private DateFormat() {}
    }

    /**
     * API paths.
     */
    public static final class ApiPaths {
        public static final String API_BASE = "/api";
        public static final String AUTH = API_BASE + "/auth";
        public static final String DOCTORS = API_BASE + "/doctors";
        public static final String PATIENTS = API_BASE + "/patients";
        public static final String APPOINTMENTS = API_BASE + "/appointments";
        public static final String AVAILABILITY = API_BASE + "/availability";
        public static final String REPORTS = API_BASE + "/reports";
        public static final String NOTIFICATIONS = API_BASE + "/notifications";
        public static final String LABORATORIES = API_BASE + "/laboratories";
        
        private ApiPaths() {}
    }
}
