package esprit.canditature.FeignClient;

import esprit.canditature.DTO.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CANDIDAT")
public interface CandidatClient {

    @GetMapping("/api/candidates/{id}")
    Candidate findById(@PathVariable("id") Long id);
}