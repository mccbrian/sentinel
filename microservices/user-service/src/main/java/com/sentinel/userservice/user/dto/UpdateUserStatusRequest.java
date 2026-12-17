package com.sentinel.userservice.user.dto;

import com.sentinel.userservice.user.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserStatus status){}