package app.exception;

/**
 * Dilempar ketika saldo kas tidak mencukupi untuk sebuah transaksi.
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
