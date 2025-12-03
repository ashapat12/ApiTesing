package testCases;

import org.testng.Assert;

import org.testng.annotations.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import util.ConfigReader;

import static io.restassured.RestAssured.*;

import java.util.concurrent.TimeUnit;


public class GetAllAccounts extends Authentication {
	String baseURI;
	String allAccountEndPoint;
	String headerContentType;
	String authGetAllAccount;
	String firstAccountId;
	
	
	public GetAllAccounts() {
		baseURI = getProperty("base_uri");
		allAccountEndPoint = getProperty("get_all_account_end_point");
		headerContentType = getProperty("header_content_type");
		
	}
	
		@Test
		public void getAllAccount() {
			
			Response response=
					
			given()
				.baseUri(baseURI)
				.header("Content-Type", headerContentType)
				.auth().preemptive().basic("demo@codefios.com", "abc123")
				.log().all().
				
			when()
				.get(allAccountEndPoint).
				
			then()
				.log().all()
				.extract().response();
			
			int statusCode = response.getStatusCode();
			System.out.println("Status code" + statusCode);
			Assert.assertEquals(statusCode, 200, "Status codes are not matching");
			
			String actualHeaderContentType = response.getHeader("Content-Type");
			System.out.println("Response headder content type: " + actualHeaderContentType);
			Assert.assertEquals(actualHeaderContentType, headerContentType);
			
			String responseBody = response.getBody().asString();
			System.out.println("responseBody:" + responseBody);
			
			JsonPath jp = new JsonPath(responseBody);
			firstAccountId = jp.get("records[0].account_id");
			System.out.println("First account ID:"+ firstAccountId);
		
			if(firstAccountId != null) {
				System.out.println("First account ID is NOT null.");
			}else {
				System.out.println("First account ID is NULL");
			}
		}
}
