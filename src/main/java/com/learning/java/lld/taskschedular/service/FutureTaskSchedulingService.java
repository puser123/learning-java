package com.learning.java.lld.taskschedular.service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;

class Task {
    private String name;
    private Long startTimeInMillSec;

    Task(String name, Long startTimeInMs) {
        this.name = name;
        this.startTimeInMillSec = startTimeInMs;
    }
    public void execute() throws Exception {
        //
        Thread.sleep(10);
    }

    public String getName() {
        return name;
    }

}

/**
 * Requirement is that a client can create task with timestamp, you have 5 worker threads which will be picking thread
 * from queue so design a service which can execute these task in future.
 *
 */
public class FutureTaskSchedulingService {

    ExecutorService executorService = Executors.newScheduledThreadPool(3);
    // You can directly call executor service to schedule task and use
}
