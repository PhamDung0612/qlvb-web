package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DonViNhanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static DonViNhan getDonViNhanSample1() {
        return new DonViNhan().id(1L).ghiChu("ghiChu1");
    }

    public static DonViNhan getDonViNhanSample2() {
        return new DonViNhan().id(2L).ghiChu("ghiChu2");
    }

    public static DonViNhan getDonViNhanRandomSampleGenerator() {
        return new DonViNhan().id(longCount.incrementAndGet()).ghiChu(UUID.randomUUID().toString());
    }
}
