package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LichSuKyTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static LichSuKy getLichSuKySample1() {
        return new LichSuKy().id(1L).maBamTruoc("maBamTruoc1").maBamSau("maBamSau1").thongBao("thongBao1");
    }

    public static LichSuKy getLichSuKySample2() {
        return new LichSuKy().id(2L).maBamTruoc("maBamTruoc2").maBamSau("maBamSau2").thongBao("thongBao2");
    }

    public static LichSuKy getLichSuKyRandomSampleGenerator() {
        return new LichSuKy()
            .id(longCount.incrementAndGet())
            .maBamTruoc(UUID.randomUUID().toString())
            .maBamSau(UUID.randomUUID().toString())
            .thongBao(UUID.randomUUID().toString());
    }
}
