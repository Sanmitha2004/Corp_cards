package com.corpcards.modules.compliance.service;

import com.corpcards.modules.compliance.entity.PolicyRule;
import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
import com.corpcards.modules.notifications.entity.Notification;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.transactions.entity.CardTransaction;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolicyCheckService {

    private final PolicyRuleRepository policyRuleRepo;
    private final BreachService breachService;
    private final NotificationService notificationService;
    private final UserRepository userRepo;
    private final CardTransactionRepository txnRepo;

    // Called after every new transaction
    @Transactional
    public void checkTransaction(CardTransaction txn) {
        try {
            Long programId = txn.getCardAccount().getProgram().getProgramId();
            if (programId == null) return;
            List<PolicyRule> rules = policyRuleRepo
                    .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
            for (PolicyRule rule : rules) {
                if (evaluateRule(rule.getRuleExpression(), txn)) {
                    if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
                        String notes = buildNotes(txn, rule);
                        breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
                        notifyBreach(txn, rule, notes);
                        log.info("Breach created: txn={}, rule={}, sev={}", txn.getTxnId(), rule.getRuleName(), rule.getSeverity());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Policy check failed txn {}: {}", txn.getTxnId(), e.getMessage(), e);
        }
    }

    // Scan ALL existing transactions — called from admin Breaches page
    @Transactional
    public int scanAllTransactions() {
        List<CardTransaction> allTxns = txnRepo.findAll();
        int count = 0;
        for (CardTransaction txn : allTxns) {
            try {
                Long programId = txn.getCardAccount().getProgram().getProgramId();
                if (programId == null) continue;
                List<PolicyRule> rules = policyRuleRepo
                        .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
                for (PolicyRule rule : rules) {
                    if (evaluateRule(rule.getRuleExpression(), txn)) {
                        if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
                            String notes = buildNotes(txn, rule);
                            breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
                            notifyBreach(txn, rule, notes);
                            count++;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Scan failed txn {}: {}", txn.getTxnId(), e.getMessage());
            }
        }
        log.info("Scan complete: {} breaches created", count);
        return count;
    }

    private String buildNotes(CardTransaction txn, PolicyRule rule) {
        return String.format("Transaction #%d (₹%s at %s) violated rule '%s'",
                txn.getTxnId(), txn.getAmount().toPlainString(),
                txn.getMerchantName(), rule.getRuleName());
    }

    private boolean evaluateRule(String expression, CardTransaction txn) {
        try {
            expression = expression.trim();
            BigDecimal amount = txn.getAmount();
            if (expression.contains("amount")) {
                String[] parts = expression.split("\\s+");
                if (parts.length >= 3) {
                    String op = parts[1];
                    BigDecimal val = new BigDecimal(parts[2]);
                    switch (op) {
                        case ">":  return amount.compareTo(val) > 0;
                        case ">=": return amount.compareTo(val) >= 0;
                        case "<":  return amount.compareTo(val) < 0;
                        case "<=": return amount.compareTo(val) <= 0;
                        case "==": return amount.compareTo(val) == 0;
                        case "!=": return amount.compareTo(val) != 0;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Rule eval failed '{}': {}", expression, e.getMessage());
        }
        return false;
    }

    private void notifyBreach(CardTransaction txn, PolicyRule rule, String notes) {
        String msg = "⚠️ Policy Breach: " + notes + " [" + rule.getSeverity().name() + "]";

        // Always notify card holder (employee)
        notificationService.send(txn.getCardAccount().getHolderUserId(), msg,
                Notification.NotificationCategory.POLICY, txn.getTxnId(), "TRANSACTION");

        // Always notify Admin
        notifyByRole(User.UserRole.ADMIN, msg, txn.getTxnId());

        // INFO → no extra notification
        // FLAG → notify Manager
        if (rule.getSeverity() == PolicyRule.RuleSeverity.FLAG ||
                rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
            notifyByRole(User.UserRole.MANAGER, msg, txn.getTxnId());
        }
        // BLOCK → notify Compliance
        if (rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
            notifyByRole(User.UserRole.COMPLIANCE, msg, txn.getTxnId());
        }
    }

    private void notifyByRole(User.UserRole role, String msg, Long txnId) {
        try {
            List<User> users = userRepo.findByRoleAndDeletedFalse(role);
            for (User u : users) {
                notificationService.send(u.getUserId(), msg,
                        Notification.NotificationCategory.POLICY, txnId, "TRANSACTION");
            }
        } catch (Exception e) {
            log.warn("Notify {} failed: {}", role, e.getMessage());
        }
    }
}