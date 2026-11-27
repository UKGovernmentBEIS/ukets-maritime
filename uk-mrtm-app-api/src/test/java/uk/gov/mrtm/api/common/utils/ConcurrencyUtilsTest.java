package uk.gov.mrtm.api.common.utils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.Test;

import uk.gov.netz.api.common.exception.BusinessException;
import uk.gov.netz.api.common.exception.ErrorCode;

class ConcurrencyUtilsTest {

    @Test
    void completeCompletableFutures_skipsNullAndDone() {
        assertDoesNotThrow(() -> ConcurrencyUtils.completeCompletableFutures(
            null, CompletableFuture.completedFuture("done")));
    }

    @Test
    void completeCompletableFutures_waitsForSuccessfulFuture() {
        CompletableFuture<?> future = new CompletableFuture<>() {
            @Override
            public boolean isDone() {
                return false;
            }

            @Override
            public Object get() {
                return "ok";
            }
        };
        assertDoesNotThrow(() -> ConcurrencyUtils.completeCompletableFutures(future));
    }

    @Test
    void completeCompletableFutures_rethrowsBusinessExceptionCause() {
        BusinessException cause = new BusinessException(ErrorCode.INTERNAL_SERVER);
        CompletableFuture<?> future = pendingFutureThrowing(new ExecutionException(cause));

        assertThatThrownBy(() -> ConcurrencyUtils.completeCompletableFutures(future))
            .isSameAs(cause);
    }

    @Test
    void completeCompletableFutures_wrapsNonBusinessExecutionException() {
        CompletableFuture<?> future = pendingFutureThrowing(
            new ExecutionException(new IllegalStateException("boom")));

        assertThatThrownBy(() -> ConcurrencyUtils.completeCompletableFutures(future))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(ErrorCode.INTERNAL_SERVER);
    }

    @Test
    void completeCompletableFutures_wrapsInterruptedException() {
        CompletableFuture<?> future = new CompletableFuture<>() {
            @Override
            public boolean isDone() {
                return false;
            }

            @Override
            public Object get() throws InterruptedException {
                throw new InterruptedException("interrupted");
            }
        };

        assertThatThrownBy(() -> ConcurrencyUtils.completeCompletableFutures(future))
            .isInstanceOf(BusinessException.class);
        Thread.interrupted();
    }

    private static CompletableFuture<?> pendingFutureThrowing(ExecutionException exception) {
        return new CompletableFuture<>() {
            @Override
            public boolean isDone() {
                return false;
            }

            @Override
            public Object get() throws ExecutionException {
                throw exception;
            }
        };
    }
}
