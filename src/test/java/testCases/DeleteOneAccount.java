package testCases;
import static io.restassured.RestAssured.*;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class DeleteOneAccount extends Authentication {

	String baseURI;
	String headerContentType;
	String deleteAccountEndPoint;
	String oneAccountEndPoint;
	
	
	public DeleteOneAccount() {
		baseURI = getProperty("base_uri");
		headerContentType = getProperty("header_content_type");		
		deleteAccountEndPoint = getProperty("delete_account_end_point");
		oneAccountEndPoint = getProperty("get_one_account_end_point");
	}
	
	@Test (priority=1)
	public void deleteOneAccount() {
		Response response=
		
		given()
			.baseUri(baseURI)
			.header("Content-Type", headerContentType)
			.header("Authorization", "Bearer "+ authenticateBearerToken())
			//.auth().preemptive().basic("demo@codefios.com", "abc123")
			.queryParam("account_id", 790)
			.log().all().
		when()
			.delete(deleteAccountEndPoint).
		then()
			.log().all()
			.extract().response();

		int statusCode = response.getStatusCode();
		System.out.println("Status code:"+statusCode);
		Assert.assertEquals(statusCode, 200, "Status codes are not matching.");
		
		String responseBody = response.getBody().asString();
		
		JsonPath jPath = new JsonPath(responseBody);
		String accountDeletedMessage = jPath.getString("message");
		Assert.assertEquals(accountDeletedMessage, "Account deleted successfully.", "Message does not match");
	}
	
	@Test (priority=2)
	public void getOneAccount() {
		
		Response response=
				
				given()
					.baseUri(baseURI)
					.header("Content-Type", headerContentType)
					.header("Authorization","Bearer "+ authenticateBearerToken())
				//	.header("Authorization", "Bearer " + generateBearerToken())
					.queryParam("account_id", 790)
					.log().all().
					
					
				when()
					.get(oneAccountEndPoint).
					
				then()
					.log().all()
					.extract().response();
		
		int statusCode = response.statusCode();
	//	Assert.assertEquals(statusCode, 404);
		SoftAssert softAssert = new SoftAssert();
		softAssert.assertEquals(statusCode, 200);
		
		String responseBody = response.body().asString();
		JsonPath jPath = new JsonPath(responseBody);
		String actualDeleteAccountMessage = jPath.getString("message");
		Assert.assertEquals(actualDeleteAccountMessage, "No Record Found");
	}
}
