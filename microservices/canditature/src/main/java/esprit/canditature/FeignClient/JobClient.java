package esprit.canditature.FeignClient;

import esprit.canditature.DTO.JobResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "JOB", fallbackFactory = JobClientFallbackFactory.class)
public interface JobClient {

    @GetMapping("/api/jobs/{id}")
    JobResponse findById(@PathVariable("id") Long id);
}