package com.automation.utils;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Cookies;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Logs a one-line summary of every API call and keeps the details so they can be reported if a test fails.
 *
 * <p>Sensitive headers, all request cookies and sensitive JSON text fields are masked. URLs are not, so review this
 * class before using the framework with an API that carries secrets in them.
 */
public final class ApiLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(ApiLoggingFilter.class);
    private static final int MAX_BODY_LENGTH = 2_000;
    private static final Set<String> SENSITIVE_HEADERS =
            Set.of("authorization", "proxy-authorization", "cookie", "set-cookie", "x-api-key");

    // Usernames are masked only in requests, where they are login details. In responses they are ordinary data.
    private static final Pattern SENSITIVE_REQUEST_FIELDS = jsonTextFields("username|password|token");
    private static final Pattern SENSITIVE_RESPONSE_FIELDS = jsonTextFields("password|token");

    private static final ThreadLocal<List<String>> RECORDED_DETAILS = ThreadLocal.withInitial(ArrayList::new);

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpecification,
            FilterContext context) {
        // Recorded before sending, so the request is still available if the connection fails.
        record(describeRequest(request));

        long start = System.nanoTime();
        Response response = context.next(request, responseSpecification);
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        LOG.info("{} {} -> {} ({} ms)", request.getMethod(), request.getURI(), response.statusCode(), elapsedMs);
        record(describeResponse(response));
        return response;
    }

    /** Returns the exchanges recorded on this thread since the last call to {@link #clearRecordedDetails()}. */
    public static String recordedDetails() {
        return String.join(System.lineSeparator(), RECORDED_DETAILS.get());
    }

    public static void clearRecordedDetails() {
        RECORDED_DETAILS.remove();
    }

    private static void record(String details) {
        RECORDED_DETAILS.get().add(details);
        LOG.debug(details);
    }

    private static String describeRequest(FilterableRequestSpecification request) {
        Object body = request.getBody();
        return "REQUEST  %s %s%n%s%s%n%s".formatted(
                request.getMethod(),
                request.getURI(),
                describeHeaders(request.getHeaders()),
                describeCookies(request.getCookies()),
                body == null ? "<no body>" : describeBody(body.toString(), SENSITIVE_REQUEST_FIELDS));
    }

    private static String describeResponse(Response response) {
        return "RESPONSE %s%n%s%n%s".formatted(
                response.statusLine(),
                describeHeaders(response.headers()),
                describeBody(response.asString(), SENSITIVE_RESPONSE_FIELDS));
    }

    private static String describeCookies(Cookies cookies) {
        return cookies.asList().stream()
                .map(cookie -> System.lineSeparator() + "  Cookie: " + cookie.getName() + "=****")
                .collect(Collectors.joining());
    }

    private static String describeHeaders(Headers headers) {
        return headers.asList().stream()
                .map(ApiLoggingFilter::describeHeader)
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private static String describeHeader(Header header) {
        boolean sensitive = SENSITIVE_HEADERS.contains(header.getName().toLowerCase(Locale.ROOT));
        return "  " + header.getName() + ": " + (sensitive ? "****" : header.getValue());
    }

    /** Masks before truncating, so that a cut-off value cannot escape the mask. */
    private static String describeBody(String body, Pattern sensitiveFields) {
        return truncate(sensitiveFields.matcher(body).replaceAll("$1\"****\""));
    }

    private static Pattern jsonTextFields(String names) {
        return Pattern.compile("(\"(?:" + names + ")\"\\s*:\\s*)\"(?:[^\"\\\\]|\\\\.)*\"", Pattern.CASE_INSENSITIVE);
    }

    private static String truncate(String body) {
        return body.length() <= MAX_BODY_LENGTH
                ? body
                : body.substring(0, MAX_BODY_LENGTH) + "... [truncated, " + body.length() + " characters in total]";
    }
}
