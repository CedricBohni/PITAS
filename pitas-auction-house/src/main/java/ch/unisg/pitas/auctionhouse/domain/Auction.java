package ch.unisg.pitas.auctionhouse.domain;

import lombok.Getter;
import lombok.Setter;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Domain entity that models an auction.
 */
@Getter
public class Auction {
    // Auctions have two possible states:
    // - open: waiting for bids
    // - closed: the auction deadline has expired, there may or may not be a winning bid
    public enum Status {
        OPEN, CLOSED
    }

    private final AuctionId auctionId;

    private AuctionStatus auctionStatus;

    // Identifier of the auction feed where this auction was started (can be null)
    @Setter
    private AuctionFeedId auctionFeedId;

    // URI that identifies the job for which the auction was launched. URIs are uniform identifiers
    // and can be referenced independent of context: because we have defined a uniform HTTP API for
    // PITAS-Jobs, we can dereference this URI to retrieve a complete representation of the
    // auctioned job.
    @Setter
    private CallbackUri callback;

    // The type of the job being auctioned. We could also retrieve the job type by dereferencing
    // the job's URI, but given that the bidding is defined primarily based on job types, knowing
    // the job type avoids an additional HTTP request.
    private final AuctionedJob job;

    // The deadline by which bids can be placed. Once the deadline expires, the auction is closed.
    private final AuctionDeadline deadline;

    // Available bids.
    private final List<Bid> bids;

    /**
     * Constructs an auction.
     *
     * @param job      the type of the job being auctioned
     * @param deadline the deadline by which the auction is open for bids
     */
    public Auction(AuctionedJob job, AuctionDeadline deadline) {
        // Generates an incremental identifier
        //ToDo give own UUID
        this.auctionId = new AuctionId(job.getJobId().value());
        this.auctionStatus = new AuctionStatus(Status.OPEN);
        this.job = job;
        this.deadline = deadline;
        this.bids = new ArrayList<>();
    }

    /**
     * Constructs an auction.
     *
     * @param job      the type of the job being auctioned
     * @param deadline the deadline by which the auction is open for bids
     * @param callback the callback URI of the auction
     */
    public Auction(AuctionId auctionId, CallbackUri callback,
                   AuctionedJob job, AuctionDeadline deadline, AuctionStatus status) {
        this.auctionId = auctionId;
        this.callback = callback;
        this.job = job;
        this.deadline = deadline;
        this.auctionStatus = status;
        this.bids = new ArrayList<>();
    }

    /**
     * Places a bid for this auction.
     *
     * @param bid the bid
     */
    public void addBid(Bid bid) {
        bids.add(bid);
    }

    /**
     * Selects a bid randomly from the bids available for this auction.
     *
     * @return a winning bid or Optional. Empty if no bid was made in this auction.
     */
    public Optional<Bid> selectBid() {
        if (bids.isEmpty()) {
            return Optional.empty();
        }

        int index = new Random().nextInt(bids.size());
        return Optional.of(bids.get(index));
    }

    /**
     * Checks if the auction is open for bids.
     *
     * @return true if open for bids, false if the auction is closed
     */
    public boolean isOpen() {
        return auctionStatus.value() == Status.OPEN;
    }

    /**
     * Closes the auction. Called by the StartAuctionService after the auction deadline has expired.
     */
    public void close() {
        auctionStatus = new AuctionStatus(Status.CLOSED);
    }

    /*
     * Definitions of Value Objects
     */


    public record AuctionId(String value) {
    }

    public record AuctionStatus(Status value) {
    }

    public record AuctionFeedId(String value) {
    }

    public record CallbackUri(URI value) {
    }

    public record AuctionDeadline(int value) {
    }
}
