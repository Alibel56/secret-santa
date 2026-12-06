package com.practice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.notification.entity.NotificationDelivery;
import com.practice.notification.entity.NotificationType;
import com.practice.notification.repository.NotificationDeliveryRepository;
import com.practice.notification.scheduler.PartyDateReminderScheduler;
import com.practice.notification.service.NotificationDeliveryService;
import com.practice.wishlist.dto.request.ProductMetadata;
import com.practice.wishlist.entity.Marketplace;
import com.practice.wishlist.service.impl.ProductMetadataServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.hbm2ddl.create_namespaces=true",
        "spring.jpa.show-sql=false",
        "app.security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.notifications.delivery-delay-ms=3600000",
        "app.notifications.reminder-cron=-",
        "app.notifications.from=santa@example.test"
})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")
class BackendRegressionTest {

    private static final String SCHEMA = "santa_test_" + UUID.randomUUID().toString().replace("-", "");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("TEST_DB_URL"));
        registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("TEST_DB_USER", "postgres"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("TEST_DB_PASSWORD", ""));
        registry.add("spring.jpa.properties.hibernate.default_schema", () -> SCHEMA);
    }

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private NotificationDeliveryRepository deliveries;
    @Autowired private NotificationDeliveryService deliveryService;
    @Autowired private PartyDateReminderScheduler reminders;

    @MockitoBean private ProductMetadataServiceImpl products;
    @MockitoBean private JavaMailSender smtp;

    @Test
    void sendsAndReadsChatAcrossRequestsAndKeepsSantaAnonymous() throws Exception {
        Participant santa = register();
        Participant receiver = register();
        Participant stranger = register();
        String groupId = createGroup(santa, tomorrow().plusDays(1));
        joinGroup(groupId, santa, receiver);
        String drawId = read(call(post("/api/draws"), santa, Map.of("groupId", groupId))
                .andExpect(status().isCreated())).path("id").asText();

        String assignmentId = read(call(get("/api/draws/{id}/my-assignment", drawId), santa, null)
                .andExpect(status().isOk())).path("assignmentId").asText();
        String conversationId = read(call(get("/api/chats/{id}", assignmentId), santa, null)
                .andExpect(status().isOk())).path("id").asText();
        call(get("/api/chats"), receiver, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
        call(get("/api/chats"), stranger, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        List<NotificationDelivery> drawEmails = deliveries.findAll().stream()
                .filter(d -> d.getEventKey().equals(drawId)).toList();
        assertThat(drawEmails).hasSize(2);
        drawEmails.forEach(d -> deliveryService.deliver(d.getId()));
        verify(smtp).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, santa, "жеребьёвка")));
        verify(smtp).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, receiver, "жеребьёвка")));

        String messageUrl = "/api/chats/" + conversationId + "/messages";
        call(post(messageUrl), stranger, Map.of("content", "No access"))
                .andExpect(status().isForbidden());
        call(get(messageUrl), stranger, null).andExpect(status().isForbidden());

        JsonNode message = read(call(post(messageUrl), santa, Map.of("content", "  Привет!  "))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.senderId").value(santa.id())));
        UUID messageId = UUID.fromString(message.path("id").asText());
        assertThat(jdbc.queryForObject("select content from " + SCHEMA + ".chat_messages where id = ?",
                String.class, messageId)).isEqualTo("Привет!");
        call(get(messageUrl), receiver, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(messageId.toString()))
                .andExpect(jsonPath("$.content[0].content").value("Привет!"))
                .andExpect(jsonPath("$.content[0].senderId").isEmpty());

        NotificationDelivery messageEmail = deliveries.findAll().stream()
                .filter(d -> d.getEventKey().equals(messageId.toString())).findFirst().orElseThrow();
        doThrow(new MailSendException("SMTP unavailable")).doNothing().when(smtp)
                .send(argThat((SimpleMailMessage mail) -> addressedTo(mail, receiver, "новое сообщение")));
        deliveryService.deliver(messageEmail.getId());
        NotificationDelivery pending = deliveries.findById(messageEmail.getId()).orElseThrow();
        assertThat(pending.getSentAt()).isNull();
        assertThat(pending.getAttempts()).isEqualTo(1);
        assertThat(pending.getNextAttemptAt()).isNotNull();

        jdbc.update("update " + SCHEMA + ".notification_deliveries set next_attempt_at = CURRENT_TIMESTAMP where id = ?",
                messageEmail.getId());
        deliveryService.deliver(messageEmail.getId());
        deliveryService.deliver(messageEmail.getId());
        assertThat(deliveries.findById(messageEmail.getId()).orElseThrow().getSentAt()).isNotNull();
        verify(smtp, times(2)).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, receiver, "новое сообщение")));
        verify(smtp, never()).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, santa, "новое сообщение")));
    }

    @Test
    void updatesUnwantedCommentAndPreservesOmittedValue() throws Exception {
        Participant owner = register();
        Participant stranger = register();
        String id = read(call(post("/api/v1/unwanted-objects"), owner,
                Map.of("name", "Кружка", "comment", "Старый комментарий"))
                .andExpect(status().isCreated())).path("id").asText();
        String url = "/api/v1/unwanted-objects/" + id;
        call(put(url), stranger, Map.of("name", "Чужой подарок")).andExpect(status().isNotFound());

        String comment = "т".repeat(1000);
        call(put(url), owner, Map.of("name", "Новая кружка", "comment", comment))
                .andExpect(status().isOk()).andExpect(jsonPath("$.comment").value(comment));
        call(get(url), owner, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новая кружка"))
                .andExpect(jsonPath("$.comment").value(comment));
        call(put(url), owner, Map.of("name", "Термокружка")).andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value(comment));
        call(put(url), owner, Map.of("name", "Термокружка", "comments", "Текст из клиента"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.comment").value("Текст из клиента"));
        Map<String, Object> clearComment = new java.util.HashMap<>();
        clearComment.put("name", "Термокружка");
        clearComment.put("comment", null);
        call(put(url), owner, clearComment).andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").isEmpty());
        call(delete(url), owner, null).andExpect(status().isNoContent());
        call(get(url), owner, null).andExpect(status().isNotFound());
    }

    @Test
    void returnsWishlistItemIdAndDeletesOnlyOwnersItem() throws Exception {
        Participant owner = register();
        Participant stranger = register();
        String groupId = createGroup(owner, tomorrow().plusDays(1));
        String wishlistId = read(call(post("/api/wishlists"), owner, Map.of("groupId", groupId))
                .andExpect(status().isCreated())).path("id").asText();

        String productUrl = "https://kaspi.kz/shop/p/test/";
        when(products.fetchProduct(productUrl)).thenReturn(
                new ProductMetadata("Test product", "Description", null, BigDecimal.TEN, "KZT", Marketplace.KASPI));
        String itemId = read(call(post("/api/wishlists/{id}/items", wishlistId), owner,
                Map.of("productUrl", productUrl)).andExpect(status().isOk())).path("id").asText();
        String url = "/api/wishlists/items/" + itemId;

        call(delete(url), stranger, null).andExpect(status().isNotFound());
        call(get("/api/wishlists/{id}", wishlistId), owner, null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(itemId));
        call(delete(url), owner, null).andExpect(status().isNoContent());
        call(get("/api/wishlists/{id}", wishlistId), owner, null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
        assertThat(jdbc.queryForObject("select count(*) from " + SCHEMA + ".wishlist_items where id = ?",
                Long.class, UUID.fromString(itemId))).isZero();
    }

    @Test
    void sendsOneReminderPerMemberAndIgnoresRepeatedSchedulerRuns() throws Exception {
        Participant owner = register();
        Participant member = register();
        Participant stranger = register();
        String groupId = createGroup(owner, tomorrow());
        joinGroup(groupId, owner, member);

        reminders.sendPartyDateReminders();
        reminders.sendPartyDateReminders();
        List<NotificationDelivery> emails = deliveries.findAll().stream()
                .filter(d -> d.getType() == NotificationType.PARTY_DATE_REMINDER)
                .filter(d -> d.getGroup().getId().toString().equals(groupId)).toList();
        assertThat(emails).extracting(NotificationDelivery::getEmail)
                .containsExactlyInAnyOrder(owner.email(), member.email());
        emails.forEach(d -> deliveryService.deliver(d.getId()));
        emails.forEach(d -> deliveryService.deliver(d.getId()));

        verify(smtp).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, owner, "скоро праздник")));
        verify(smtp).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, member, "скоро праздник")));
        verify(smtp, never()).send(argThat((SimpleMailMessage mail) -> addressedTo(mail, stranger, "скоро праздник")));
        call(delete("/api/groups/{id}", groupId), owner, null).andExpect(status().isNoContent());
        assertThat(deliveries.findAllById(emails.stream().map(NotificationDelivery::getId).toList())).isEmpty();
    }

    private Participant register() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        JsonNode body = read(call(post("/auth/register"), null, Map.of(
                "firstName", "Test", "lastName", "User", "email", email, "password", "TestPassword123"))
                .andExpect(status().isCreated()));
        return new Participant(body.path("userId").asText(), email, body.path("accessToken").asText());
    }

    private String createGroup(Participant owner, LocalDate partyDate) throws Exception {
        call(post("/api/groups"), owner, Map.of("name", "Test group", "budget", 10000, "partyDate", partyDate))
                .andExpect(status().isCreated());
        return read(call(get("/api/groups/my"), owner, null).andExpect(status().isOk())).get(0).path("id").asText();
    }

    private void joinGroup(String groupId, Participant owner, Participant member) throws Exception {
        // Membership is established through the same endpoints a client uses.
        call(post("/api/groups/{id}/invitations/{userId}", groupId, member.id()), owner, null)
                .andExpect(status().is2xxSuccessful());
        call(post("/api/groups/{id}/invitations/approve", groupId), member, null)
                .andExpect(status().is2xxSuccessful());
    }

    private ResultActions call(MockHttpServletRequestBuilder request, Participant user, Object body) throws Exception {
        if (user != null) {
            request.header(AUTHORIZATION, "Bearer " + user.token());
        }
        if (body != null) {
            request.contentType(APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        return mvc.perform(request);
    }

    private JsonNode read(ResultActions response) throws Exception {
        return json.readTree(response.andReturn().getResponse().getContentAsByteArray());
    }

    private static boolean addressedTo(SimpleMailMessage mail, Participant recipient, String subject) {
        return mail != null && List.of(mail.getTo()).contains(recipient.email())
                && "santa@example.test".equals(mail.getFrom()) && mail.getSubject().contains(subject);
    }

    private LocalDate tomorrow() {
        return LocalDate.now(ZoneId.of(NotificationDeliveryService.PARTY_ZONE)).plusDays(1);
    }

    private record Participant(String id, String email, String token) {
    }
}
