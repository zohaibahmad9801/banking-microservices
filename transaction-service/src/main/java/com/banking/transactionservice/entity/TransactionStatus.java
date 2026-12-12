package com.banking.transactionservice.entity;

/*
* Transaction Life cycle
* PENDING -> PROCESSING -> COMPLETED(clean transaction)
*         ->PENDING_VERIFICATION(suspicion detected)
*          -> if user clarify than COMPLETED(verified)
*           -> if not verified than FLAGGED(SAGA REFUND)
*            -> If transaction failed (FAILED) also FLAGGED
*
*
* */
public enum TransactionStatus {

PENDING,
PROCESSING,
PENDING_VERIFICATION,
COMPLETED,
FAILED,
FLAGGED

}
