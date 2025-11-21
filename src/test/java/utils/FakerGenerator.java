package utils;

import net.datafaker.Faker;
import java.util.Locale;

public class FakerGenerator {
    private static final Faker faker = new Faker(new Locale("ru"));

    public static String getRandomEmail() {
        return faker.internet().emailAddress();
    }

    public static String getRandomName() {
        return faker.name().firstName() + " " + faker.name().lastName();
    }

    public static String getRandomPassword() {
        return faker.regexify("[A-Za-z0-9!@#$%^&*()]{8,16}");
    }

    public static String getRandomFirstName() {
        return faker.name().firstName();
    }

    public static String getRandomLastName() {
        return faker.name().lastName();
    }
}