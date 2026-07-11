package com.warehouse.warehouse_management_system.util;

/**
 * Application-wide constants used across all layers of the warehouse
 * management system. All fields are {@code public static final}.
 *
 * <p>Constants are grouped by domain for readability.</p>
 */
public final class Constants {

    // -------------------------------------------------------------------------
    // Private constructor – utility class must not be instantiated
    // -------------------------------------------------------------------------
    private Constants() {
        throw new UnsupportedOperationException("Constants is a utility class and cannot be instantiated.");
    }

    // =========================================================================
    // API & Endpoint Constants
    // =========================================================================

    /** Base path for all API v1 endpoints. */
    public static final String API_BASE_PATH = "/api/v1";

    /** Endpoint path for authentication operations. */
    public static final String AUTH_PATH = API_BASE_PATH + "/auth";

    /** Endpoint path for user management operations. */
    public static final String USER_PATH = API_BASE_PATH + "/users";

    /** Endpoint path for product management operations. */
    public static final String PRODUCT_PATH = API_BASE_PATH + "/products";

    /** Endpoint path for category management operations. */
    public static final String CATEGORY_PATH = API_BASE_PATH + "/categories";

    /** Endpoint path for inventory management operations. */
    public static final String INVENTORY_PATH = API_BASE_PATH + "/inventory";

    /** Endpoint path for order management operations. */
    public static final String ORDER_PATH = API_BASE_PATH + "/orders";

    /** Endpoint path for supplier management operations. */
    public static final String SUPPLIER_PATH = API_BASE_PATH + "/suppliers";

    /** Endpoint path for warehouse management operations. */
    public static final String WAREHOUSE_PATH = API_BASE_PATH + "/warehouses";

    /** Endpoint path for dashboard analytics. */
    public static final String DASHBOARD_PATH = API_BASE_PATH + "/dashboard";

    // =========================================================================
    // JWT / Security Constants
    // =========================================================================

    /** HTTP header used to carry the JWT token. */
    public static final String AUTHORIZATION_HEADER = "Authorization";

    /** Prefix that precedes the JWT token in the Authorization header. */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Length of the "Bearer " prefix string. */
    public static final int TOKEN_PREFIX_LENGTH = TOKEN_PREFIX.length();

    /** Default token expiration time in milliseconds (24 hours). */
    public static final long JWT_EXPIRATION_MS = 86_400_000L;

    /** Default token expiration time in milliseconds for refresh tokens (7 days). */
    public static final long JWT_REFRESH_EXPIRATION_MS = 604_800_000L;

    // =========================================================================
    // Pagination Defaults
    // =========================================================================

    /** Default page number for paginated queries (0-indexed). */
    public static final int DEFAULT_PAGE_NUMBER = 0;

    /** Default number of records returned per page. */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** Maximum allowed page size to protect against abuse. */
    public static final int MAX_PAGE_SIZE = 100;

    /** Default sort field used when no sort parameter is supplied. */
    public static final String DEFAULT_SORT_BY = "id";

    /** Default sort direction. */
    public static final String DEFAULT_SORT_DIRECTION = "asc";

    // =========================================================================
    // Role Constants
    // =========================================================================

    /** Spring Security role for administrators. */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    /** Spring Security role for warehouse managers. */
    public static final String ROLE_MANAGER = "ROLE_MANAGER";

    /** Spring Security role for standard users / staff. */
    public static final String ROLE_USER = "ROLE_USER";

    // =========================================================================
    // Date / Time Formats
    // =========================================================================

    /** Standard date format used across the application. */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /** Standard date-time format used across the application. */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /** ISO 8601 date-time format. */
    public static final String ISO_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    /** Display-friendly date format (e.g., "15 Jan 2025"). */
    public static final String DISPLAY_DATE_FORMAT = "dd MMM yyyy";

    // =========================================================================
    // Inventory / Stock Constants
    // =========================================================================

    /** Minimum stock level threshold that triggers a low-stock warning. */
    public static final int LOW_STOCK_THRESHOLD = 10;

    /** Default reorder quantity used when no custom value is set. */
    public static final int DEFAULT_REORDER_QUANTITY = 50;

    // =========================================================================
    // Success Messages
    // =========================================================================

    public static final String MSG_CREATED_SUCCESS      = "Resource created successfully.";
    public static final String MSG_UPDATED_SUCCESS      = "Resource updated successfully.";
    public static final String MSG_DELETED_SUCCESS      = "Resource deleted successfully.";
    public static final String MSG_FETCHED_SUCCESS      = "Resource fetched successfully.";
    public static final String MSG_LIST_FETCHED_SUCCESS = "Resources fetched successfully.";
    public static final String MSG_LOGIN_SUCCESS        = "Login successful.";
    public static final String MSG_LOGOUT_SUCCESS       = "Logout successful.";
    public static final String MSG_REGISTER_SUCCESS     = "Registration successful.";
    public static final String MSG_PASSWORD_CHANGED     = "Password changed successfully.";

    // =========================================================================
    // Error Messages
    // =========================================================================

    public static final String ERR_NOT_FOUND           = "The requested resource was not found.";
    public static final String ERR_UNAUTHORIZED        = "You are not authorized to perform this action.";
    public static final String ERR_FORBIDDEN           = "Access to this resource is forbidden.";
    public static final String ERR_BAD_REQUEST         = "Invalid request data.";
    public static final String ERR_CONFLICT            = "A resource with the provided data already exists.";
    public static final String ERR_INTERNAL_SERVER     = "An unexpected error occurred. Please try again later.";
    public static final String ERR_INVALID_CREDENTIALS = "Invalid username or password.";
    public static final String ERR_TOKEN_EXPIRED       = "Your session has expired. Please log in again.";
    public static final String ERR_TOKEN_INVALID       = "Invalid authentication token.";
    public static final String ERR_INSUFFICIENT_STOCK  = "Insufficient stock to fulfill the request.";
    public static final String ERR_DUPLICATE_EMAIL     = "An account with this email already exists.";
    public static final String ERR_DUPLICATE_USERNAME  = "An account with this username already exists.";

    // =========================================================================
    // Validation Constants
    // =========================================================================

    /** Maximum length for a product name. */
    public static final int MAX_PRODUCT_NAME_LENGTH = 255;

    /** Maximum length for a category name. */
    public static final int MAX_CATEGORY_NAME_LENGTH = 100;

    /** Minimum password length enforced on registration. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    /** Maximum password length. */
    public static final int MAX_PASSWORD_LENGTH = 128;

    // =========================================================================
    // Cache Key Prefixes
    // =========================================================================

    public static final String CACHE_KEY_PRODUCT   = "product:";
    public static final String CACHE_KEY_CATEGORY  = "category:";
    public static final String CACHE_KEY_USER      = "user:";
    public static final String CACHE_KEY_INVENTORY = "inventory:";
    public static final String CACHE_KEY_ORDER     = "order:";
}
