package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ChucVuTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static ChucVu getChucVuSample1() {
        return new ChucVu().id(1L).ma("ma1").ten("ten1").capBac(1);
    }

    public static ChucVu getChucVuSample2() {
        return new ChucVu().id(2L).ma("ma2").ten("ten2").capBac(2);
    }

    public static ChucVu getChucVuRandomSampleGenerator() {
        return new ChucVu()
            .id(longCount.incrementAndGet())
            .ma(UUID.randomUUID().toString())
            .ten(UUID.randomUUID().toString())
            .capBac(intCount.incrementAndGet());
    }
}
