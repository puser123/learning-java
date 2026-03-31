package com.learning.java.lld.taskschedular.service;

import java.util.HashSet;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

//
//class ThreadPoolExecutor extends AbstractExecutorService {
//    // ctl tracks both the number of workers and the pool state
//    private final AtomicInteger ctl = new AtomicInteger(ctlOf(RUNNING, 0));
//    private static final int COUNT_BITS = Integer.SIZE - 3;
//    private static final int CAPACITY   = (1 << COUNT_BITS) - 1;
//
//    // Run state constants
//    private static final int RUNNING    = -1 << COUNT_BITS;
//    private static final int SHUTDOWN   =  0 << COUNT_BITS;
//    private static final int STOP       =  1 << COUNT_BITS;
//    private static final int TIDYING    =  2 << COUNT_BITS;
//    private static final int TERMINATED =  3 << COUNT_BITS;
//
//    // Methods to get the worker count and run state
//    private static int runStateOf(int c)     { return c & ~CAPACITY; }
//    private static int workerCountOf(int c)  { return c & CAPACITY; }
//    private static int ctlOf(int rs, int wc) { return rs | wc; }
//
//    // Lock for worker set management
//    private final ReentrantLock mainLock = new ReentrantLock();
//    private final HashSet<Worker> workers = new HashSet<>();
//
//    // Queue for tasks
//    private final BlockingQueue<Runnable> workQueue;
//
//    // Constructor
//    public ThreadPoolExecutor(int corePoolSize, int maximumPoolSize,
//                              long keepAliveTime, TimeUnit unit,
//                              BlockingQueue<Runnable> workQueue) {
//        this.workQueue = workQueue;
//        // Initialization of other fields omitted for brevity
//    }
//
//    // Method to execute a new task
//    public void execute(Runnable command) {
//        if (command == null) throw new NullPointerException();
//        int c = ctl.get();
//        if (workerCountOf(c) < CAPACITY) {
//            // Try to add a new worker to handle the task
//            if (addWorker(command, true)) {
//                return;
//            }
//            c = ctl.get(); // Re-read ctl
//        }
//
//        // If task can't be handled immediately, add to queue
//        if (isRunning(c) && workQueue.offer(command)) {
//            int recheck = ctl.get();
//            if (!isRunning(recheck) && remove(command)) {
//                reject(command);
//            }
//        } else if (!addWorker(command, false)) {
//            reject(command);
//        }
//    }
//
//    // Checks if the thread pool is running
//    private boolean isRunning(int c) {
//        return runStateOf(c) == RUNNING;
//    }
//
//    // Method to add a new worker thread
//    private boolean addWorker(Runnable firstTask, boolean core) {
//        retry:
//        for (;;) {
//            int c = ctl.get();
//            int rs = runStateOf(c);
//
//            // Check if the pool is shutting down or stopped
//            if (rs >= SHUTDOWN && !(rs == SHUTDOWN && firstTask == null && !workQueue.isEmpty())) {
//                return false;
//            }
//
//            for (;;) {
//                int wc = workerCountOf(c);
//                if (wc >= CAPACITY || wc >= (core ? corePoolSize : maximumPoolSize)) {
//                    return false;
//                }
//                if (compareAndIncrementWorkerCount(c)) {
//                    break retry;
//                }
//                c = ctl.get();  // Re-read ctl
//                if (runStateOf(c) != rs) {
//                    continue retry;
//                }
//            }
//        }


//
//        boolean workerStarted = false;
//        boolean workerAdded = false;
//        Worker w = null;
//        try {
//            w = new Worker(firstTask);
//            final Thread t = w.thread;
//            if (t != null) {
//                final ReentrantLock mainLock = this.mainLock;
//                mainLock.lock();
//                try {
//                    int rs = runStateOf(ctl.get());
//                    if (rs < SHUTDOWN || (rs == SHUTDOWN && firstTask == null)) {
//                        if (t.isAlive()) {
//                            throw new IllegalThreadStateException();
//                        }
//                        workers.add(w);
//                        workerAdded = true;
//                    }
//                } finally {
//                    mainLock.unlock();
//                }
//                if (workerAdded) {
//                    t.start();
//                    workerStarted = true;
//                }
//            }
//        } finally {
//            if (!workerStarted) {
//                addWorkerFailed(w);
//            }
//        }
//        return workerStarted;
//    }
//
//    // Method to decrement the worker count
//    private void decrementWorkerCount() {
//        ctl.addAndGet(-1);
//    }
//
//    // Method called when a worker exits
//    private void processWorkerExit(Worker w, boolean completedAbruptly) {
//        if (completedAbruptly) {
//            decrementWorkerCount();
//        }
//
//        final ReentrantLock mainLock = this.mainLock;
//        mainLock.lock();
//        try {
//            workers.remove(w);
//        } finally {
//            mainLock.unlock();
//        }
//
//        tryTerminate();
//
//        int c = ctl.get();
//        if (isRunning(c) || (runStateOf(c) == SHUTDOWN && !workQueue.isEmpty())) {
//            addWorker(null, false);
//        }
//    }
//
//    // Handling worker addition failure
//    private void addWorkerFailed(Worker w) {
//        final ReentrantLock mainLock = this.mainLock;
//        mainLock.lock();
//        try {
//            if (w != null) {
//                workers.remove(w);
//            }
//            decrementWorkerCount();
//            tryTerminate();
//        } finally {
//            mainLock.unlock();
//        }
//    }
//
//    // Placeholder for termination process
//    private void tryTerminate() {
//        // Termination logic omitted for brevity
//    }
//
//    // Method to increment the worker count atomically
//    private boolean compareAndIncrementWorkerCount(int expect) {
//        return ctl.compareAndSet(expect, expect + 1);
//    }
//
//    // Worker class
//    private final class Worker implements Runnable {
//        final Thread thread;
//        Runnable firstTask;
//
//        Worker(Runnable firstTask) {
//            this.firstTask = firstTask;
//            this.thread = new Thread(this);
//        }
//
//        @Override
//        public void run() {
//            runWorker(this);
//        }
//    }
//
//    // Run the given worker
//    private void runWorker(Worker w) {
//        Runnable task = w.firstTask;
//        w.firstTask = null;
//        boolean completedAbruptly = true;
//        try {
//            while (task != null || (task = getTask()) != null) {
//                task.run();
//                task = null;
//            }
//            completedAbruptly = false;
//        } finally {
//            processWorkerExit(w, completedAbruptly);
//        }
//    }
//
//    // Method to get a new task from the queue
//    private Runnable getTask() {
//        try {
//            return workQueue.take();
//        } catch (InterruptedException retry) {
//            return null;
//        }
//    }
//
//    // Method to reject a task
//    private void reject(Runnable command) {
//        // Rejection policy logic omitted for brevity
//    }
//}
public class JavaThreadPoolExecutor {
}
