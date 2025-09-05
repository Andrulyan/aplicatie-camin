package com.proiect.camin_backend.model;

/**
 * Enum for bathroom types in dormitory rooms
 */
public enum BathroomType {
    PRIVATE,      // Private bathroom in room
    SHARED_FLOOR, // Shared bathroom on same floor
    SHARED_WING,  // Shared bathroom in wing/section
    NONE          // No bathroom access (rare case)
}
