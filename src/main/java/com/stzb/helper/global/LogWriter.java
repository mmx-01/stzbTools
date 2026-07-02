package com.stzb.helper.global;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LogWriter {

    private static final int MAX_LOG_ENTRIES = 1000;
    private static final LogWriter instance = new LogWriter();

    private final List<String> entries = new ArrayList<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LogWriter() {
    }

    public static LogWriter getInstance() {
        return instance;
    }

    public void write(String message) {
        String ts = LocalDateTime.now().format(formatter);
        String line = "[" + ts + "] " + message;
        System.out.println(line);

        lock.writeLock().lock();
        try {
            entries.add(line);
            if (entries.size() > MAX_LOG_ENTRIES) {
                entries.remove(0);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<String> getLogs() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(entries);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void clear() {
        lock.writeLock().lock();
        try {
            entries.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }
}