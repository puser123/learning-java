package com.learning.java.lld.taskschedular.service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TaskManager {
    private ScheduledExecutorService executorService ;

    TaskManager() {
        executorService = Executors.newScheduledThreadPool(5);
    }

    public void addTask() {
        Thread thread = new Thread(() -> {});
        executorService.schedule(() -> {}, 10, TimeUnit.SECONDS);
    }
}
