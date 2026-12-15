package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PhienBanTepTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static PhienBanTep getPhienBanTepSample1() {
        return new PhienBanTep().id(1L).phienBan(1).duongDan("duongDan1").maBam("maBam1");
    }

    public static PhienBanTep getPhienBanTepSample2() {
        return new PhienBanTep().id(2L).phienBan(2).duongDan("duongDan2").maBam("maBam2");
    }

    public static PhienBanTep getPhienBanTepRandomSampleGenerator() {
        return new PhienBanTep()
            .id(longCount.incrementAndGet())
            .phienBan(intCount.incrementAndGet())
            .duongDan(UUID.randomUUID().toString())
            .maBam(UUID.randomUUID().toString());
    }
}
