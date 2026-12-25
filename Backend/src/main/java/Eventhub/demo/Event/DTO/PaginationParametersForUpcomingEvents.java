package Eventhub.demo.Event.DTO;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.RequestParam;

@Getter
@Setter
public class PaginationParametersForUpcomingEvents {
    @Min(value = 0, message = "Page size must be equal to or greater than 0")
    int size = 10;
    @Min(value = 0, message = "Page number must be equal to or greater than 0")
    int page = 0;
}
