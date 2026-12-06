package com.practice.wishlist.integration.marketplace.providers;

import com.practice.wishlist.dto.request.ProductMetadata;
import com.practice.wishlist.entity.Marketplace;
import com.practice.wishlist.integration.marketplace.MarketplaceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class KaspiProvider implements MarketplaceProvider {

    private final RestClient marketplaceRestClient;
    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(String url) {

        if (url == null || url.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(url);

            String host = uri.getHost();

            return "https".equalsIgnoreCase(uri.getScheme())
                    && host != null
                    && (host.equalsIgnoreCase("kaspi.kz")
                    || host.toLowerCase(Locale.ROOT)
                    .endsWith(".kaspi.kz"))
                    && uri.getPath() != null
                    && uri.getPath().startsWith("/shop/p/");

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @Override
    public ProductMetadata fetchProduct(String url) {

        if (!supports(url)) {
            throw new IllegalArgumentException(
                    "Invalid Kaspi product URL"
            );
        }

        String html;

        try {
            html = marketplaceRestClient.get()
                    .uri(URI.create(url))
                    .header(
                            HttpHeaders.USER_AGENT,
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                                    + "AppleWebKit/537.36 "
                                    + "(KHTML, like Gecko) "
                                    + "Chrome/131.0.0.0 Safari/537.36"
                    )
                    .header(
                            HttpHeaders.ACCEPT,
                            MediaType.TEXT_HTML_VALUE
                    )
                    .retrieve()
                    .body(String.class);

        } catch (RestClientException exception) {
            throw new RestClientException(
                    "Unable to access Kaspi product page"
            );
        }

        if (html == null || html.isBlank()) {
            throw new RestClientException(
                    "Kaspi returned an empty response"
            );
        }

        Document document = Jsoup.parse(html, url);

        JsonNode productNode = findProductNode(document);

        String title = firstNonBlank(
                jsonText(productNode, "name"),
                getMeta(document, "og:title"),
                getElementText(document, "h1"),
                document.title()
        );

        String description = firstNonBlank(
                jsonText(productNode, "description"),
                getMeta(document, "og:description"),
                getMeta(document, "description")
        );

        String imageUrl = firstNonBlank(
                jsonImage(productNode),
                getMeta(document, "og:image"),
                getMeta(document, "twitter:image")
        );

        BigDecimal price = firstNonNull(
                jsonPrice(productNode),
                parsePrice(getMeta(document, "product:price:amount")),
                parsePrice(getMeta(document, "itemprop:price"))
        );

        String currency = firstNonBlank(
                jsonCurrency(productNode),
                getMeta(document, "product:price:currency"),
                price != null ? "KZT" : null
        );

        if (title == null) {
            throw new RestClientException(
                    "Unable to extract product information from Kaspi"
            );
        }

        return new ProductMetadata(
                limitLength(title, 150),
                limitLength(description, 1000),
                imageUrl != null && imageUrl.length() <= 2048 ? imageUrl : null,
                price,
                currency,
                Marketplace.KASPI
        );
    }

    private String limitLength(String value, int maxLength) {
        if (value == null || value.codePointCount(0, value.length()) <= maxLength) {
            return value;
        }
        return value.substring(0, value.offsetByCodePoints(0, maxLength));
    }

    private JsonNode findProductNode(Document document) {

        for (var element : document.select(
                "script[type=application/ld+json]"
        )) {
            try {
                JsonNode root = objectMapper.readTree(element.data());

                JsonNode product = findProduct(root);

                if (product != null) {
                    return product;
                }

            } catch (Exception ignored) {
                // Некорректный JSON-LD пропускаем
            }
        }

        return null;
    }

    private JsonNode findProduct(JsonNode node) {

        if (node == null) {
            return null;
        }

        if (node.isArray()) {
            for (JsonNode child : node) {
                JsonNode result = findProduct(child);

                if (result != null) {
                    return result;
                }
            }
        }

        JsonNode type = node.get("@type");

        if (isProductType(type)) {
            return node;
        }

        if (node.has("@graph")) {
            return findProduct(node.get("@graph"));
        }

        return null;
    }

    private boolean isProductType(JsonNode type) {

        if (type == null) {
            return false;
        }

        if (type.isArray()) {
            for (JsonNode value : type) {
                if (isProductType(value)) {
                    return true;
                }
            }

            return false;
        }

        return type.asText().equalsIgnoreCase("Product")
                || type.asText().endsWith("/Product");
    }

    private String jsonText(JsonNode node, String field) {

        if (node == null) {
            return null;
        }

        JsonNode value = node.get(field);

        if (value == null || value.isNull()) {
            return null;
        }

        if (value.isObject() && value.has("name")) {
            return value.get("name").asText();
        }

        return value.isValueNode() ? value.asText() : null;
    }

    private String jsonImage(JsonNode node) {

        if (node == null) {
            return null;
        }

        JsonNode image = node.get("image");

        if (image == null || image.isNull()) {
            return null;
        }

        if (image.isArray()) {
            return image.isEmpty() ? null : image.get(0).asText();
        }

        if (image.isObject()) {
            return jsonText(image, "url");
        }

        return image.asText();
    }

    private BigDecimal jsonPrice(JsonNode node) {

        if (node == null) {
            return null;
        }

        JsonNode offers = node.get("offers");

        if (offers == null || offers.isNull()) {
            return null;
        }

        if (offers.isArray()) {
            return offers.isEmpty()
                    ? null
                    : extractOfferPrice(offers.get(0));
        }

        return extractOfferPrice(offers);
    }

    private BigDecimal extractOfferPrice(JsonNode offer) {

        if (offer == null) {
            return null;
        }

        JsonNode price = offer.has("lowPrice")
                ? offer.get("lowPrice")
                : offer.get("price");

        if (price == null || price.isNull()) {
            return null;
        }

        return parsePrice(price.asText());
    }

    private String jsonCurrency(JsonNode node) {

        if (node == null) {
            return null;
        }

        JsonNode offers = node.get("offers");

        if (offers == null || offers.isNull()) {
            return null;
        }

        JsonNode offer = offers.isArray()
                ? (offers.isEmpty() ? null : offers.get(0))
                : offers;

        if (offer == null) {
            return null;
        }

        JsonNode currency = offer.get("priceCurrency");

        return currency == null ? null : currency.asText();
    }

    private BigDecimal parsePrice(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(
                    value.replaceAll("[^0-9.]", "")
            );
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String getMeta(Document document, String property) {

        String value = document
                .select("meta[property=" + property + "]")
                .attr("content");

        if (value.isBlank()) {
            value = document
                    .select("meta[name=" + property + "]")
                    .attr("content");
        }

        return value.isBlank() ? null : value;
    }

    private String getElementText(Document document, String selector) {

        var element = document.selectFirst(selector);

        return element == null ? null : element.text();
    }

    private String firstNonBlank(String... values) {

        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        return null;
    }

    private BigDecimal firstNonNull(BigDecimal... values) {

        for (BigDecimal value : values) {
            if (value != null) {
                return value;
            }
        }

        return null;
    }
}