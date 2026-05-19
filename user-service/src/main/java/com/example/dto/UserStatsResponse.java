package com.example.dto;

public record UserStatsResponse(
    long totalUsers,
    long activeUsers,
    long inactiveUsers,
    long suspendedUsers,
    long deletedUsers
) {
}
