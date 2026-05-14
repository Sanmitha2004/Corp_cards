package com.corpcards.modules.disputes.service;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.disputes.dto.DisputeDtos;
import com.corpcards.modules.disputes.entity.DisputeCase;
import com.corpcards.modules.disputes.entity.DisputeDocument;
import com.corpcards.modules.disputes.repository.DisputeCaseRepository;
import com.corpcards.modules.disputes.repository.DisputeDocumentRepository;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeCaseRepository caseRepo;
    private final DisputeDocumentRepository docRepo;
    private final CardTransactionRepository txnRepo;

    @Transactional
    public DisputeDtos.DisputeCaseResponse openDispute(DisputeDtos.OpenDisputeRequest req) {
        var txn = txnRepo.findById(req.getTxnId())
                .orElseThrow(() -> new ResourceNotFoundException("CardTransaction", "id", req.getTxnId()));
        DisputeCase dc = DisputeCase.builder()
                .transaction(txn).reasonCode(req.getReasonCode()).description(req.getDescription()).build();
        return toCaseResponse(caseRepo.save(dc));
    }

    @Transactional
    public DisputeDtos.DisputeCaseResponse updateStatus(Long caseId, DisputeDtos.UpdateDisputeStatusRequest req) {
        DisputeCase dc = caseRepo.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("DisputeCase", "id", caseId));
        dc.setStatus(req.getStatus());
        return toCaseResponse(caseRepo.save(dc));
    }

    @Transactional
    public DisputeDtos.DisputeDocumentResponse addDocument(Long caseId, DisputeDtos.AddDocumentRequest req) {
        DisputeCase dc = caseRepo.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("DisputeCase", "id", caseId));
        DisputeDocument doc = DisputeDocument.builder()
                .disputeCase(dc).docType(req.getDocType()).fileUri(req.getFileUri()).build();
        return toDocResponse(docRepo.save(doc));
    }

    @Transactional(readOnly = true)
    public Page<DisputeDtos.DisputeCaseResponse> getOpenCases(Pageable pageable) {
        return caseRepo.findByStatusAndDeletedFalse(DisputeCase.DisputeStatus.OPEN, pageable).map(this::toCaseResponse);
    }

    @Transactional(readOnly = true)
    public Page<DisputeDtos.DisputeCaseResponse> getMyDisputes(Long userId, Pageable pageable) {
        return caseRepo.findByTransaction_CardAccount_HolderUserIdAndDeletedFalse(userId, pageable).map(this::toCaseResponse);
    }

    @Transactional(readOnly = true)
    public List<DisputeDtos.DisputeDocumentResponse> getDocuments(Long caseId) {
        return docRepo.findByDisputeCase_CaseIdAndDeletedFalse(caseId).stream()
                .map(this::toDocResponse).collect(Collectors.toList());
    }

    private DisputeDtos.DisputeCaseResponse toCaseResponse(DisputeCase d) {
        DisputeDtos.DisputeCaseResponse r = new DisputeDtos.DisputeCaseResponse();
        r.setCaseId(d.getCaseId()); r.setTxnId(d.getTransaction().getTxnId());
        r.setReasonCode(d.getReasonCode()); r.setDescription(d.getDescription());
        r.setOpenedDate(d.getOpenedDate().toString()); r.setStatus(d.getStatus().name());
        r.setCreatedAt(d.getCreatedAt() != null ? d.getCreatedAt().toString() : null); return r;
    }

    private DisputeDtos.DisputeDocumentResponse toDocResponse(DisputeDocument d) {
        DisputeDtos.DisputeDocumentResponse r = new DisputeDtos.DisputeDocumentResponse();
        r.setDisputeDocId(d.getDisputeDocId()); r.setCaseId(d.getDisputeCase().getCaseId());
        r.setDocType(d.getDocType().name()); r.setFileUri(d.getFileUri());
        r.setUploadedDate(d.getUploadedDate().toString()); return r;
    }
}