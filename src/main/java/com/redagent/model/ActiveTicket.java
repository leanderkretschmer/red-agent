package com.redagent.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class ActiveTicket {
    private Ticket ticket;
    private LocalDateTime startTime;
    private LocalDateTime pauseStartTime;
    private Duration pausedDuration;
    private boolean isPaused;
    private boolean isStopped;

    public ActiveTicket(Ticket ticket) {
        this.ticket = ticket;
        this.startTime = LocalDateTime.now();
        this.pausedDuration = Duration.ZERO;
        this.isPaused = false;
        this.isStopped = false;
    }

    public Duration getElapsedTime() {
        if (isStopped) {
            return Duration.ZERO;
        }
        
        LocalDateTime endTime = isPaused ? pauseStartTime : LocalDateTime.now();
        Duration elapsed = Duration.between(startTime, endTime);
        return elapsed.minus(pausedDuration);
    }

    public void pause() {
        if (!isPaused && !isStopped) {
            isPaused = true;
            pauseStartTime = LocalDateTime.now();
        }
    }

    public void resume() {
        if (isPaused && !isStopped) {
            LocalDateTime now = LocalDateTime.now();
            Duration pauseDuration = Duration.between(pauseStartTime, now);
            pausedDuration = pausedDuration.plus(pauseDuration);
            isPaused = false;
        }
    }

    public void stop() {
        isStopped = true;
        isPaused = false;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isStopped() {
        return isStopped;
    }
}

