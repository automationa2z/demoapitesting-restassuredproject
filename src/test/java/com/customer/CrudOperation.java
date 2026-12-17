package com.customer;

import io.qameta.allure.*;
import io.qameta.allure.restassured.AllureRestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import static io.restassured.RestAssured.given;

@Epic("Epic-01")
@Feature("Get Create Update Delete Customer")
public class CrudOperation {

    private static final Logger logger = LogManager.getLogger(CrudOperation.class);

    public static HashMap<String, String> payload = new HashMap<>();
    @BeforeClass
    // need to generate this data before the tests
    public void generatePayload() {
        payload.put("name", "John Dow");
        payload.put("email", "jdow@gmail.com");
        payload.put("tier", "enterprise");
    }

    @Story("customer story no 1")
    @Test
    @Owner("MD")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that status code is 200 when we make get request to customers")
    public void makeGetRequest() {
        logger.info("\n**** -----> makeGetRequest test execution started.....");
        // Getting customers details
        given()
                .filter(new AllureRestAssured())
                .when()
                .get("https://api.qaautomationlabs.com/v1/customers?page=1&limit=10")
                .then()
                .statusCode(200)
                .statusLine("HTTP/1.1 200 OK")
                .header("Content-Type", "application/json; charset=utf-8");

    }

    @Story("customer story no 1")
    @Test
    @Owner("MD")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that status code is 201 when we make post request to customers")
    public void makePostRequest(){
        logger.info("\n**** -----> makePostRequest test execution started.....");
        given()
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(payload)
                .when()
                .post("https://api.qaautomationlabs.com/v1/customers")
                .then()
                .statusCode(201);

    }

    @Story("customer story no 2")
    @Test
    @Owner("MD")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that status code is 201 when we make post request to customers")
    public void makePutRequest() {
        logger.info("\n**** -----> makePutRequest test execution started.....");
        // make a put request to replace a customer
        given()
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(payload)
                .when()
                // failing the test using non functional url
                .put("https://api.qaautomationlabs.com/customers/1")
                .then()
                .statusCode(200);
    }


    @Story("customer story no 2")
    @Test
    @Owner("MD")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that status code is 204 when we make delete request to customers")
    public void makeDeleteRequest() {
        logger.info("\n**** -----> makeDeleteRequest test execution started.....");
        given()
                .filter(new AllureRestAssured())
                .when()
                .delete("https://api.qaautomationlabs.com/v1/customers/1")
                .then()
                .statusCode(204);
    }

}
