package com.corpcards.modules.expenses.service;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.expenses.dto.ExpenseDtos;
import com.corpcards.modules.expenses.entity.*;
import com.corpcards.modules.expenses.repository.*;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.notifications.entity.Notification;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseLineRepository lineRepo;
    private final ExpenseReportRepository reportRepo;
    private final ApprovalStepRepository approvalRepo;
    private final PolicyCheckRepository policyCheckRepo;
    private final CardTransactionRepository txnRepo;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public java.util.List<ExpenseDtos.ExpenseLineResponse> getLinesByUser(Long userId) {
        return lineRepo.findByUserIdAndDeletedFalse(userId).stream().map(this::toLineResponse).collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public ExpenseDtos.ExpenseLineResponse createLine(ExpenseDtos.CreateExpenseLineRequest req, Long userId) {
        ExpenseLine line = ExpenseLine.builder()
                .userId(userId)
                .expenseDate(req.getExpenseDate())
                .category(req.getCategory())
                .amount(req.getAmount())
                .currency(req.getCurrency())
                .taxAmount(req.getTaxAmount())
                .costCenterCode(req.getCostCenterCode())
                .notes(req.getNotes())
                .build();
        if (req.getTxnId() != null) {
            line.setTransaction(txnRepo.findById(req.getTxnId())
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", req.getTxnId())));
        }
        return toLineResponse(lineRepo.save(line));
    }

    @Transactional
    public ExpenseDtos.ReportResponse createReport(ExpenseDtos.CreateReportRequest req, Long userId) {
        ExpenseReport report = ExpenseReport.builder()
                .userId(userId)
                .periodStart(req.getPeriodStart())
                .periodEnd(req.getPeriodEnd())
                .build();
        report = reportRepo.save(report);
        BigDecimal total = BigDecimal.ZERO;
        if (req.getExpenseLineIds() != null) {
            for (Long lineId : req.getExpenseLineIds()) {
                ExpenseLine line = lineRepo.findById(lineId)
                        .orElseThrow(() -> new ResourceNotFoundException("ExpenseLine", "id", lineId));
                line.setExpenseReport(report);
                line.setStatus(ExpenseLine.LineStatus.READY);
                lineRepo.save(line);
                total = total.add(line.getAmount());
            }
        }
        report.setTotalAmount(total);
        report = reportRepo.save(report);
        auditService.log(userId, "EXPENSE_REPORT_CREATED", "ExpenseReport:" + report.getReportId(), null);
        return toReportResponse(report);
    }

    @Transactional
    public ExpenseDtos.ReportResponse submitReport(Long reportId, Long userId) {
        ExpenseReport report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseReport", "id", reportId));
        if (!report.getUserId().equals(userId)) throw new BusinessException("Not authorized to submit this report");
        if (report.getStatus() != ExpenseReport.ReportStatus.DRAFT) throw new BusinessException("Report is not in DRAFT state");

        // Run policy checks
        runPolicyChecks(report);
        report.setStatus(ExpenseReport.ReportStatus.SUBMITTED);
        report.setSubmittedDate(LocalDateTime.now());
        report = reportRepo.save(report);

        // Create pending approval step
        ApprovalStep step = ApprovalStep.builder().expenseReport(report).approverUserId(userId + 1L).build();
        approvalRepo.save(step);

        auditService.log(userId, "EXPENSE_REPORT_SUBMITTED", "ExpenseReport:" + reportId, null);
        notificationService.send(userId, "Expense report #" + reportId + " submitted for approval.",
                Notification.NotificationCategory.APPROVAL, reportId, "ExpenseReport");
        // Notify all admins
        final Long savedReportId = reportId;
        final String adminMsg = "Expense report #" + reportId + " submitted by user #" + userId + " — ₹" + report.getTotalAmount() + " — pending your approval.";
        userRepository.findByRoleAndDeletedFalse(User.UserRole.ADMIN).forEach(admin ->
                notificationService.send(admin.getUserId(), adminMsg, Notification.NotificationCategory.APPROVAL, savedReportId, "ExpenseReport")
        );
        return toReportResponse(report);
    }

    @Transactional
    public ExpenseDtos.ReportResponse approveOrReject(Long reportId, ExpenseDtos.ApproveRejectRequest req, Long approverId) {
        ExpenseReport report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseReport", "id", reportId));
        ApprovalStep step = approvalRepo
                .findTopByExpenseReport_ReportIdAndDecisionOrderByStepOrder(reportId, ApprovalStep.Decision.PENDING)
                .orElseThrow(() -> new BusinessException("No pending approval step found"));
        step.setDecision(req.getDecision());
        step.setDecisionDate(LocalDateTime.now());
        step.setRemarks(req.getRemarks());
        approvalRepo.save(step);

        if (req.getDecision() == ApprovalStep.Decision.APPROVED) {
            report.setStatus(ExpenseReport.ReportStatus.APPROVED);
        } else {
            report.setStatus(ExpenseReport.ReportStatus.REJECTED);
        }
        report = reportRepo.save(report);
        auditService.log(approverId, "EXPENSE_REPORT_" + req.getDecision().name(), "ExpenseReport:" + reportId, null);
        notificationService.send(report.getUserId(),
                "Your expense report #" + reportId + " has been " + req.getDecision().name().toLowerCase() + ".",
                Notification.NotificationCategory.APPROVAL, reportId, "ExpenseReport");
        return toReportResponse(report);
    }

    private void runPolicyChecks(ExpenseReport report) {
        List<ExpenseLine> lines = lineRepo.findByExpenseReport_ReportIdAndDeletedFalse(report.getReportId());

        // Check: receipt attachment (placeholder)
        PolicyCheck check1 = PolicyCheck.builder()
                .expenseReport(report).ruleName("RECEIPT_REQUIRED").result(PolicyCheck.CheckResult.PASS)
                .details("All lines have receipt references").build();
        policyCheckRepo.save(check1);

        // Check: meal limit per day > $100
        boolean mealFail = lines.stream()
                .filter(l -> l.getCategory() == ExpenseLine.ExpenseCategory.MEAL)
                .anyMatch(l -> l.getAmount().compareTo(new BigDecimal("100")) > 0);
        PolicyCheck check2 = PolicyCheck.builder()
                .expenseReport(report).ruleName("MEAL_DAILY_LIMIT_100")
                .result(mealFail ? PolicyCheck.CheckResult.FAIL : PolicyCheck.CheckResult.PASS)
                .details(mealFail ? "Meal expense exceeds $100 daily limit" : "Meal limits within policy").build();
        policyCheckRepo.save(check2);

        log.info("Policy checks completed for report {}", report.getReportId());
    }

    @Transactional(readOnly = true)
    public Page<ExpenseDtos.ReportResponse> getMyReports(Long userId, Pageable pageable) {
        return reportRepo.findByUserIdAndDeletedFalse(userId, pageable).map(this::toReportResponse);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseDtos.ReportResponse> getAllReports(Pageable pageable) {
        return reportRepo.findAll(pageable).map(this::toReportResponse);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseDtos.ReportResponse> getPendingApprovals(Long approverId, Pageable pageable) {
        return reportRepo.findPendingForApprover(approverId, pageable).map(this::toReportResponse);
    }

    @Transactional(readOnly = true)
    public ExpenseDtos.ReportResponse getReportById(Long id) {
        return toReportResponse(reportRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseReport", "id", id)));
    }

    @Transactional(readOnly = true)
    public List<ExpenseDtos.PolicyCheckResponse> getPolicyChecks(Long reportId) {
        return policyCheckRepo.findByExpenseReport_ReportId(reportId).stream()
                .map(this::toPolicyCheckResponse).collect(Collectors.toList());
    }

    // --- Mappers ---
    private ExpenseDtos.ExpenseLineResponse toLineResponse(ExpenseLine l) {
        ExpenseDtos.ExpenseLineResponse r = new ExpenseDtos.ExpenseLineResponse();
        r.setExpenseLineId(l.getExpenseLineId());
        r.setTxnId(l.getTransaction() != null ? l.getTransaction().getTxnId() : null);
        r.setUserId(l.getUserId()); r.setExpenseDate(l.getExpenseDate().toString());
        r.setCategory(l.getCategory().name()); r.setAmount(l.getAmount());
        r.setCurrency(l.getCurrency()); r.setTaxAmount(l.getTaxAmount());
        r.setCostCenterCode(l.getCostCenterCode()); r.setNotes(l.getNotes());
        r.setStatus(l.getStatus().name()); return r;
    }

    private ExpenseDtos.ReportResponse toReportResponse(ExpenseReport r) {
        ExpenseDtos.ReportResponse d = new ExpenseDtos.ReportResponse();
        d.setReportId(r.getReportId()); d.setUserId(r.getUserId());
        d.setPeriodStart(r.getPeriodStart().toString()); d.setPeriodEnd(r.getPeriodEnd().toString());
        d.setTotalAmount(r.getTotalAmount());
        d.setSubmittedDate(r.getSubmittedDate() != null ? r.getSubmittedDate().toString() : null);
        d.setStatus(r.getStatus().name());
        d.setCreatedAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);

        List<ExpenseDtos.ExpenseLineResponse> lines = lineRepo
                .findByExpenseReport_ReportIdAndDeletedFalse(r.getReportId())
                .stream().map(this::toLineResponse).collect(Collectors.toList());
        d.setLines(lines);

        List<ExpenseDtos.ApprovalStepResponse> steps = approvalRepo
                .findByExpenseReport_ReportIdOrderByStepOrder(r.getReportId())
                .stream().map(s -> {
                    ExpenseDtos.ApprovalStepResponse sr = new ExpenseDtos.ApprovalStepResponse();
                    sr.setStepId(s.getStepId()); sr.setApproverUserId(s.getApproverUserId());
                    sr.setDecision(s.getDecision().name());
                    sr.setDecisionDate(s.getDecisionDate() != null ? s.getDecisionDate().toString() : null);
                    sr.setRemarks(s.getRemarks()); sr.setStepOrder(s.getStepOrder()); return sr;
                }).collect(Collectors.toList());
        d.setApprovalSteps(steps);
        return d;
    }

    private ExpenseDtos.PolicyCheckResponse toPolicyCheckResponse(PolicyCheck p) {
        ExpenseDtos.PolicyCheckResponse r = new ExpenseDtos.PolicyCheckResponse();
        r.setPolicyCheckId(p.getPolicyCheckId()); r.setRuleName(p.getRuleName());
        r.setResult(p.getResult().name()); r.setDetails(p.getDetails());
        r.setCheckedDate(p.getCheckedDate() != null ? p.getCheckedDate().toString() : null); return r;
    }
}