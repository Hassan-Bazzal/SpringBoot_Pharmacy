package com.Medical.Pharmacy.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlyCountDto {
    private int year;
    private int month;
    private long count;
}
