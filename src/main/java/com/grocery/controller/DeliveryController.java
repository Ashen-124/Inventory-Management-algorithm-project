package com.grocery.controller;

import com.grocery.model.DeliveryRequest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

public class DeliveryController {
    private final Queue<DeliveryRequest> pending = new LinkedList<>();
    private final Deque<DeliveryRequest> processedStack = new ArrayDeque<>();

    public synchronized void addDeliveryRequest(DeliveryRequest request) {
        pending.add(request);
    }

    public synchronized Optional<DeliveryRequest> peekNext() {
        return Optional.ofNullable(pending.peek());
    }

    public synchronized Optional<DeliveryRequest> processNext() {
        DeliveryRequest request = pending.poll();
        if (request != null) {
            processedStack.push(request);
        }
        return Optional.ofNullable(request);
    }

    public synchronized Optional<DeliveryRequest> undoLastProcessed() {
        DeliveryRequest request = processedStack.poll();
        if (request != null) {
            ((LinkedList<DeliveryRequest>) pending).addFirst(request);
        }
        return Optional.ofNullable(request);
    }

    public synchronized List<DeliveryRequest> getPendingRequests() {
        return new ArrayList<>(pending);
    }

    public synchronized List<DeliveryRequest> getProcessedHistory() {
        return new ArrayList<>(processedStack);
    }
}

