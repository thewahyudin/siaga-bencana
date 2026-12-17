package com.siagabencana.dispatch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {
    private Long id;
    private String teamName;
    private String city;
    private String address;
    private double latitude;
    private double longitude;
    private String phoneNumber;
    private TeamAvailability availability;
}
