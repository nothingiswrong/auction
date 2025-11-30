package com.auction.services.auction.scheduling;

import com.auction.exceptions.NotFoundException;
import com.auction.models.auction.AuctionStatus;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidHistoryRepository;
import com.auction.services.auction.IllegalAuctionStateException;
import com.auction.services.order.OrderService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

public class ShiftAuctionWinnerJob implements Job {
    @Autowired
    AuctionRepository auctionRepository;
    @Autowired
    BidHistoryRepository bidHistoryRepository;
    @Autowired
    OrderService orderService;
    @Autowired
    TransactionTemplate txTemplate;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        txTemplate.execute(status -> {
            var auctionId = (Long) jobExecutionContext.getJobDetail().getJobDataMap().get("auctionId");
            var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                    () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
            );
            if (auction.getAuctionStatus() != AuctionStatus.FINISHED_BY_TIME) {
                throw new IllegalAuctionStateException(String.format(
                        "Tried to shift auction winner, but auction with id %d was not FINISHED_BY_TIME", auctionId));
            }
            var previousWinner = auction.getWinner();
            orderService.deleteUsersOrderByProductId(previousWinner.getId(), auction.getProduct().getId());

            var winningBid = bidHistoryRepository.findTopByAuctionIdOrderBySumDesc(auctionId).orElseThrow(
                    () -> new NotFoundException(String.format("Failed to find winning bid in auction with id %d", auctionId))
            );
            var nextGreatestBidSum = bidHistoryRepository.findTopByAuctionIdAndSumLessThanOrderBySumDesc(auctionId,
                    winningBid.getSum());
            if (nextGreatestBidSum.isEmpty()) {
                return null;
            }
            var nextWinner = nextGreatestBidSum.get().getOwner();
            auction.setWinner(nextWinner);
            orderService.deleteUsersOrderByProductId(previousWinner.getId(), auction.getProduct().getId());
            orderService.createAuctionPrizeOrder(nextWinner.getId(), auction.getProduct().getId());
            //TODO: schedule again
            return null;
        });
    }
}
