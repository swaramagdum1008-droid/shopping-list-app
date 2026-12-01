package com.example.shopping;

import com.example.shopping.model.User;
import com.example.shopping.repository.ShoppingItemRepository;
import com.example.shopping.repository.UserRepository;
import com.example.shopping.service.CurrentUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShoppingApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ShoppingItemRepository itemRepository;
    @Autowired UserRepository userRepository;
    @MockBean JavaMailSender mailSender;

    /** Start every test with an empty list and no spending limit. */
    @BeforeEach
    void cleanUp() {
        itemRepository.deleteAll();
        User user = userRepository.findByUsername(CurrentUser.DEFAULT_USERNAME).orElseThrow();
        user.setSpendingLimit(null);
        userRepository.save(user);
    }

    private JsonNode addItem(String name, String price, int quantity) throws Exception {
        String body = "{\"name\":\"" + name + "\",\"price\":" + price + ",\"quantity\":" + quantity + "}";
        String response = mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response);
    }

    // ---------- story 1: view ----------

    @Test
    void emptyListAtStart() throws Exception {
        mvc.perform(get("/api/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));
    }

    // ---------- story 2: add ----------

    @Test
    void addedItemAppearsInList() throws Exception {
        addItem("Apples", "1.20", 3);
        mvc.perform(get("/api/list"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Apples"))
                .andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.items[0].purchased").value(false));
    }

    @Test
    void priceAndQuantityAreOptional() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Salt\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items[0].price").value(0.0))
                .andExpect(jsonPath("$.items[0].quantity").value(1));
    }

    @Test
    void duplicateItemIsRejectedIgnoringCaseAndSpaces() throws Exception {
        addItem("Milk", "1.00", 1);
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  mILK \",\"price\":1,\"quantity\":1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("\"mILK\" is already on your list"));
    }

    @Test
    void blankNameIsRejected() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \",\"price\":1,\"quantity\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Item name is required."));
    }

    @Test
    void missingNameIsRejected() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{\"price\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Item name is required."));
    }

    @Test
    void negativePriceIsRejected() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"price\":-1,\"quantity\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Price cannot be negative."));
    }

    // ---------- story 3: remove ----------

    @Test
    void removeItem() throws Exception {
        long id = addItem("Eggs", "2.00", 1).get("items").get(0).get("id").asLong();
        mvc.perform(delete("/api/items/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void removeUnknownItemGives404WithMessage() throws Exception {
        mvc.perform(delete("/api/items/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Item 999999 was not found"));
    }

    // ---------- story 4: cross off ----------

    @Test
    void markItemBoughtAndUndo() throws Exception {
        long id = addItem("Bread", "1.50", 1).get("items").get(0).get("id").asLong();
        mvc.perform(patch("/api/items/" + id + "/purchased").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchased\":true}"))
                .andExpect(jsonPath("$.items[0].purchased").value(true));
        mvc.perform(patch("/api/items/" + id + "/purchased").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchased\":false}"))
                .andExpect(jsonPath("$.items[0].purchased").value(false));
    }

    // ---------- story 5: saved between visits ----------

    @Test
    void listAndTickStateAreSaved() throws Exception {
        long id = addItem("Rice", "3.00", 1).get("items").get(0).get("id").asLong();
        mvc.perform(patch("/api/items/" + id + "/purchased").contentType(MediaType.APPLICATION_JSON)
                .content("{\"purchased\":true}"));
        // A fresh request reads it back from the database.
        mvc.perform(get("/api/list"))
                .andExpect(jsonPath("$.items[0].name").value("Rice"))
                .andExpect(jsonPath("$.items[0].purchased").value(true));
    }

    // ---------- story 6: reorder ----------

    @Test
    void reorderChangesTheOrderAndIsSaved() throws Exception {
        addItem("A", "1", 1);
        addItem("B", "1", 1);
        JsonNode items = addItem("C", "1", 1).get("items");
        long a = items.get(0).get("id").asLong();
        long b = items.get(1).get("id").asLong();
        long c = items.get(2).get("id").asLong();

        mvc.perform(put("/api/items/order").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ids\":[" + c + "," + a + "," + b + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("C"))
                .andExpect(jsonPath("$.items[1].name").value("A"))
                .andExpect(jsonPath("$.items[2].name").value("B"));

        mvc.perform(get("/api/list")).andExpect(jsonPath("$.items[0].name").value("C"));
    }

    @Test
    void reorderWithMissingItemIsRejected() throws Exception {
        addItem("A", "1", 1);
        JsonNode items = addItem("B", "1", 1).get("items");
        mvc.perform(put("/api/items/order").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ids\":[" + items.get(0).get("id").asLong() + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The new order must contain every item exactly once"));
    }

    // ---------- story 7: total ----------

    @Test
    void totalIsPriceTimesQuantity() throws Exception {
        addItem("Milk", "1.50", 2);    // 3.00
        addItem("Bread", "2.00", 1);   // 2.00
        mvc.perform(get("/api/list")).andExpect(jsonPath("$.total").value(5.0));
    }

    // ---------- story 8: spending limit ----------

    @Test
    void overBudgetFlagFollowsTheLimit() throws Exception {
        addItem("Cheese", "5.00", 1);

        mvc.perform(put("/api/limit").contentType(MediaType.APPLICATION_JSON).content("{\"limit\":4.00}"))
                .andExpect(jsonPath("$.overBudget").value(true));
        // Exactly on the limit is still inside the budget.
        mvc.perform(put("/api/limit").contentType(MediaType.APPLICATION_JSON).content("{\"limit\":5.00}"))
                .andExpect(jsonPath("$.overBudget").value(false));
        // No limit means never over budget.
        mvc.perform(put("/api/limit").contentType(MediaType.APPLICATION_JSON).content("{\"limit\":null}"))
                .andExpect(jsonPath("$.spendingLimit").isEmpty())
                .andExpect(jsonPath("$.overBudget").value(false));
    }

    @Test
    void negativeLimitIsRejected() throws Exception {
        mvc.perform(put("/api/limit").contentType(MediaType.APPLICATION_JSON).content("{\"limit\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Limit cannot be negative."));
    }

    // ---------- story 9: email ----------

    @Test
    void shareSendsAnEmail() throws Exception {
        addItem("Tea", "2.50", 1);
        mvc.perform(post("/api/share").contentType(MediaType.APPLICATION_JSON).content("{\"to\":\"partner@example.com\"}"))
                .andExpect(status().isOk());
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void shareRejectsBadEmailAddress() throws Exception {
        mvc.perform(post("/api/share").contentType(MediaType.APPLICATION_JSON).content("{\"to\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Please enter a valid email address."));
    }

    @Test
    void shareReportsMailServerProblems() throws Exception {
        doThrow(new MailSendException("down")).when(mailSender).send(any(SimpleMailMessage.class));
        mvc.perform(post("/api/share").contentType(MediaType.APPLICATION_JSON).content("{\"to\":\"partner@example.com\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Could not send the email. Please try again later."));
    }

    // ---------- story 10: login (not built yet) ----------

    // ---------- errors that can happen on any story ----------

    @Test
    void invalidJsonReturns400WithMessage() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The request body is missing or is not valid JSON."));
    }

    @Test
    void badIdInAddressReturns400() throws Exception {
        mvc.perform(patch("/api/items/abc/purchased").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchased\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The value of \"id\" is not valid."));
    }

    @Test
    void wrongMethodAndUnknownAddressKeepTheirStatus() throws Exception {
        mvc.perform(delete("/api/list")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    void unexpectedErrorGives500WithSafeMessage() throws Exception {
        // The mail sender is used here only as an easy way to cause an unexpected error.
        doThrow(new RuntimeException("secret internal detail")).when(mailSender).send(any(SimpleMailMessage.class));
        mvc.perform(post("/api/share").contentType(MediaType.APPLICATION_JSON).content("{\"to\":\"partner@example.com\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Something went wrong. Please try again later."));
    }
}