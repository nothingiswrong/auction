package com.auction.services.auction;

import com.auction.exceptions.ForbiddenActionException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.auction.Auction;
import com.auction.models.auction.AuctionStatus;
import com.auction.models.auction.Bid;
import com.auction.models.auction.BidHistoryItem;
import com.auction.models.product.SaleStatus;
import com.auction.repository.*;
import com.auction.services.auction.scheduling.AuctionFinishJob;
import com.auction.services.auction.mapper.AuctionMapper;
import com.auction.services.auction.scheduling.ShiftAuctionWinnerJob;
import com.auction.services.order.OrderService;
import com.auction.services.wallet.WalletService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
@Slf4j
public class AuctionServiceImpl implements AuctionService {
    private ProductRepository productRepository;
    private UserRepository userRepository;
    private AuctionRepository auctionRepository;
    private BidHistoryRepository bidHistoryRepository;
    private BidRepository bidRepository;

    private WalletService walletService;
    private OrderService orderService;
    private Scheduler scheduler;

    private TransactionTemplate txTemplate;


    @Override
    @Transactional
    public long startAuction(long userId, AuctionStartDTO auctionStartDTO) {
        var product = productRepository.findByIdWithLock(auctionStartDTO.getProductId()).orElseThrow(
                () -> new NotFoundException(String.format("Product with id %d not found", auctionStartDTO.getProductId()))
        );
        if (product.getSeller().getId() != userId) {
            throw new NotFoundException(String.format("User with id %d not found", userId));
        }
        if (product.getSaleStatus() != SaleStatus.ON_SALE) {
            throw new IllegalAuctionStateException(String.format(
                    "Can't start auction of product with id %d because it's status is not ON_SALE", product.getId()));
        }
        product.setSaleStatus(SaleStatus.AUCTION);

        var auction = new Auction();
        auction.setAuctionEndTime(auctionStartDTO.getAuctionEndTime());
        auction.setStartPrice(auctionStartDTO.getStartPrice());
        auction.setMinStep(auctionStartDTO.getMinStep());
        auction.setProduct(product);
        auction.setBuySum(auctionStartDTO.getBuySum());
        auction.setOwner(userRepository.getReferenceById(userId));
        auction.setAuctionStatus(AuctionStatus.RUNNING);

        auction = auctionRepository.save(auction);
        try {
            scheduleAuctionFinishJob(auction);
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
        return auction.getId();
    }

    @Override
    @Transactional
    public void cancelAuction(long userId, long auctionId) {
        var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
        if (auction.getProduct().getSeller().getId() != userId) {
            throw new ForbiddenActionException(String.format("User with id %d cannot perform this action", userId));
        }
        auction.setAuctionStatus(AuctionStatus.CANCELED);
        var product = productRepository.findByIdWithLock(auction.getProduct().getId()).orElseThrow(
                () -> new NotFoundException(String.format("Product with id %d not found", auction.getProduct().getId()))
        );
        product.setSaleStatus(SaleStatus.ON_SALE);
        CompletableFuture.runAsync(() -> cleanupAfterAuctionCancelled(auction));
    }

    @Override
    @Transactional
    public void makeBid(long userId, long auctionId, BigDecimal sum) {
        var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException(String.format("User with id %d not found", userId));
        }
        if (auction.getAuctionStatus() != AuctionStatus.RUNNING) {
            throw new IllegalAuctionStateException(String.format("Auction with id %d is not running", auctionId));
        }
        var highestBidOptional = bidRepository.findTopByAuctionOrderBySumDesc(auction);
        var currentBidOptional = bidRepository.findByOwnerId(userId);
        if (sum.compareTo(auction.getStartPrice()) < 0) {
            throw new IllegalAuctionStateException("Sum is too low");
        }
        if (highestBidOptional.isPresent()) {
            if (sum.compareTo(highestBidOptional.get().getSum()) <= 0 || highestBidOptional.get().getOwner().getId() == userId) {
                throw new IllegalAuctionStateException("Bid conditions are violated");
            }
            if (sum.subtract(highestBidOptional.get().getSum()).compareTo(auction.getMinStep()) < 0) {
                throw new IllegalAuctionStateException("Sum is too low");
            }
        }
        Bid bid;
        if (currentBidOptional.isPresent()) {
            bid = currentBidOptional.get();
            bid.setTime(Instant.now());
            walletService.increaseReservedSumUntilNeededSum(userId, auction.getProduct().getId(), sum);
            bid.setSum(sum);
        } else {
            bid = new Bid();
            bid.setAuction(auction);
            bid.setOwner(userRepository.getReferenceById(userId));
            bid.setTime(Instant.now());
            walletService.increaseReservedSumUntilNeededSumOrCreate(userId, auction.getProduct().getId(), sum);
            bid.setSum(sum);
            bidRepository.save(bid);
        }
        bidHistoryRepository.save(new BidHistoryItem(bid));
    }

    @Override
    @Transactional
    public void buyAuction(long userId, long auctionId) {
        var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
        walletService.increaseReservedSumUntilNeededSumOrCreate(userId, auction.getProduct().getId(), auction.getBuySum());
        auction.setAuctionStatus(AuctionStatus.FINISHED_WITH_BUYOUT);
        auction.getProduct().setSaleStatus(SaleStatus.GOT_AUCTIONED);
        orderService.createAuctionPrizeOrder(userId, auction.getProduct().getId());
        CompletableFuture.runAsync(() -> cleanupAfterAuctionFinishedSuccessfully(auction, userId));
    }


    @Override
    public AuctionDTO getAuction(long auctionId) {
        var auction = auctionRepository.findById(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
        return AuctionMapper.toDto(auction, bidHistoryRepository);
    }

    private void cleanupAfterAuctionFinishedSuccessfully(Auction auction, long winnerId) {
        var bidsToRollBack = bidRepository.findAllByAuctionIdAndOwnerIdNot(auction.getId(), winnerId);
        rollbackBids(bidsToRollBack, auction.getProduct().getId());
        var bid = bidRepository.findByOwnerId(winnerId).orElseThrow(
                () -> new IllegalAuctionStateException(String.format("Couldn't fine auction winner with id %d", winnerId))
        );
        bidRepository.delete(bid);
    }

    private void cleanupAfterAuctionCancelled(Auction auction) {
        rollbackBids(bidRepository.findAllByAuctionId(auction.getId()), auction.getProduct().getId());
    }

    private void rollbackBids(Stream<Bid> bids, long productId) {
        txTemplate.execute(status -> {
            try {
                bids.forEach(bid -> {
                    walletService.freeReservedSum(bid.getOwner().getId(), productId);
                    bidRepository.delete(bid);
                });
            } catch (Exception e) {
                log.error("Error while rolling back bids of auction of product with id {}. {}", productId, e.getMessage());
                throw new RuntimeException(e);
            }
            return null;
        });
    }

    @Override
    public void finishAuctionByTime(long auctionId) {
        txTemplate.execute(status -> {
            var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                    () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
            );
            if (auction.getAuctionEndTime().compareTo(Instant.now()) < 0) {
                throw new IllegalAuctionStateException(String.format("The end time of the auction with id %d has not yet arrived", auctionId));
            }
            auction.setAuctionStatus(AuctionStatus.FINISHING);
            return null;
        });
        txTemplate.execute(status -> {
            var auction = auctionRepository.findByIdWithLock(auctionId).get();
            removeLateBidsAfterAuctionFinished(auction);
            var maxBid = bidRepository.findTopByAuctionIdOrderBySumDesc(auctionId).orElseThrow(
                    () -> new IllegalAuctionStateException(String.format("Failed to get max bid of auction with id %d", auctionId))
            );
            var winner = maxBid.getOwner();
            auction.setWinner(winner);
            auction.setAuctionStatus(AuctionStatus.FINISHED_BY_TIME);
            try {
                scheduleAuctionPrizeShift(auction);
            } catch (SchedulerException e) {
                throw new RuntimeException(e);
            }
            CompletableFuture.runAsync(() -> cleanupAfterAuctionFinishedSuccessfully(auction, winner.getId()));
            return null;
        });
    }

    private void removeLateBidsAfterAuctionFinished(Auction auction) {
        var lateBids = bidRepository.findByAuctionIdAndTimeGreaterThanEqual(auction.getId(), auction.getAuctionEndTime());
        var validBids = new ArrayList<Bid>();
        var inValidBids = new ArrayList<Bid>();
        for (var bid : lateBids) {
            var previousBidHistoryItemOptional = bidHistoryRepository.findTopByAuctionIdAndOwnerIdAndTimeLessThanOrderByTimeDesc(
                    auction.getId(), bid.getOwner().getId(), auction.getAuctionEndTime());
            if (previousBidHistoryItemOptional.isPresent()) {
                var previousBidHistoryItem = previousBidHistoryItemOptional.get();
                bid.setTime(previousBidHistoryItem.getTime());
                bid.setSum(previousBidHistoryItem.getSum());
                validBids.add(bid);
            } else {
                inValidBids.add(bid);
            }
        }
        bidRepository.deleteAll(inValidBids);
        bidRepository.saveAll(validBids);
    }

    private void scheduleAuctionFinishJob(Auction auction) throws SchedulerException {
        var jobKey = JobKey.jobKey(Long.toString(auction.getId()), "auctions");
        var jobDataMap = new JobDataMap();
        jobDataMap.put("auctionId", auction.getId());
        var jobDetail = JobBuilder.newJob(AuctionFinishJob.class)
                .withIdentity(jobKey)
                .usingJobData(jobDataMap)
                .storeDurably()
                .build();
        var trigger = TriggerBuilder.newTrigger()
                .withIdentity("Auction" + auction.getId() + "trigger", "auctions")
                .forJob(jobDetail)
                .startAt(Date.from(auction.getAuctionEndTime()))
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withMisfireHandlingInstructionFireNow())
                .build();
        scheduler.scheduleJob(jobDetail, trigger);
    }

    private void scheduleAuctionPrizeShift(Auction auction) throws SchedulerException {
        var jobKey = JobKey.jobKey(Long.toString(auction.getId()), "auctions");
        var jobDataMap = new JobDataMap();
        jobDataMap.put("auctionId", auction.getId());
        var jobDetail = JobBuilder.newJob(ShiftAuctionWinnerJob.class)
                .withIdentity(jobKey)
                .usingJobData(jobDataMap)
                .storeDurably()
                .build();
        var trigger = TriggerBuilder.newTrigger()
                .withIdentity("Auction" + auction.getId() + "trigger", "auctions")
                .forJob(jobDetail)
                .startAt(Date.from(Instant.now().plusSeconds(60 * 60 * 60 * 48)))
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withMisfireHandlingInstructionFireNow())
                .build();
        scheduler.scheduleJob(jobDetail, trigger);
    }
}
