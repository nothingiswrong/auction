package com.auction.services.auction;

import com.auction.models.auction.Auction;
import com.auction.models.auction.AuctionStatus;
import com.auction.models.auction.Bid;
import com.auction.models.product.SaleStatus;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.ProductRepository;
import com.auction.repository.WalletRepository;
import com.auction.services.wallet.exceptions.InsufficientFundsException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Slf4j
public class AuctionServiceFullTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("auctiondb")
            .withUsername("admin")
            .withPassword("admin");


    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    AuctionService auctionService;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    AuctionRepository auctionRepository;
    @Autowired
    WalletRepository walletRepository;
    @Autowired
    BidRepository bidRepository;
    @Autowired
    TransactionTemplate txTemplate;

    Auction auction;


    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void testStartAuctionSuccess() {
        var productId = 101L;
        var startDTO = new AuctionStartDTO(
                productId,
                new BigDecimal("50"),
                new BigDecimal("10"),
                new BigDecimal("200"),
                Instant.now().plusSeconds(60 * 60)
        );
        var id = auctionService.startAuction(1L, startDTO);
        var product = productRepository.findById(productId).get();
        assertEquals(SaleStatus.AUCTION, product.getSaleStatus());
        assertTrue(auctionRepository.existsById(id));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidSuccess() {
        var id = startAuction();
        auctionService.makeBid(1L, id, BigDecimal.valueOf(100));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidFailed_BidSumIsTooLow() {
        var id = startAuction();
        assertThrows(IllegalAuctionStateException.class,
                () -> auctionService.makeBid(1L, id, BigDecimal.valueOf(5)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidFailed_BidSumLessThanMinimalStep() {
        var id = startAuction();
        auctionService.makeBid(2L, id, BigDecimal.valueOf(60));
        assertThrows(IllegalAuctionStateException.class,
                () -> auctionService.makeBid(1L, id, BigDecimal.valueOf(65)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidFailed_PersonTriedToBidTwoTimesInARow() {
        var id = startAuction();
        auctionService.makeBid(2L, id, BigDecimal.valueOf(60));
        assertThrows(IllegalAuctionStateException.class,
                () -> auctionService.makeBid(2L, id, BigDecimal.valueOf(65)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidFailed_PersonTriedToBidWithInsufficientFunds() {
        var id = startAuction();
        var userId = 1L;
        var wallet = walletRepository.findByUserId(1L).get();
        wallet.setFreeBalance(BigDecimal.valueOf(10));
        walletRepository.save(wallet);

        assertThrows(InsufficientFundsException.class,
                () -> auctionService.makeBid(userId, id, BigDecimal.valueOf(120)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void makeBidFailed_AuctionIsNotRunning() {
        var id = startAuction();
        var auction = auctionRepository.findById(id).get();
        auction.setAuctionStatus(AuctionStatus.FINISHED_BY_TIME);
        auctionRepository.save(auction);

        assertThrows(IllegalAuctionStateException.class,
                () -> auctionService.makeBid(1L, id, BigDecimal.valueOf(120)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void buyAuctionSuccess() {
        var id = startAuction();
        var userId = 1L;
        var freeBalanceSum = walletRepository.findByUserId(userId).get().getFreeBalance();
        var auctionBuySum = auctionRepository.findById(id).get().getBuySum();
        auctionService.buyAuction(userId, id);
        assertEquals(AuctionStatus.FINISHED_WITH_BUYOUT, auctionRepository.findById(id).get().getAuctionStatus());
        assertEquals(freeBalanceSum.subtract(auctionBuySum), walletRepository.findByUserId(userId).get().getFreeBalance());
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void multipleBidsInvariant() throws InterruptedException {
        var wallets = walletRepository.findAll();
        for (var w: wallets) {
            w.setFreeBalance(BigDecimal.valueOf(1000000000));
        }
        walletRepository.saveAll(wallets);
        var random = new Random();
        var counter = new AtomicInteger(0);
        var tasksCount = 1000;
        var latch = new CountDownLatch(tasksCount);
        var executor = Executors.newFixedThreadPool(40);

        var userIds = new int[]{1, 2, 3};
        var auctionId = startAuction();

        for (int i = 0; i < tasksCount; i++) {
            int t = i;
            executor.submit(() -> {
                try {
                    var currentUserId = userIds[random.nextInt(userIds.length)];
                    var bidSum = generateBidSum(t);
                    auctionService.makeBid(currentUserId, auctionId, bidSum);
                } catch (Exception e) {
                    log.error("Error in bid: {}", e.getMessage());
                    counter.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        log.info("EXCEPTIONS: {}", counter.get());
        txTemplate.execute(status -> {
            var bids = bidRepository.findAllByAuctionId(auctionId).sorted(Comparator.comparing(Bid::getTime)).toList();
            for (int i = 1; i < bids.size(); i++) {
                assertTrue(bids.get(i).getSum().compareTo(bids.get(i-1).getSum()) > 0);
                assertTrue(bids.get(i).getOwner().getId() != bids.get(i-1).getOwner().getId());
            }
            return null;
        });
    }


    BigDecimal generateBidSum(int iteration) {
        var lowerBound = 100;
        var upperBound = 1000 * iteration;
        var sum = lowerBound + (upperBound - lowerBound) * Math.random();
        return BigDecimal.valueOf(sum);
    }


    private long startAuction() {
        var productId = 101L;
        var startDTO = new AuctionStartDTO(
                productId,
                new BigDecimal("50"),
                new BigDecimal("10"),
                new BigDecimal("200"),
                Instant.now().plusSeconds(60 * 60)
        );
        return auctionService.startAuction(1L, startDTO);
    }

} 

