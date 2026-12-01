package app.exception;

/**
 * Dilempar ketika nominal, jumlah unit, atau data angka lain tidak valid.
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
