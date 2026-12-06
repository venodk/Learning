package wise;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.*;
import java.util.function.Supplier;
import static java.util.stream.Collectors.toList;


// You don't need to make any changes for this class
abstract class Request {
    String host;
    abstract Response call(); // This makes request to external server
}

// You don't need to make any changes for this class
class Response {
    int status;
    String body;
}

enum CircuitStatus {
    OPEN,
    CLOSED
}

class CircuitBreakerOpenException extends RuntimeException {
    CircuitBreakerOpenException(String message) {
        super(message);
    }
}

/**
 * Encapsulates the state and transition logic of the circuit breaker for a single host.
 * Thread-safe for concurrent use.
 */
class CircuitBreaker {
    private final AtomicReference<CircuitStatus> status = new AtomicReference<>(CircuitStatus.CLOSED);
    private final AtomicLong openUntil = new AtomicLong(0);
    private final ConcurrentLinkedQueue<Integer> failureTimestamps = new ConcurrentLinkedQueue<>();
    
    private static final int FAILURE_THRESHOLD = 3;
    private static final int FAILURE_WINDOW_MINUTES = 10;
    private static final int OPEN_DURATION_MINUTES = 5;

    /**
     * Executes the given operation within the context of the circuit breaker.
     * This decorator pattern ensures all outcomes are correctly recorded.
     */
    public <T> T execute(int currentTime, Supplier<T> operation) {
        if (isCircuitOpen(currentTime)) {
            // In a real framework like Resilience4j, this would throw a CallNotPermittedException
            throw new CircuitBreakerOpenException("Circuit breaker is open");
        }

        try {
            return operation.get();
        } catch (Exception e) {
            recordFailure(currentTime);
            throw e;
        }
    }

    private boolean isCircuitOpen(int currentTime) {
        if (status.get() == CircuitStatus.OPEN) {
            if (currentTime >= openUntil.get()) {
                // Cool-down period elapsed, attempt to transition back to CLOSED
                if (status.compareAndSet(CircuitStatus.OPEN, CircuitStatus.CLOSED)) {
                    failureTimestamps.clear(); // Reset failure history
                    return false; // CORRECTED: Circuit is now CLOSED, so it is NOT open.
                }
            }
        }
        return status.get() == CircuitStatus.OPEN;
    }

    private void recordFailure(int currentTime) {
        failureTimestamps.add(currentTime);

        // Clean up old timestamps efficiently since they are added in monotonically increasing order.
        int windowStart = currentTime - FAILURE_WINDOW_MINUTES;
        // failureTimestamps.removeIf( timeStamp -> timeStamp <= windowStart);
        Integer oldestFailure;
        while ((oldestFailure = failureTimestamps.peek()) != null && oldestFailure <= windowStart) {
            failureTimestamps.poll();
        }

        // If threshold reached and currently closed, trip the circuit
        if (status.get() == CircuitStatus.CLOSED && failureTimestamps.size() >= FAILURE_THRESHOLD) {
            if (status.compareAndSet(CircuitStatus.CLOSED, CircuitStatus.OPEN)) {
                openUntil.set(currentTime + OPEN_DURATION_MINUTES);
            }
        }
    }
}


/*
 * This class will be used multiple times to make API requests to different services.
 * Example :
 *  Request requestToServiceB = buildRequest("service-b.com");
 *  Response responseFromServiceB = webClient.execute(requestToServiceB);
 *
 *  Request requestToServiceC = buildRequest("service-c.com");
 *  Response responseFromServiceC = webClient.execute(requestToServiceC);
 */
class WebClient {

    private final ConcurrentHashMap<String, CircuitBreaker> circuitBreakers = new ConcurrentHashMap<>();

    private int getCurrentTimeInMinutes() {
        return Clock.getCurrentTimeInMinutes();
    }

    public Response execute(Request request) throws Exception {
        int currentTime = getCurrentTimeInMinutes();
        String host = request.host;
        
        CircuitBreaker circuitBreaker = circuitBreakers.computeIfAbsent(host, k -> new CircuitBreaker());

        // Delegate the execution to the CircuitBreaker.
        // The WebClient determines what constitutes a failure (any non-200 status)
        // and throws an exception to signal the failure to the generic CircuitBreaker.
        return circuitBreaker.execute(
                currentTime,
                () -> {
                   Response response = request.call();
                   // Modified for test harness compatibility: any non-200 is treated as a failure.
                   if (response.status != 200) {
                       throw new RuntimeException("Server error");
                   }
                   return response;
                }
        );
    }
}


//-----------------------------------------------------------------------------------
// ***************************** CODE AUTOMATION FOR TESTS **************************
//-----------------------------------------------------------------------------------

// These are for test automations, You don't need to worry about these classes below

class Clock {
    private static int currentTimeInMinutes = 0;

    protected static int getCurrentTimeInMinutes() {
        return currentTimeInMinutes;
    }

    protected static void setCurrentTime(int mins) {
        currentTimeInMinutes = mins;
    }
}

class Tests {

    public static void main(String[] args) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(System.getenv("OUTPUT_PATH")));

        int requestsCount = Integer.parseInt(bufferedReader.readLine().trim());

        List<String> requests = IntStream.range(0, requestsCount).mapToObj(i -> {
            try {
                return bufferedReader.readLine();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }).collect(toList());

        List<String> results = handleRequests(requests);
        for (String status: results) {
            bufferedWriter.write(status);
            bufferedWriter.newLine();
        }

        bufferedReader.close();
        bufferedWriter.close();
    }

    private static List<String> handleRequests(List<String> requests) {
        WebClient circuitBreaker = new WebClient();
        List<String> responseStatuses = new ArrayList<>();
        for (String request : requests) {
            String[] requestParts = request.split(",");
            var requestTime = Integer.parseInt(requestParts[0].trim());
            Clock.setCurrentTime(requestTime);
            var requestAPIHost = requestParts[1].trim();
            var responseStatus = requestParts[2].trim();
            var mockRequest = new MockRequest(requestAPIHost, Integer.parseInt(responseStatus));
            try {
                var response = circuitBreaker.execute(mockRequest);
                responseStatuses.add(String.valueOf(response.status));
            } catch (Exception ex) {
                // Candidate can throw an exception or return 429 when web-client blocks the request
                responseStatuses.add("429");
            }
        }
        return responseStatuses;
    }

    // Mocked Request class to handle mocked responses
    static class MockResponse extends Response {
        public MockResponse(int status, String content) {
            super.status = status;
            super.body = content;
        }
    }


    // Mocked Request class to handle request and response codes via test-cases
    static class MockRequest extends Request {
        int mockResponseCode;
        public MockRequest(String host, int mockResponseCode) {
            super.host = host;
            this.mockResponseCode = mockResponseCode;
        }

        public Response call() {
            try {
                return new MockResponse(this.mockResponseCode, null);
            } catch(Exception e) {
                return null;
            }
        }
    }
}