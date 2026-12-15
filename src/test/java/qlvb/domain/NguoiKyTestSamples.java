package qlvb.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class NguoiKyTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static NguoiKy getNguoiKySample1() {
        return new NguoiKy().id(1L).thuTu(1);
    }

    public static NguoiKy getNguoiKySample2() {
        return new NguoiKy().id(2L).thuTu(2);
    }

    public static NguoiKy getNguoiKyRandomSampleGenerator() {
        return new NguoiKy().id(longCount.incrementAndGet()).thuTu(intCount.incrementAndGet());
    }
}
