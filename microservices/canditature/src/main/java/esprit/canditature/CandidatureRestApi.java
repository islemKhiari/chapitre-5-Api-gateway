package esprit.canditature;

import esprit.canditature.DTO.Candidate;
import esprit.canditature.DTO.CandidatureRequest;
import esprit.canditature.DTO.CandidatureResponse;
import esprit.canditature.DTO.JobResponse;
import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.FeignClient.JobClient;
import esprit.canditature.entity.Candidature;
import esprit.canditature.service.ICandidatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final ICandidatureService service;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(ICandidatureService service, CandidatClient candidatClient, JobClient jobClient) {
        this.service = service;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }

    @GetMapping("/applications")
    public List<Candidature> findAll(@RequestParam(required = false) Long candidateId,
                                     @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping("/applications")
    public ResponseEntity<Candidature> create(@RequestBody CandidatureRequest request) {
        Candidature created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/applications/{id}")
    public Candidature update(@PathVariable("id") Long id, @RequestBody CandidatureRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}