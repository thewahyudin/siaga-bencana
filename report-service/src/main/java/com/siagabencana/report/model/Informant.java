package com.siagabencana.report.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Informant {
    private Long id;
    private String name;
    private String phoneNumber;
}
