package esprit.canditature.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JobResponse(Long id, String name, String description,
                          Boolean available, LocalDate date,
                          CategoryResponse category) {}