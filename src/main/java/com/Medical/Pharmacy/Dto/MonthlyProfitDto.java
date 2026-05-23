package com.Medical.Pharmacy.Dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlyProfitDto {
    private int year;
    private int month;
    private double profit;
}
