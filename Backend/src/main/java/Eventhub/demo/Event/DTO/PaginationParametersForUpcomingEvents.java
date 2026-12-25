package Eventhub.demo.Event.DTO;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationParametersForUpcomingEvents {
    @Min(value = 1, message = "Page size must be equal to or greater than 0")
    int size = 10;
    @Min(value = 0, message = "Page number must be equal to or greater than 0")
    int page = 0;
}
