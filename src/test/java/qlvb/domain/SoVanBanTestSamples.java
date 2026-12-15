package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SoVanBanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static SoVanBan getSoVanBanSample1() {
        return new SoVanBan().id(1L).ten("ten1").nam(1).soHienTai(1);
    }

    public static SoVanBan getSoVanBanSample2() {
        return new SoVanBan().id(2L).ten("ten2").nam(2).soHienTai(2);
    }

    public static SoVanBan getSoVanBanRandomSampleGenerator() {
        return new SoVanBan()
            .id(longCount.incrementAndGet())
            .ten(UUID.randomUUID().toString())
            .nam(intCount.incrementAndGet())
            .soHienTai(intCount.incrementAndGet());
    }
}
