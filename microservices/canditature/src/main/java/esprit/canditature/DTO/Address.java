package esprit.canditature.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Address(Long id, String street, String houseNumber,
                      String zipCode, Long candidateId) {}