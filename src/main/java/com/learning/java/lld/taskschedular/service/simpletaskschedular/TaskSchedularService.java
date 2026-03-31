package com.learning.java.lld.taskschedular.service.simpletaskschedular;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.PriorityBlockingQueue;

interface ExecutionContext {
    public void execute() throws InterruptedException;
}
class RunExecutionContext implements ExecutionContext {
    public void execute() throws InterruptedException {
        System.out.println("Thread getting executed: " +  Thread.currentThread().getName());
        Thread.sleep(1000);
    }
}

abstract class ScheduledTask implements ExecutionContext {

    public final ExecutionContext context;
    ScheduledTask(ExecutionContext context) {
        this.context =context;
    }
    public void execute() throws InterruptedException {
        context.execute();;
    }

    abstract boolean isRecurring();
    abstract Long getNextExecutionTime();
    abstract Optional<ScheduledTask> nextScheduleTask();
}

class OneTimeTask extends ScheduledTask {

    private final Long executionTime;

    OneTimeTask(ExecutionContext context, Long time) {
        super(context);
       this.executionTime  = time;
    }
    @Override
    boolean isRecurring() {
        return false;
    }

    @Override
    Long getNextExecutionTime() {
        return executionTime;
    }

    @Override
    Optional<ScheduledTask> nextScheduleTask() {
        return Optional.empty();
    }
}

class RecurringTask extends ScheduledTask {

    private final Long executionTime;
    private final long interval;

    RecurringTask(ExecutionContext context, Long time, Long interval) {
        super(context);
        this.executionTime  = time;
        this.interval = interval;
    }
    @Override
    boolean isRecurring() {
        return true;
    }

    @Override
    Long getNextExecutionTime() {
        return executionTime;
    }

    @Override
    Optional<ScheduledTask> nextScheduleTask() {
        return Optional.of(new RecurringTask(context, executionTime + interval, interval));
    }

}

interface TaskStore<T extends ScheduledTask> {
    T peek();
    T poll();
    void add(T task);
    T take() throws InterruptedException;
    boolean remove(T task);
    boolean isEmpty();
}

class PriorityBlockingQueueTaskStore implements TaskStore<ScheduledTask> {

    private final PriorityBlockingQueue<ScheduledTask> priorityBlockingQueue;
    private final Set<ScheduledTask> scheduledTaskSet;

    PriorityBlockingQueueTaskStore(Comparator<ScheduledTask> comparator, Integer queueSize) {
        this.priorityBlockingQueue = new PriorityBlockingQueue<>(queueSize, comparator);
        this.scheduledTaskSet = new HashSet<>();
    }

    @Override
    public ScheduledTask peek() {
        return priorityBlockingQueue.peek();
    }
    @Override
    public ScheduledTask take() throws InterruptedException {
        return priorityBlockingQueue.take();
    }

    @Override
    public ScheduledTask poll() {
        return priorityBlockingQueue.poll();
    }

    @Override
    public void add(ScheduledTask task) {
        priorityBlockingQueue.offer(task);
    }

    @Override
    public boolean remove(ScheduledTask task) {
        if(this.priorityBlockingQueue.contains(task)) {
            this.priorityBlockingQueue.remove(task);
            return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return priorityBlockingQueue.isEmpty();
    }
}

/**
 * This is basically task runner which is a single thread which picks task from the queue and run continuously
 *
 */
class TaskRunner implements Runnable {

    private final TaskStore<ScheduledTask> store;
    private boolean running;
    TaskRunner(TaskStore<ScheduledTask> scheduledTaskTaskStore) {
        this.store = scheduledTaskTaskStore;
        this.running = true;
    }

    @Override
    public void run() {

        while(running && ! Thread.currentThread().isInterrupted()) {
            try {
                ScheduledTask task = store.take();
                long delay = task.getNextExecutionTime() - Instant.now().toEpochMilli();
                if(delay > 0) {
                    store.add(task);
                    synchronized (this) {
                        wait(delay);
                    }
                } else {
                    task.execute();
                    if(task.isRecurring()) {
                        store.add(task.nextScheduleTask().get());
                    }
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void stop() {
        this.running = false;
        synchronized (this) {
            notify(); // Notify the thread to wake up and stop
        }
    }
}

class ExecutorConfig {
    private int numThreads;
    public ExecutorConfig(int numThreads) {
        this.numThreads = numThreads;
    }

    public int getNumThreads() {
        return numThreads;
    }
}

class TaskSchedular {
    private final List<Thread> threadList;
    private final List<TaskRunner> taskRunners;
    private final TaskStore<ScheduledTask> taskStore;

    TaskSchedular(ExecutorConfig config, TaskStore<ScheduledTask> taskTaskStore) {
        this.threadList = new ArrayList<>();
        this.taskRunners = new ArrayList<>();
        this.taskStore = taskTaskStore;

        for(int i=0;i<config.getNumThreads();i++) {
            TaskRunner runner = new TaskRunner(this.taskStore);
            Thread  thread = new Thread(runner);
            threadList.add(thread);
            taskRunners.add(runner);
        }
    }

    public void start() {
        threadList.forEach(thread -> thread.start());
    }
    public void stop() {
        taskRunners.forEach(taskRunner -> taskRunner.stop());
        threadList.forEach(thread -> {
            thread.interrupt();
            try {
                thread.join();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
    }
}

public class TaskSchedularService {

    public static void main(String[] args) {
        ExecutionContext executionContext = new RunExecutionContext();
        TaskStore<ScheduledTask> taskStore = new PriorityBlockingQueueTaskStore(Comparator.comparing(ScheduledTask::getNextExecutionTime), 10);
        taskStore.add(new RecurringTask(executionContext,Instant.now().toEpochMilli() + 5000, Long.valueOf(2000)));
        taskStore.add(new RecurringTask(executionContext,Instant.now().toEpochMilli() + 15000, Long.valueOf(2000)));
        taskStore.add(new RecurringTask(executionContext,Instant.now().toEpochMilli() + 500, Long.valueOf(2000)));
        taskStore.add(new OneTimeTask(executionContext,Instant.now().toEpochMilli() + 500));
        taskStore.add(new OneTimeTask(executionContext,Instant.now().toEpochMilli() + 1500));
        ExecutorConfig executorConfig = new ExecutorConfig(5);
        TaskSchedular taskSchedular = new TaskSchedular(executorConfig, taskStore);
        taskSchedular.start();;

    }
}
