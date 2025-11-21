import config.Endpoints;
import utils.FakerGenerator;
import io.restassured.RestAssured;
import org.junit.Before;

public class BaseTest {

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
    }

    protected String getRandomEmail() {
        return FakerGenerator.getRandomEmail();
    }

    protected String getRandomName() {
        return FakerGenerator.getRandomName();
    }

    protected String getRandomPassword() {
        return FakerGenerator.getRandomPassword();
    }

    protected final String PASSWORD = "password";
}