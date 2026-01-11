package com.ngovantai.example909.dto;

import com.ngovantai.example909.entity.CoffeeTable;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoffeeTableDto {
    private Long id;
    private Integer number;
    private Integer capacity;
    private CoffeeTable.TableStatus status;
}
