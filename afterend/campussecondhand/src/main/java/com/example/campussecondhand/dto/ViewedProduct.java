package com.example.campussecondhand.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ViewedProduct(Long id, String title, BigDecimal price, String images, LocalDateTime viewedAt) {}
