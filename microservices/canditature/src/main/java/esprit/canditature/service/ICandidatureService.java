package esprit.canditature.service;

import esprit.canditature.DTO.CandidatureRequest;
import esprit.canditature.DTO.CandidatureResponse;
import esprit.canditature.entity.Candidature;
import java.util.List;

public interface ICandidatureService {
    List<Candidature> findAll(Long candidateId, Long jobId);
    CandidatureResponse findById(Long id);
    Candidature create(CandidatureRequest request);
    Candidature update(Long id, CandidatureRequest request);
    void delete(Long id);
}