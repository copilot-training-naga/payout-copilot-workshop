package com.payout.workshop.payout.ledger;

import com.payout.workshop.payout.fx.ConversionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * LAB TASK (Tier 1): apply a COMPLETED payout to the recipient's balance.
 *
 * Requirements:
 *  - Look up the account by accountId; fail loudly (no silent no-op) if missing.
 *  - Convert `amount`/`payoutCurrency` into the account's own currency using
 *    ConversionService when they differ.
 *  - Persist the updated balance. Rely on AccountBalance's @Version field for
 *    optimistic locking - do not add your own manual locking here.
 */
@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final ConversionService conversionService;

    public LedgerService(AccountRepository accountRepository, ConversionService conversionService) {
        this.accountRepository = accountRepository;
        this.conversionService = conversionService;
    }

    @Transactional
    public void creditAccount(String accountId, BigDecimal amount, String payoutCurrency) {
        AccountBalance account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
        BigDecimal creditedAmount = payoutCurrency.equals(account.getCurrency())
                ? amount
                : conversionService.convert(amount, payoutCurrency, account.getCurrency());
        account.credit(creditedAmount);
        accountRepository.save(account);
    }
}
