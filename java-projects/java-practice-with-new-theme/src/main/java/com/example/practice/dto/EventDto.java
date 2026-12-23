package com.example.practice.dto;

import java.io.Serializable;
import java.util.Date;

public record EventDto(String name, Date date, int totalSeats) implements Serializable {
}
