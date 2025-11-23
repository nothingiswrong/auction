package com.auction.services.auction;

import com.auction.models.auction.Auction;
import com.auction.models.product.Product;
import com.auction.models.product.ProductQuality;
import com.auction.models.user.User;
import com.auction.models.product.SaleStatus;
import com.auction.models.user.UserRole;
import com.auction.repository.*;
import com.auction.services.order.OrderService;
import com.auction.services.wallet.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuctionServiceImplTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuctionRepository auctionRepository;
    @Mock
    private BidHistoryRepository bidHistoryRepository;
    @Mock
    private BidRepository bidRepository;

    @Mock
    private WalletService walletService;
    @Mock
    private OrderService orderService;
    @Mock
    private TransactionTemplate txTemplate;

    @InjectMocks
    AuctionServiceImpl auctionService;

    Product product;
    User seller;


    public AuctionServiceImplTest() {

    }

    @BeforeEach
    void setup() {
        seller = new User();
        seller.setId(1);
        seller.setName("Andrew");
        seller.setRole(UserRole.REGULAR);
        seller.setEmail("andrew@gmail.com");
        seller.setPasswordHash("1234");

        product = new Product();
        product.setId(1);
        product.setSaleStatus(SaleStatus.ON_SALE);
        product.setDescription("description");
        product.setPrice(new BigDecimal("100"));
        product.setSeller(seller);
        product.setQuality(ProductQuality.NEW);

        when(productRepository.findByIdWithLock(product.getId())).thenReturn(Optional.of(product));
        when(userRepository.getReferenceById(seller.getId())).thenReturn(seller);
    }

    @Test
    void startAuction() {
        when(auctionRepository.save(any(Auction.class))).thenReturn(new Auction());
        var startDTO = new AuctionStartDTO(
                product.getId(),
                new BigDecimal("50"),
                new BigDecimal("10"),
                new BigDecimal("200"),
                Instant.now().plusSeconds(60  * 60)
        );

        auctionService.startAuction(seller.getId(), startDTO );
        verify(auctionRepository).save(any(Auction.class));
    }

    @Test
    void cancelAuction() {

    }

    @Test
    void makeBid() {
    }

    @Test
    void buyAuction() {
    }

    @Test
    void getAuction() {
    }
}