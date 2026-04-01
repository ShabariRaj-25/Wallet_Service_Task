package com.example.wallet;

import com.example.wallet.entity.Wallet;
import com.example.wallet.repository.WalletRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:postgresql://localhost:5432/wallet",
		"spring.datasource.username=user",
		"spring.datasource.password=pass"
})
@AutoConfigureMockMvc

class WalletApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private WalletRepository walletRepository;

	@Autowired
	private ObjectMapper objectMapper;

	private UUID walletId;

	@BeforeEach
	void setup() {
		walletRepository.deleteAll();
		walletId = UUID.randomUUID();
		Wallet wallet = new Wallet(walletId, 1000L, 0L);
		walletRepository.save(wallet);
	}

	@Test
	void testDeposit() throws Exception {
		String body = """
				{
				  "walletId": "%s",
				  "operationType": "DEPOSIT",
				  "amount": 500
				}
				""".formatted(walletId);

		mockMvc.perform(post("/api/v1/wallet")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk());
	}

	@Test
	void testWithdraw() throws Exception {
		String body = """
				{
				  "walletId": "%s",
				  "operationType": "WITHDRAW",
				  "amount": 500
				}
				""".formatted(walletId);

		mockMvc.perform(post("/api/v1/wallet")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk());
	}

	@Test
	void testGetBalance() throws Exception {
		mockMvc.perform(get("/api/v1/wallets/" + walletId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(1000));
	}

	@Test
	void testWalletNotFound() throws Exception {
		mockMvc.perform(get("/api/v1/wallets/" + UUID.randomUUID()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Wallet not found"));
	}

	@Test
	void testInsufficientFunds() throws Exception {
		String body = """
				{
				  "walletId": "%s",
				  "operationType": "WITHDRAW",
				  "amount": 9999
				}
				""".formatted(walletId);

		mockMvc.perform(post("/api/v1/wallet")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Insufficient balance"));
	}
}