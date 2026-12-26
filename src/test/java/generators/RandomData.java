package generators;

import api.models.User;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomData {
    private RandomData() {
    }

    public static User user() {
        String username = "ui" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String password = "Test" + UUID.randomUUID().toString().substring(0, 8) + "7$";
        return new User(username, password);
    }

    public static String name() {
        return namePart() + " " + namePart();
    }

    public static String nameDifferentFrom(String previous) {
        String name;
        do {
            name = name();
        } while (name.equals(previous));
        return name;
    }

    private static String namePart() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder part = new StringBuilder();
        part.append((char) random.nextInt('A', 'Z' + 1));
        int length = random.nextInt(3, 10);
        while (part.length() < length) {
            part.append((char) random.nextInt('a', 'z' + 1));
        }
        return part.toString();
    }

    public static BigDecimal amount(BigDecimal min, BigDecimal max) {
        long minCents = min.movePointRight(2).longValueExact();
        long maxCents = max.movePointRight(2).longValueExact();
        long cents = ThreadLocalRandom.current().nextLong(minCents, maxCents + 1);
        return BigDecimal.valueOf(cents, 2);
    }
}
