package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple matrix calculator.
 */
public class MultiThreadedSumMatrix implements SumMatrix {
    private final int threads;

    /**
     * New MultiThreadedSumMatrix calculator.
     * 
     * @param threads numebr of threads to execute calcultation
     */
    public MultiThreadedSumMatrix(final int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("threads count should be > 0");
        }
        this.threads = threads;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double sum(final double[][] matrix) {
        final int size = matrix.length % threads + matrix.length / threads;
        final List<Worker> workers = new ArrayList<>(threads);
        for (int index = 0; index < matrix.length; index += size) {
            workers.add(new Worker(matrix, index, Math.min(index + size, matrix.length)));
        }
        for (final Worker worker: workers) {
            worker.start();
        }
        double sum = 0;
        for (final var worker : workers) {
            try {
                worker.join();
                sum += worker.getSum();
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
        return sum;
    }

    private final class Worker implements Runnable {
        private final double[][] matrix;
        private final int start;
        private final int end;
        private final Thread thread;

        private double sum;

        /**
         * Summer worker.
         * 
         * @param matrix matrix with elements to sum
         * @param start start matrix index
         * @param end end matrix index
         */
        private Worker(final double[][] matrix, final int start, final int end) {
            this.matrix = matrix;
            this.start = start;
            this.end = end;
            this.thread = new Thread(this);
        }

        @Override
        public synchronized void run() {
            IO.println("processing rows in range [" + this.start + "," + this.end + ")");
            for (int index = start; index < this.end; index++) {
                for (final var value : this.matrix[index]) {
                    this.sum += value;
                }
            }
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        /**
         * Get current thread result.
         * 
         * @return the sum result.
         */
        synchronized double getSum() {
            return sum;
        }
    }
}
