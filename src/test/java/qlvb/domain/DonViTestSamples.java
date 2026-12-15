package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class DonViTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static DonVi getDonViSample1() {
        return new DonVi().id(1L).ma("ma1").ten("ten1").thuTu(1);
    }

    public static DonVi getDonViSample2() {
        return new DonVi().id(2L).ma("ma2").ten("ten2").thuTu(2);
    }

    public static DonVi getDonViRandomSampleGenerator() {
        return new DonVi()
            .id(longCount.incrementAndGet())
            .ma(UUID.randomUUID().toString())
            .ten(UUID.randomUUID().toString())
            .thuTu(intCount.incrementAndGet());
    }
}
