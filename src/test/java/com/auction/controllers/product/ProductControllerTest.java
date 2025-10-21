package com.auction.controllers.product;

import com.auction.models.product.ProductQuality;
import com.auction.models.user.UserRole;
import com.auction.repository.ProductRepository;
import com.auction.services.auth.JwtUtils;
import com.auction.services.product.ProductCreationDTO;
import com.auction.services.product.ProductDetailsDTO;
import com.auction.services.product.ProductUpdateDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import com.auction.models.user.User;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ProductRepository productRepository;

    User requestUser;

    String accessToken;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setRequestUser() {
        requestUser = new User();
        requestUser.setId(1L);
        requestUser.setName("Alice");
        requestUser.setRole(UserRole.REGULAR);
        requestUser.setProfileImageUrl("https://example.com/images/alice.jpg");
        requestUser.setEmail("alice@example.com");
        requestUser.setPasswordHash("$2a$10$zwXuHuhWZ/ifwidQWqdRL.kFsIpehSowcKa68PPSs8F5xDCGKc9sK");
        accessToken = "Bearer " + jwtUtils.generateToken(requestUser.getId(), requestUser.getName(), requestUser.getRole());
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql",})
    void createProductSuccess() throws Exception {

        var dto = new ProductCreationDTO();
        dto.setName("Apple iPhone 14");
        dto.setPrice(new BigDecimal("799.99"));
        dto.setDescription("Brand new iPhone 14 with 128GB storage, Midnight color");
        dto.setProductQuality(ProductQuality.NEW);

        var productPart = new MockMultipartFile(
                "dto",
                "dto.json",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(dto)
        );

        var imagePart = new MockMultipartFile(
                "images",
                "image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                objectMapper.writeValueAsBytes("image".getBytes())
        );

        var idStr = mockMvc.perform(MockMvcRequestBuilders.multipart("/product/")
                        .file(productPart)
                        .file(imagePart)
                        .header("Authorization", accessToken)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertTrue(productRepository.existsById(Long.parseLong(idStr)));
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql",})
    void createProductFailed_InvalidAccessToken() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.multipart("/product/")
                        .header("Authorization", accessToken + "xxx")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isForbidden());
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void updateProductSuccess() throws Exception {
        var dto = new ProductUpdateDTO();
        dto.setId(101);
        dto.setName("Apple iPhone 14");
        dto.setPrice(new BigDecimal("799.99"));
        dto.setDescription("Brand new iPhone 14 with 128GB storage, Midnight color");

        mockMvc.perform(MockMvcRequestBuilders.put("/product/" + 101)
                        .header("Authorization", accessToken)
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    @Sql(scripts = {"/data/cleanup.sql", "/data/insert_test_data.sql"})
    void getProductSuccess() throws Exception {
        var productStr = mockMvc.perform(MockMvcRequestBuilders.get("/product/" + 101))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        var productDto = objectMapper.readValue(productStr, ProductDetailsDTO.class);
        assertNotNull(productDto);

    }


}