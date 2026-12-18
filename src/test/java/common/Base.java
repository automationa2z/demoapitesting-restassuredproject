package common;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.Properties;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

public class Base {
    protected static Properties config = new Properties();
    protected static String sessionId;

    @BeforeClass
    public void setup() throws Exception {
        //Defaults to "qa" if running directly from an IDE without -Denv
        String env = System.getProperty("env", "qa");
        String propFile = env + ".properties";

        try(InputStream input = getClass().getClassLoader().getResourceAsStream(propFile)){
            if (input == null) {
                throw new RuntimeException("Configuration file not found: "+ propFile);
            }
            config.load(input);
        }

        RestAssured.baseURI = getBaseUrl();
        //RestAssured.basePath = "/v1";

        // 2. Fetch Session ID before applying global specs
        sessionId = fetchSessionId();

        // 3. Configure Global RequestSpecification
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                // Attach Session ID (use .addHeader() if your API uses a custom header instead of a cookie)
               // .addCookie("JSESSIONID", sessionId)
                // Attach Allure listener globally so all requests/responses appear in reports
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();

        // 4. Configure Global ResponseSpecification
        RestAssured.responseSpecification = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(5000L)) // Global SLA assertion (5 seconds)
                .log(LogDetail.ALL)
                .build();

        RestAssured.config = RestAssured.config()
                .logConfig(LogConfig.logConfig().blacklistDefaultSensitiveHeaders()
                        .enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL));

    }

    private String fetchSessionId() {
        // Make a clean login request without the global spec
        Response loginResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"username\": \"admin\", \"password\": \"secret123\"}")
                .when()
                .post("/auth/login");

        // Extract from Cookie (or use .jsonPath().getString("token") if returned in JSON body)
        return loginResponse.getCookie("JSESSIONID");
    }

    public static String getBaseUrl() {
        return config.getProperty("base.url");
    }


    public void blackListedHeadersTest(){
        given()
                // .pathParam("customerId", 10)
                .when()
                //.get("/v1/customers/{customerId}")

                //Inline (Unnamed) Path Parameters
                .get("/v1/customers/{customerId}", 1)
                .then()
                .statusCode(200)
                .header("Content-Type", "application/json; charset=utf-8")
                .log().all();
    }



}




