package rs.raf.pds.faulttolerance.core;

import java.util.concurrent.TimeUnit;

/**
 * Retry policy sa exponential backoff
 * Koristi se za retry-je na gRPC greške
 */
public class RetryPolicy {
    
    private final int maxRetries;
    private final long initialDelayMs;
    private final long maxDelayMs;
    private final double backoffMultiplier;
    private final long timeoutMs;
    
    // Default vrednosti
    public static final RetryPolicy DEFAULT = new RetryPolicy(3, 100, 5000, 2.0, 5000);
    
    public RetryPolicy(int maxRetries, long initialDelayMs, long maxDelayMs, 
                      double backoffMultiplier, long timeoutMs) {
        this.maxRetries = maxRetries;
        this.initialDelayMs = initialDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.backoffMultiplier = backoffMultiplier;
        this.timeoutMs = timeoutMs;
    }
    
    /**
     * Izvršava operaciju sa retry logikom
     * @param operation Operacija za izvršavanje
     * @param description Opis operacije (za logging)
     * @return Rezultat operacije
     * @throws Exception Ako sve retry-je padnu
     */
    public <T> T executeWithRetry(RetryableOperation<T> operation, String description) throws Exception {
        long startTime = System.currentTimeMillis();
        Exception lastException = null;
        
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                // Proveri timeout
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed > timeoutMs) {
                    throw new TimeoutException("Timeout nakon " + elapsed + "ms pri " + description);
                }
                
                return operation.execute();
                
            } catch (Exception e) {
                lastException = e;
                
                if (attempt < maxRetries) {
                    long delay = calculateBackoffDelay(attempt);
                    System.out.println("Pokušaj " + (attempt + 1) + " neuspešan, pokušavam za " + 
                                     delay + "ms: " + e.getMessage());
                    Thread.sleep(delay);
                } else {
                    System.err.println("Sve retry-je neuspešne za " + description);
                }
            }
        }
        
        throw new Exception("Operacija " + description + " je neuspešna nakon " + 
                          maxRetries + " pokušaja", lastException);
    }
    
    /**
     * Izračunava exponential backoff delay
     */
    private long calculateBackoffDelay(int attemptNumber) {
        long delay = (long) (initialDelayMs * Math.pow(backoffMultiplier, attemptNumber));
        return Math.min(delay, maxDelayMs);
    }
    
    /**
     * Interfejs za retry-janu operaciju
     */
    @FunctionalInterface
    public interface RetryableOperation<T> {
        T execute() throws Exception;
    }
    
    /**
     * Custom timeout exception
     */
    public static class TimeoutException extends Exception {
        public TimeoutException(String message) {
            super(message);
        }
    }
    
    // Getters
    public int getMaxRetries() {
        return maxRetries;
    }
    
    public long getInitialDelayMs() {
        return initialDelayMs;
    }
    
    public long getMaxDelayMs() {
        return maxDelayMs;
    }
    
    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }
    
    public long getTimeoutMs() {
        return timeoutMs;
    }
}
