package org.petcare.petcare.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.petcare.petcare.Enums.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentUpdateRequest {
    private AppointmentStatus status;
    private LocalDate date;
}
