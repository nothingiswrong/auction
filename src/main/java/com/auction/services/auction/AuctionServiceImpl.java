package com.auction.services.auction;

import com.auction.exceptions.ForbiddenActionException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.auction.Auction;
import com.auction.models.auction.AuctionStatus;
import com.auction.models.auction.Bid;
import com.auction.models.auction.BidHistoryItem;
import com.auction.models.product.SaleStatus;
import com.auction.repository.*;
import com.auction.services.order.OrderService;
import com.auction.services.wallet.WalletService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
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

    private TransactionTemplate txTemplate;


    @Override
    @Transactional
    public long startAuction(long userId, AuctionStartDTO auctionStartDTO) {
        var product = productRepository.findByIdWithLock(auctionStartDTO.getProductId()).orElseThrow(
                () -> new NotFoundException(String.format("Product with id %d not found", auctionStartDTO.getProductId()))
        );
        product.setSaleStatus(SaleStatus.AUCTION);

        var auction = new Auction();
        auction.setAuctionEndTime(auctionStartDTO.getAuctionEndTime());
        auction.setStartPrice(auctionStartDTO.getStartPrice());
        auction.setMinStep(auctionStartDTO.getMinStep());
        auction.setProduct(product);
        auction.setBuySum(auctionStartDTO.getBuySum());
        auction.setOwner(userRepository.getReferenceById(userId));

        return auctionRepository.save(auction).getId();
    }

    @Override
    @Transactional
    public void cancelAuction(long userId, long auctionId) {
        var auction = auctionRepository.findByIdWithLock(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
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
        var highestBidOptional = bidRepository.findTopByAuctionOrderBySumDesc(auction);
        var currentBidOptional = bidRepository.findByOwnerId(userId);
        if (highestBidOptional.isPresent() &&
                (sum.compareTo(highestBidOptional.get().getSum()) <= 0 || highestBidOptional.get().getOwner().getId() == userId)) {
            throw new ForbiddenActionException("Bid conditions are violated");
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
        auction.getProduct().setSaleStatus(SaleStatus.SOLD);
        orderService.createOrder(userId, auction.getProduct().getId());
        CompletableFuture.runAsync(() -> cleanupAfterAuctionFinishedSuccessfully(auction, userId));
    }


    @Override
    public AuctionDTO getAuction(long auctionId) {
        var auction = auctionRepository.findById(auctionId).orElseThrow(
                () -> new NotFoundException(String.format("Auction with id %d not found", auctionId))
        );
        return null;
    }

    private void cleanupAfterAuctionFinishedSuccessfully(Auction auction, long winnerId) {
        var bidsToRollBack = bidRepository.findAllByOwnerIdNot(winnerId);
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
            }
            return null;
        });
    }
}
