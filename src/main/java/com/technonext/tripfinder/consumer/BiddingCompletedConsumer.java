package com.technonext.tripfinder.consumer;

public interface BiddingCompletedConsumer {
    void consume(String message);
}
