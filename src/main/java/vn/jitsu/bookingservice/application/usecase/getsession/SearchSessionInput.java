package vn.jitsu.bookingservice.application.usecase.getsession;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SearchSessionInput {
    private String name;
    private String regionCode;
    private LocalDate startDate;
    private LocalDate endDate;

    private Integer page;
    private Integer size;
}
